package com.szkingdom.module.custom.ssoLogin.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

/**
 * 证网 CAS 返回的 {@code serviceResponse} 节点。
 *
 * <p>CAS 返回结构可能包含认证成功或认证失败信息。本系统当前只接受
 * {@code authenticationSuccess} 节点，缺少该节点时会按 ticket 校验失败处理。</p>
 */
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class ZzjsHttpServiceResponse {

    /**
     * 认证成功节点。
     */
    private ZzjsHttpAuthenticationSuccess authenticationSuccess;
}
