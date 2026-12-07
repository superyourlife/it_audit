package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskWorkbenchIndicatorsDao;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskWorkbenchIndicatorsVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskWorkbenchIndicatorsVo.Metric;
import com.szkingdom.koca.admin.tenant.holder.TenantIdHolder;
import com.szkingdom.koca.auth.bean.AuthRole;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TechRiskWorkbenchIndicatorsService {
    private final TechRiskWorkbenchIndicatorsDao dao;
    /** 仅同义指标去重；总数、比例、分项、合计均为独立业务指标。 */
    private static final Map<String,String> REPLACEMENTS = Map.of(
        "1101001_COUNT_ORG", "OV_CORE_DATA_ORG_COUNT",
        "1100402_COUNT_ORG", "OV_DATA_RISK_ASSESSED_ORG_COUNT",
        "1060603_IN_ONEYARE_SUM_D_1060101_SUM", "OV_SYS_STRESS_TEST_RATIO",
        "RGZN_BA_R_T", "OV_AI_FILED_RATIO",
        "RGZN_GC_R_T", "OV_AI_DOMESTIC_RATIO");

    public TechRiskWorkbenchIndicatorsService(TechRiskWorkbenchIndicatorsDao dao) { this.dao = dao; }

    public TechRiskWorkbenchIndicatorsVo query() {
        TrustedPrincipal principal = AuthContextHolder.getPrincipal();
        Assert.notNull(principal, "当前登录用户不存在");
        Collection<AuthRole> roles = principal.getAuthRoles();
        Assert.isTrue(roles != null && roles.stream().anyMatch(role -> role != null
            && role.getRoleName() != null && (role.getRoleName().contains("中证技术")
            || role.getRoleName().contains("科技司"))), "当前角色无权查看全行业指标");
        String tenantId = TenantIdHolder.getTenantId();
        TechRiskWorkbenchIndicatorsVo source = dao.selectLatestSource(tenantId);
        if (source == null) return new TechRiskWorkbenchIndicatorsVo();
        List<Metric> rows = dao.selectMetrics(tenantId, source);
        // 仅有新编码的模型定义而缺少本次结果时，仍展示新指标--，不回退旧编码数值。
        Set<String> codes = rows.stream().map(Metric::getMetricCode).collect(Collectors.toSet());
        List<Metric> result = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (Metric metric : rows) {
            if (codes.contains(REPLACEMENTS.get(metric.getMetricCode())) || !seen.add(metric.getMetricCode())) continue;
            if ("SUCCESS".equals(metric.getResultStatus()) && metric.getResultValue() != null) {
                metric.setDisplayValue(metric.getDecimalScale() == null
                    ? metric.getResultValue().stripTrailingZeros().toPlainString()
                    : metric.getResultValue().setScale(Math.max(0, Math.min(8, metric.getDecimalScale())), RoundingMode.HALF_UP).toPlainString());
            } else metric.setDisplayValue("--");
            result.add(metric);
        }
        source.setMetrics(result);
        return source;
    }
}
