/*
 * <p>文件名称: SecurityOrgAiModelBySelfHandler.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.handler.metric.securityorg;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.metric.TechRiskMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.metric.TechRiskMetricHandlerUtils;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.TechRiskSecurityOrgStatHandlerUtils;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricLoadContext;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricValueVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeRangeVo;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 统计证券机构人工智能模型中的自研模型数量和国产模型数量（决策24）。
 *
 * <p>国产认定：同一模型实例中 1090113“是否国产”=是；或 1090113 为空且 1090102 建设模式=自研。
 * 1090113 只在建设模式为合作开发或外购时填报，自研模型没有该字段。
 * 1090103 现为“信息技术服务商名称”，不再参与国产判断。</p>
 *
 * <p>Bean 名称沿用历史值 {@code SecurityOrgAiModelBySelfHandler}，指标主档按此名称引用，不能改名。</p>
 */
@Component("SecurityOrgAiModelBySelfHandler")
public class SecurityOrgAiModelBySelfHandler implements TechRiskMetricHandler {
    /** 国产模型数量。 */
    private static final String TARGET_METRIC_CODE_GC = "1090103_IS_GC_COUNT";
    /** 自研模型数量。 */
    private static final String TARGET_METRIC_CODE_ZY = "1090102_IS_ZY_COUNT";

    /** 建设模式：自研、合作开发、外购。 */
    private static final String BUILD_MODE_CODE = "1090102";
    /** 是否国产：仅合作开发、外购模型填报。 */
    private static final String DOMESTIC_FLAG_CODE = "1090113";
    private static final String SELF_BUILT = "自研";
    private static final String YES = "是";

    private final TechRiskSecurityOrgDao securityOrgDao;

    /**
     * 创建人工智能模型自研/国产数量指标处理器。
     *
     * @param securityOrgDao 证券机构数据访问对象
     */
    public SecurityOrgAiModelBySelfHandler(TechRiskSecurityOrgDao securityOrgDao) {
        this.securityOrgDao = securityOrgDao;
    }

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return "人工智能模型自建数量/国产厂商数量的获取类";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        return 100;
    }

    /** {@inheritDoc} */
    @Override
    public Set<String> getSupportedDomainCodes() {
        return Collections.singleton("SECURITY_ORG");
    }

    /**
     * 按模型实例统计自研数量和国产数量。
     *
     * @param context 指标批量取数上下文
     * @return 目标指标的数量原始值；没有任何人工智能模型数据的机构不返回值
     */
    @Override
    public List<TechRiskMetricValueVo> batchLoad(TechRiskMetricLoadContext context) {
        // 第一步：校验采集上下文并筛选具备机构编码的对象和有效指标。
        TechRiskMetricHandlerUtils.validateContext(context);
        List<TechRiskObject> objects = TechRiskMetricHandlerUtils.validObjects(context.getObjects());
        List<TechRiskMetric> targetMetrics = TechRiskMetricHandlerUtils.validMetrics(context.getMetrics()).stream()
            .filter(metric -> TARGET_METRIC_CODE_GC.equalsIgnoreCase(metric.getMetricCode())
                || TARGET_METRIC_CODE_ZY.equalsIgnoreCase(metric.getMetricCode()))
            .collect(Collectors.toList());
        if (targetMetrics.isEmpty() || objects.isEmpty()) {
            return Collections.emptyList();
        }

        // 第二步：人工智能（1090000）为“变更”类表单，随实时报送提交：最新报送取机构最新 KV 年度，
        // 指定年度时取实时报送年度（当年），不取年报年度（上一年）。
        TechRiskTimeRangeVo timeRange = context.getTimeRange();
        List<String> orgCodes = objects.stream().map(TechRiskMetricHandlerUtils::resolveOrgCode).distinct()
            .collect(Collectors.toList());
        List<String> queryCodes = List.of(BUILD_MODE_CODE, DOMESTIC_FLAG_CODE);
        List<TechRiskSecurityOrgDao.IndicatorValueRow> rows;
        if (timeRange.isLatestReport()) {
            rows = securityOrgDao.selectLatestRealtimeValues(orgCodes, queryCodes);
        } else {
            String reportYear = timeRange.getTimePoint() != null
                ? timeRange.getTimePoint() : timeRange.getRealtimeReportYear();
            TechRiskMetricHandlerUtils.requireText(reportYear, "人工智能模型自建数量/国产厂商数量 报送年度不能为空");
            rows = securityOrgDao.selectValues(orgCodes, reportYear, queryCodes);
        }
        if (rows == null || rows.isEmpty()) {
            return Collections.emptyList();
        }

        // 第三步：按机构建实例树，以“有建设模式的模型实例”为单位判定，是否国产取同一实例的1090113。
        Map<String, SecurityOrgInstanceTree> trees = SecurityOrgInstanceTree.build(rows);
        Map<String, Counts> countsByOrg = new HashMap<>();
        for (TechRiskSecurityOrgDao.IndicatorValueRow row : rows) {
            if (row == null || !TechRiskSecurityOrgStatHandlerUtils.hasText(row.getOrgCode())
                || !TechRiskSecurityOrgStatHandlerUtils.hasText(row.getIndicatorValue())
                || !TechRiskSecurityOrgStatHandlerUtils.matchesSourceCode(row.getMetricCode(), BUILD_MODE_CODE)) {
                continue;
            }
            String orgCode = row.getOrgCode().trim();
            String buildMode = row.getIndicatorValue().trim();
            SecurityOrgInstanceTree.Instance model = trees.get(orgCode).instance(
                TechRiskSecurityOrgStatHandlerUtils.hasText(row.getParentId())
                    ? row.getParentId() : SecurityOrgInstanceTree.ROOT_ID);
            String domesticFlag = model == null ? null : model.value(DOMESTIC_FLAG_CODE);
            Counts counts = countsByOrg.computeIfAbsent(orgCode, ignored -> new Counts());
            String identity = TechRiskSecurityOrgStatHandlerUtils.rowIdentity(row);
            if (SELF_BUILT.equals(buildMode)) {
                counts.selfBuilt.add(identity);
            }
            if (isDomestic(buildMode, domesticFlag)) {
                counts.domestic.add(identity);
            }
        }

        // 第四步：每个机构按目标指标返回数量文本，明细保留实例和取值便于核对。
        List<TechRiskMetricValueVo> results = new ArrayList<>();
        for (TechRiskObject object : objects) {
            Counts counts = countsByOrg.get(TechRiskMetricHandlerUtils.resolveOrgCode(object));
            if (counts == null) {
                continue;
            }
            for (TechRiskMetric metric : targetMetrics) {
                List<String> details = TARGET_METRIC_CODE_GC.equalsIgnoreCase(metric.getMetricCode())
                    ? counts.domestic : counts.selfBuilt;
                results.add(TechRiskMetricHandlerUtils.value(object.getId(), metric,
                    Integer.toString(details.size()), null, details));
            }
        }
        return results;
    }

    /** 1090113=是为国产；1090113未填时，自研模型视为国产。 */
    static boolean isDomestic(String buildMode, String domesticFlag) {
        if (TechRiskSecurityOrgStatHandlerUtils.hasText(domesticFlag)) {
            return YES.equals(domesticFlag.trim());
        }
        return SELF_BUILT.equals(buildMode);
    }

    /** 单个机构的计数明细。 */
    private static final class Counts {
        private final List<String> selfBuilt = new ArrayList<>();
        private final List<String> domestic = new ArrayList<>();
    }
}
