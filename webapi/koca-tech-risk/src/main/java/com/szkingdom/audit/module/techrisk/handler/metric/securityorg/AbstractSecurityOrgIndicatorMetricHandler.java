package com.szkingdom.audit.module.techrisk.handler.metric.securityorg;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.metric.TechRiskMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.metric.TechRiskMetricHandlerUtils;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricLoadContext;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricValueVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeRangeVo;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/** 证券机构指标明细批量取数的公共实现。 */
abstract class AbstractSecurityOrgIndicatorMetricHandler implements TechRiskMetricHandler {
    protected final TechRiskSecurityOrgDao indicatorDataDao;

    /**
     * 创建证券机构指标通用取数处理器。
     *
     * @param indicatorDataDao 证券机构指标数据访问对象
     */
    protected AbstractSecurityOrgIndicatorMetricHandler(
        TechRiskSecurityOrgDao indicatorDataDao) {
        this.indicatorDataDao = indicatorDataDao;
    }

    /** {@inheritDoc} */
    @Override
    public Set<String> getSupportedDomainCodes() {
        return Collections.singleton("SECURITY_ORG");
    }

    /** {@inheritDoc} */
    @Override
    public List<TechRiskMetricValueVo> batchLoad(TechRiskMetricLoadContext context) {
        TechRiskMetricHandlerUtils.validateContextWithTimeRange(context,
            "模型运行时间范围不能为空");
        boolean latestReport = context.getTimeRange().isLatestReport();
        String reportYear = latestReport ? null : resolveReportYear(context.getTimeRange());
        if (!latestReport) {
            TechRiskMetricHandlerUtils.requireText(reportYear, "指标报送年度不能为空");
        }

        List<TechRiskObject> objects = TechRiskMetricHandlerUtils.validObjects(context.getObjects());
        List<TechRiskMetric> metrics = TechRiskMetricHandlerUtils.validMetrics(context.getMetrics());
        if (objects.isEmpty() || metrics.isEmpty()) {
            return Collections.emptyList();
        }
        List<String> orgCodes = objects.stream().map(TechRiskMetricHandlerUtils::resolveOrgCode).distinct()
            .collect(Collectors.toList());
        List<String> metricCodes = metrics.stream().map(metric -> metric.getMetricCode().trim())
            .distinct().collect(Collectors.toList());
        List<TechRiskSecurityOrgDao.IndicatorValueRow> rows = latestReport
            ? selectLatestValues(orgCodes, metricCodes)
            : indicatorDataDao.selectValues(orgCodes, reportYear, metricCodes);
        Map<String, TechRiskSecurityOrgDao.IndicatorValueRow> valueIndex =
            (rows == null ? Collections.<TechRiskSecurityOrgDao.IndicatorValueRow>emptyList() : rows)
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(row -> key(row.getOrgCode(), row.getMetricCode()),
                    Function.identity(), (first, ignored) -> first));

        List<TechRiskMetricValueVo> values = new ArrayList<>();
        for (TechRiskObject object : objects) {
            for (TechRiskMetric metric : metrics) {
                TechRiskSecurityOrgDao.IndicatorValueRow row = valueIndex.get(
                    key(TechRiskMetricHandlerUtils.resolveOrgCode(object), metric.getMetricCode()));
                if (row != null) {
                    values.add(TechRiskMetricHandlerUtils.value(object.getId(), metric,
                        row.getIndicatorValue()));
                }
            }
        }
        return values;
    }

    /**
     * 解析当前处理器使用的报告年度。
     *
     * @param timeRange 模型时间范围
     * @return 报告年度
     */
    protected abstract String resolveReportYear(TechRiskTimeRangeVo timeRange);

    /** 按当前处理器的取数口径查询各机构最新年度的指标明细。 */
    protected abstract List<TechRiskSecurityOrgDao.IndicatorValueRow> selectLatestValues(
        List<String> orgCodes, List<String> metricCodes);

    /**
     * 生成机构和指标的组合索引键，避免不同机构的同编码指标相互覆盖。
     *
     * @param orgCode 机构编码
     * @param metricCode 指标编码
     * @return 组合索引键
     */
    private String key(String orgCode, String metricCode) {
        return orgCode + "\u0000" + metricCode;
    }
}
