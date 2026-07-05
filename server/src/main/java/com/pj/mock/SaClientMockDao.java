package com.pj.mock;

import cn.dev33.satoken.oauth2.consts.GrantType;
import cn.dev33.satoken.oauth2.data.model.loader.SaClientModel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pj.entity.OAuth2Client;
import com.pj.mapper.OAuth2ClientMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * 从数据库读取 OAuth2 客户端数据
 */
@Component
public class SaClientMockDao {

    @Autowired
    private OAuth2ClientMapper oAuth2ClientMapper;

    /**
     * 根据客户端ID从数据库获取客户端信息
     * @param clientId 客户端ID
     * @return SaClientModel 客户端信息
     */
    public SaClientModel getClientModel(String clientId) {
        LambdaQueryWrapper<OAuth2Client> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OAuth2Client::getClientId, clientId);
        OAuth2Client client = oAuth2ClientMapper.selectOne(wrapper);

        if (client == null) {
            return null;
        }

        SaClientModel model = new SaClientModel();
        model.clientId = client.getClientId();
        model.clientSecret = client.getClientSecret();

        // 解析 allow_redirect_uris（逗号分隔）
        if (client.getAllowRedirectUris() != null) {
            for (String uri : client.getAllowRedirectUris().split(",")) {
                model.addAllowRedirectUris(uri.trim());
            }
        }

        // 解析 contract_scopes（逗号分隔）
        if (client.getContractScopes() != null) {
            model.addContractScopes(
                Arrays.stream(client.getContractScopes().split(","))
                    .map(String::trim)
                    .toArray(String[]::new)
            );
        }

        // 解析 allow_grant_types（逗号分隔）
        if (client.getAllowGrantTypes() != null) {
            for (String type : client.getAllowGrantTypes().split(",")) {
                model.addAllowGrantTypes(GrantType.valueOf(type.trim()));
            }
        }

        return model;
    }
}
