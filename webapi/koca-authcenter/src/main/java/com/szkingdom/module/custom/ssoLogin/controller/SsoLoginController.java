package com.szkingdom.module.custom.ssoLogin.controller;

import com.szkingdom.koca.core.protocol.Result;
import com.szkingdom.module.custom.ssoLogin.service.SsoLoginService;
import com.szkingdom.module.custom.ssoLogin.vo.response.SsoLoginResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 三方系统统一 SSO 登录接口。
 *
 * <p>该接口与原统一登录接口保持一致：前端统一传递 {@code credential}，
 * 服务端依据请求参数 {@code loginType} 判断当前使用的登录方式。
 * 中证技术 HTTP CAS 场景下，{@code credential} 的值就是证网返回的 ticket。</p>
 *
 * <p>调用地址与原统一三方登录接口保持一致：</p>
 *
 * <pre>
 * GET /externalSystem/sso_login?credential=ST-xxxx
 * </pre>
 *
 * <p>同时保留当前项目自定义模块下的调用地址，两个地址使用同一个统一分派服务。</p>
 */
@RestController
@RequiredArgsConstructor
@RequestMapping({"/externalSystem", "/api/custom"})
@Tag(name = "三方系统统一 SSO 登录")
public class SsoLoginController {

    /** 三方系统统一 SSO 登录分派服务。 */
    private final SsoLoginService ssoLoginService;

    /**
     * 统一三方系统凭证转本系统 Token。
     *
     * @param credential 认证凭据，具体含义由当前登录方式决定
     * @param loginType 登录方式
     * @return 统一 Result 包装的登录结果
     */
    @GetMapping("/sso_login")
    @Operation(summary = "统一三方系统凭证转 Token",
            description = "通过请求参数 loginType 区分不同三方系统登录方式（zzjs_http / zzjs_we_chat）")
    public Result<SsoLoginResponse> ssoLogin(
            @RequestParam("credential")
            @Parameter(description = "认证凭据：code/ticket/access_token")
            String credential,
            @RequestParam(value = "loginType", required = false)
            @Parameter(description = "跳转地址，部分登录方式使用")
            String loginType) {
        return new Result<>(ssoLoginService.ssoLogin(credential, loginType));
    }
}
