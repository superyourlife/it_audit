package com.szkingdom.module.custom.ssoLogin.service;

import com.szkingdom.module.custom.ssoLogin.vo.response.SsoLoginResponse;

/**
 * 三方系统统一 SSO 登录服务。
 *
 * <p>统一登录服务负责根据配置选择具体的三方登录方式。Controller 只依赖本接口，
 * 不需要感知证网 CAS、银河 IAM 或其他认证平台的具体协议。</p>
 */
public interface SsoLoginService {

    /**
     * 使用三方系统凭证登录本系统。
     *
     * <p>{@code credential} 的具体含义由登录方式决定。对于中证技术 HTTP CAS
     * 登录，它是前端从证网回调地址获取的 ticket；对于其他登录方式，可以是
     * code、access_token 或其他认证凭据。</p>
     *
     * @param credential 三方系统认证凭据
     * @param loginType 登录方式
     * @return 登录成功后的本系统 Token 和三方用户标识
     */
    SsoLoginResponse ssoLogin(String credential, String loginType);
}
