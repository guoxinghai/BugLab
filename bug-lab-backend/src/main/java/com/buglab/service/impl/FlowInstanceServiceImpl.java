package com.buglab.service.impl;

import io.jsonwebtoken.Claims;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.buglab.common.Result;
import com.buglab.entity.*;
import com.buglab.mapper.FlowApprovalRecordMapper;
import com.buglab.mapper.FlowDefinitionMapper;
import com.buglab.mapper.FlowDistributionMapper;
import com.buglab.mapper.FlowFormFieldMapper;
import com.buglab.mapper.FlowInstanceMapper;
import com.buglab.mapper.FlowNodeMapper;
import com.buglab.mapper.UserRoleMapper;
import com.buglab.mapper.UserMapper;
import com.buglab.service.FlowInstanceService;
import com.buglab.utils.JwtUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FlowInstanceServiceImpl implements FlowInstanceService {

    @Resource
    private FlowInstanceMapper flowInstanceMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private FlowDefinitionMapper flowDefinitionMapper;

    @Resource
    private FlowNodeMapper flowNodeMapper;

    @Resource
    private FlowApprovalRecordMapper flowApprovalRecordMapper;

    @Resource
    private FlowFormFieldMapper flowFormFieldMapper;

    @Resource
    private FlowDistributionMapper flowDistributionMapper;

    @Resource
    private UserRoleMapper userRoleMapper;

    @Resource
    private JwtUtils jwtUtils;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Result<Map<String, Object>> getPublishedFlows() {
        LambdaQueryWrapper<FlowDefinition> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FlowDefinition::getStatus, 1);
        List<FlowDefinition> flows = flowDefinitionMapper.selectList(wrapper);

        Map<String, Object> data = new HashMap<>();
        data.put("records", flows);
        return Result.success(data);
    }

    @Override
    @Transactional
    public Result<Void> startFlow(Map<String, Object> params, String token) {
        try {
            Claims claims = jwtUtils.verifyToken(token.startsWith("Bearer ") ? token.substring(7) : token);
            Long userId = claims.get("userId", Long.class);
            String username = claims.get("username", String.class);

            Long flowId = Long.valueOf(params.get("flowId").toString());
            Map<String, Object> formData = (Map<String, Object>) params.get("formData");

            FlowDefinition flow = flowDefinitionMapper.selectById(flowId);
            if (flow == null || flow.getStatus() != 1) {
                return Result.error("流程不存在或未上线");
            }

            // 获取第一个节点（发起节点）
            List<FlowNode> nodes = flowNodeMapper.selectByFlowId(flowId);
            if (nodes.isEmpty()) {
                return Result.error("流程节点未配置");
            }

            // 权限校验：检查用户是否拥有发起节点的角色（发起人）
            FlowNode startNode = nodes.get(0);
            if (startNode.getRoleId() != null) {
                List<Long> userRoleIds = userRoleMapper.getRoleIdsByUserId(userId);
                if (!userRoleIds.contains(startNode.getRoleId())) {
                    return Result.error("您没有发起此流程的权限，需要发起人角色");
                }
            }

            // 校验表单字段（必填项 + 长度上限）
            Result<Void> fieldCheck = validateFormData(flowId, formData);
            if (fieldCheck != null) {
                return fieldCheck;
            }

            // 创建流程实例
            FlowInstance instance = new FlowInstance();
            instance.setFlowId(flowId);
            instance.setFlowName(flow.getFlowName());
            try {
                instance.setFormData(objectMapper.writeValueAsString(formData));
            } catch (Exception e) {
                instance.setFormData("{}");
            }
            instance.setStatus("processing");
            instance.setStartUserId(userId);
            instance.setStartUserName(username);

            // 设置当前节点为第一个节点之后的节点
            FlowNode nextNode = nodes.size() > 1 ? nodes.get(1) : null;
            instance.setCurrentNodeId(nextNode != null ? nextNode.getId() : null);

            flowInstanceMapper.insert(instance);

            // 记录发起记录
            FlowApprovalRecord record = new FlowApprovalRecord();
            record.setInstanceId(instance.getId());
            record.setNodeId(startNode.getId());
            record.setNodeName(startNode.getNodeName());
            record.setHandlerId(userId);
            record.setHandlerName(username);
            record.setAction("start");
            record.setComment("流程发起");
            flowApprovalRecordMapper.insert(record);

            return Result.success("流程发起成功");
        } catch (Exception e) {
            return Result.error("流程发起失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Map<String, Object>> getTodoList(Integer pageNum, Integer pageSize, String token) {
        try {
            Claims claims = jwtUtils.verifyToken(token.startsWith("Bearer ") ? token.substring(7) : token);
            Long userId = claims.get("userId", Long.class);

            // 获取用户角色
            List<Long> userRoleIds = userRoleMapper.getRoleIdsByUserId(userId);

            // 查询所有处理中的流程实例
            Page<FlowInstance> page = new Page<>(pageNum, pageSize);
            LambdaQueryWrapper<FlowInstance> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(FlowInstance::getStatus, "processing");
            wrapper.orderByDesc(FlowInstance::getCreateTime);

            IPage<FlowInstance> pageResult = flowInstanceMapper.selectPage(page, wrapper);

            // 按角色/分发记录过滤，并附加节点信息
            List<Map<String, Object>> filtered = new ArrayList<>();
            for (FlowInstance instance : pageResult.getRecords()) {
                if (instance.getCurrentNodeId() != null) {
                    FlowNode currentNode = flowNodeMapper.selectById(instance.getCurrentNodeId());
                    if (currentNode != null && canHandleNode(userId, instance, currentNode)) {
                        filtered.add(wrapInstanceWithNode(instance, currentNode));
                    }
                }
            }

            Map<String, Object> data = new HashMap<>();
            data.put("records", filtered);
            data.put("total", filtered.size());

            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取待办失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Map<String, Object>> getMyStarted(Integer pageNum, Integer pageSize, String token) {
        try {
            Claims claims = jwtUtils.verifyToken(token.startsWith("Bearer ") ? token.substring(7) : token);
            Long userId = claims.get("userId", Long.class);

            Page<FlowInstance> page = new Page<>(pageNum, pageSize);
            LambdaQueryWrapper<FlowInstance> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(FlowInstance::getStartUserId, userId);
            wrapper.orderByDesc(FlowInstance::getCreateTime);

            IPage<FlowInstance> pageResult = flowInstanceMapper.selectPage(page, wrapper);

            // 附加当前节点名称
            List<Map<String, Object>> records = new ArrayList<>();
            for (FlowInstance instance : pageResult.getRecords()) {
                FlowNode currentNode = instance.getCurrentNodeId() != null
                        ? flowNodeMapper.selectById(instance.getCurrentNodeId()) : null;
                records.add(wrapInstanceWithNode(instance, currentNode));
            }

            Map<String, Object> data = new HashMap<>();
            data.put("records", records);
            data.put("total", pageResult.getTotal());

            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取我发起的失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Map<String, Object>> getMyHandled(Integer pageNum, Integer pageSize, String token) {
        try {
            Claims claims = jwtUtils.verifyToken(token.startsWith("Bearer ") ? token.substring(7) : token);
            Long userId = claims.get("userId", Long.class);

            // 查询用户处理过的流程
            List<FlowInstance> instances = flowInstanceMapper.selectHandledByUserId(userId);

            // 附加当前节点名称
            List<Map<String, Object>> records = new ArrayList<>();
            for (FlowInstance instance : instances) {
                FlowNode currentNode = instance.getCurrentNodeId() != null
                        ? flowNodeMapper.selectById(instance.getCurrentNodeId()) : null;
                records.add(wrapInstanceWithNode(instance, currentNode));
            }

            Map<String, Object> data = new HashMap<>();
            data.put("records", records);
            data.put("total", records.size());

            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取我经办的失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Map<String, Object>> getFlowDetail(Long id) {
        FlowInstance instance = flowInstanceMapper.selectById(id);
        if (instance == null) {
            return Result.error("流程实例不存在");
        }

        // 获取审批记录
        List<FlowApprovalRecord> records = flowApprovalRecordMapper.selectByInstanceId(id);

        // 获取流程节点和表单字段定义（用于前端展示流转关系和字段值）
        List<FlowNode> nodes = flowNodeMapper.selectByFlowId(instance.getFlowId());
        List<FlowFormField> fields = flowFormFieldMapper.selectByFlowId(instance.getFlowId());

        Map<String, Object> data = new HashMap<>();
        data.put("instance", instance);
        data.put("records", records);
        data.put("nodes", nodes);
        data.put("fields", fields);

        return Result.success(data);
    }

    @Override
    @Transactional
    public Result<Void> approve(Long id, String comment, Map<String, Object> formData, String token) {
        try {
            Claims claims = jwtUtils.verifyToken(token.startsWith("Bearer ") ? token.substring(7) : token);
            Long userId = claims.get("userId", Long.class);
            String username = claims.get("username", String.class);

            FlowInstance instance = flowInstanceMapper.selectById(id);
            if (instance == null) {
                return Result.error("流程实例不存在");
            }

            if (!"processing".equals(instance.getStatus())) {
                return Result.error("流程已结束");
            }

            // 审批意见长度上限 100 字
            if (comment != null && comment.length() > 100) {
                return Result.error("审批意见长度不能超过100字");
            }

            // 获取当前节点
            FlowNode currentNode = flowNodeMapper.selectById(instance.getCurrentNodeId());
            if (currentNode == null) {
                return Result.error("当前节点不存在");
            }

            // 权限校验
            if (!canHandleNode(userId, instance, currentNode)) {
                return Result.error("您没有审批此节点的权限");
            }

            // 如果是发起节点（被驳回后重新提交/补正），允许更新表单数据并校验
            if ("start".equals(currentNode.getNodeType())) {
                if (formData != null && !formData.isEmpty()) {
                    Result<Void> fieldCheck = validateFormData(instance.getFlowId(), formData);
                    if (fieldCheck != null) {
                        return fieldCheck;
                    }
                    instance.setFormData(objectMapper.writeValueAsString(formData));
                }
            }

            // 记录审批
            FlowApprovalRecord record = new FlowApprovalRecord();
            record.setInstanceId(id);
            record.setNodeId(currentNode.getId());
            record.setNodeName(currentNode.getNodeName());
            record.setHandlerId(userId);
            record.setHandlerName(username);
            record.setAction("approve");
            record.setComment(comment);
            flowApprovalRecordMapper.insert(record);

            // 获取下一节点（跳过已分发的分发节点）
            List<FlowNode> nodes = flowNodeMapper.selectByFlowId(instance.getFlowId());
            FlowNode nextNode = getNextNodeSkippingDistributed(nodes, currentNode.getNodeOrder(), instance.getId());

            if (nextNode == null) {
                // 没有下一节点，流程结束（最后一个节点通过后流程办结）
                instance.setStatus("approved");
                instance.setCurrentNodeId(null);
            } else {
                // 流转到下一节点
                instance.setCurrentNodeId(nextNode.getId());
            }

            flowInstanceMapper.updateById(instance);

            return Result.success("审批通过");
        } catch (Exception e) {
            return Result.error("审批失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<Void> reject(Long id, String comment, String token) {
        try {
            Claims claims = jwtUtils.verifyToken(token.startsWith("Bearer ") ? token.substring(7) : token);
            Long userId = claims.get("userId", Long.class);
            String username = claims.get("username", String.class);

            FlowInstance instance = flowInstanceMapper.selectById(id);
            if (instance == null) {
                return Result.error("流程实例不存在");
            }

            FlowNode currentNode = flowNodeMapper.selectById(instance.getCurrentNodeId());
            if (currentNode == null) {
                return Result.error("当前节点不存在");
            }

            // 审批意见长度上限 100 字
            if (comment != null && comment.length() > 100) {
                return Result.error("审批意见长度不能超过100字");
            }

            // 权限校验
            if (!canHandleNode(userId, instance, currentNode)) {
                return Result.error("您没有驳回此节点的权限");
            }

            // 记录驳回
            FlowApprovalRecord record = new FlowApprovalRecord();
            record.setInstanceId(id);
            record.setNodeId(currentNode.getId());
            record.setNodeName(currentNode.getNodeName());
            record.setHandlerId(userId);
            record.setHandlerName(username);
            record.setAction("reject");
            record.setComment(comment);
            flowApprovalRecordMapper.insert(record);

            // 获取驳回目标节点
            Integer rejectTarget = currentNode.getRejectTarget();
            if (rejectTarget == null) {
                // 默认驳回发起节点
                rejectTarget = 0;
            }

            List<FlowNode> nodes = flowNodeMapper.selectByFlowId(instance.getFlowId());
            FlowNode targetNode = getNodeByOrder(nodes, rejectTarget);

            if (targetNode != null) {
                instance.setCurrentNodeId(targetNode.getId());
            }

            flowInstanceMapper.updateById(instance);

            return Result.success("驳回成功");
        } catch (Exception e) {
            return Result.error("驳回失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Map<String, Object>> getAssignableUsers(Long id) {
        FlowInstance instance = flowInstanceMapper.selectById(id);
        if (instance == null) {
            return Result.error("流程实例不存在");
        }

        // 获取审核员角色(roleId=2)和复核员角色(roleId=3)下的所有用户
        List<Map<String, Object>> auditors = userRoleMapper.selectUsersByRoleId(2L);
        List<Map<String, Object>> reviewers = userRoleMapper.selectUsersByRoleId(3L);

        Map<String, Object> data = new HashMap<>();
        data.put("auditors", auditors);
        data.put("reviewers", reviewers);

        return Result.success(data);
    }

    @Override
    @Transactional
    public Result<Void> distribute(Long id, Map<String, Object> params, String token) {
        try {
            Claims claims = jwtUtils.verifyToken(token.startsWith("Bearer ") ? token.substring(7) : token);
            Long userId = claims.get("userId", Long.class);
            String username = claims.get("username", String.class);

            FlowInstance instance = flowInstanceMapper.selectById(id);
            if (instance == null) {
                return Result.error("流程实例不存在");
            }

            if (!"processing".equals(instance.getStatus())) {
                return Result.error("流程已结束");
            }

            FlowNode currentNode = flowNodeMapper.selectById(instance.getCurrentNodeId());
            if (currentNode == null || !"distribute".equals(currentNode.getNodeType())) {
                return Result.error("当前节点不是分发节点");
            }

            // 权限校验
            if (!canHandleNode(userId, instance, currentNode)) {
                return Result.error("您没有操作此分发节点的权限");
            }

            // 获取分发数据
            List<Integer> auditorIds = (List<Integer>) params.get("auditorIds");
            List<Integer> reviewerIds = (List<Integer>) params.get("reviewerIds");

            if ((auditorIds == null || auditorIds.isEmpty()) && (reviewerIds == null || reviewerIds.isEmpty())) {
                return Result.error("请至少分配一个审核员或复核员");
            }

            // 保存分发记录
            saveDistributionRecords(instance.getId(), auditorIds, 2L); // 审核员 roleId=2
            saveDistributionRecords(instance.getId(), reviewerIds, 3L); // 复核员 roleId=3

            // 记录分发操作
            FlowApprovalRecord record = new FlowApprovalRecord();
            record.setInstanceId(id);
            record.setNodeId(currentNode.getId());
            record.setNodeName(currentNode.getNodeName());
            record.setHandlerId(userId);
            record.setHandlerName(username);
            record.setAction("distribute");
            record.setComment("分发处理人");
            flowApprovalRecordMapper.insert(record);

            // 流转到下一节点
            List<FlowNode> nodes = flowNodeMapper.selectByFlowId(instance.getFlowId());
            FlowNode nextNode = getNextNode(nodes, currentNode.getNodeOrder());

            if (nextNode == null) {
                instance.setStatus("approved");
                instance.setCurrentNodeId(null);
            } else {
                instance.setCurrentNodeId(nextNode.getId());
            }

            flowInstanceMapper.updateById(instance);

            return Result.success("分发成功");
        } catch (Exception e) {
            return Result.error("分发失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Map<String, Object>> getAllProcessingFlows(Integer pageNum, Integer pageSize, String keyword) {
        Page<FlowInstance> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<FlowInstance> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FlowInstance::getStatus, "processing");
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.like(FlowInstance::getFlowName, keyword.trim());
        }
        wrapper.orderByDesc(FlowInstance::getCreateTime);

        IPage<FlowInstance> pageResult = flowInstanceMapper.selectPage(page, wrapper);

        // 附加当前节点名称
        List<Map<String, Object>> records = new ArrayList<>();
        for (FlowInstance instance : pageResult.getRecords()) {
            FlowNode currentNode = instance.getCurrentNodeId() != null
                    ? flowNodeMapper.selectById(instance.getCurrentNodeId()) : null;
            Map<String, Object> map = wrapInstanceWithNode(instance, currentNode);
            // 附加审批记录数量
            List<FlowApprovalRecord> approvalRecords = flowApprovalRecordMapper.selectByInstanceId(instance.getId());
            map.put("_approvalCount", approvalRecords != null ? approvalRecords.size() : 0);
            records.add(map);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("records", records);
        data.put("total", pageResult.getTotal());

        return Result.success(data);
    }

    @Override
    @Transactional
    public Result<Void> deleteFlowInstance(Long id) {
        FlowInstance instance = flowInstanceMapper.selectById(id);
        if (instance == null) {
            return Result.error("流程实例不存在");
        }

        // 删除关联的审批记录
        flowApprovalRecordMapper.deleteByInstanceId(id);
        // 删除关联的分发记录
        flowDistributionMapper.deleteByInstanceId(id);
        // 删除流程实例
        flowInstanceMapper.deleteById(id);

        return Result.success("删除成功");
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 校验表单字段：必填项不能为空，文本/多行文本不能超过长度上限。
     * 通过校验返回 null，否则返回错误 Result。
     */
    private Result<Void> validateFormData(Long flowId, Map<String, Object> formData) {
        if (formData == null) {
            return null;
        }
        List<FlowFormField> fields = flowFormFieldMapper.selectByFlowId(flowId);
        for (FlowFormField field : fields) {
            Object val = formData.get(field.getFieldName());
            String str = (val == null) ? "" : val.toString();

            // 必填校验
            if (field.getRequired() != null && field.getRequired() == 1) {
                if (str.trim().isEmpty()) {
                    return Result.error("字段【" + field.getFieldName() + "】为必填项，请填写");
                }
            }

            // 长度上限校验（仅文本/多行文本）
            if (field.getMaxLength() != null && field.getMaxLength() > 0) {
                if (str.length() > field.getMaxLength()) {
                    return Result.error("字段【" + field.getFieldName() + "】长度不能超过" + field.getMaxLength() + "个字符");
                }
            }
        }
        return null;
    }

    /**
     * 判断用户是否有权限处理当前节点。
     * 规则：
     * 1. 若该节点之前存在分发节点，且该节点是 audit/review 类型：只有被分发的用户可处理
     * 2. 否则按角色判断：用户需拥有该节点绑定的角色
     */
    private boolean canHandleNode(Long userId, FlowInstance instance, FlowNode currentNode) {
        if (currentNode.getRoleId() == null) {
            return true; // 无角色限制
        }

        // 查找该节点之前是否存在分发节点
        List<FlowNode> allNodes = flowNodeMapper.selectByFlowId(instance.getFlowId());
        FlowNode distributeNode = findPreviousDistributeNode(allNodes, currentNode.getNodeOrder());

        // 分发节点之后且当前节点是 audit/review — 检查分发分配
        if (distributeNode != null
                && ("audit".equals(currentNode.getNodeType()) || "review".equals(currentNode.getNodeType()))) {
            List<FlowDistribution> distributions = flowDistributionMapper
                    .selectByInstanceAndRole(instance.getId(), currentNode.getRoleId());
            for (FlowDistribution dist : distributions) {
                if (dist.getUserId().equals(userId)) {
                    return true;
                }
            }
            return false;
        }

        // 默认角色校验
        List<Long> userRoleIds = userRoleMapper.getRoleIdsByUserId(userId);
        return userRoleIds.contains(currentNode.getRoleId());
    }

    /**
     * 查找当前节点之前的分发节点
     */
    private FlowNode findPreviousDistributeNode(List<FlowNode> nodes, int currentNodeOrder) {
        for (FlowNode node : nodes) {
            if ("distribute".equals(node.getNodeType()) && node.getNodeOrder() < currentNodeOrder) {
                return node;
            }
        }
        return null;
    }

    /**
     * 保存分发记录
     */
    private void saveDistributionRecords(Long instanceId, List<Integer> userIds, Long roleId) {
        if (userIds == null || userIds.isEmpty()) return;
        for (Integer uid : userIds) {
            // 查询用户名
            com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.buglab.entity.User> wrapper =
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
            wrapper.eq(com.buglab.entity.User::getId, uid.longValue());
            com.buglab.entity.User user = userMapper.selectById(uid.longValue());

            FlowDistribution dist = new FlowDistribution();
            dist.setInstanceId(instanceId);
            dist.setRoleId(roleId);
            dist.setUserId(uid.longValue());
            dist.setUserName(user != null ? user.getUsername() : String.valueOf(uid));
            flowDistributionMapper.insert(dist);
        }
    }

    private FlowNode getNextNode(List<FlowNode> nodes, int currentOrder) {
        for (FlowNode node : nodes) {
            if (node.getNodeOrder() > currentOrder) {
                return node;
            }
        }
        return null;
    }

    /**
     * 获取下一个节点，跳过已经分发过的分发节点。
     * 场景：驳回后重新提交时，分发节点不应该再次经过。
     */
    private FlowNode getNextNodeSkippingDistributed(List<FlowNode> nodes, int currentOrder, Long instanceId) {
        // 检查该实例是否已有分发记录
        List<FlowDistribution> existingDistributions = flowDistributionMapper.selectByInstanceId(instanceId);
        boolean alreadyDistributed = existingDistributions != null && !existingDistributions.isEmpty();

        FlowNode nextNode = getNextNode(nodes, currentOrder);
        while (nextNode != null && "distribute".equals(nextNode.getNodeType()) && alreadyDistributed) {
            nextNode = getNextNode(nodes, nextNode.getNodeOrder());
        }
        return nextNode;
    }

    private FlowNode getNodeByOrder(List<FlowNode> nodes, int order) {
        for (FlowNode node : nodes) {
            if (node.getNodeOrder() == order) {
                return node;
            }
        }
        return nodes.get(0); // 默认返回第一个节点
    }

    /**
     * 将 FlowInstance 转为 Map，并附加当前节点的名称和类型信息
     */
    private Map<String, Object> wrapInstanceWithNode(FlowInstance instance, FlowNode currentNode) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", instance.getId());
        map.put("flowId", instance.getFlowId());
        map.put("flowName", instance.getFlowName());
        map.put("formData", instance.getFormData());
        map.put("status", instance.getStatus());
        map.put("currentNodeId", instance.getCurrentNodeId());
        map.put("startUserId", instance.getStartUserId());
        map.put("startUserName", instance.getStartUserName());
        map.put("createTime", instance.getCreateTime());
        map.put("updateTime", instance.getUpdateTime());
        if (currentNode != null) {
            map.put("_nodeName", currentNode.getNodeName());
            map.put("_nodeType", currentNode.getNodeType());
        } else {
            map.put("_nodeName", "已结束");
            map.put("_nodeType", "end");
        }
        return map;
    }
}
