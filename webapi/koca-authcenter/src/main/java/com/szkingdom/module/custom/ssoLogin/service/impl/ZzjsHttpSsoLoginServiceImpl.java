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
import com.szkingdom.module.custom.ssoLogin.client.ZzjsHttpCasClient;
import com.szkingdom.module.custom.ssoLogin.exception.ZzjsHttpSsoErrorCode;
import com.szkingdom.module.custom.ssoLogin.exception.ZzjsHttpSsoLoginException;
import com.szkingdom.module.custom.ssoLogin.model.ZzjsHttpAuthenticationSuccess;
import com.szkingdom.module.custom.ssoLogin.model.ZzjsHttpCasAttributes;
import com.szkingdom.module.custom.ssoLogin.model.ZzjsHttpCasResponse;
import com.szkingdom.module.custom.ssoLogin.service.ZzjsHttpSsoLoginService;
import com.szkingdom.module.custom.ssoLogin.vo.response.SsoLoginResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;

/**
 * 中证技术 HTTP SSO 登录业务编排。
 *
 * <p>本类负责证网 CAS 通信、外部状态校验和 Token 生成。证网用户与本地用户的
 * 绑定查询、手机号匹配、自动开户和状态校验交由 {@link ZzjsHttpUserProvisioningService}
 * 处理，并与企业微信链路复用同一套通用外部用户开户服务。</p>
 *
 * <p>完整流程如下：</p>
 *
 * <ol>
 *     <li>校验 ticket 参数；</li>
 *     <li>调用证网 CAS serviceValidate 接口；</li>
 *     <li>读取证网返回的 user、id 和 account；</li>
 *     <li>以 attributes.id 作为外部身份主键；</li>
 *     <li>校验证网账号是否锁定或禁用；</li>
 *     <li>按外部身份绑定查询本地用户，未绑定时按手机号匹配或自动开户；</li>
 *     <li>读取本地用户状态；非正常状态用户进入游客模式；</li>
 *     <li>正常用户查询角色和组织信息，非正常用户跳过角色查询后生成系统 Token；</li>
 *     <li>组装登录响应。</li>
 * </ol>
 */
@Slf4j
@Service("zzjsHttpSsoLoginService")
@RequiredArgsConstructor
public class ZzjsHttpSsoLoginServiceImpl implements ZzjsHttpSsoLoginService {

    private final ZzjsHttpCasClient casClient;
    private final ZzjsHttpUserProvisioningService provisioningService;
    private final UserInfoService userInfoService;
    private final UserOrgInfoDao userOrgInfoDao;
    private final TokenAuthHandlerDelegate tokenAuthHandlerDelegate;

    /**
     * 执行中证技术 HTTP SSO 登录。
     *
     * <p>证网 attributes.id 是唯一外部身份主键。登录不再使用 account、id、user
     * 多候选匹配本地 userNo。</p>
     *
     * @param ticket 前端传入的证网 CAS ticket
     * @return 登录成功后的本系统 Token 和外部用户标识
     * @throws ZzjsHttpSsoLoginException ticket 无效、外部用户状态异常或自动开户失败时抛出
     */
    @Override
    public SsoLoginResponse login(String ticket) {
        validateTicket(ticket);

        ZzjsHttpCasResponse casResponse = casClient.validateTicket(ticket);
        ZzjsHttpAuthenticationSuccess authenticationSuccess =
                getAuthenticationSuccess(casResponse);
        ZzjsHttpCasAttributes attributes = authenticationSuccess.getAttributes();

        String user = StringUtils.trimToNull(authenticationSuccess.getUser());
        String account = attributes == null
                ? null
                : StringUtils.trimToNull(attributes.getAccount());
        String externalUserId = provisioningService.normalizeExternalUserId(
                attributes == null ? null : attributes.getId());

        if (externalUserId == null) {
            throw new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.TICKET_CHECK_FAILED,
                    "证网 CAS 返回的用户 id 为空");
        }
        validateExternalUserStatus(attributes);
        log.info("证网用户认证成功，id={}, account={}, user={}",
                externalUserId, account, user);
        UserInfoResponseVo localUser =
                provisioningService.resolveLocalUser(externalUserId, attributes);

        String token = createToken(localUser);
        SsoLoginResponse response =
                new SsoLoginResponse(0, token, user, externalUserId, account);
        response.setGuest(!isNormalLocalUser(localUser));
        return response;
    }

    private void validateTicket(String ticket) {
        if (StringUtils.isBlank(ticket)) {
            throw new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.INVALID_PARAMETER,
                    "证网 CAS ticket 不能为空");
        }
    }

    private ZzjsHttpAuthenticationSuccess getAuthenticationSuccess(
            ZzjsHttpCasResponse casResponse) {
        if (casResponse == null
                || casResponse.getServiceResponse() == null
                || casResponse.getServiceResponse().getAuthenticationSuccess() == null) {
            throw new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.TICKET_CHECK_FAILED,
                    "证网 CAS 返回内容未找到 authenticationSuccess");
        }
        return casResponse.getServiceResponse().getAuthenticationSuccess();
    }

    /**
     * 校验证网侧用户状态。
     *
     * <p>证网状态字段采用单字符标识：{@code accountLocked=T} 表示账号锁定，
     * {@code accountEnabled=F} 表示账号禁用。保持现场既有兼容逻辑，字段为空或
     * 其他值时不额外拒绝。</p>
     *
     * @param attributes 证网返回的用户属性
     * @throws ZzjsHttpSsoLoginException 证网用户被锁定或禁用时抛出
     */
    private void validateExternalUserStatus(ZzjsHttpCasAttributes attributes) {
        if (attributes == null) {
            return;
        }
        if ("T".equalsIgnoreCase(attributes.getAccountLocked())) {
            throw new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.EXTERNAL_USER_LOCKED);
        }
        if ("F".equalsIgnoreCase(attributes.getAccountEnabled())) {
            throw new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.EXTERNAL_USER_DISABLED);
        }
    }

    private String createToken(UserInfoResponseVo userInfo) {
        Set<AuthRole> roleSet = Collections.emptySet();
        if (isNormalLocalUser(userInfo)) {
            roleSet = userInfoService.getRoleSet(userInfo.getUserNo());
            if (roleSet == null) {
                roleSet = Collections.emptySet();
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
