package com.szkingdom.module.editUser.service.impl;

import com.szkingdom.koca.admin.user.service.UserRoleInfoService;
import com.szkingdom.koca.admin.user.vo.response.UserRoleResultVo;
import com.szkingdom.koca.auth.bean.AuthRole;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import com.szkingdom.koca.bex.support.MaskHandler;
import com.szkingdom.koca.bex.support.impl.IdCardMaskHandler;
import com.szkingdom.koca.bex.support.impl.MobileMaskHandler;
import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.editUser.dao.UserQueryDao;
import com.szkingdom.module.editUser.service.UserQueryService;
import com.szkingdom.module.editUser.vo.UserQueryAllPageVo;
import com.szkingdom.module.editUser.vo.UserQueryResultVo;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 自定义用户查询服务实现。
 *
 * <p>数据范围完全由后端根据当前登录用户计算：科技司 &gt; 证监局 &gt;
 * 机构人员/核心机构人员；没有命中特殊角色时保留全量查询。</p>
 */
@Service("userQueryService")
@RequiredArgsConstructor
public class UserQueryServiceImpl implements UserQueryService {

    private static final String ROLE_TECH_DEPT = "科技司";
    private static final String ROLE_CSRC_REGION = "证监局";
    private static final String ROLE_INSTITUTION = "机构人员";
    private static final String ROLE_CORE_INSTITUTION = "核心机构人员";
    private static final String ERROR_CODE = "200001";
    private static final int DEFAULT_PAGE_NUM = 1;
    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final MaskHandler MOBILE_MASK_HANDLER = new MobileMaskHandler();
    private static final MaskHandler ID_CARD_MASK_HANDLER = new IdCardMaskHandler();

    private final UserQueryDao userQueryDao;
    private final UserRoleInfoService userRoleInfoService;

    /**
     * 分页查询人员综合信息。
     *
     * @param request 查询条件
     * @return 人员综合信息
     */
    @Override
    public List<UserQueryResultVo> queryUserPage(UserQueryAllPageVo request) {
        // 第一步：初始化分页参数并清理机构名称。
        UserQueryAllPageVo query = normalizeQuery(request);

        // 第二步：根据当前登录用户角色计算后端数据范围。
        TrustedPrincipal principal = currentPrincipal();
        applyQueryScope(query, principal);

        // 第三步：根据租户条件执行人员查询。
        List<UserQueryResultVo> result;
        if (StringUtils.isEmpty(query.getTenantId()) || "*".equals(query.getTenantId())) {
            result = userQueryDao.queryUserSyntheticalPage(query);
        } else {
            result = userQueryDao.queryUserTenantPage(query);
        }

        // 第四步：批量补充人员角色编号，避免逐行查询。
        fillUserRoles(result, query.getTenantId());

        // 第五步：按原 Bex 配置对手机号和证件号脱敏。
        maskSensitiveFields(result);

        return result;
    }

    private UserQueryAllPageVo normalizeQuery(UserQueryAllPageVo request) {
        UserQueryAllPageVo query = request == null ? new UserQueryAllPageVo() : request;
        if (query.getPageNum() == null || query.getPageNum() <= 0) {
            query.setPageNum(DEFAULT_PAGE_NUM);
        }
        if (query.getPageSize() == null || query.getPageSize() <= 0) {
            query.setPageSize(DEFAULT_PAGE_SIZE);
        }
        query.setOrgName(StringUtils.trimToNull(query.getOrgName()));
        query.setScopeRoleName(null);
        query.setCurrentOrgCode(null);
        return query;
    }

    /**
     * 根据当前登录用户角色设置后端查询范围。
     *
     * <p>优先级：科技司 &gt; 证监局 &gt; 机构人员/核心机构人员。</p>
     */
    private void applyQueryScope(UserQueryAllPageVo query, TrustedPrincipal principal) {
        String roleNames = currentRoleNames(principal);
        if (roleNames.contains(ROLE_TECH_DEPT)) {
            query.setScopeRoleName(ROLE_TECH_DEPT);
            return;
        }
        if (roleNames.contains(ROLE_CSRC_REGION)) {
            query.setScopeRoleName(ROLE_CSRC_REGION);
            return;
        }
        if (roleNames.contains(ROLE_INSTITUTION)
                || roleNames.contains(ROLE_CORE_INSTITUTION)) {
            query.setCurrentOrgCode(resolveCurrentOrgCode(principal));
        }
    }

