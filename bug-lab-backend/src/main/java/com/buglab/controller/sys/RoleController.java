package com.buglab.controller.sys;

import com.buglab.common.Result;
import com.buglab.entity.Role;
import com.buglab.service.RoleService;
import com.buglab.service.MenuService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/role")
public class RoleController {

    @Resource
    private RoleService roleService;

    @Resource
    private MenuService menuService;

    @GetMapping("/list")
    public Result<List<Role>> listRoles() {
        return roleService.listRoles();
    }

    @GetMapping("/menus/all")
    public Result<List<Map<String, Object>>> getAllMenus() {
        return menuService.getAllMenus();
    }

    @GetMapping("/menus/{roleId}")
    public Result<List<Map<String, Object>>> getRoleMenus(@PathVariable Long roleId) {
        return menuService.getMenusByRoleId(roleId);
    }

    @PostMapping("/assign-menus/{roleId}")
    public Result<Void> assignMenus(@PathVariable Long roleId, @RequestBody Map<String, List<Long>> params) {
        return menuService.assignMenus(roleId, params.get("menuIds"));
    }
}
