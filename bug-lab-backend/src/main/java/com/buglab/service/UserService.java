package com.buglab.service;

import com.buglab.common.Result;
import com.buglab.entity.User;

import java.util.List;
import java.util.Map;

public interface UserService {

    Result<Map<String, Object>> login(String username, String password);

    Result<Map<String, Object>> getUserInfo(String token);

    Result<Map<String, Object>> listUsers(Integer pageNum, Integer pageSize, String name, Long roleId, Integer status);

    Result<Void> addUser(User user);

    Result<Void> updateUser(Long id, User user);

    Result<Void> deleteUser(Long id);

    Result<Void> resetPassword(Long id);

    Result<Void> assignRoles(Long userId, List<Long> roleIds);
}
