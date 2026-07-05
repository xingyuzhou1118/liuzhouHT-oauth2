package com.second.client1.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;


@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Value("${client.security.default-success-url}")
    private String defaultSuccessUrl;

    @Value("${client.security.login-page}")
    private String loginPage;


    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeRequests(authorize -> authorize
                        .antMatchers("/", "/login", "/error", "/favicon.ico",
                                "/css/**", "/js/**", "/images/**", "/custom-logout").permitAll()
                        .anyRequest().authenticated()
                )
                .oauth2Login(oauth2 -> oauth2
                        .loginPage(loginPage)
                        .defaultSuccessUrl(defaultSuccessUrl, true)
                )
                .logout(logout -> logout
                        .logoutUrl("/cu-logout")
                        .permitAll()
                )
                .csrf(csrf -> csrf.disable());
        return http.build();
    }


//    @Bean
//    public OAuth2UserService<OAuth2UserRequest, OAuth2User> customOAuth2UserService() {
//        return userRequest -> {
//            // 不调用远程用户信息端点，创建本地用户对象
//            Map<String, Object> attributes = new HashMap<>();
//            attributes.put("name", "user_" + System.currentTimeMillis());
//            attributes.put("authorities", "ROLE_USER");
//            attributes.put("registrationId", userRequest.getClientRegistration().getRegistrationId());
//
//            return new DefaultOAuth2User(
//                    AuthorityUtils.createAuthorityList("ROLE_USER"),
//                    attributes,
//                    "name"  // 使用 name 作为用户名属性
//            );
//        };
//    }


}
