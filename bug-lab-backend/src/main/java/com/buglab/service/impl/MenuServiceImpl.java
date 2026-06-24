package com.buglab.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.buglab.common.Result;
import com.buglab.entity.Menu;
import com.buglab.mapper.MenuMapper;
import com.buglab.mapper.RoleMenuMapper;
import com.buglab.service.MenuService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class MenuServiceImpl implements MenuService {

    @Resource
    private MenuMapper menuMapper;

    @Resource
    private RoleMenuMapper roleMenuMapper;

    @Override
    public Result<List<Map<String, Object>>> getAllMenus() {
        LambdaQueryWrapper<Menu> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Menu::getParentId).orderByAsc(Menu::getSort);
        List<Menu> menus = menuMapper.selectList(wrapper);
        return Result.success(buildMenuTree(menus));
    }

    @Override
    public Result<List<Map<String, Object>>> getMenusByRoleId(Long roleId) {
        List<Menu> menus = menuMapper.selectMenusByRoleId(roleId);
        return Result.success(buildMenuTree(menus));
    }

    @Override
    @Transactional
    public Result<Void> assignMenus(Long roleId, List<Long> menuIds) {
        // 先删除原有菜单权限
        roleMenuMapper.deleteByRoleId(roleId);

        // 再添加新菜单权限
        for (Long menuId : menuIds) {
            roleMenuMapper.insert(roleId, menuId);
        }

        return Result.success("菜单权限分配成功");
    }

    private List<Map<String, Object>> buildMenuTree(List<Menu> menus) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Menu menu : menus) {
            Map<String, Object> menuMap = new HashMap<>();
            menuMap.put("id", menu.getId());
            menuMap.put("menuName", menu.getMenuName());
            menuMap.put("menuPath", menu.getMenuPath());
            menuMap.put("menuComponent", menu.getMenuComponent());
            menuMap.put("menuIcon", menu.getMenuIcon());
            menuMap.put("parentId", menu.getParentId());
            result.add(menuMap);
        }
        return result;
    }
}
