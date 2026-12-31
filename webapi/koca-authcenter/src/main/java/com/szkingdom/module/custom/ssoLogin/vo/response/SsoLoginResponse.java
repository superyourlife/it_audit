package com.szkingdom.module.custom.ssoLogin.vo.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 三方系统统一 SSO 登录结果。
 *
 * <p>该对象作为统一登录接口的 {@code Result.body} 返回。字段采用各三方登录
 * 方式共用的返回约定，避免 Controller 直接返回 {@code Map}，也避免返回对象
 * 与某一种认证协议强绑定。</p>
 */
@Getter
@Setter
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SsoLoginResponse {

    /**
     * 登录状态：{@code 0} 表示登录成功。
     */
    private Integer status;

    /**
     * 本系统生成的认证 Token。
     */
    private String token;

    /**
     * 三方系统返回的基础用户标识。
     */
    private String user;

    /**
     * 三方系统返回的用户 ID。
     */
    private String userId;

    /**
     * 三方系统返回的用户账号。
     */
    private String account;

    /**
     * 三方系统原始认证凭据。
     *
     * <p>企业微信 H5 登录沿用原接口约定，将前端传入的 code 返回在该字段中；
     * 其他登录方式通常不需要返回该字段。</p>
     */
    private String code;

    /**
     * 登录过程中的业务提示信息。
     */
    private String msg;

    /**
     * 是否以游客模式登录。非正常本地用户允许完成 SSO 认证，但不加载菜单权限。
     */
    private Boolean guest;

    /**
     * 创建通用登录成功结果。
     *
     * @param status 登录状态
     * @param token 本系统认证 Token
     * @param user 三方系统基础用户标识
     * @param userId 三方系统用户 ID
     * @param account 三方系统用户账号
     */
    public SsoLoginResponse(
            Integer status,
            String token,
            String user,
            String userId,
            String account) {
        this.status = status;
        this.token = token;
        this.user = user;
        this.userId = userId;
        this.account = account;
    }

    /**
     * 创建包含企业微信 code 的登录成功结果。
     *
     * @param status 登录状态
     * @param token 本系统认证 Token
     * @param user 三方系统基础用户标识
     * @param userId 三方系统用户 ID
     * @param account 三方系统用户账号
     * @param code 企业微信 H5 OAuth code
     * @param msg 业务提示信息
     */
    public SsoLoginResponse(
            Integer status,
            String token,
            String user,
            String userId,
            String account,
            String code,
            String msg) {
        this(status, token, user, userId, account);
        this.code = code;
        this.msg = msg;
    }
}
