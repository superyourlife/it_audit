package com.szkingdom.module.custom.ssoLogin.service.impl;

import com.szkingdom.module.custom.ssoLogin.config.SsoLoginType;
import com.szkingdom.module.custom.ssoLogin.exception.ZzjsHttpSsoErrorCode;
import com.szkingdom.module.custom.ssoLogin.exception.ZzjsHttpSsoLoginException;
import com.szkingdom.module.custom.ssoLogin.service.SsoLoginService;
import com.szkingdom.module.custom.ssoLogin.service.ZzjsHttpSsoLoginService;
import com.szkingdom.module.custom.ssoLogin.service.ZzjsWeChatSsoLoginService;
import com.szkingdom.module.custom.ssoLogin.vo.response.SsoLoginResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * 三方系统统一 SSO 登录分派服务。
 *
 * <p>统一入口由本类接收，再依据请求参数 {@code loginType} 选择具体登录实现。
 * 每一种登录方式的协议处理和用户登录细节均保留在独立 Service 中，避免不同
 * 认证平台的 HTTP 调用、字段解析和状态判断全部堆叠在 Controller 中。</p>
 *
 * <p>后续扩展新的登录方式时，新增对应的专用登录 Service，在
 * {@link SsoLoginType} 中增加登录类型，再在
 * {@link #ssoLogin(String, String)} 中增加对应的分派判断即可。</p>
 */
@Slf4j
@Service("ssoLoginService")
@RequiredArgsConstructor
public class SsoLoginServiceImpl implements SsoLoginService {

    private final ZzjsHttpSsoLoginService zzjsHttpSsoLoginService;
    private final ZzjsWeChatSsoLoginService zzjsWeChatSsoLoginService;

    /**
     * 根据请求参数选择三方登录方式。
     *
     * <p>当前支持两种登录方式：</p>
     *
     * <ul>
     *     <li>{@code zzjs_http}：使用证网 CAS ticket 校验并生成本系统 Token；</li>
     *     <li>{@code zzjs_we_chat}：使用企业微信 H5 OAuth code 获取 UserId，
     *     再生成本系统 Token。</li>
     * </ul>
     *
     * <p>{@code service} 参数为兼容统一三方登录接口保留，当前两种中证技术登录
     * 方式均不使用该参数。</p>
     *
     * @param credential 三方系统认证凭据
     * @param loginType 登录方式
     * @return 具体登录实现返回的登录结果
     * @throws ZzjsHttpSsoLoginException 未配置登录方式或登录方式不受支持时抛出
     */
    @Override
    public SsoLoginResponse ssoLogin(String credential, String loginType) {
        if (StringUtils.isBlank(loginType)) {
            log.warn("未配置三方系统登录方式，请联系管理员！");
            throw new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.INVALID_PARAMETER,
                    "未配置三方系统登录方式");
        }

        if (SsoLoginType.ZZJS_HTTP.matches(loginType)) {
            log.info("中证技术 HTTP CAS SSO 登录开始");
            return zzjsHttpSsoLoginService.login(credential);
        }

        if (SsoLoginType.ZZJS_WE_CHAT.matches(loginType)) {
            log.info("中证技术企业微信 H5 SSO 登录开始");
            return zzjsWeChatSsoLoginService.login(credential);
        }

        log.warn("不支持的三方系统登录方式：{}", loginType);
        throw new ZzjsHttpSsoLoginException(
                ZzjsHttpSsoErrorCode.UNSUPPORTED_LOGIN_TYPE,
                "不支持的三方系统登录方式：" + loginType);
    }
}
