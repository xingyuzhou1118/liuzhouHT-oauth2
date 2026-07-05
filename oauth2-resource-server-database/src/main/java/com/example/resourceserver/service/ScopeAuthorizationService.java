
package com.example.resourceserver.service;

import org.springframework.stereotype.Service;
import java.util.Arrays;
import java.util.List;

@Service
public class ScopeAuthorizationService {

    /**
     * 验证令牌是否具备访问指定资源的权限
     */
    public boolean hasScope(String tokenScope, String requiredScope) {
        if (tokenScope == null || requiredScope == null) {
            return false;
        }

        List<String> scopes = Arrays.asList(tokenScope.split("[,\\s]+"));
        return scopes.contains(requiredScope) || scopes.contains("all");
    }

    /**
     * 验证令牌是否具备访问指定资源的任一权限
     */
    public boolean hasAnyScope(String tokenScope, String... requiredScopes) {
        if (tokenScope == null || requiredScopes == null) {
            return false;
        }

        List<String> scopes = Arrays.asList(tokenScope.split("[,\\s]+"));

        // 如果有 "all" 权限，直接通过
        if (scopes.contains("all")) {
            return true;
        }

        // 检查是否有任一需要的权限
        for (String requiredScope : requiredScopes) {
            if (scopes.contains(requiredScope)) {
                return true;
            }
        }

        return false;
    }
}
