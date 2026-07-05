package com.example.resourceserver.config;

import cn.dev33.satoken.stp.StpInterface;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class StpInterfaceImpl implements StpInterface {

    /**
     * 根据当前 token 携带的 scope 字符串，拆成权限列表
     */
    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        String scope = (String) StpUtil.getExtra("scope");
        if (scope == null || scope.trim().isEmpty()) {
            return Collections.emptyList();
        }
        List<String> list = new ArrayList<>();
        for (String s : scope.trim().split("\\s+")) {
            if (!s.isEmpty()) {
                list.add(s);
            }
        }
        return list;
    }

    /**
     * 未使用角色，直接返回空列表
     */
    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        return Collections.emptyList();
    }
}