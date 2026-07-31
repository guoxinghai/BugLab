package com.buglab.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.buglab.common.Result;
import com.buglab.entity.FlowDefinition;
import com.buglab.entity.FlowFormField;
import com.buglab.entity.FlowNode;
import com.buglab.mapper.FlowDefinitionMapper;
import com.buglab.mapper.FlowFormFieldMapper;
import com.buglab.mapper.FlowNodeMapper;
import com.buglab.service.FlowDefinitionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FlowDefinitionServiceImpl implements FlowDefinitionService {

    @Resource
    private FlowDefinitionMapper flowDefinitionMapper;

    @Resource
    private FlowFormFieldMapper flowFormFieldMapper;

    @Resource
    private FlowNodeMapper flowNodeMapper;

    @Override
    public Result<Map<String, Object>> listFlows(Integer pageNum, Integer pageSize, String flowName) {
        LambdaQueryWrapper<FlowDefinition> wrapper = new LambdaQueryWrapper<>();
        if (flowName != null && !flowName.isEmpty()) {
            wrapper.like(FlowDefinition::getFlowName, flowName);
        }
        wrapper.orderByDesc(FlowDefinition::getCreateTime);

        Page<FlowDefinition> page = new Page<>(pageNum, pageSize);
        IPage<FlowDefinition> pageResult = flowDefinitionMapper.selectPage(page, wrapper);

        Map<String, Object> data = new HashMap<>();
        data.put("records", pageResult.getRecords());
        data.put("total", pageResult.getTotal());

        return Result.success(data);
    }

    @Override
    @Transactional
    public Result<Void> addFlow(FlowDefinition flowDefinition) {
        flowDefinition.setStatus(0); // 草稿状态
        flowDefinitionMapper.insert(flowDefinition);
        return Result.success("添加流程成功");
    }

    @Override
    @Transactional
    public Result<Void> updateFlow(Long id, FlowDefinition flowDefinition) {
        // 已上线的流程不能修改
        FlowDefinition existing = flowDefinitionMapper.selectById(id);
        if (existing != null && existing.getStatus() == 1) {
            return Result.error("已上线的流程不能修改");
        }

        flowDefinition.setId(id);
        flowDefinitionMapper.updateById(flowDefinition);
        return Result.success("更新流程成功");
    }

    @Override
    @Transactional
    public Result<Void> deleteFlow(Long id) {
        flowDefinitionMapper.deleteById(id);
        // 删除关联的表单字段和节点
        flowFormFieldMapper.deleteByFlowId(id);
        flowNodeMapper.deleteByFlowId(id);
        return Result.success("删除流程成功");
    }

    @Override
    @Transactional
    public Result<Void> publishFlow(Long id) {
        FlowDefinition flow = flowDefinitionMapper.selectById(id);
        if (flow == null) {
            return Result.error("流程不存在");
        }

        // 检查是否有节点配置
        List<FlowNode> nodes = flowNodeMapper.selectByFlowId(id);
        if (nodes.isEmpty()) {
            return Result.error("请先配置流程节点");
        }

        flow.setStatus(1); // 上线状态
        flowDefinitionMapper.updateById(flow);
        return Result.success("流程已上线");
    }

    @Override
    public Result<Map<String, Object>> getFlowNodes(Long flowId) {
        List<FlowFormField> fields = flowFormFieldMapper.selectByFlowId(flowId);
        List<FlowNode> nodes = flowNodeMapper.selectByFlowId(flowId);

        Map<String, Object> data = new HashMap<>();
        data.put("fields", fields);
        data.put("nodes", nodes);

        return Result.success(data);
    }

    @Override
    @Transactional
    public Result<Void> saveFlowNodes(Long flowId, Map<String, Object> params) {
        // 先删除原有配置
        flowFormFieldMapper.deleteByFlowId(flowId);
        flowNodeMapper.deleteByFlowId(flowId);

        // 保存表单字段
        List<Map<String, Object>> fieldList = (List<Map<String, Object>>) params.get("fields");
        if (fieldList != null) {
            for (int i = 0; i < fieldList.size(); i++) {
                Map<String, Object> fieldMap = fieldList.get(i);
                FlowFormField field = new FlowFormField();
                field.setFlowId(flowId);
                field.setFieldName((String) fieldMap.get("fieldName"));
                field.setFieldType((String) fieldMap.get("fieldType"));
                // 顺序取数组下标，保证配置顺序与展示顺序一致
                field.setSort(i);
                // 长度上限（仅文本/多行文本有意义，空或0表示不限制）
                Object maxLengthObj = fieldMap.get("maxLength");
                if (maxLengthObj instanceof Number) {
                    field.setMaxLength(((Number) maxLengthObj).intValue());
                } else if (maxLengthObj instanceof String && !((String) maxLengthObj).trim().isEmpty()) {
                    try {
                        field.setMaxLength(Integer.parseInt(((String) maxLengthObj).trim()));
                    } catch (NumberFormatException ignore) {
                        field.setMaxLength(null);
                    }
                }
                // 是否必填：兼容 Number(1/0) 与 Boolean
                Object requiredObj = fieldMap.get("required");
                if (requiredObj instanceof Number) {
                    field.setRequired(((Number) requiredObj).intValue());
                } else if (requiredObj instanceof Boolean) {
                    field.setRequired(((Boolean) requiredObj) ? 1 : 0);
                } else {
                    field.setRequired(0);
                }
                flowFormFieldMapper.insert(field);
            }
        }

        // 保存流程节点
        List<Map<String, Object>> nodeList = (List<Map<String, Object>>) params.get("nodes");
        if (nodeList != null) {
            for (int i = 0; i < nodeList.size(); i++) {
                Map<String, Object> nodeMap = nodeList.get(i);
                FlowNode node = new FlowNode();
                node.setFlowId(flowId);
                node.setNodeName((String) nodeMap.get("nodeName"));
                node.setNodeType((String) nodeMap.get("nodeType"));
                // 安全转换 roleId（Integer/Long 兼容）
                Object roleIdObj = nodeMap.get("roleId");
                if (roleIdObj instanceof Number) {
                    node.setRoleId(((Number) roleIdObj).longValue());
                }
                // nodeOrder 由后端按数组顺序自动赋值
                node.setNodeOrder(i);
                Object rejectObj = nodeMap.get("rejectTarget");
                if (rejectObj instanceof Number) {
                    node.setRejectTarget(((Number) rejectObj).intValue());
                }
                flowNodeMapper.insert(node);
            }
        }

        return Result.success("保存成功");
    }
}
