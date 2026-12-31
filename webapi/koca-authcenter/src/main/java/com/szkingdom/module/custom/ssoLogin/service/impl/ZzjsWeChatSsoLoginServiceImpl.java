package com.szkingdom.module.custom.ssoLogin.service.impl;

import com.szkingdom.koca.admin.user.constant.UserConstant;
import com.szkingdom.koca.admin.user.dao.UserOrgInfoDao;
import com.szkingdom.koca.admin.user.service.UserInfoService;
import com.szkingdom.koca.admin.user.util.TrustedPrincipalCovertUtils;
import com.szkingdom.koca.admin.user.vo.response.UserInfoResponseVo;
import com.szkingdom.koca.admin.user.vo.response.UserOrgInfoResultVo;
import com.szkingdom.koca.auth.bean.AuthRole;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.security.authentication.token.TokenAuthHandlerDelegate;
import com.szkingdom.module.custom.ssoLogin.client.ZzjsWeChatClient;
import com.szkingdom.module.custom.ssoLogin.exception.ZzjsHttpSsoErrorCode;
import com.szkingdom.module.custom.ssoLogin.exception.ZzjsHttpSsoLoginException;
import com.szkingdom.module.custom.ssoLogin.model.ZzjsWeChatUserDetailResponse;
import com.szkingdom.module.custom.ssoLogin.model.ZzjsWeChatUserInfoResponse;
import com.szkingdom.module.custom.ssoLogin.service.ZzjsWeChatSsoLoginService;
import com.szkingdom.module.custom.ssoLogin.vo.response.SsoLoginResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

/**
 * 中证技术企业微信 H5 SSO 登录业务实现。
 *
 * <p>登录时先通过 H5 code 获取企微 UserId，再交由企微开户适配器查询外部身份绑定。
 * 未绑定用户根据配置自动创建本地用户并建立绑定，随后生成本系统 Token。</p>
 */
@Slf4j
@Service("zzjsWeChatSsoLoginService")
@RequiredArgsConstructor
public class ZzjsWeChatSsoLoginServiceImpl implements ZzjsWeChatSsoLoginService {

    /** 企业微信成员已激活状态。 */
    private static final int WECHAT_USER_STATUS_ACTIVE = 1;

    private final ZzjsWeChatClient weChatClient;
    private final ZzjsWeChatUserProvisioningService provisioningService;
    private final UserInfoService userInfoService;
    private final UserOrgInfoDao userOrgInfoDao;
    private final TokenAuthHandlerDelegate tokenAuthHandlerDelegate;

    /**
     * 执行企业微信 H5 code 登录。
     *
     * <p>成功返回的 {@code code} 字段保留原企业微信登录接口的返回约定。</p>
     *
     * @param code 企业微信 H5 OAuth 临时 code
     * @return 登录成功后的本系统 Token 和企业微信 UserId
     * @throws ZzjsHttpSsoLoginException code 无效、成员状态异常或自动开户失败时抛出
     */
    @Override
    public SsoLoginResponse login(String code) {
        validateCode(code);

        ZzjsWeChatUserInfoResponse userInfoResponse = weChatClient.getUserInfo(code);
        String userId = provisioningService.normalizeUserId(userInfoResponse.getUserId());
        if (StringUtils.isBlank(userId)) {
            throw new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.WE_CHAT_TOKEN_CHECK_FAILED,
                    "中证技术企业微信 H5 用户信息中 UserId 为空");
        }

        ZzjsWeChatUserDetailResponse detail = weChatClient.getUserDetail(userId);
        validateWeChatUserStatus(userId, detail);

        UserInfoResponseVo localUser = provisioningService.resolveLocalUser(userId, detail);
        String token = createToken(localUser);
        SsoLoginResponse response =
                new SsoLoginResponse(0, token, null, userId, null, code, null);
        response.setGuest(!isNormalLocalUser(localUser));
        return response;
    }

    private void validateCode(String code) {
        if (StringUtils.isBlank(code)) {
            log.warn("中证技术企业微信 H5 登录失败：code 为空");
            throw new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.INVALID_PARAMETER,
                    "中证技术企业微信 H5 code 不能为空");
        }
    }

    private void validateWeChatUserStatus(
            String userId,
            ZzjsWeChatUserDetailResponse detail) {
        String detailUserId = provisioningService.normalizeUserId(detail.getUserId());
        if (!userId.equals(detailUserId)) {
            log.warn("企业微信 H5 UserId 与成员详情不一致，h5UserId={}, detailUserId={}",
                    userId, detailUserId);
            throw new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.WE_CHAT_USER_DETAIL_FAILED,
                    "企业微信用户信息不一致");
        }
        if (detail.getStatus() == null || detail.getStatus() != WECHAT_USER_STATUS_ACTIVE) {
            log.warn("企业微信成员状态不允许登录，userId={}, status={}",
                    userId, detail.getStatus());
            throw new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.WE_CHAT_USER_UNAVAILABLE,
                    "企业微信成员未激活、已禁用或已退出企业");
        }
    }

    private String createToken(UserInfoResponseVo userInfo) {
        Set<AuthRole> roleSet = new HashSet<>();
        if (isNormalLocalUser(userInfo)) {
            roleSet = userInfoService.getRoleSet(userInfo.getUserNo());
            if (roleSet == null) {
                roleSet = new HashSet<>();
            }
        }
        UserOrgInfoResultVo userOrgInfo = userOrgInfoDao.getVoByUserNo(userInfo.getUserNo());
        TrustedPrincipal trustedPrincipal = TrustedPrincipalCovertUtils.covert(
                userInfo,
                userOrgInfo,
                roleSet,
                new ArrayList<>());
        return tokenAuthHandlerDelegate.createToken(trustedPrincipal);
    }

    private boolean isNormalLocalUser(UserInfoResponseVo userInfo) {
        return userInfo != null
                && UserConstant.USER_STATUS_NORMAL.equals(userInfo.getUserStatus());
    }
}
