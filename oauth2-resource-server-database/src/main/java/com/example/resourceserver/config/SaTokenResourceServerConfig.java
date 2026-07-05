package com.example.resourceserver.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.stp.StpInterface;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;

    @Configuration
    public class SaTokenResourceServerConfig implements WebMvcConfigurer {

        // 注册拦截器
        @Override
        public void addInterceptors(InterceptorRegistry registry) {
            // 注册 Sa-Token 拦截器，校验规则为 StpUtil.checkLogin() 登录校验。
            registry.addInterceptor(new SaInterceptor(handle -> StpUtil.checkLogin()))
                    .addPathPatterns("/**")
                    .excludePathPatterns(); // 排除不需要登录的接口
        }

        /**
         * 权限认证接口实现
         */
        @Bean
    public StpInterface stpInterface() {
        return new StpInterface() {
            /**
             * 返回指定账号id所拥有的权限码集合
             */
            @Override
            public List<String> getPermissionList(Object loginId, String loginType) {
                try {
                    // 从 Session 中获取权限（实际项目中应该从数据库查询）
                    Object permissionsObj = StpUtil.getSession().get("permissions");
                    if (permissionsObj != null) {
                        String permissions = permissionsObj.toString();
                        if (!permissions.isEmpty()) {
                            return Arrays.asList(permissions.split(","));
                        }
                    }
                } catch (Exception e) {
                    System.out.println("获取权限列表异常：" + e.getMessage());
                }
                return new ArrayList<>(); // 返回空列表
            }

            /**
             * 返回指定账号id所拥有的角色标识集合
             */
            @Override
            public List<String> getRoleList(Object loginId, String loginType) {
                try {
                    // 从 Session 中获取角色（实际项目中应该从数据库查询）
                    Object rolesObj = StpUtil.getSession().get("roles");
                    if (rolesObj != null) {
                        String roles = rolesObj.toString();
                        if (!roles.isEmpty()) {
                            return Arrays.asList(roles.split(","));
                        }
                    }
                } catch (Exception e) {
                    System.out.println("获取角色列表异常：" + e.getMessage());
                }
                return new ArrayList<>(); // 返回空列表
            }
        };
    }
}