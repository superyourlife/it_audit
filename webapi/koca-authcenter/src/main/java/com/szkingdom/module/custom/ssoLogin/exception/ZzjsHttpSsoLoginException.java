package com.szkingdom.module.custom.ssoLogin.exception;

import com.szkingdom.koca.core.exception.BizException;

/**
 * 中证技术 HTTP SSO 登录业务异常。
 *
 * <p>该异常继承项目统一的 {@code BizException}，业务层只需要抛出本异常，
 * 上层异常处理器即可按照项目既有格式返回错误码和错误信息。默认情况下使用
 * {@link ZzjsHttpSsoErrorCode} 中定义的错误描述，也支持针对具体场景补充更明确的描述。</p>
 */
public class ZzjsHttpSsoLoginException extends BizException {

    /**
     * 使用错误码对应的默认错误描述创建异常。
     *
     * @param errorCode 中证技术 HTTP SSO 错误码
     */
    public ZzjsHttpSsoLoginException(ZzjsHttpSsoErrorCode errorCode) {
        this(errorCode, errorCode.getMessage());
    }

    /**
     * 使用指定错误描述创建异常。
     *
     * @param errorCode 中证技术 HTTP SSO 错误码
     * @param message 当前业务场景的具体错误描述
     */
    public ZzjsHttpSsoLoginException(ZzjsHttpSsoErrorCode errorCode, String message) {
        super(errorCode.getCode(), message);
    }
}
