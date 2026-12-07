package com.szkingdom.module.custom.ssoLogin.exception;

import lombok.Getter;

/**
 * 通用外部用户绑定和自动开户异常。
 *
 * <p>该异常只表达外部身份流程的通用失败原因，由具体登录链路转换为
 * 各自对外的错误码，避免把企微错误码泄漏到证网 CAS 链路。</p>
 */
@Getter
public class ZzjsExternalUserProvisioningException extends RuntimeException {

    /** 通用外部用户开户失败原因。 */
    public enum Reason {
        /** 未绑定用户自动开户开关已关闭。 */
        AUTO_PROVISION_DISABLED,
        /** 外部身份绑定已失效。 */
        BINDING_INACTIVE,
        /** 绑定对应的本地用户不存在。 */
        LOCAL_USER_MISSING,
        /** 自动开户发生并发冲突且未查询到已有绑定。 */
        PROVISIONING_CONFLICT
    }

    /** 失败原因。 */
    private final Reason reason;

    /**
     * @param reason 失败原因
     * @param message 日志和排障信息
     */
    public ZzjsExternalUserProvisioningException(Reason reason, String message) {
        super(message);
        this.reason = reason;
    }
}
