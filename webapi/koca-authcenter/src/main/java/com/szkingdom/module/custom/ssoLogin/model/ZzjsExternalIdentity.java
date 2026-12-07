package com.szkingdom.module.custom.ssoLogin.model;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 第三方外部身份与本地用户的绑定关系。
 */
@Getter
@Setter
public class ZzjsExternalIdentity {

    /** 身份来源，例如 zzjs_we_chat、zzjs_http。 */
    private String provider;

    /** 第三方系统中的稳定用户标识。 */
    private String externalUserId;

    /** 本系统用户编号。 */
    private String localUserNo;

    /** 绑定状态，0 表示有效。 */
    private String bindingStatus;

    /** 创建时间。 */
    private Date createTime;

    /** 更新时间。 */
    private Date updateTime;

    /** 最近一次成功登录时间。 */
    private Date lastLoginTime;
}