    private void fillUserRoles(List<UserQueryResultVo> result, String tenantId) {
        if (CollectionUtils.isEmpty(result)) {
            return;
        }
        List<String> userNos = result.stream()
                .map(UserQueryResultVo::getUserNo)
                .collect(Collectors.toList());
        List<UserRoleResultVo> userRoleResultVos =
                userRoleInfoService.findListByUserNos(userNos, tenantId);
        Map<String, List<UserRoleResultVo>> userNoMap = Optional
                .ofNullable(userRoleResultVos)
                .orElseGet(ArrayList::new)
                .stream()
                .collect(Collectors.groupingBy(UserRoleResultVo::getUserNo));

        for (UserQueryResultVo userResultVo : result) {
            List<String> roleNos = Optional
                    .ofNullable(userNoMap.get(userResultVo.getUserNo()))
                    .orElseGet(ArrayList::new)
                    .stream()
                    .map(UserRoleResultVo::getRoleNo)
                    .collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(roleNos)) {
                userResultVo.setUserRoles(String.join(",", roleNos));
            }
        }
    }


    private void maskSensitiveFields(List<UserQueryResultVo> result) {
        if (CollectionUtils.isEmpty(result)) {
            return;
        }
        for (UserQueryResultVo userResultVo : result) {
            userResultVo.setMobileTel((String) MOBILE_MASK_HANDLER.mask(userResultVo.getMobileTel()));
            userResultVo.setIdCode((String) ID_CARD_MASK_HANDLER.mask(userResultVo.getIdCode()));
        }
    }

    private TrustedPrincipal currentPrincipal() {
        TrustedPrincipal principal;
        try {
            principal = AuthContextHolder.getPrincipal();
        } catch (RuntimeException exception) {
            throw new BizException(ERROR_CODE, "获取当前登录用户失败");
        }
        if (principal == null || StringUtils.isBlank(principal.getUserNo())) {
            throw new BizException(ERROR_CODE, "获取当前登录用户失败");
        }
        return principal;
    }

    private String currentRoleNames(TrustedPrincipal principal) {
        Collection<AuthRole> roles = principal.getAuthRoles();
        if (CollectionUtils.isEmpty(roles)) {
            return "";
        }
        return roles.stream()
                .filter(role -> role != null)
                .map(AuthRole::getRoleName)
                .map(StringUtils::trimToEmpty)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.joining(","));
    }

    /**
     * 优先从登录主体 others.orgInfo.orgCode 获取机构代码，取不到再查 user_org_info。
     */
    private String resolveCurrentOrgCode(TrustedPrincipal principal) {
        String orgCode = orgCodeFromPrincipal(principal);
        if (StringUtils.isNotBlank(orgCode)) {
            return orgCode;
        }

        List<String> orgCodes = userQueryDao.selectOrgCodesByUserNo(principal.getUserNo());
        orgCode = Optional.ofNullable(orgCodes)
                .orElseGet(ArrayList::new)
                .stream()
                .filter(StringUtils::isNotBlank)
                .map(StringUtils::trim)
                .findFirst()
                .orElse(null);
        if (StringUtils.isBlank(orgCode)) {
            throw new BizException(ERROR_CODE, "未获取到当前用户所属机构");
        }
        return orgCode;
    }

    private String orgCodeFromPrincipal(TrustedPrincipal principal) {
        Map<String, Object> others = principal.getOthers();
        if (others == null) {
            return null;
        }
        Object orgInfo = others.get("orgInfo");
        if (orgInfo instanceof Map<?, ?> map) {
            return objectText(map.get("orgCode"));
        }
        if (orgInfo == null) {
            return null;
        }
        try {
            Method getter = orgInfo.getClass().getMethod("getOrgCode");
            return objectText(getter.invoke(orgInfo));
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    private String objectText(Object value) {
        return value == null ? null : StringUtils.trimToNull(String.valueOf(value));
    }
}




