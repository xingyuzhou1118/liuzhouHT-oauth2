package com.pj.oauth2.h5;

import cn.dev33.satoken.oauth2.SaOAuth2Manager;
import cn.dev33.satoken.util.SaResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.Set;

@Component
public class ClearUserOAuth2Data {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    public void clear(long loginId) {
        // 示例：清除与该用户相关的 OAuth2 授权数据
        String keyPrefix = "oauth2:user:" + loginId;
        Set<String> keys = stringRedisTemplate.keys(keyPrefix + "*");
        if (!keys.isEmpty()) {
            stringRedisTemplate.delete(keys);
        }
    }
}

