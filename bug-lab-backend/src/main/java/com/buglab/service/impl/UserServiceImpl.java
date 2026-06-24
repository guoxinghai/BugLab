package com.buglab.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.buglab.common.Result;
import com.buglab.entity.Menu;
import com.buglab.entity.Role;
import com.buglab.entity.User;
import com.buglab.mapper.UserMapper;
import com.buglab.mapper.UserRoleMapper;
import com.buglab.mapper.MenuMapper;
import com.buglab.service.MenuService;
import com.buglab.service.RoleService;
import com.buglab.service.UserService;
import com.buglab.utils.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class UserServiceImpl implements UserService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private RoleService roleService;

    @Resource
    private MenuService menuService;

    @Resource
    private MenuMapper menuMapper;

    @Resource
    private UserRoleMapper userRoleMapper;

    @Resource
    private JwtUtils jwtUtils;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public Result<Map<String, Object>> login(String username, String password) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        User user = userMapper.selectOne(wrapper);

        if (user == null) {
            return Result.error("用户不存在");
        }

        if (user.getStatus() == 0) {
            return Result.error("账号已被禁用");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            return Result.error("密码错误");
        }

        // 生成 Token
        String token = jwtUtils.generateToken(user.getId(), user.getUsername());

        // 获取用户角色和菜单
        List<Role> roles = userMapper.selectRolesByUserId(user.getId());
        List<Menu> menus = userMapper.selectMenusByUserId(user.getId());

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", user);
        data.put("roles", roles);
        data.put("menus", buildMenuFlatList(ensureParentMenus(menus)));

        return Result.success("登录成功", data);
    }

    @Override
    public Result<Map<String, Object>> getUserInfo(String token) {
        try {
            String realToken = token.startsWith("Bearer ") ? token.substring(7) : token;
            Long userId = jwtUtils.getUserIdFromToken(realToken);
            User user = userMapper.selectById(userId);
            List<Role> roles = userMapper.selectRolesByUserId(userId);
            List<Menu> menus = userMapper.selectMenusByUserId(userId);

            Map<String, Object> data = new HashMap<>();
            data.put("user", user);
            data.put("roles", roles);
            data.put("menus", buildMenuFlatList(ensureParentMenus(menus)));

            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取用户信息失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Map<String, Object>> listUsers(Integer pageNum, Integer pageSize, String name, Long roleId, Integer status) {
        // 简化实现，实际应连表查询
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (name != null && !name.isEmpty()) {
            wrapper.like(User::getRealName, name);
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        wrapper.orderByDesc(User::getCreateTime);

        Page<User> page = new Page<>(pageNum, pageSize);
        IPage<User> pageResult = userMapper.selectPage(page, wrapper);

        // 补充角色信息
        List<User> records = pageResult.getRecords();
        for (User user : records) {
            List<Role> roles = userMapper.selectRolesByUserId(user.getId());
            user.setRoles(roles); // 需要在 User 实体中添加 roles 字段
        }

        Map<String, Object> data = new HashMap<>();
        data.put("records", records);
        data.put("total", pageResult.getTotal());

        return Result.success(data);
    }

    @Override
    @Transactional
    public Result<Void> addUser(User user) {
        // 检查用户名是否存在
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, user.getUsername());
        if (userMapper.selectCount(wrapper) > 0) {
            return Result.error("用户名已存在");
        }

        // 设置初始密码
        String initPassword = user.getPassword() != null ? user.getPassword() : "123456";
        user.setPassword(passwordEncoder.encode(initPassword));
        user.setStatus(1);

        userMapper.insert(user);
        return Result.success("添加用户成功");
    }

    @Override
    @Transactional
    public Result<Void> updateUser(Long id, User user) {
        user.setId(id);
        userMapper.updateById(user);
        return Result.success("更新用户成功");
    }

    @Override
    @Transactional
    public Result<Void> deleteUser(Long id) {
        // 删除用户角色关联
        userRoleMapper.deleteByUserId(id);
        userMapper.deleteById(id);
        return Result.success("删除用户成功");
    }

    @Override
    @Transactional
    public Result<Void> resetPassword(Long id) {
        User user = new User();
        user.setId(id);
        user.setPassword(passwordEncoder.encode("123456"));
        userMapper.updateById(user);
        return Result.success("密码已重置为123456");
    }

    @Override
    @Transactional
    public Result<Void> assignRoles(Long userId, List<Long> roleIds) {
        // 先删除原有角色
        userRoleMapper.deleteByUserId(userId);
        // 再添加新角色
        if (roleIds != null) {
            for (Long roleId : roleIds) {
                userRoleMapper.insert(userId, roleId);
            }
        }
        return Result.success("角色分配成功");
    }

    /**
     * 确保所有菜单的父级菜单也包含在列表中。
     * 解决前端树形构建时因缺少父节点导致子节点挂载失败的问题。
     */
    private List<Menu> ensureParentMenus(List<Menu> menus) {
        Set<Long> existingIds = menus.stream().map(Menu::getId).collect(Collectors.toSet());
        Set<Long> missingParentIds = new HashSet<>();
        for (Menu menu : menus) {
            if (menu.getParentId() != 0 && !existingIds.contains(menu.getParentId())) {
                missingParentIds.add(menu.getParentId());
            }
        }
        if (!missingParentIds.isEmpty()) {
            List<Menu> parentMenus = menuMapper.selectBatchIds(missingParentIds);
            // 递归处理，确保祖先节点也全部包含
            List<Menu> allMenus = new ArrayList<>(menus);
            allMenus.addAll(parentMenus);
            return ensureParentMenus(allMenus);
        }
        return menus;
    }

    /**
     * 将菜单列表转为扁平 Map 列表（由前端负责构建树形结构）
     */
    private List<Map<String, Object>> buildMenuFlatList(List<Menu> menus) {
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
