package com.example.resourceserver.controller;

import com.example.resourceserver.config.FrontendConfig;
import com.example.resourceserver.entity.SysUser;
import com.example.resourceserver.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.util.SaResult;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/acc/")
@CrossOrigin(origins = "${frontend.base-url}")  // 允许前端域名访问
public class LoginAuthController {

    @Autowired
    private FrontendConfig frontendConfig;

    @Autowired
    private UserService userService;

    // ==================== 基础接口 ====================

    //========新增的zhu接口


    @RequestMapping("isLogin")
    public SaResult isLogin() {
        boolean isLogin = StpUtil.isLogin();
        return SaResult.ok("当前客户端是否登录：" + isLogin);
    }

    @RequestMapping("checkLogin")
    public SaResult checkLogin() {
        StpUtil.checkLogin(); // 如果未登录，会抛出 NotLoginException
        return SaResult.ok("校验登录成功，这行字符串是只有登录后才会返回的信息");
    }

    @RequestMapping("getLoginId")
    public SaResult getLoginId() {
        Object userId = StpUtil.getLoginId();
        return SaResult.ok("当前客户端登录的账号id是：" + userId);
    }

    @RequestMapping("tokenInfo")
    public SaResult tokenInfo() {
        return SaResult.data(StpUtil.getTokenInfo());
    }

    @RequestMapping("profile")
    public SaResult profile() {
        StpUtil.checkLogin();
        Long userId = StpUtil.getLoginIdAsLong();
        SysUser user = userService.getById(userId);
        if (user == null) {
            return SaResult.error("用户不存在");
        }
        Map<String, Object> data = new HashMap<>();
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        data.put("scope", user.getScope());
        return SaResult.data(data);
    }

    // 扩展一个接口来获取用户详情
    @RequestMapping("userInfo")
    public SaResult userInfo() {
        StpUtil.checkLogin(); // 确保已登录
        Long userId = StpUtil.getLoginIdAsLong();
        SysUser user = userService.getById(userId);
        if (user == null) {
            return SaResult.error("用户不存在");
        }

        Map<String, Object> data = new HashMap<>();
        data.put("name", user.getUsername());
        data.put("dept", user.getDept()); // 假设你有 dept 字段
        data.put("avatar", user.getAvatar()); // 可选：头像 URL 或首字母
        data.put("role", user.getRole());   // 可选：角色信息
        return SaResult.data(data);
    }

    @RequestMapping("gsOnly")
    public SaResult gsOnly() {
        StpUtil.checkLogin();
        Long userId = StpUtil.getLoginIdAsLong();
        SysUser user = userService.getById(userId);
        if (user == null) {
            return SaResult.error("用户不存在");
        }
        Set<String> scopes = Arrays.stream(user.getScope().split(","))
                .map(String::trim)
                .collect(Collectors.toSet());
        if (!scopes.contains("gaoshou")) {
            return SaResult.error("无权限访问");
        }
        return SaResult.ok("欢迎高手，这里是专属接口");
    }

    // ==================== 新增：跳转接口 ====================

    /**
     * 接口名称：获取跳转地址（返回 JSON）
     * 请求方式：GET
     * 路径：http://localhost:8086/acc/redirect
     * 功能：根据用户的 scope 权限返回对应的跳转页面路径
     * 返回示例：
     * {
     *   "msg": "跳转地址：/high-level",
     *   "code": 200,
     *   "data": "/high-level"
     * }
     */
    @RequestMapping("redirect")
    public SaResult redirect() {
        StpUtil.checkLogin();   // 必须登录
        Long userId = StpUtil.getLoginIdAsLong();
        SysUser user = userService.getById(userId);
        if (user == null) {
            return SaResult.error("用户不存在");
        }

        Set<String> scopes = Arrays.stream(user.getScope().split(","))
                .map(String::trim)
                .collect(Collectors.toSet());

        String targetUrl;
        if (scopes.contains("admin")) {
            targetUrl = "/admin";
        } else if (scopes.contains("gaoshou")) {
            targetUrl = "/high-level";
        } else if (scopes.contains("userinfo")) {
            targetUrl = "/user-info";
        } else {
            targetUrl = "/guest";
        }

        // 正确使用 SaResult.data()
        Map<String, Object> data = new HashMap<>();
        data.put("url", targetUrl);
        return SaResult.ok("跳转地址：" + targetUrl).data(data);
    }

    /**
     * 接口名称：直接跳转到对应页面
     * 请求方式：GET
     * 路径：http://localhost:8086/acc/goto
     * 功能：直接重定向到指定页面（Spring MVC 的 redirect 视图）
     * 示例：访问此接口后会自动跳转到 /high-level 或 /user-info 等
     */
    @RequestMapping("goto")
    public String gotoPage() {
        StpUtil.checkLogin();
        Long userId = StpUtil.getLoginIdAsLong();
        SysUser user = userService.getById(userId);
        if (user == null) {
            return "redirect:/error";
        }

        Set<String> scopes = Arrays.stream(user.getScope().split(","))
                .map(String::trim)
                .collect(Collectors.toSet());

        String path = scopes.contains("admin") ? "/admin" :
                scopes.contains("gaoshou") ? "/high-level" :
                        scopes.contains("userinfo") ? "/user-info" : "/guest";

        // 确保路径以 / 开头
        if (!path.startsWith("/")) {
            path = "/" + path;
        }

        // 重定向到客户端的页面（8080）
        // 使用动态配置的客户端基础URL
        return "redirect:" + frontendConfig.getClientBaseUrl();

    }
    @RequestMapping("/ui/zhu")
    public String zhuPage() {
        System.out.println("Accessing /ui/zhu");
        System.out.println("Is login: " + StpUtil.isLogin());
        System.out.println("Current user: " + StpUtil.getLoginId());

        return "redirect:" + frontendConfig.getClientBaseUrl() + "/zhu.html";
    }




}
