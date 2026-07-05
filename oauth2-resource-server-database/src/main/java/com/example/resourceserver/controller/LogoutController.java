// ================================
// 6. 单点登出控制器 - LogoutController.java
// ================================
package com.example.resourceserver.controller;

import com.example.resourceserver.service.OAuth2TokenService;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/logout")
public class LogoutController {

    @Autowired
    private OAuth2TokenService tokenService;

    private static final String SSO_LOGOUT_SECRET = "sso-logout-secret-abc123";

    /**
     * 接收认证服务器的登出通知
     */
    @PostMapping("/notify")
    public ResponseEntity<?> handleLogoutNotify(@RequestParam String userId,
                                                @RequestParam String sign,
                                                @RequestParam(required = false) String accessToken) {
        try {
            // 1. 验证签名
            if (!verifyLogoutSign(userId, sign)) {
                return ResponseEntity.badRequest().body(createErrorResponse("invalid_sign", "签名验证失败"));
            }


            // 2. 如果提供了具体的 access_token，将其加入黑名单
            if (accessToken != null && !accessToken.isEmpty()) {
                tokenService.revokeToken(accessToken);
            }

            // 3. 这里可以添加更多清理逻辑，比如：
            // - 清除用户相关的缓存
            // - 通知其他服务用户已登出
            // - 记录登出日志等

            Map<String, String> response = new HashMap<>();
            response.put("message", "成功：用户[" + userId + "]的令牌已处理");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(createErrorResponse("internal_error", "处理登出通知失败：" + e.getMessage()));
        }
    }

    /**
     * 验证登出通知签名
     */
    private boolean verifyLogoutSign(String userId, String sign) {
        String content = "userId=" + userId;
        String expectedSign = DigestUtils.md5Hex(content + SSO_LOGOUT_SECRET);
        return expectedSign.equals(sign);
    }

    /**
     * 创建错误响应
     */
    private Map<String, String> createErrorResponse(String error, String description) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("error", error);
        errorResponse.put("error_description", description);
        return errorResponse;
    }
}