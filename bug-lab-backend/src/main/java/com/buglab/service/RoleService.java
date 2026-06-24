package com.buglab.service;

import com.buglab.common.Result;
import com.buglab.entity.Role;

import java.util.List;

public interface RoleService {

    Result<List<Role>> listRoles();

    Result<Void> addRole(Role role);

    Result<Void> updateRole(Long id, Role role);

    Result<Void> deleteRole(Long id);
}
