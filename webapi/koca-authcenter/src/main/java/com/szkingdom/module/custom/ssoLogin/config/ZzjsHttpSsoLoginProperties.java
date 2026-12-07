package com.szkingdom.module.custom.ssoLogin.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 中证技术 HTTP SSO 登录配置。
 *
 * <p>配置由 Nacos 提供，配置键为 {@code zzjs.zzjs_http.*}（位于 {@code zzjs} 节点下）。
 * 证网 CAS serviceValidate 地址必须是完整地址并以 {@code ticket=} 结尾，例如：</p>
 *
 * <pre>
 * zzjs:
 *   zzjs_http:
 *     url: http://zneris-aknewsim.csrc.gov.cn/urms/cas/serviceValidate?ticket=
 *     auto-provision-enabled: true
 * </pre>
 *
 * <p>认证地址和 service 参数不在本服务中拼接，由前端按照证网约定访问认证地址，
 * 后端只使用这里配置的校验地址拼接前端传入的 ticket。</p>
 */
@Component
public class ZzjsHttpSsoLoginProperties {

    /** 证网 CAS serviceValidate 完整地址。 */
    private final String serviceValidateUrl;

    /** 未绑定用户首次登录时是否允许自动开户。 */
    private final boolean autoProvisionEnabled;

    /**
     * 创建登录配置对象。
     *
     * @param serviceValidateUrl Nacos 中配置的完整 CAS serviceValidate 地址
     * @param autoProvisionEnabled 是否允许未绑定用户自动开户
     */
    public ZzjsHttpSsoLoginProperties(
            @Value("${zzjs.zzjs_http.url:}") String serviceValidateUrl,
            @Value("${zzjs.zzjs_http.auto-provision-enabled:true}") boolean autoProvisionEnabled) {
        this.serviceValidateUrl = serviceValidateUrl;
        this.autoProvisionEnabled = autoProvisionEnabled;
    }

    /**
     * 获取 CAS serviceValidate 地址。
     *
     * @return 完整的 CAS 校验地址；未配置时返回空字符串
     */
    public String getServiceValidateUrl() {
        return serviceValidateUrl;
    }

    /**
     * @return 是否允许未绑定用户自动开户
     */
    public boolean isAutoProvisionEnabled() {
        return autoProvisionEnabled;
    }
}
