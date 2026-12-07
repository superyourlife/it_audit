package com.szkingdom.module.custom.ssoLogin.config;

/**
 * 三方系统统一 SSO 登录方式。
 *
 * <p>统一登录入口根据请求参数 {@code loginType} 选择具体实现，
 * Controller 不直接绑定某一种三方认证协议。</p>
 */
public enum SsoLoginType {

    /**
     * 中证技术证网 HTTP CAS 登录。
     */
    ZZJS_HTTP("zzjs_http"),

    /**
     * 中证技术企业微信 H5 OAuth 登录。
     */
    ZZJS_WE_CHAT("zzjs_we_chat");

    private final String code;

    SsoLoginType(String code) {
        this.code = code;
    }

    /**
     * 判断入参值是否匹配当前登录方式。
     *
     * @param value 请求参数传入的登录方式
     * @return 入参值匹配时返回 {@code true}
     */
    public boolean matches(String value) {
        return code.equalsIgnoreCase(value == null ? null : value.trim());
    }

    /**
     * 获取登录方式编码。
     *
     * @return 登录方式编码
     */
    public String getCode() {
        return code;
    }
}
