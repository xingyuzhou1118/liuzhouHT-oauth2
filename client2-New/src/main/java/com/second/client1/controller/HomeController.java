package com.second.client1.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import cn.dev33.satoken.stp.StpUtil;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.Set;


@Controller
public class HomeController {

    //8.29night
    private final OAuth2AuthorizedClientService authorizedClientService;

    public HomeController(OAuth2AuthorizedClientService authorizedClientService, RedisTemplate<String, Object> redisTemplate) {
        this.authorizedClientService = authorizedClientService;
        this.redisTemplate = redisTemplate;
    }

    //注入动态的配置
    @Value("${client.home-url}")
    private String homeUrl;

    @Value("${client.logout-url}")
    private String logoutUrl;

    @Value("${client.security-logout-url}")
    private String securityLogoutUrl;

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/login")
    public String login(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            return "redirect:" +homeUrl;
        }
        System.out.println("Showing login page\n");
        return "login1";
    }


    @GetMapping("/home")
    public String home(@AuthenticationPrincipal OAuth2User principal,Authentication authentication, Model model) {
        // 处理未认证的情况
        if (principal != null) {
            // 安全地获取用户属性
            Object name = principal.getAttribute("name");
            model.addAttribute("name", name != null ? name : "Unknown User");
            model.addAttribute("attributes", principal.getAttributes());

            // 添加OAuth2认证信息和访问令牌
            if (authentication instanceof OAuth2AuthenticationToken oauth2Token) {
                // 获取授权客户端信息
                OAuth2AuthorizedClient authorizedClient = authorizedClientService
                        .loadAuthorizedClient(
                                oauth2Token.getAuthorizedClientRegistrationId(),
                                oauth2Token.getName());

                if (authorizedClient != null) {
                    // 获取访问令牌
                    OAuth2AccessToken accessToken = authorizedClient.getAccessToken();
                    model.addAttribute("accessToken", accessToken.getTokenValue());
                    model.addAttribute("expiresAt", accessToken.getExpiresAt());
                    model.addAttribute("scopes", accessToken.getScopes());
                }

                // 添加用户信息
                model.addAttribute("userName", oauth2Token.getName());
                model.addAttribute("userAttributes", oauth2Token.getPrincipal().getAttributes());
            }
        } else {
            // 用户未认证
            model.addAttribute("name", "Guest");
            model.addAttribute("attributes", null);
        }
//        return "home";
        return "redirect:" + targetServerUrl;
    }



    @Value("${target.server.url}")
    private String targetServerUrl;

    @GetMapping("/redirect-to-server")
    public String redirectToServer() {
        // 重定向到新服务器，使用配置文件中的地址
        return "redirect:" + targetServerUrl;
    }

    @RequestMapping("/security-logout")
    public String aaa(){
        System.out.println("=====security-logout被执行=====");
        return "redirect:" + logoutUrl;
    }
    @RequestMapping("/logout")
    public String logout(HttpServletRequest request, HttpServletResponse response) {
        // 1. Sa-Token登出
        StpUtil.logout();
        System.out.println("=====logout被执行=====");

//        // 2. 清理Spring Security上下文

        // 2. 清理Spring Security上下文
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null) {
            new SecurityContextLogoutHandler().logout(request, response, auth);
        }

        // 3. 清理 HttpSession
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        // 4. 清除 Cookies
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                cookie.setValue("");
                cookie.setPath("/");
                cookie.setMaxAge(0);
                response.addCookie(cookie);
            }
        }
        // 5. 清理Redis数据
        return "redirect:/clearRedisCache";
    }


    @RequestMapping("/clearRedisCache")
    public String clearCurrentUserAuthData() {
        System.out.println("=====clearRedisCache被执行=====");
        try {
            Object loginId = StpUtil.getLoginIdDefaultNull();
            if (loginId != null) {
                // 只清理必要的用户数据
                deleteKeysByPattern("sa-token:*" + loginId + "*");
                deleteKeysByPattern("authorized_client:*" + loginId + "*");
                deleteKeysByPattern("spring:security:*" + loginId + "*");
                deleteKeysByPattern("spring:session:*" + loginId + "*");
            }
        } catch (Exception e) {
            System.err.println("Redis清理错误: " + e.getMessage());
        }
        return "redirect:" + securityLogoutUrl;
    }
    private final RedisTemplate<String, Object> redisTemplate;
    private void deleteKeysByPattern(String pattern) {
        Set<String> keys = redisTemplate.keys(pattern);
        if (!keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }


}



