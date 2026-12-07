package com.szkingdom.module.custom.ssoLogin.service;

import com.szkingdom.module.custom.ssoLogin.vo.response.SsoLoginResponse;

/**
 * 中证技术企业微信 H5 SSO 登录服务。
 *
 * <p>该服务负责将企业微信 H5 OAuth code 转换为本系统 Token。
 * 企业微信接口通信由 {@code ZzjsWeChatClient} 负责，本服务只负责登录业务编排。</p>
 */
public interface ZzjsWeChatSsoLoginService {

    /**
     * 使用企业微信 H5 OAuth code 登录本系统。
     *
     * @param code 前端从企业微信 H5 OAuth 回调地址获取的临时 code
     * @return 登录成功后的本系统 Token 和企业微信用户编号
     */
    SsoLoginResponse login(String code);
}
