package com.szkingdom.module.operationStatistics.service;

import com.szkingdom.koca.admin.user.service.UserInfoService;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.operationStatistics.model.StatisticsScope;
import com.szkingdom.module.softwarevulnerability.util.VulnContext;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class StatisticsScopeResolver {
    private final UserInfoService userInfoService;

    public StatisticsScope resolve(String orgId) {
        String requestedOrg = StringUtils.trimToNull(orgId);
        // 第三方按明确传入的机构统计，不叠加当前登录人的角色或辖区。
        if (requestedOrg != null) {
            return new StatisticsScope(false, requestedOrg, null);
        }
        TrustedPrincipal principal;
        try {
            principal = AuthContextHolder.getPrincipal();
        } catch (RuntimeException ex) {
            principal = null;
        }
        if (principal == null) {
            return new StatisticsScope(true, null, null);
        }
        if (VulnContext.hasAnyRole(principal, "科技司", "中证技术")) {
            return new StatisticsScope(false, null, null);
        }
        if (VulnContext.hasAnyRole(principal, "证监局")) {
            Map<String, Object> detail = StringUtils.isBlank(principal.getUserNo())
                ? null : userInfoService.userDetail(principal.getUserNo());
            Object value = detail == null ? null : detail.get("idIssAgcy");
            String region = value == null ? null : StringUtils.trimToNull(value.toString());
            if (region == null) {
                throw new BizException("200001", "未配置当前证监局所属辖区");
            }
            return new StatisticsScope(false, null, region.endsWith("证监局") ? region : region + "证监局");
        }
        return new StatisticsScope(true, null, null);
    }
}
