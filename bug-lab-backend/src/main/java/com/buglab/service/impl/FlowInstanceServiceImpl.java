package com.buglab.service.impl;

import io.jsonwebtoken.Claims;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.buglab.common.Result;
import com.buglab.entity.*;
import com.buglab.mapper.FlowApprovalRecordMapper;
import com.buglab.mapper.FlowDefinitionMapper;
import com.buglab.mapper.FlowInstanceMapper;
import com.buglab.mapper.FlowNodeMapper;
import com.buglab.mapper.UserRoleMapper;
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
    private FlowDefinitionMapper flowDefinitionMapper;

    @Resource
    private FlowNodeMapper flowNodeMapper;

    @Resource
    private FlowApprovalRecordMapper flowApprovalRecordMapper;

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

            // 按角色过滤：只返回当前节点角色与用户角色匹配的实例
            List<FlowInstance> filtered = new ArrayList<>();
            for (FlowInstance instance : pageResult.getRecords()) {
                if (instance.getCurrentNodeId() != null) {
                    FlowNode currentNode = flowNodeMapper.selectById(instance.getCurrentNodeId());
                    if (currentNode != null && currentNode.getRoleId() != null
                            && userRoleIds.contains(currentNode.getRoleId())) {
                        filtered.add(instance);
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

            Map<String, Object> data = new HashMap<>();
            data.put("records", pageResult.getRecords());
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

            Map<String, Object> data = new HashMap<>();
            data.put("records", instances);
            data.put("total", instances.size());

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

        Map<String, Object> data = new HashMap<>();
        data.put("instance", instance);
        data.put("records", records);

        return Result.success(data);
    }

    @Override
    @Transactional
    public Result<Void> approve(Long id, String comment, String token) {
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

            // 获取当前节点
            FlowNode currentNode = flowNodeMapper.selectById(instance.getCurrentNodeId());
            if (currentNode == null) {
                return Result.error("当前节点不存在");
            }

            // 权限校验：检查用户是否拥有当前节点所需的角色
            if (currentNode.getRoleId() != null) {
                List<Long> userRoleIds = userRoleMapper.getRoleIdsByUserId(userId);
                if (!userRoleIds.contains(currentNode.getRoleId())) {
                    return Result.error("您没有审批此节点的权限");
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

            // 获取下一节点
            List<FlowNode> nodes = flowNodeMapper.selectByFlowId(instance.getFlowId());
            FlowNode nextNode = getNextNode(nodes, currentNode.getNodeOrder());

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

            // 权限校验：检查用户是否拥有当前节点所需的角色
            if (currentNode.getRoleId() != null) {
                List<Long> userRoleIds = userRoleMapper.getRoleIdsByUserId(userId);
                if (!userRoleIds.contains(currentNode.getRoleId())) {
                    return Result.error("您没有驳回此节点的权限");
                }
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

    private FlowNode getNextNode(List<FlowNode> nodes, int currentOrder) {
        for (FlowNode node : nodes) {
            if (node.getNodeOrder() > currentOrder) {
                return node;
            }
        }
        return null;
    }

    private FlowNode getNodeByOrder(List<FlowNode> nodes, int order) {
        for (FlowNode node : nodes) {
            if (node.getNodeOrder() == order) {
                return node;
            }
        }
        return nodes.get(0); // 默认返回第一个节点
    }
}
