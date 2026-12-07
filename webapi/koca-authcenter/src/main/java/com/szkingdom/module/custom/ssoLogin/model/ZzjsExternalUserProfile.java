package com.szkingdom.module.custom.ssoLogin.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 自动开户使用的第三方用户资料。
 */
@Getter
@RequiredArgsConstructor
public class ZzjsExternalUserProfile {

    /** 第三方用户姓名。 */
    private final String name;

    /** 第三方用户手机号。 */
    private final String mobile;

    /** 第三方用户邮箱。 */
    private final String email;
}
