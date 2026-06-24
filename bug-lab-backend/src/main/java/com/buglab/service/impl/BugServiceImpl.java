package com.buglab.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.buglab.common.Result;
import com.buglab.entity.BugBinding;
import com.buglab.entity.BugInfo;
import com.buglab.mapper.BugBindingMapper;
import com.buglab.mapper.BugInfoMapper;
import com.buglab.service.BugService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BugServiceImpl implements BugService {

    @Resource
    private BugInfoMapper bugInfoMapper;

    @Resource
    private BugBindingMapper bugBindingMapper;

    @Override
    public Result<Map<String, Object>> listBugs(Integer pageNum, Integer pageSize, String bugName, String bugType) {
        LambdaQueryWrapper<BugInfo> wrapper = new LambdaQueryWrapper<>();
        if (bugName != null && !bugName.isEmpty()) {
            wrapper.like(BugInfo::getBugName, bugName);
        }
        if (bugType != null && !bugType.isEmpty()) {
            wrapper.eq(BugInfo::getBugType, bugType);
        }
        wrapper.orderByDesc(BugInfo::getCreateTime);

        Page<BugInfo> page = new Page<>(pageNum, pageSize);
        IPage<BugInfo> pageResult = bugInfoMapper.selectPage(page, wrapper);

        Map<String, Object> data = new HashMap<>();
        data.put("records", pageResult.getRecords());
        data.put("total", pageResult.getTotal());

        return Result.success(data);
    }

    @Override
    @Transactional
    public Result<Void> addBug(BugInfo bugInfo) {
        bugInfo.setStatus(0); // 默认禁用
        bugInfoMapper.insert(bugInfo);
        return Result.success("添加Bug成功");
    }

    @Override
    @Transactional
    public Result<Void> updateBug(Long id, BugInfo bugInfo) {
        bugInfo.setId(id);
        bugInfoMapper.updateById(bugInfo);
        return Result.success("更新Bug成功");
    }

    @Override
    @Transactional
    public Result<Void> deleteBug(Long id) {
        bugInfoMapper.deleteById(id);
        // 删除绑定关系
        bugBindingMapper.deleteByBugId(id);
        return Result.success("删除Bug成功");
    }

    @Override
    @Transactional
    public Result<Void> toggleBug(Long id, Integer status) {
        BugInfo bug = new BugInfo();
        bug.setId(id);
        bug.setStatus(status);
        bugInfoMapper.updateById(bug);
        return Result.success(status == 1 ? "Bug已启用" : "Bug已禁用");
    }

    @Override
    @Transactional
    public Result<Void> bindBug(Map<String, Object> params) {
        Long bugId = Long.valueOf(params.get("bugId").toString());

        // 先删除原有绑定
        bugBindingMapper.deleteByBugId(bugId);

        // 添加新的绑定
        List<Map<String, Object>> bindings = (List<Map<String, Object>>) params.get("bindings");
        if (bindings != null) {
            for (Map<String, Object> binding : bindings) {
                BugBinding bugBinding = new BugBinding();
                bugBinding.setBugId(bugId);
                bugBinding.setTargetType((String) binding.get("targetType"));
                bugBinding.setTargetId((String) binding.get("targetId"));
                bugBindingMapper.insert(bugBinding);
            }
        }

        return Result.success("绑定成功");
    }

    @Override
    public Result<List<Map<String, Object>>> getBugBindings(Long bugId) {
        List<BugBinding> bindings = bugBindingMapper.selectByBugId(bugId);

        List<Map<String, Object>> result = new ArrayList<>();
        for (BugBinding binding : bindings) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", binding.getId());
            map.put("targetType", binding.getTargetType());
            map.put("targetId", binding.getTargetId());
            result.add(map);
        }

        return Result.success(result);
    }

    @Override
    public Result<List<BugInfo>> getEnabledBugs(String targetType, String targetId) {
        List<BugInfo> bugs = bugInfoMapper.selectEnabledByTarget(targetType, targetId);
        return Result.success(bugs);
    }
}
