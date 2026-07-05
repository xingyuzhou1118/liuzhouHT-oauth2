package com.second.client1.config;

// Deleted:import jakarta.servlet.*;
// Deleted:import jakarta.servlet.http.HttpServletRequest;
import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class Cheak implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String queryString = httpRequest.getQueryString();
        String requestURI = httpRequest.getRequestURI();

        // 检查多项数据
        if (requestURI != null && requestURI.contains("/login/oauth2/code/") && queryString != null) {
            String[] params = queryString.split("&");
            for (String param : params) {
                if (param.startsWith("code=")) {
                    String authCode = param.substring(5);
                    System.out.println("======= OAuth2 授权码捕获 =======");
                    System.out.println("授权码: " + authCode);
                    System.out.println("请求URI: " + requestURI);
                    System.out.println("================================");
                    break;
                }
            }
        }

        chain.doFilter(request, response);
    }
}
