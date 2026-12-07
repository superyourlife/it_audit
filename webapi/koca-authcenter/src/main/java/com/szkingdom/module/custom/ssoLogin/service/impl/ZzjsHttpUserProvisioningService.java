package com.szkingdom.module.custom.ssoLogin.service.impl;

import com.szkingdom.koca.admin.user.vo.response.UserInfoResponseVo;
import com.szkingdom.module.custom.ssoLogin.config.ZzjsHttpSsoLoginProperties;
import com.szkingdom.module.custom.ssoLogin.exception.ZzjsExternalUserProvisioningException;
import com.szkingdom.module.custom.ssoLogin.exception.ZzjsHttpSsoErrorCode;
import com.szkingdom.module.custom.ssoLogin.exception.ZzjsHttpSsoLoginException;
import com.szkingdom.module.custom.ssoLogin.model.ZzjsExternalUserProfile;
import com.szkingdom.module.custom.ssoLogin.model.ZzjsHttpCasAttributes;
import com.szkingdom.module.custom.ssoLogin.service.ZzjsExternalUserProvisioningPolicy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * 中证技术证网 CAS 外部身份适配器。
 *
 * <p>只负责证网 id 规范化、用户资料转换和证网错误码转换。绑定查询、手机号匹配、
 * 自动开户、状态校验和资料刷新统一委托给
 * {@link ZzjsExternalUserProvisioningService}。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ZzjsHttpUserProvisioningService
        implements ZzjsExternalUserProvisioningPolicy {

    /** 中证技术 HTTP CAS 身份来源。 */
    public static final String PROVIDER = "zzjs_http";

    /** 外部身份表 external_user_id 字段最大字符数。 */
    public static final int EXTERNAL_USER_ID_MAX_LENGTH = 255;

    private final ZzjsExternalUserProvisioningService provisioningService;

    private final ZzjsHttpSsoLoginProperties properties;

    /**
     * 规范化证网用户 ID。CAS id 保持原始大小写，只去除首尾空白。
     *
     * @param externalId 证网 attributes.id
     * @return 规范化 ID；空值返回 null
     */
    public String normalizeExternalUserId(String externalId) {
        String normalized = StringUtils.trimToNull(externalId);
        if (normalized != null
                && normalized.codePointCount(0, normalized.length())
                > EXTERNAL_USER_ID_MAX_LENGTH) {
            throw new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.TICKET_CHECK_FAILED,
                    "证网 CAS 返回的用户 id 超过 "
                            + EXTERNAL_USER_ID_MAX_LENGTH + " 个字符");
        }
        return normalized;
    }

    /**
     * 解析证网用户对应的本地用户；未绑定时优先按手机号匹配，仍未匹配时按配置自动开户。
     *
     * @param externalId 规范化后的证网用户 ID
     * @param attributes 证网用户属性
     * @return 可登录的本地用户
     */
    public UserInfoResponseVo resolveLocalUser(
            String externalId,
            ZzjsHttpCasAttributes attributes) {
        ZzjsExternalUserProfile profile = attributes == null
                ? new ZzjsExternalUserProfile(null, null, null)
                : new ZzjsExternalUserProfile(
                        attributes.getName(), attributes.getTelephone(), attributes.getEmail());
        try {
            return provisioningService.resolveOrProvision(this, externalId, profile);
        } catch (ZzjsExternalUserProvisioningException e) {
            throw mapException(e);
        }
    }

    @Override
    public String getProvider() {
        return PROVIDER;
    }

    @Override
    public String getUserNoPrefix() {
        return "CAS_";
    }

    @Override
    public String getUserCode() {
        return "zzjs_http";
    }

    @Override
    public String getRemark() {
        return "中证技术 HTTP CAS 自动开户";
    }

    @Override
    public String getFallbackNamePrefix() {
        return "证网";
    }

    @Override
    public boolean isAutoProvisionEnabled() {
        return properties.isAutoProvisionEnabled();
    }

    @Override
    public boolean isClearRemoteAvatarEnabled() {
        return false;
    }

    private ZzjsHttpSsoLoginException mapException(
            ZzjsExternalUserProvisioningException exception) {
        log.warn("证网 CAS 外部身份处理失败，reason={}, message={}",
                exception.getReason(), exception.getMessage());
        return switch (exception.getReason()) {
            case AUTO_PROVISION_DISABLED -> new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.ZZJS_HTTP_AUTO_PROVISION_DISABLED);
            case BINDING_INACTIVE, PROVISIONING_CONFLICT -> new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.ZZJS_HTTP_BINDING_CONFLICT);
            case LOCAL_USER_MISSING -> new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.LOCAL_USER_NOT_FOUND,
                    "证网用户绑定对应的本地用户不存在");
        };
    }
}
