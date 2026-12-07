package com.szkingdom.module.custom.ssoLogin.service.impl;

import com.szkingdom.koca.admin.user.vo.response.UserInfoResponseVo;
import com.szkingdom.module.custom.ssoLogin.config.ZzjsWeChatSsoLoginProperties;
import com.szkingdom.module.custom.ssoLogin.exception.ZzjsExternalUserProvisioningException;
import com.szkingdom.module.custom.ssoLogin.exception.ZzjsHttpSsoErrorCode;
import com.szkingdom.module.custom.ssoLogin.exception.ZzjsHttpSsoLoginException;
import com.szkingdom.module.custom.ssoLogin.model.ZzjsExternalUserProfile;
import com.szkingdom.module.custom.ssoLogin.model.ZzjsWeChatUserDetailResponse;
import com.szkingdom.module.custom.ssoLogin.service.ZzjsExternalUserProvisioningPolicy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Locale;

/**
 * 企业微信外部身份适配器。
 *
 * <p>只负责企微 UserId 规范化、用户资料转换和企微错误码转换。绑定查询、手机号匹配、
 * 自动开户、状态校验和资料刷新统一委托给
 * {@link ZzjsExternalUserProvisioningService}。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ZzjsWeChatUserProvisioningService
        implements ZzjsExternalUserProvisioningPolicy {

    /** 企业微信身份来源。 */
    public static final String PROVIDER = "zzjs_we_chat";

    /** 有效绑定状态。 */
    public static final String BINDING_STATUS_ACTIVE =
            ZzjsExternalUserProvisioningService.BINDING_STATUS_ACTIVE;

    private final ZzjsExternalUserProvisioningService provisioningService;

    private final ZzjsWeChatSsoLoginProperties properties;

    /**
     * 规范化企微 UserId。企微 UserId 不区分大小写，统一 trim 后转小写。
     *
     * @param userId 原始 UserId
     * @return 规范化 UserId；空值返回 null
     */
    public String normalizeUserId(String userId) {
        String normalized = StringUtils.trimToNull(userId);
        return normalized == null ? null : normalized.toLowerCase(Locale.ROOT);
    }

    /**
     * 解析企微用户对应的本地用户；未绑定时优先按手机号匹配，仍未匹配时按配置自动开户。
     *
     * @param userId 规范化后的企微 UserId
     * @param detail 企微成员详情
     * @return 可登录的本地用户
     */
    public UserInfoResponseVo resolveLocalUser(
            String userId,
            ZzjsWeChatUserDetailResponse detail) {
        ZzjsExternalUserProfile profile = new ZzjsExternalUserProfile(
                detail.getName(), detail.getMobile(), detail.getEmail());
        try {
            return provisioningService.resolveOrProvision(this, userId, profile);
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
        return "WX_";
    }

    @Override
    public String getUserCode() {
        return "wechat";
    }

    @Override
    public String getRemark() {
        return "企业微信自动开户";
    }

    @Override
    public String getFallbackNamePrefix() {
        return "企微";
    }

    @Override
    public boolean isAutoProvisionEnabled() {
        return properties.isAutoProvisionEnabled();
    }

    @Override
    public boolean isClearRemoteAvatarEnabled() {
        return true;
    }

    private ZzjsHttpSsoLoginException mapException(
            ZzjsExternalUserProvisioningException exception) {
        log.warn("企业微信外部身份处理失败，reason={}, message={}",
                exception.getReason(), exception.getMessage());
        return switch (exception.getReason()) {
            case AUTO_PROVISION_DISABLED -> new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.WE_CHAT_AUTO_PROVISION_DISABLED);
            case BINDING_INACTIVE, PROVISIONING_CONFLICT -> new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.WE_CHAT_BINDING_CONFLICT);
            case LOCAL_USER_MISSING -> new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.WE_CHAT_LOCAL_USER_INVALID);
        };
    }
}
