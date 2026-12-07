package com.szkingdom.module.custom.ssoLogin.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

/**
 * 证网 CAS {@code authenticationSuccess.attributes} 节点。
 *
 * <p>字段名称与证网 JSON 返回字段保持一致。当前登录流程使用
 * {@code id} 作为外部身份主键，使用 {@code accountLocked} 和
 * {@code accountEnabled} 校验外部状态，{@code telephone} 用于匹配本地用户手机号；
 * {@code account}、姓名、电话和邮箱用于登录响应或自动开户资料。</p>
 */
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class ZzjsHttpCasAttributes {

    /**
     * 证网账号锁定标识：{@code T} 表示已锁定。
     */
    private String accountLocked;

    /**
     * 证网用户姓名。
     */
    private String name;

    /**
     * 证网用户联系电话，用于按 koca_user_info_base.mobile_tel 匹配本地用户。
     */
    private String telephone;

    /**
     * 证网用户 ID，作为 tsgz_user_external_identity.external_user_id。
     */
    private String id;

    /**
     * 证网用户账号，用于日志和登录响应。
     */
    private String account;

    /**
     * 证网用户邮箱。
     */
    private String email;

    /**
     * 证网账号启用标识：{@code F} 表示已禁用。
     */
    private String accountEnabled;
}
