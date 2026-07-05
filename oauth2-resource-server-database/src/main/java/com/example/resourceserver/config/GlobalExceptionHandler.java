package com.example.resourceserver.config;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @Autowired
    private FrontendConfig frontendConfig;
    /**
     * 处理未登录异常：重定向到登录页
     */
    @ExceptionHandler(NotLoginException.class)
    public String handleNotLoginException(NotLoginException e) {
        return "redirect:" +frontendConfig.getLoginUrl();
    }

    /**
     * 处理权限不足异常
     */
    @ExceptionHandler(NotPermissionException.class)
    public Map<String, Object> handlerNotPermissionException(NotPermissionException e) {
        Map<String, Object> map = new HashMap<>();
        map.put("code", 403);
        map.put("message", "权限不足，缺少权限：" + e.getPermission());
        return map;
    }

    /**
     * 处理角色不足异常
     */
    @ExceptionHandler(NotRoleException.class)
    public Map<String, Object> handlerNotRoleException(NotRoleException e) {
        Map<String, Object> map = new HashMap<>();
        map.put("code", 403);
        map.put("message", "角色权限不足，缺少角色：" + e.getRole());
        return map;
    }

    /**
     * 其他异常
     */
    @ExceptionHandler(Exception.class)
    public Map<String, Object> handlerException(Exception e) {
        Map<String, Object> map = new HashMap<>();
        map.put("code", 500);
        map.put("message", "系统异常：" + e.getMessage());
        e.printStackTrace();
        return map;
    }
}
