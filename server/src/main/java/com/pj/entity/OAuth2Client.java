package com.pj.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * OAuth2 客户端实体
 */
@Data
@TableName("oauth2_client")
public class OAuth2Client {
    private Long id;
    private String clientId;
    private String clientSecret;
    private String allowRedirectUris;
    private String contractScopes;
    private String allowGrantTypes;
}
