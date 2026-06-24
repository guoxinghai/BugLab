package com.buglab.service;

import com.buglab.common.Result;
import com.buglab.entity.FlowDefinition;

import java.util.Map;

public interface FlowDefinitionService {

    Result<Map<String, Object>> listFlows(Integer pageNum, Integer pageSize, String flowName);

    Result<Void> addFlow(FlowDefinition flowDefinition);

    Result<Void> updateFlow(Long id, FlowDefinition flowDefinition);

    Result<Void> deleteFlow(Long id);

    Result<Void> publishFlow(Long id);

    Result<Map<String, Object>> getFlowNodes(Long flowId);

    Result<Void> saveFlowNodes(Long flowId, Map<String, Object> params);
}
