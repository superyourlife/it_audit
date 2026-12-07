package com.szkingdom.module.custom.ssoLogin.service.impl;

import com.szkingdom.koca.admin.user.constant.UserConstant;
import com.szkingdom.koca.admin.user.dao.UserBaseInfoDao;
import com.szkingdom.koca.admin.user.model.UserInfoBase;
import com.szkingdom.koca.admin.user.vo.response.UserInfoResponseVo;
import com.szkingdom.module.custom.ssoLogin.dao.ZzjsExternalIdentityDao;
import com.szkingdom.module.custom.ssoLogin.dao.ZzjsLocalUserDao;
import com.szkingdom.module.custom.ssoLogin.exception.ZzjsExternalUserProvisioningException;
import com.szkingdom.module.custom.ssoLogin.exception.ZzjsHttpSsoErrorCode;
import com.szkingdom.module.custom.ssoLogin.exception.ZzjsHttpSsoLoginException;
import com.szkingdom.module.custom.ssoLogin.model.ZzjsExternalIdentity;
import com.szkingdom.module.custom.ssoLogin.model.ZzjsExternalUserProfile;
import com.szkingdom.module.custom.ssoLogin.service.ZzjsExternalUserProvisioningPolicy;
import com.szkingdom.module.custom.ssoLogin.util.ZzjsExternalUserProfileUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 第三方外部身份解析、手机号匹配、自动开户和资料同步通用服务。
 *
 * <p>企微和证网 CAS 共用本类完成绑定查询、手机号匹配本地用户、本地用户状态
 * 校验、自动开户、资料刷新及最近登录时间记录。各登录方式只通过
 * {@link ZzjsExternalUserProvisioningPolicy} 提供自身差异参数，并将通用失败原因
 * 转换为各自对外的错误码。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ZzjsExternalUserProvisioningService {

    /** 有效绑定状态。 */
    public static final String BINDING_STATUS_ACTIVE = "0";

    private final ZzjsExternalIdentityDao externalIdentityDao;

    private final UserBaseInfoDao userBaseInfoDao;

    private final ZzjsLocalUserDao localUserDao;

    private final ZzjsExternalUserRegistrationService registrationService;

    /**
     * 解析外部身份对应的本地用户；未绑定时优先按手机号匹配，仍未匹配时按策略自动开户。
     *
     * @param policy 当前登录方式的开户策略
     * @param externalUserId 第三方用户标识
     * @param profile 第三方用户资料
     * @return 可登录的本地用户
     */
    public UserInfoResponseVo resolveOrProvision(
            ZzjsExternalUserProvisioningPolicy policy,
            String externalUserId,
            ZzjsExternalUserProfile profile) {
        ZzjsExternalIdentity binding = findBinding(policy.getProvider(), externalUserId);
        if (binding != null) {
            return resolveBoundUser(policy, binding, profile);
        }

        ZzjsExternalIdentity mobileBinding =
                matchAndBindByMobile(policy, externalUserId, profile);
        if (mobileBinding != null) {
            return resolveBoundUser(policy, mobileBinding, profile);
        }

        if (!policy.isAutoProvisionEnabled()) {
            log.warn("外部用户自动开户未开启，拒绝新用户登录，provider={}, externalUserId={}",
                    policy.getProvider(), externalUserId);
            throw new ZzjsExternalUserProvisioningException(
                    ZzjsExternalUserProvisioningException.Reason.AUTO_PROVISION_DISABLED,
                    "外部用户自动开户未开启");
        }

        try {
            log.info("外部用户首次登录，开始自动开户，provider={}, externalUserId={}",
                    policy.getProvider(), externalUserId);
            return registrationService.createUserAndBinding(policy, externalUserId, profile);
        } catch (DataIntegrityViolationException e) {
            log.warn("外部用户自动开户发生并发冲突，provider={}, externalUserId={}",
                    policy.getProvider(), externalUserId);
            ZzjsExternalIdentity concurrentBinding =
                    findBinding(policy.getProvider(), externalUserId);
            if (concurrentBinding == null) {
                throw new ZzjsExternalUserProvisioningException(
                        ZzjsExternalUserProvisioningException.Reason.PROVISIONING_CONFLICT,
                        "外部用户自动开户冲突，请重试");
            }
            return resolveBoundUser(policy, concurrentBinding, profile);
        }
    }

    /**
     * 按身份来源和外部用户标识查询绑定。
     *
     * @param provider 身份来源
     * @param externalUserId 第三方用户标识
     * @return 绑定关系，不存在时返回 null
     */
    public ZzjsExternalIdentity findBinding(String provider, String externalUserId) {
        return externalIdentityDao.getByExternalUserId(provider, externalUserId);
    }

    /**
     * 按第三方手机号匹配本地用户并建立外部身份绑定。
     *
     * @param policy 当前登录方式的开户策略
     * @param externalUserId 第三方用户标识
     * @param profile 第三方用户资料
     * @return 新建的绑定关系；手机号为空或未匹配到本地用户时返回 null
     */
    private ZzjsExternalIdentity matchAndBindByMobile(
            ZzjsExternalUserProvisioningPolicy policy,
            String externalUserId,
            ZzjsExternalUserProfile profile) {
        String mobile = ZzjsExternalUserProfileUtils.resolveMobile(
                profile == null ? null : profile.getMobile());
        if (mobile == null) {
            log.debug("外部用户未提供有效手机号，跳过手机号匹配，provider={}, externalUserId={}",
                    policy.getProvider(), externalUserId);
            return null;
        }

        List<String> userNos = localUserDao.getUserNosByMobileTel(mobile);
        if (userNos == null || userNos.isEmpty()) {
            log.info("外部用户手机号未匹配到本地用户，provider={}, externalUserId={}",
                    policy.getProvider(), externalUserId);
            return null;
        }
        if (userNos.size() > 1) {
            log.warn("外部用户手机号匹配到多个本地用户，provider={}, externalUserId={}, matchedCount={}",
                    policy.getProvider(), externalUserId, userNos.size());
            throw new ZzjsExternalUserProvisioningException(
                    ZzjsExternalUserProvisioningException.Reason.PROVISIONING_CONFLICT,
                    "手机号匹配到多个本地用户，无法自动绑定");
        }

        String localUserNo = userNos.get(0);
        UserInfoResponseVo matchedUser = userBaseInfoDao.getInfoByUserNo(localUserNo);
        if (matchedUser == null) {
            log.warn("外部用户手机号匹配到的本地用户不存在，provider={}, externalUserId={}, userNo={}",
                    policy.getProvider(), externalUserId, localUserNo);
            throw new ZzjsExternalUserProvisioningException(
                    ZzjsExternalUserProvisioningException.Reason.LOCAL_USER_MISSING,
                    "手机号匹配到的本地用户不存在");
        }
        validateLocalUserStatus(matchedUser);

        try {
            ZzjsExternalIdentity binding = registrationService.bindExistingUser(
                    policy, externalUserId, localUserNo);
            log.info("外部用户手机号匹配本地用户成功并完成绑定，provider={}, externalUserId={}, userNo={}",
                    policy.getProvider(), externalUserId, localUserNo);
            return binding;
        } catch (DataIntegrityViolationException e) {
            ZzjsExternalIdentity concurrentBinding =
                    findBinding(policy.getProvider(), externalUserId);
            if (concurrentBinding != null) {
                log.info("外部用户手机号匹配绑定发生并发，使用已建立的绑定，provider={}, externalUserId={}",
                        policy.getProvider(), externalUserId);
                return concurrentBinding;
            }
            log.warn("外部用户手机号匹配绑定冲突，provider={}, externalUserId={}, userNo={}",
                    policy.getProvider(), externalUserId, localUserNo);
            throw new ZzjsExternalUserProvisioningException(
                    ZzjsExternalUserProvisioningException.Reason.PROVISIONING_CONFLICT,
                    "手机号匹配到的本地用户已绑定其他外部身份");
        }
    }

    private UserInfoResponseVo resolveBoundUser(
            ZzjsExternalUserProvisioningPolicy policy,
            ZzjsExternalIdentity binding,
            ZzjsExternalUserProfile profile) {
        if (!BINDING_STATUS_ACTIVE.equals(binding.getBindingStatus())) {
            log.warn("外部身份绑定已失效，provider={}, externalUserId={}, status={}",
                    binding.getProvider(), binding.getExternalUserId(), binding.getBindingStatus());
            throw new ZzjsExternalUserProvisioningException(
                    ZzjsExternalUserProvisioningException.Reason.BINDING_INACTIVE,
                    "外部身份绑定已失效");
        }

        UserInfoResponseVo localUser = userBaseInfoDao.getInfoByUserNo(binding.getLocalUserNo());
        if (localUser == null) {
            log.warn("外部身份绑定对应的本地用户不存在，provider={}, externalUserId={}, userNo={}",
                    binding.getProvider(), binding.getExternalUserId(), binding.getLocalUserNo());
            localUser = repairBindingByMobile(binding, profile);
            if (localUser == null) {
                throw new ZzjsExternalUserProvisioningException(
                        ZzjsExternalUserProvisioningException.Reason.LOCAL_USER_MISSING,
                        "外部身份绑定对应的本地用户不存在");
            }
        }
        validateLocalUserStatus(localUser);

        try {
            if (policy.isClearRemoteAvatarEnabled()) {
                clearInvalidAvatar(localUser.getUserNo(), localUser.getUserIcon());
            }
            refreshProfile(localUser.getUserNo(), profile);
            UserInfoResponseVo refreshedUser =
                    userBaseInfoDao.getInfoByUserNo(binding.getLocalUserNo());
            if (refreshedUser != null) {
                localUser = refreshedUser;
            }
        } catch (RuntimeException e) {
            log.warn("外部用户资料同步失败，不阻断登录，provider={}, userNo={}",
                    policy.getProvider(), localUser.getUserNo(), e);
        }
        try {
            recordLogin(binding.getProvider(), binding.getExternalUserId());
        } catch (RuntimeException e) {
            log.warn("外部用户最近登录时间更新失败，不阻断登录，provider={}, externalUserId={}",
                    binding.getProvider(), binding.getExternalUserId(), e);
        }
        return localUser;
    }

    /**
     * 已有绑定指向的本地用户不存在时，按手机号重新匹配并修正绑定。
     *
     * @param binding 当前外部身份绑定
     * @param profile 第三方用户资料
     * @return 重新匹配到的本地用户；无法匹配时返回 null
     */
    private UserInfoResponseVo repairBindingByMobile(
            ZzjsExternalIdentity binding,
            ZzjsExternalUserProfile profile) {
        String mobile = ZzjsExternalUserProfileUtils.resolveMobile(
                profile == null ? null : profile.getMobile());
        if (mobile == null) {
            log.warn("失效外部身份绑定缺少有效手机号，无法自动修复，provider={}, externalUserId={}, userNo={}",
                    binding.getProvider(), binding.getExternalUserId(), binding.getLocalUserNo());
            return null;
        }

        List<String> userNos = localUserDao.getUserNosByMobileTel(mobile);
        if (userNos == null || userNos.isEmpty()) {
            log.warn("失效外部身份绑定未匹配到手机号对应的本地用户，provider={}, externalUserId={}",
                    binding.getProvider(), binding.getExternalUserId());
            return null;
        }
        if (userNos.size() > 1) {
            log.warn("失效外部身份绑定手机号匹配到多个本地用户，provider={}, externalUserId={}, matchedCount={}",
                    binding.getProvider(), binding.getExternalUserId(), userNos.size());
            throw new ZzjsExternalUserProvisioningException(
                    ZzjsExternalUserProvisioningException.Reason.PROVISIONING_CONFLICT,
                    "手机号匹配到多个本地用户，无法修复外部身份绑定");
        }

        String matchedUserNo = userNos.get(0);
        UserInfoResponseVo matchedUser = userBaseInfoDao.getInfoByUserNo(matchedUserNo);
        if (matchedUser == null) {
            log.warn("失效外部身份绑定手机号匹配到的本地用户不存在，provider={}, externalUserId={}, userNo={}",
                    binding.getProvider(), binding.getExternalUserId(), matchedUserNo);
            return null;
        }
        validateLocalUserStatus(matchedUser);

        try {
            int updated = externalIdentityDao.updateLocalUserNo(
                    binding.getProvider(),
                    binding.getExternalUserId(),
                    binding.getLocalUserNo(),
                    matchedUserNo,
                    new Date());
            if (updated == 0) {
                ZzjsExternalIdentity currentBinding =
                        findBinding(binding.getProvider(), binding.getExternalUserId());
                if (currentBinding != null
                        && !binding.getLocalUserNo().equals(currentBinding.getLocalUserNo())) {
                    UserInfoResponseVo concurrentlyMatchedUser =
                            userBaseInfoDao.getInfoByUserNo(currentBinding.getLocalUserNo());
                    if (concurrentlyMatchedUser != null) {
                        binding.setLocalUserNo(currentBinding.getLocalUserNo());
                        binding.setUpdateTime(currentBinding.getUpdateTime());
                        log.info("失效外部身份绑定已被并发修复，使用最新绑定，provider={}, externalUserId={}, userNo={}",
                                currentBinding.getProvider(),
                                currentBinding.getExternalUserId(),
                                currentBinding.getLocalUserNo());
                        return concurrentlyMatchedUser;
                    }
                }
                throw new ZzjsExternalUserProvisioningException(
                        ZzjsExternalUserProvisioningException.Reason.PROVISIONING_CONFLICT,
                        "外部身份绑定修复冲突，请重试");
            }
        } catch (DataIntegrityViolationException e) {
            log.warn("外部身份绑定修复与现有绑定冲突，provider={}, externalUserId={}, userNo={}",
                    binding.getProvider(), binding.getExternalUserId(), matchedUserNo);
            throw new ZzjsExternalUserProvisioningException(
                    ZzjsExternalUserProvisioningException.Reason.PROVISIONING_CONFLICT,
                    "手机号匹配到的本地用户已绑定其他外部身份");
        }

        binding.setLocalUserNo(matchedUserNo);
        binding.setUpdateTime(new Date());
        log.info("失效外部身份绑定已按手机号修复，provider={}, externalUserId={}, userNo={}",
                binding.getProvider(), binding.getExternalUserId(), matchedUserNo);
        return matchedUser;
    }

    /**
     * 使用第三方最新资料刷新本地用户来源字段。
     *
     * <p>仅使用有效的新值更新，不使用空值覆盖已有资料。</p>
     *
     * @param userNo 本地用户编号
     * @param profile 第三方用户资料
     */
    public void refreshProfile(String userNo, ZzjsExternalUserProfile profile) {
        if (profile == null) {
            return;
        }
        UserInfoBase update = new UserInfoBase();
        update.setUserNo(userNo);
        boolean changed = false;

        String userName = ZzjsExternalUserProfileUtils.resolveValidUserName(profile.getName());
        if (userName != null) {
            update.setUserName(userName);
            changed = true;
        }
        String mobile = ZzjsExternalUserProfileUtils.resolveMobile(profile.getMobile());
        if (mobile != null) {
            update.setMobileTel(mobile);
            changed = true;
        }
        String email = ZzjsExternalUserProfileUtils.resolveEmail(profile.getEmail());
        if (email != null) {
            update.setEmail(email);
            changed = true;
        }
        if (changed && !userBaseInfoDao.updateByObject(update)) {
            log.warn("外部用户资料同步未更新任何本地用户记录，userNo={}", userNo);
        }
    }

    /**
     * 清理历史版本误写入用户头像字段的第三方远程地址。
     *
     * @param userNo 本地用户编号
     * @param userIcon 当前用户头像字段
     */
    public void clearInvalidAvatar(String userNo, String userIcon) {
        if (!ZzjsExternalUserProfileUtils.isRemoteUrl(userIcon)) {
            return;
        }
        UserInfoBase update = new UserInfoBase();
        update.setUserNo(userNo);
        update.setUserIcon("");
        if (userBaseInfoDao.updateByObject(update)) {
            log.info("已清理外部用户历史远程头像地址，userNo={}", userNo);
        } else {
            log.warn("外部用户历史远程头像地址清理失败，userNo={}", userNo);
        }
    }

    /**
     * 记录最近一次成功登录时间。
     *
     * @param provider 身份来源
     * @param externalUserId 第三方用户标识
     */
    public void recordLogin(String provider, String externalUserId) {
        externalIdentityDao.updateLastLoginTime(provider, externalUserId, new Date());
    }

    private void validateLocalUserStatus(UserInfoResponseVo userInfo) {
        if (UserConstant.USER_STATUS_CANCEL.equals(userInfo.getUserStatus())) {
            throw new ZzjsHttpSsoLoginException(ZzjsHttpSsoErrorCode.LOCAL_USER_CANCELLED);
        }
        if (UserConstant.USER_STATUS_LOCK.equals(userInfo.getUserStatus())) {
            throw new ZzjsHttpSsoLoginException(ZzjsHttpSsoErrorCode.LOCAL_USER_LOCKED);
        }
        if (UserConstant.USER_STATUS_FREEZE.equals(userInfo.getUserStatus())) {
            throw new ZzjsHttpSsoLoginException(ZzjsHttpSsoErrorCode.LOCAL_USER_FROZEN);
        }
    }

}
