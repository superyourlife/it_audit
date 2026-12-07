package com.szkingdom.module.custom.ssoLogin.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 企业微信 user/get 接口返回的成员详情。
 */
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class ZzjsWeChatUserDetailResponse {

    /** 企业微信接口错误码，0 表示成功。 */
    private Integer errcode;

    /** 企业微信接口错误信息。 */
    private String errmsg;

    /** 成员 UserId。 */
    @JsonProperty("userid")
    private String userId;

    /** 成员姓名。 */
    private String name;

    /** 手机号码。 */
    private String mobile;

    /** 邮箱。 */
    private String email;

    /** 头像地址。 */
    private String avatar;

    /** 成员所属部门 ID 列表。 */
    private List<Long> department;

    /** 主部门 ID。 */
    @JsonProperty("main_department")
    private Long mainDepartment;

    /** 成员状态：1 已激活，2 已禁用，4 未激活，5 退出企业。 */
    private Integer status;
}
