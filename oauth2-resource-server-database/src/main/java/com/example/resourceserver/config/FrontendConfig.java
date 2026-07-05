package com.example.resourceserver.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Getter
@Component
public class FrontendConfig {

    // 获取Getter方法
    @Value("${frontend.base-url}")
    private String baseUrl;

    @Value("${frontend.auth-server-url}")
    private String authServiceUrl;

    @Value("${frontend.logout-url}")
    private String logoutUrl;

    @Value("${frontend.login-url}")
    private String loginUrl;

    @Value("${frontend.client-logout-url}")
    private String clientLogoutUrl;

    @Value("${frontend.client-base-url}")
    private String clientBaseUrl;


}