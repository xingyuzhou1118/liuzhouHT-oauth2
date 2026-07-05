package com.example.resourceserver.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SaTokenConfig {
    // 配置已移至 application.yml 文件中
    // 不再需要通过代码配置
    // 设置放行路径
    @Bean
    public SaInterceptor saInterceptor() {
        return new SaInterceptor(handler -> {
            // 放行登出相关路径
            SaRouter.match("/**")
                    .notMatch("/local-logout", "/acc/userInfo") // 放行这些路径
                    .check(r -> StpUtil.checkLogin()); // 其他路径需要登录
        });
    }
}
