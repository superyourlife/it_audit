package com.szkingdom.module.custom.ssoLogin.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 中证技术企业微信 H5 SSO 登录配置。
 *
 * <p>配置沿用原系统的 Nacos 配置键：</p>
 *
 * <pre>
 * zzjs:
 *   request-param:
 *     corpid: 企业微信 CorpId
 *     corpsecret: 企业微信 CorpSecret
 *     access-token-url: 获取 access_token 的地址
 *     user-information-url: 根据 access_token 和 code 获取用户信息的地址
 * </pre>
 *
 * <p>所有配置均使用默认空值，避免在当前启用其他 SSO 方式时因为企业微信配置
 * 未配置而导致应用启动失败。只有实际选择 {@code zzjs_we_chat} 登录方式时，
 * 企业微信 Client 才会校验这些配置是否完整。</p>
 */
@Component
public class ZzjsWeChatSsoLoginProperties {

    /** 企业微信 CorpId。 */
    private final String corpId;

    /** 企业微信 CorpSecret。 */
    private final String corpSecret;

    /** 获取企业微信 access_token 的接口地址。 */
    private final String accessTokenUrl;

    /** 根据 access_token 和 H5 code 获取企业成员信息的接口地址。 */
    private final String userInformationUrl;

    /** 根据 access_token 和 UserId 获取企业成员详情的接口地址。 */
    private final String userDetailUrl;

    /** 未绑定用户首次登录时是否允许自动开户。 */
    private final boolean autoProvisionEnabled;

    /**
     * @param corpId 企业微信 CorpId
     * @param corpSecret 企业微信 CorpSecret
     * @param accessTokenUrl 获取 access_token 的接口地址
     * @param userInformationUrl 获取企业成员信息的接口地址
     * @param userDetailUrl 获取企业成员详情的接口地址
     * @param autoProvisionEnabled 是否允许自动开户
     */
    public ZzjsWeChatSsoLoginProperties(
            @Value("${zzjs.request-param.corpid:}") String corpId,
            @Value("${zzjs.request-param.corpsecret:}") String corpSecret,
            @Value("${zzjs.request-param.access-token-url:}") String accessTokenUrl,
            @Value("${zzjs.request-param.user-information-url:}") String userInformationUrl,
            @Value("${zzjs.request-param.user-detail-url:}") String userDetailUrl,
            @Value("${zzjs.request-param.auto-provision-enabled:true}") boolean autoProvisionEnabled) {
        this.corpId = corpId;
        this.corpSecret = corpSecret;
        this.accessTokenUrl = accessTokenUrl;
        this.userInformationUrl = userInformationUrl;
        this.userDetailUrl = userDetailUrl;
        this.autoProvisionEnabled = autoProvisionEnabled;
    }

    /**
     * @return 企业微信 CorpId
     */
    public String getCorpId() {
        return corpId;
    }

    /**
     * @return 企业微信 CorpSecret
     */
    public String getCorpSecret() {
        return corpSecret;
    }

    /**
     * @return 获取 access_token 的接口地址
     */
    public String getAccessTokenUrl() {
        return accessTokenUrl;
    }

    /**
     * @return 获取企业成员信息的接口地址
     */
    public String getUserInformationUrl() {
        return userInformationUrl;
    }

    /**
     * @return 获取企业成员详情的接口地址
     */
    public String getUserDetailUrl() {
        return userDetailUrl;
    }

    /**
     * @return 是否允许未绑定用户自动开户
     */
    public boolean isAutoProvisionEnabled() {
        return autoProvisionEnabled;
    }
}
