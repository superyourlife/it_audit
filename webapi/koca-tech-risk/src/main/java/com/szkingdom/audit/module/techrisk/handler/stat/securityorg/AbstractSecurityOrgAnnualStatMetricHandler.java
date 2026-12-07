package com.szkingdom.audit.module.techrisk.handler.stat.securityorg;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasure;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasureType;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMetricLoadContext;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/** 年报统计处理器基类，复用证券机构统一最新年报明细查询。 */
public abstract class AbstractSecurityOrgAnnualStatMetricHandler
    extends AbstractSecurityOrgReportStatMetricHandler {

    /**
     * 创建证券机构年报统计处理器。
     *
     * @param securityOrgDao 证券机构数据访问对象
     */
    protected AbstractSecurityOrgAnnualStatMetricHandler(TechRiskSecurityOrgDao securityOrgDao) {
        super(securityOrgDao);
    }

    @Override
    protected List<TechRiskSecurityOrgDao.IndicatorValueRow> selectRows(List<String> orgCodes,
        List<String> sourceCodes) {
        return securityOrgDao.selectLatestAnnualValues(orgCodes, sourceCodes);
    }

    @Override
    public TechRiskStatMeasureType getMeasureType() {
        return TechRiskStatMeasureType.NUMBER;
    }

    /** 按指标内容去重后统计指定底层指标的有效明细数量。 */
    protected TechRiskStatMeasure count(String objectId, TechRiskMetric metric,
        List<TechRiskSecurityOrgDao.IndicatorValueRow> rows, String sourceCode) {
        List<String> distinctValues = TechRiskSecurityOrgStatHandlerUtils.nonBlank(rows, sourceCode).stream()
            .map(row -> row.getIndicatorValue().trim()).distinct().collect(Collectors.toList());
        long count = distinctValues.size();
        TechRiskStatMeasure measure = TechRiskSecurityOrgStatHandlerUtils.number(objectId, metric.getMetricCode(),
            Long.toString(count),
            BigDecimal.valueOf(count));
        measure.setDistinctValues(distinctValues);
        return measure;
    }

    /** 汇总指定底层指标的合法数值，并将非法值隔离为失败结果。 */
    protected TechRiskStatMeasure sum(String objectId, TechRiskMetric metric,
        List<TechRiskSecurityOrgDao.IndicatorValueRow> rows, String sourceCode) {
        BigDecimal total = BigDecimal.ZERO;
        List<String> rawValues = new ArrayList<>();
        for (TechRiskSecurityOrgDao.IndicatorValueRow row
            : TechRiskSecurityOrgStatHandlerUtils.nonBlank(rows, sourceCode)) {
            rawValues.add(row.getIndicatorValue().trim());
            try {
                total = total.add(new BigDecimal(row.getIndicatorValue().trim()));
            } catch (NumberFormatException exception) {
                return TechRiskSecurityOrgStatHandlerUtils.failed(objectId,
                    metric.getMetricCode(), "FAILED", "数值格式非法");
            }
        }
        TechRiskStatMeasure measure = TechRiskSecurityOrgStatHandlerUtils.number(objectId,
            metric.getMetricCode(), String.join(",", rawValues), total);
        measure.setDistinctValues(rawValues);
        return measure;
    }

    /**
     * 按所属实例计数：有效取值所在的不同 PARENT_ID 个数。
     *
     * <p>用于“拥有同城 / 异地灾备的系统数量”这类“满足条件的系统数”：取值是机房名称，多个系统共用一个机房时
     * 按内容去重会把系统数算少（整体风险情况改造决策 B9 修复的问题）。</p>
     */
    protected TechRiskStatMeasure countParents(String objectId, TechRiskMetric metric,
        List<TechRiskSecurityOrgDao.IndicatorValueRow> rows, String sourceCode) {
        List<TechRiskSecurityOrgDao.IndicatorValueRow> filled =
            TechRiskSecurityOrgStatHandlerUtils.nonBlank(rows, sourceCode);
        long count = filled.stream().map(row -> String.valueOf(row.getParentId())).distinct().count();
        TechRiskStatMeasure measure = TechRiskSecurityOrgStatHandlerUtils.number(objectId, metric.getMetricCode(),
            Long.toString(count), BigDecimal.valueOf(count));
        // 只做留痕：保留去重后的填报内容（如机房名称），计数口径仍是父实例数（决策 B9）。
        measure.setDistinctValues(filled.stream().map(row -> row.getIndicatorValue().trim()).distinct()
            .collect(Collectors.toList()));
        return measure;
    }

    /** 按日期阈值统计去重后的机构明细数量。 */
    protected TechRiskStatMeasure countDates(String objectId, TechRiskMetric metric,
        List<TechRiskSecurityOrgDao.IndicatorValueRow> rows, String sourceCode,
        String threshold) {
        long count = TechRiskSecurityOrgStatHandlerUtils.nonBlank(rows, sourceCode).stream()
            .filter(row -> TechRiskSecurityOrgStatHandlerUtils.onOrAfter(
                row.getIndicatorValue(), threshold))
            .map(row -> String.valueOf(row.getParentId())).distinct().count();
        return TechRiskSecurityOrgStatHandlerUtils.number(objectId, metric.getMetricCode(),
            Long.toString(count), BigDecimal.valueOf(count));
    }

}
