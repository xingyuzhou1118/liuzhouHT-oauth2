package com.pj.oauth2;


import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.oauth2.config.SaOAuth2ServerConfig;
import cn.dev33.satoken.oauth2.processor.SaOAuth2ServerProcessor;
import cn.dev33.satoken.oauth2.strategy.SaOAuth2Strategy;
import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.util.SaResult;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pj.entity.SysUser;
import com.pj.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.ModelAndView;

import java.util.HashMap;

import java.util.Map;
import java.util.Set;

/**
 * Sa-Token-OAuth2 Server 认证端 Controller
 *
 * @author click33
 */
@RestController
public class SaOAuth2ServerController {
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    // OAuth2-Server 端：处理所有 OAuth2 相关请求

    @RequestMapping("/oauth2/*")

    public Object request() {
        System.out.println("------- 进入请求: " + SaHolder.getRequest().getUrl());
        System.out.println("---------- 进入请求/oauth2/*");
        return SaOAuth2ServerProcessor.instance.dister();
    }

// 登出接口
    @RequestMapping(value = "/oauth2/logout", method = {RequestMethod.POST, RequestMethod.GET})
    public SaResult logout() {
        // 检查是否已登录
        if (StpUtil.isLogin()) {
            // 获取当前登录用户ID
            Object loginId = StpUtil.getLoginId();
            String userId = String.valueOf(loginId);

            System.out.println("用户 " + userId + " 执行登出操作");

            try {
                // 1. 使用Sa-Token标准方法登出
                StpUtil.logout(loginId);

                // 2. 直接清理Redis中所有相关的用户数据
                clearUserRedisData(userId);

                System.out.println("用户 " + userId + " 的所有数据已清除");

                return SaResult.ok("登出成功，已清除所有相关会话数据和令牌");

            } catch (Exception e) {
                System.err.println("清除用户数据时出错: " + e.getMessage());
                // 确保基础登出
                StpUtil.logout();
                return SaResult.ok("登出成功，已清除基础会话数据");
            }
        } else {
            return SaResult.ok("用户未登录");
        }
    }

    /**
     * 清理用户在Redis中的所有相关数据
     * @param userId 用户ID
     */
    private void clearUserRedisData(String userId) {
        if (stringRedisTemplate == null) {
            System.err.println("stringRedisTemplate未注入，无法直接清理Redis数据");
            return;
        }

        try {
            // 定义需要清理的Redis键模式
            String[] patterns = {
                    "satoken:login:*:" + userId,         // 登录会话相关
                    "satoken:oauth2:*:" + userId,        // OAuth2相关令牌
                    "satoken:oauth2:*:" + userId + ":*", // OAuth2详细数据
                    "*:" + userId,                       // 包含用户ID的所有键
                    "*:" + userId + ":*"                 // 用户ID相关的复合键
            };

            // 遍历所有模式并删除匹配的键
            for (String pattern : patterns) {
                Set<String> keys = stringRedisTemplate.keys(pattern);
                if (!keys.isEmpty()) {
                    stringRedisTemplate.delete(keys);
                    System.out.println("已删除Redis键数量: " + keys.size() + ", 模式: " + pattern);
                }
            }

            System.out.println("用户 " + userId + " 的Redis数据清理完成");
        } catch (Exception e) {
            System.err.println("清理Redis数据时发生错误: " + e.getMessage());
            throw e;
        }
    }



    // Sa-Token OAuth2 定制化配置
    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    public void configOAuth2Server(SaOAuth2ServerConfig oauth2Server) {
        System.out.println("---------- 进入配置===Star to test login information");

        // 未登录 → 跳 login2.html
        SaOAuth2Strategy.instance.notLoginView = () -> new ModelAndView("login2");

        System.out.println("---------- 进入配置===Logined=====End to test login information");

        // 登录校验
        SaOAuth2Strategy.instance.doLoginHandle = (username, pwd) ->
        {
            // 更安全的查询方式，添加空值检查
            if (username == null || username.trim().isEmpty()) {
                return SaResult.error("账号不能为空");
            }

            // 使用更明确的查询方式
            LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(SysUser::getUsername, username);

            SysUser user = userMapper.selectOne(queryWrapper);
            if (user == null) {
                return SaResult.error("账号不存在");
            }
            if (!passwordEncoder.matches(pwd, user.getPassword())) {
                return SaResult.error("密码错误");
            }
            StpUtil.login(user.getId());


            // 强制跳转到确认页面 - 获取原始请求参数
            String clientId = SaHolder.getRequest().getParam("client_id");
            System.out.println("=========用户ID===  " + clientId);

            // 如果是OAuth2授权请求，始终要求确认
            if (clientId != null) {
                System.out.println("---------- Need Confirm 进入配置用户id =" +clientId);
                return SaResult.get(411, "need confirm", null);
            }else{
                System.out.println("---------- 进入配置用户id = null" );
//                return SaResult.get(411, "need confirm", null);
            }
			return SaResult.ok().set("satoken", StpUtil.getTokenValue());
		};
            // 确认页面
            SaOAuth2Strategy.instance.confirmView = (clientId, scopes) -> {
                if (clientId != null){
                    System.out.println("---------- 进入配置1===进入确认页面");
                    System.out.println("---------- 进入配置用户id =" +clientId);
                    Map<String, Object> map = new HashMap<>();
                    map.put("clientId", clientId);
                    map.put("scope", scopes);
                    return new ModelAndView("confirm", map);
                } else {
                    System.out.println("---------- 进入配置2===进入确认页面");
                    System.out.println("---------- 进入配置用户id = null" );
                    Map<String, Object> map = new HashMap<>();
                    map.put("clientId", clientId);
                    map.put("scope", scopes);
                    return new ModelAndView("confirm", map); // 或其他处理方式
                }
            };
        }
    }