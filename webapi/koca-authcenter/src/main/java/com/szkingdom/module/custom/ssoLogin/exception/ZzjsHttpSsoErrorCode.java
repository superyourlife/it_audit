package com.szkingdom.module.custom.ssoLogin.exception;

/**
 * 中证技术 HTTP SSO 登录错误码。
 *
 * <p>错误码用于复用项目现有的 {@code BizException} 异常返回机制。枚举中的
 * {@code code} 保持与原统一登录流程中的错误码兼容，{@code message} 是默认的
 * 面向调用方的错误描述。</p>
 */
public enum ZzjsHttpSsoErrorCode {

    /** 请求参数为空或服务端登录地址未配置。 */
    INVALID_PARAMETER("CAS_INVALID_PARAM", "中证技术 HTTP SSO 登录参数错误"),

    /** 调用证网 CAS 服务时发生连接、超时或线程中断。 */
    CAS_CONNECT_ERROR("CAS_CONNECT_ERROR", "中证技术 CAS 服务访问失败"),

    /** 企业微信 access_token 或用户信息校验失败。 */
    WE_CHAT_TOKEN_CHECK_FAILED("CAS_TOKEN_CHECK_FAIL", "中证技术企业微信用户校验失败"),

    /** 企业微信成员详情获取失败。 */
    WE_CHAT_USER_DETAIL_FAILED("WE_CHAT_USER_DETAIL_FAIL", "中证技术企业微信成员信息获取失败"),

    /** 企业微信成员未激活、已禁用、未关注或已退出企业。 */
    WE_CHAT_USER_UNAVAILABLE("WE_CHAT_USER_UNAVAILABLE", "中证技术企业微信成员当前不可登录"),

    /** 未绑定用户自动开户开关已关闭。 */
    WE_CHAT_AUTO_PROVISION_DISABLED(
            "WE_CHAT_AUTO_PROVISION_DISABLED",
            "中证技术企业微信自动开户未开启"),

    /** 企业微信外部身份与本地用户绑定冲突。 */
    WE_CHAT_BINDING_CONFLICT("WE_CHAT_BINDING_CONFLICT", "中证技术企业微信用户绑定冲突"),

    /** 已绑定本地用户不存在或状态异常。 */
    WE_CHAT_LOCAL_USER_INVALID("WE_CHAT_LOCAL_USER_INVALID", "本系统对应的企业微信用户状态异常"),

    /** 未绑定证网用户自动开户开关已关闭。 */
    ZZJS_HTTP_AUTO_PROVISION_DISABLED(
            "ZZJS_HTTP_AUTO_PROVISION_DISABLED",
            "中证技术证网自动开户未开启"),

    /** 证网外部身份与本地用户绑定冲突。 */
    ZZJS_HTTP_BINDING_CONFLICT(
            "ZZJS_HTTP_BINDING_CONFLICT",
            "中证技术证网用户绑定冲突"),

    /** CAS 返回非成功响应、内容为空、JSON 格式错误或缺少认证成功节点。 */
    TICKET_CHECK_FAILED("ZZJS_HTTP_TICKET_CHECK_FAIL", "证网票据校验失败"),

    /** 当前配置的三方系统登录方式没有对应的登录实现。 */
    UNSUPPORTED_LOGIN_TYPE("CAS_NOT_SUPPORT", "不支持的三方系统登录方式"),

    /** 证网返回的用户账号处于锁定状态。 */
    EXTERNAL_USER_LOCKED("ZHONGXINJIANTOU_USER_STATUS_LOCK", "证网用户已锁定"),

    /** 证网返回的用户账号处于禁用状态。 */
    EXTERNAL_USER_DISABLED("ZHONGXINJIANTOU_USER_STATUS_CANCEL", "证网用户已禁用"),

    /** 证网用户无法匹配到本系统用户。 */
    LOCAL_USER_NOT_FOUND("KOCA_SYSTEM_CHECK_FAIL", "本系统不存在对应的证网用户"),

    /** 本系统用户处于锁定状态。 */
    LOCAL_USER_LOCKED("ZHONGXINJIANTOU_USER_STATUS_LOCK", "本系统用户已锁定"),

    /** 本系统用户处于冻结状态。 */
    LOCAL_USER_FROZEN("ZHONGXINJIANTOU_USER_STATUS_FREEZE", "本系统用户已冻结"),

    /** 本系统用户已注销或已失效。 */
    LOCAL_USER_CANCELLED("ZHONGXINJIANTOU_USER_STATUS_CANCEL", "本系统用户不存在或已注销");

    /** 对外返回的业务错误码。 */
    private final String code;

    /** 默认业务错误描述。 */
    private final String message;

    /**
     * @param code 对外返回的业务错误码
     * @param message 默认业务错误描述
     */
    ZzjsHttpSsoErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    /**
     * @return 对外返回的业务错误码
     */
    public String getCode() {
        return code;
    }

    /**
     * @return 默认业务错误描述
     */
    public String getMessage() {
        return message;
    }
}
