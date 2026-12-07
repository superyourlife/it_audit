package com.szkingdom.module.custom.ssoLogin.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * 中证技术企业微信 H5 用户信息接口返回对象。
 *
 * <p>原接口返回的用户编号字段为大写开头的 {@code UserId}，使用
 * {@link JsonProperty} 显式声明 JSON 字段名称，避免依赖 Jackson 的大小写
 * 宽松匹配策略。</p>
 */
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class ZzjsWeChatUserInfoResponse {

    /** 企业微信接口错误码，0 表示成功。 */
    private Integer errcode;

    /** 企业微信接口错误信息。 */
    private String errmsg;

    /** 企业微信成员 UserId，对应本系统 userNo。 */
    @JsonProperty("UserId")
    private String userId;
}
