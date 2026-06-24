package com.buglab.controller.sys;

import com.buglab.common.Result;
import com.buglab.entity.User;
import com.buglab.service.UserService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Resource
    private UserService userService;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> params) {
        return userService.login(params.get("username"), params.get("password"));
    }

    @GetMapping("/info")
    public Result<Map<String, Object>> getUserInfo(@RequestHeader("Authorization") String token) {
        return userService.getUserInfo(token);
    }

    @GetMapping("/list")
    public Result<Map<String, Object>> listUsers(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long roleId,
            @RequestParam(required = false) Integer status) {
        return userService.listUsers(pageNum, pageSize, name, roleId, status);
    }

    @PostMapping("/add")
    public Result<Void> addUser(@RequestBody User user) {
        return userService.addUser(user);
    }

    @PutMapping("/update/{id}")
    public Result<Void> updateUser(@PathVariable Long id, @RequestBody User user) {
        return userService.updateUser(id, user);
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        return userService.deleteUser(id);
    }

    @PutMapping("/reset-password/{id}")
    public Result<Void> resetPassword(@PathVariable Long id) {
        return userService.resetPassword(id);
    }

    @PostMapping("/assign-roles/{userId}")
    public Result<Void> assignRoles(@PathVariable Long userId, @RequestBody Map<String, List<Long>> params) {
        return userService.assignRoles(userId, params.get("roleIds"));
    }
}
