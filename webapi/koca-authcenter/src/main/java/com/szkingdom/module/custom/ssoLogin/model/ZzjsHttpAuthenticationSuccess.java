package com.szkingdom.module.custom.ssoLogin.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

/**
 * 证网 CAS {@code serviceResponse.authenticationSuccess} 节点。
 *
 * <p>只有返回中存在该节点，才表示 ticket 校验通过。{@code user} 是证网返回的
 * 基础用户标识，{@code attributes} 中包含更完整的账号和状态信息。</p>
 */
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class ZzjsHttpAuthenticationSuccess {

    /**
     * CAS 返回的基础用户标识。
     *
     * <p>{@code user} 保留作为认证主体和响应字段；本地用户解析统一使用
     * {@code attributes.id} 对应的外部身份绑定，不再使用该值匹配本地用户编号。</p>
     */
    private String user;

    /**
     * CAS 返回的用户扩展属性。
     */
    private ZzjsHttpCasAttributes attributes;
}
