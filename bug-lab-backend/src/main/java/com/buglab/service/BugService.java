package com.buglab.service;

import com.buglab.common.Result;
import com.buglab.entity.BugInfo;

import java.util.List;
import java.util.Map;

public interface BugService {

    Result<Map<String, Object>> listBugs(Integer pageNum, Integer pageSize, String bugName, String bugType);

    Result<Void> addBug(BugInfo bugInfo);

    Result<Void> updateBug(Long id, BugInfo bugInfo);

    Result<Void> deleteBug(Long id);

    Result<Void> toggleBug(Long id, Integer status);

    Result<Void> bindBug(Map<String, Object> params);

    Result<List<Map<String, Object>>> getBugBindings(Long bugId);

    Result<List<BugInfo>> getEnabledBugs(String targetType, String targetId);
}
