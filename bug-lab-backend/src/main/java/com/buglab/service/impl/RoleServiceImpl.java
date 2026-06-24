package com.buglab.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.buglab.common.Result;
import com.buglab.entity.Role;
import com.buglab.mapper.RoleMapper;
import com.buglab.service.RoleService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class RoleServiceImpl implements RoleService {

    @Resource
    private RoleMapper roleMapper;

    @Override
    public Result<List<Role>> listRoles() {
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Role::getId);
        List<Role> roles = roleMapper.selectList(wrapper);
        return Result.success(roles);
    }

    @Override
    public Result<Void> addRole(Role role) {
        roleMapper.insert(role);
        return Result.success("添加角色成功");
    }

    @Override
    public Result<Void> updateRole(Long id, Role role) {
        role.setId(id);
        roleMapper.updateById(role);
        return Result.success("更新角色成功");
    }

    @Override
    public Result<Void> deleteRole(Long id) {
        // 预置角色不能删除
        Role role = roleMapper.selectById(id);
        if (role != null && role.getRoleType() == 1) {
            return Result.error("预置角色不能删除");
        }
        roleMapper.deleteById(id);
        return Result.success("删除角色成功");
    }
}
