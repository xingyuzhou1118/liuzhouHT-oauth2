package com.example.resourceserver.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.example.resourceserver.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UsersController {

    private final UserService userService;

    public UsersController(UserService userService) {
        this.userService = userService;
    }

    /**
     * GET /api/users/{username}/scope
     * 返回该用户的 scope
     */
    @GetMapping("/{username}/scope")
    public String getUserScope(@PathVariable String username) {
        String scope = userService.getUserScope(username);
        if (scope == null) {
            throw new RuntimeException("用户不存在");
        }
        return scope;
    }

    @RequestMapping("/api/user")
    public class UserProfileController {

        /**
         * 获取当前登录用户的基本信息
         * 要求必须拥有 "userinfo" 权限
         */
        @SaCheckPermission("userinfo")   // ← 关键注解
        @GetMapping("/profile")
        public Map<String, Object> getProfile() {
            // 这里简化处理：直接返回登录 id
            return Map.of(
                    "loginId", cn.dev33.satoken.stp.StpUtil.getLoginId(),
                    "message", "您拥有 userinfo 权限，访问成功！"
            );
        }
    }

}