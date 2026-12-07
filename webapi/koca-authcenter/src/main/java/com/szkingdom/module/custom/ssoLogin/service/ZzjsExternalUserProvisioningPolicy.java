package com.szkingdom.module.custom.ssoLogin.service;

/**
 * 各第三方登录方式为通用开户流程提供的策略参数。
 */
public interface ZzjsExternalUserProvisioningPolicy {

    /**
     * @return 外部身份来源
     */
    String getProvider();

    /**
     * @return 自动开户用户号前缀
     */
    String getUserNoPrefix();

    /**
     * @return 自动开户用户人员代码
     */
    String getUserCode();

    /**
     * @return 自动开户备注
     */
    String getRemark();

    /**
     * @return 姓名缺失或超长时使用的占位名称前缀
     */
    String getFallbackNamePrefix();

    /**
     * @return 是否允许未绑定用户自动开户
     */
    boolean isAutoProvisionEnabled();

    /**
     * @return 是否清理历史版本写入用户头像字段的远程地址
     */
    boolean isClearRemoteAvatarEnabled();
}
