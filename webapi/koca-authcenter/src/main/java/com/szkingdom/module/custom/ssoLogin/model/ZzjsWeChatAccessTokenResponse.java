package com.szkingdom.module.custom.ssoLogin.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * 中证技术企业微信 access_token 接口返回对象。
 *
 * <p>企业微信接口通过 {@code errcode=0} 表示调用成功，成功时返回
 * {@code access_token} 和 {@code expires_in}。</p>
 */
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class ZzjsWeChatAccessTokenResponse {

    /** 企业微信接口错误码，0 表示成功。 */
    private Integer errcode;

    /** 企业微信接口错误信息。 */
    private String errmsg;

    /** 企业微信 access_token。 */
    @JsonProperty("access_token")
    private String accessToken;

    /** access_token 的有效期，单位为秒。 */
    @JsonProperty("expires_in")
    private Long expiresIn;
}
