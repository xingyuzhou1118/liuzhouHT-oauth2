package com.example.resourceserver.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class OAuth2TokenService {

    /**
     * OAuth2 授权服务器地址，默认空串，避免启动失败。
     * 真正运行时请在 application.yml、环境变量或启动参数中覆盖：
     * sa-token:
     *   oauth2:
     *     server-url: http://localhost:8080
     */
    @Value("${sa-token.oauth2.server-url:}")
    private String oauth2ServerUrl;

    private final RedisTemplate<String, String> redisTemplate;
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public OAuth2TokenService(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * 验证 Access Token 的有效性
     */
    public TokenValidationResult validateAccessToken(String accessToken) {
        try {
            // 1. 检查令牌是否在黑名单中（已被撤销）
            if (isTokenRevoked(accessToken)) {
                return TokenValidationResult.invalid("令牌已被撤销");
            }

            // 2. 调用认证服务器验证令牌
            String url = oauth2ServerUrl + "/oauth2/check_token";

            HttpHeaders headers = new HttpHeaders();
            headers.set("Content-Type", "application/x-www-form-urlencoded");

            String body = "access_token=" + accessToken;
            HttpEntity<String> entity = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    url, HttpMethod.POST, entity, String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                JsonNode jsonResponse = objectMapper.readTree(response.getBody());

                if (jsonResponse.get("code").asInt() == 200) {
                    JsonNode data = jsonResponse.get("data");
                    return TokenValidationResult.valid(
                            data.get("loginId").asText(),
                            data.get("clientId").asText(),
                            data.get("scope").asText()
                    );
                }
            }

            return TokenValidationResult.invalid("令牌验证失败");

        } catch (Exception e) {
            return TokenValidationResult.invalid("令牌验证异常: " + e.getMessage());
        }
    }

    /**
     * 检查令牌是否已被撤销
     */
    private boolean isTokenRevoked(String accessToken) {
        return Boolean.TRUE.equals(redisTemplate.hasKey("revoked_token:" + accessToken));
    }

    /**
     * 将令牌加入黑名单
     */
    public void revokeToken(String accessToken) {
        redisTemplate.opsForValue().set("revoked_token:" + accessToken, "1", 24 * 60 * 60); // 24 小时过期
    }

    /**
     * 令牌验证结果类
     */
    public static class TokenValidationResult {
        private final boolean valid;
        private final String loginId;
        private final String clientId;
        private final String scope;
        private final String errorMessage;

        private TokenValidationResult(boolean valid, String loginId, String clientId, String scope, String errorMessage) {
            this.valid = valid;
            this.loginId = loginId;
            this.clientId = clientId;
            this.scope = scope;
            this.errorMessage = errorMessage;
        }

        public static TokenValidationResult valid(String loginId, String clientId, String scope) {
            return new TokenValidationResult(true, loginId, clientId, scope, null);
        }

        public static TokenValidationResult invalid(String errorMessage) {
            return new TokenValidationResult(false, null, null, null, errorMessage);
        }

        public boolean isValid() { return valid; }
        public String getLoginId() { return loginId; }
        public String getClientId() { return clientId; }
        public String getScope() { return scope; }
        public String getErrorMessage() { return errorMessage; }
    }
}