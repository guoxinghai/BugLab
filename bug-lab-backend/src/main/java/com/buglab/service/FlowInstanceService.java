package com.buglab.service;

import com.buglab.common.Result;

import java.util.List;
import java.util.Map;

public interface FlowInstanceService {

    Result<Map<String, Object>> getPublishedFlows();

    Result<Void> startFlow(Map<String, Object> params, String token);

    Result<Map<String, Object>> getTodoList(Integer pageNum, Integer pageSize, String token);

    Result<Map<String, Object>> getMyStarted(Integer pageNum, Integer pageSize, String token);

    Result<Map<String, Object>> getMyHandled(Integer pageNum, Integer pageSize, String token);

    Result<Map<String, Object>> getFlowDetail(Long id);

    Result<Void> approve(Long id, String comment, Map<String, Object> formData, String token);

    Result<Void> reject(Long id, String comment, String token);

    Result<Map<String, Object>> getAssignableUsers(Long id);

    Result<Void> distribute(Long id, Map<String, Object> params, String token);

    Result<Map<String, Object>> getAllProcessingFlows(Integer pageNum, Integer pageSize, String keyword);

    Result<Void> deleteFlowInstance(Long id);
}
