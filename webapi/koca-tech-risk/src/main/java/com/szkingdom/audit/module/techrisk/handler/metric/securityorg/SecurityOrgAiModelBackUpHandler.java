/*
 * <p>文件名称: SecurityOrgCiUnitMetricHandler.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.handler.metric.securityorg;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.metric.TechRiskMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.metric.TechRiskMetricHandlerUtils;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricLoadContext;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricValueVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeRangeVo;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.TechRiskSecurityOrgStatHandlerUtils;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 获取人工智能模型备案数量
 */
@Component("SecurityOrgAiModelBackUpHandler")
public class SecurityOrgAiModelBackUpHandler implements TechRiskMetricHandler {

    private final String TARGET_METRIC_CODE = "1090301_BA_IS_TRUE_COUNT";
    private static final String AI_MODEL_BACKUP_CODE = "1090301";
    private final TechRiskSecurityOrgDao securityOrgDao;

    /**
     * 创建证券机构关基单位指标处理器。
     *
     * @param securityOrgDao 证券机构数据访问对象
     */
    public SecurityOrgAiModelBackUpHandler(TechRiskSecurityOrgDao securityOrgDao) {
        this.securityOrgDao = securityOrgDao;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDisplayName() {
        // 在固定指标处理器下拉中明确该处理器的数据含义。
        return "人工智能模型备案数量";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getSortNo() {
        // 排在证券机构通用取数和现有运算处理器之后。
        return 100;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Set<String> getSupportedDomainCodes() {
        // 关基单位标识来自证券机构主档，仅支持证券机构领域。
        return Collections.singleton("SECURITY_ORG");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<TechRiskMetricValueVo> batchLoad(TechRiskMetricLoadContext context) {
        // 第一步：校验采集上下文并筛选具备机构编码的对象和有效指标。
        TechRiskMetricHandlerUtils.validateContext(context);
        List<TechRiskObject> objects = TechRiskMetricHandlerUtils.validObjects(context.getObjects());
        List<TechRiskMetric> targetMetrics = TechRiskMetricHandlerUtils.validMetrics(context.getMetrics()).stream()
                .filter(metric -> TARGET_METRIC_CODE.equalsIgnoreCase(metric.getMetricCode()))
                .collect(Collectors.toList());
        if (targetMetrics.isEmpty() || objects.isEmpty()) {
            return Collections.emptyList();
        }
        // 怎么获取人工智能模型是否备案呢？ 只取这个指标吗？ 那和这个 metrics 没有关系把~ 还是说我们直接就写死？ 又怎么判断是最新的呢？我们这里直接写死吗？ 主要是其他的指标没有什么关系，是不是？ 看看其他的是怎么获取的吧
        // 第二步：新版人工智能（1090000）为“变更”类表单，随实时报送提交，
        // 最新报送取机构最新 KV 年度；指定年度时取实时报送年度（当年），不再取年报年度（上一年）。

        TechRiskTimeRangeVo timeRange = context.getTimeRange();
        List<String> orgCodes = objects.stream().map(TechRiskMetricHandlerUtils::resolveOrgCode).distinct()
                .collect(Collectors.toList());
        List<TechRiskSecurityOrgDao.IndicatorValueRow> rows;
        // 取有效的数据获取
        if (timeRange.isLatestReport()) {
            rows = securityOrgDao.selectLatestRealtimeValues(orgCodes,
                    List.of(AI_MODEL_BACKUP_CODE));
        } else {
            // 看是不是上一年的指标+ 今年的实时做统计，如果是，那这里取去年的指标 ，比如2026 年    年报指标就取2025年，实时指标就取2026年
            String reportYear = timeRange.getTimePoint() != null
                    ? timeRange.getTimePoint() : timeRange.getRealtimeReportYear();
            TechRiskMetricHandlerUtils.requireText(reportYear, "人工智能模型备案数量报送年度不能为空");
            rows = securityOrgDao.selectValues(orgCodes, reportYear,
                    List.of(AI_MODEL_BACKUP_CODE));
        }
        // 判断 rows 不能为空
        Map<String, List<String>> detailsByOrg = new HashMap<>();
        for (TechRiskSecurityOrgDao.IndicatorValueRow row :
            TechRiskSecurityOrgStatHandlerUtils.nonBlank(rows, AI_MODEL_BACKUP_CODE)) {
            String answer = row.getIndicatorValue().trim();
            if ("是".equals(answer) || "否".equals(answer)) {
                List<String> filed = detailsByOrg.computeIfAbsent(row.getOrgCode(), ignored -> new ArrayList<>());
                if ("是".equals(answer)) {
                    filed.add(TechRiskSecurityOrgStatHandlerUtils.rowIdentity(row));
                }
            }
        }
        List<TechRiskMetricValueVo> results = new ArrayList<>();
        for (TechRiskObject object : objects) {
            String orgCode = TechRiskMetricHandlerUtils.resolveOrgCode(object);
            List<String> details = detailsByOrg.get(orgCode);
            String count = details == null ? null : Integer.toString(details.size());
            for (TechRiskMetric metric : targetMetrics) {
                results.add(TechRiskMetricHandlerUtils.value(object.getId(), metric,
                    count, null, details));
            }
        }
        return results;
    }

}
