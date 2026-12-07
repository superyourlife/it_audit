package com.szkingdom.module.custom.ssoLogin.service.impl;

import com.szkingdom.koca.admin.user.dao.UserBaseInfoDao;
import com.szkingdom.koca.admin.user.service.UserInfoService;
import com.szkingdom.koca.admin.user.vo.request.UserInfoRequestVo;
import com.szkingdom.koca.admin.user.vo.response.UserInfoResponseVo;
import com.szkingdom.module.custom.ssoLogin.dao.ZzjsExternalIdentityDao;
import com.szkingdom.module.custom.ssoLogin.exception.ZzjsExternalUserProvisioningException;
import com.szkingdom.module.custom.ssoLogin.model.ZzjsExternalIdentity;
import com.szkingdom.module.custom.ssoLogin.model.ZzjsExternalUserProfile;
import com.szkingdom.module.custom.ssoLogin.service.ZzjsExternalUserProvisioningPolicy;
import com.szkingdom.module.custom.ssoLogin.util.ZzjsExternalUserNoGenerator;
import com.szkingdom.module.custom.ssoLogin.util.ZzjsExternalUserProfileUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

/**
 * 第三方用户开户与身份绑定事务服务。
 *
 * <p>用户创建和外部身份绑定必须位于同一个事务中。该方法由独立 Bean 调用，
 * 确保 Spring 事务代理生效。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ZzjsExternalUserRegistrationService {

    /** KOCA 个人类型。 */
    private static final String USER_TYPE_PERSON = "0";

    /** 新增的外部账号证件类型。 */
    private static final String EXTERNAL_ID_TYPE = "99";

    /** 外部账号占位证件号码。 */
    private static final String EXTERNAL_ID_CODE = "1";

    private final UserBaseInfoDao userBaseInfoDao;

    private final UserInfoService userInfoService;

    private final ZzjsExternalIdentityDao externalIdentityDao;

    private final ZzjsExternalUserNoGenerator userNoGenerator;

    /**
     * 事务内创建本地用户并建立第三方身份绑定。
     *
     * @param policy 当前登录方式的开户策略
     * @param externalUserId 第三方用户标识
     * @param profile 第三方用户资料
     * @return 新建的本地用户
     */
    @Transactional(rollbackFor = Exception.class)
    public UserInfoResponseVo createUserAndBinding(
            ZzjsExternalUserProvisioningPolicy policy,
            String externalUserId,
            ZzjsExternalUserProfile profile) {
        String userNo = userNoGenerator.nextUserNo(policy.getUserNoPrefix());
        UserInfoRequestVo request = new UserInfoRequestVo();
        request.setUserNo(userNo);
        request.setUserType(USER_TYPE_PERSON);
        request.setUserCode(policy.getUserCode());
        request.setUserName(ZzjsExternalUserProfileUtils.resolveNewUserName(
                externalUserId, profile, policy.getFallbackNamePrefix()));
        request.setIdType(EXTERNAL_ID_TYPE);
        request.setIdCode(EXTERNAL_ID_CODE);
        request.setMobileTel(ZzjsExternalUserProfileUtils.resolveMobile(
                profile == null ? null : profile.getMobile()));
        request.setEmail(ZzjsExternalUserProfileUtils.resolveEmail(
                profile == null ? null : profile.getEmail()));
        request.setRemark(policy.getRemark());
        request.setCreateFlag(true);
        userInfoService.saveUserInfo(request);

        ZzjsExternalIdentity identity = buildIdentity(policy, externalUserId, userNo);
        externalIdentityDao.insert(identity);

        UserInfoResponseVo localUser = userBaseInfoDao.getInfoByUserNo(userNo);
        if (localUser == null) {
            throw new ZzjsExternalUserProvisioningException(
                    ZzjsExternalUserProvisioningException.Reason.LOCAL_USER_MISSING,
                    "外部用户自动开户后未查询到本地用户，provider="
                            + policy.getProvider() + ", userNo=" + userNo);
        }
        log.info("外部用户自动开户完成，provider={}, externalUserId={}, userNo={}",
                policy.getProvider(), externalUserId, userNo);
        return localUser;
    }

    /**
     * 将第三方身份绑定到已存在的本地用户。
     *
     * @param policy 当前登录方式的开户策略
     * @param externalUserId 第三方用户标识
     * @param localUserNo 本地用户编号
     * @return 新建的外部身份绑定
     */
    @Transactional(rollbackFor = Exception.class)
    public ZzjsExternalIdentity bindExistingUser(
            ZzjsExternalUserProvisioningPolicy policy,
            String externalUserId,
            String localUserNo) {
        ZzjsExternalIdentity identity =
                buildIdentity(policy, externalUserId, localUserNo);
        externalIdentityDao.insert(identity);
        log.info("外部用户身份绑定完成，provider={}, externalUserId={}, userNo={}",
                policy.getProvider(), externalUserId, localUserNo);
        return identity;
    }

    private ZzjsExternalIdentity buildIdentity(
            ZzjsExternalUserProvisioningPolicy policy,
            String externalUserId,
            String localUserNo) {
        Date now = new Date();
        ZzjsExternalIdentity identity = new ZzjsExternalIdentity();
        identity.setProvider(policy.getProvider());
        identity.setExternalUserId(externalUserId);
        identity.setLocalUserNo(localUserNo);
        identity.setBindingStatus(ZzjsExternalUserProvisioningService.BINDING_STATUS_ACTIVE);
        identity.setCreateTime(now);
        identity.setUpdateTime(now);
        identity.setLastLoginTime(now);
        return identity;
    }
}
