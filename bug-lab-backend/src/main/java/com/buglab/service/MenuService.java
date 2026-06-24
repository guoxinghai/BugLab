package com.buglab.service;

import com.buglab.common.Result;
import com.buglab.entity.Menu;

import java.util.List;
import java.util.Map;

public interface MenuService {

    Result<List<Map<String, Object>>> getAllMenus();

    Result<List<Map<String, Object>>> getMenusByRoleId(Long roleId);

    Result<Void> assignMenus(Long roleId, List<Long> menuIds);
}
