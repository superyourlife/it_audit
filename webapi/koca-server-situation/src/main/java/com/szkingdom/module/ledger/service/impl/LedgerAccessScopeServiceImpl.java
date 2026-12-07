package com.szkingdom.module.ledger.service.impl;

import com.szkingdom.koca.admin.user.service.UserInfoService;
import com.szkingdom.koca.auth.bean.AuthRole;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.ledger.model.LedgerAccessScope;
import com.szkingdom.module.ledger.service.LedgerAccessScopeService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class LedgerAccessScopeServiceImpl implements LedgerAccessScopeService {

    private final UserInfoService userInfoService;

    @Override
    public LedgerAccessScope currentScope() {
        TrustedPrincipal principal = currentPrincipal();
        String roleNames = currentRoleNames(principal);
        if (!roleNames.contains("证监局")) {
            return new LedgerAccessScope(false, null);
        }

        if (principal == null || StringUtils.isBlank(principal.getUserNo())) {
            throw new BizException("200001", "获取当前用户信息失败");
        }
        Map<String, Object> userDetail = userInfoService.userDetail(principal.getUserNo());
        String regionName = userDetail == null ? null : valueAsString(userDetail.get("idIssAgcy"));
        if (StringUtils.isBlank(regionName)) {
            throw new BizException("200001", "请配置所属辖区");
        }
        return new LedgerAccessScope(true, normalizeRegionName(regionName));
    }

    private TrustedPrincipal currentPrincipal() {
        try {
            return AuthContextHolder.getPrincipal();
        } catch (RuntimeException ignored) {
            return null;
        }
    }


    private String currentRoleNames(TrustedPrincipal principal) {
        if (principal == null || principal.getAuthRoles() == null) {
            return "";
        }
        List<String> roleNames = new ArrayList<>();
        for (AuthRole role : principal.getAuthRoles()) {
            if (role != null && StringUtils.isNotBlank(role.getRoleName())) {
                roleNames.add(StringUtils.trim(role.getRoleName()));
            }
        }
        return String.join(",", roleNames);
    }

    private String valueAsString(Object value) {
        return value == null ? null : StringUtils.trimToNull(String.valueOf(value));
    }

    private String normalizeRegionName(String regionName) {
        return StringUtils.endsWith(regionName, "证监局")
                ? regionName
                : regionName + "证监局";
    }
}
