package com.szkingdom.audit.module.techrisk.handler.metric.securityorg;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.metric.TechRiskMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.metric.TechRiskMetricHandlerUtils;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricLoadContext;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricValueVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeRangeVo;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/** 证券机构一对多评分指标的年报/实时聚合取数公共实现。 */
public abstract class AbstractSecurityOrgAggregatingMetricHandler implements TechRiskMetricHandler {
    protected final TechRiskSecurityOrgDao indicatorDataDao;
    private final String displayName;
    private final int sortNo;
    private final boolean realtime;
    private final Operation operation;

    protected AbstractSecurityOrgAggregatingMetricHandler(TechRiskSecurityOrgDao dao,
        String displayName, int sortNo, boolean realtime, Operation operation) {
        this.indicatorDataDao = dao; this.displayName = displayName; this.sortNo = sortNo;
        this.realtime = realtime; this.operation = operation;
    }

    @Override public String getDisplayName() { return displayName; }
    @Override public int getSortNo() { return sortNo; }
    @Override public Set<String> getSupportedDomainCodes() { return Collections.singleton("SECURITY_ORG"); }

    @Override
    public List<TechRiskMetricValueVo> batchLoad(TechRiskMetricLoadContext context) {
        TechRiskMetricHandlerUtils.validateContextWithTimeRange(context, "模型运行时间范围不能为空");
        List<TechRiskObject> objects = TechRiskMetricHandlerUtils.validObjects(context.getObjects());
        List<TechRiskMetric> metrics = TechRiskMetricHandlerUtils.validMetrics(context.getMetrics());
        if (objects.isEmpty() || metrics.isEmpty()) return Collections.emptyList();
        List<String> orgCodes = objects.stream().map(TechRiskMetricHandlerUtils::resolveOrgCode).distinct().collect(Collectors.toList());
        TechRiskTimeRangeVo range = context.getTimeRange();
        List<String> codes = metrics.stream()
            .map(metric -> TechRiskMetricHandlerUtils.baseIndicatorCode(metric.getMetricCode()))
            .distinct().collect(Collectors.toList());
        List<TechRiskSecurityOrgDao.IndicatorValueRow> rows;
        if (range.isLatestReport()) {
            rows = realtime ? indicatorDataDao.selectLatestRealtimeValues(orgCodes, codes)
                : indicatorDataDao.selectLatestAnnualValues(orgCodes, codes);
        } else {
            String year = realtime ? range.getRealtimeReportYear() : range.getAnnualReportYear();
            TechRiskMetricHandlerUtils.requireText(year, "指标报送年度不能为空");
            rows = indicatorDataDao.selectValues(orgCodes, year, codes);
        }
        if (rows == null) {
            return Collections.emptyList();
        }
        Map<String, List<TechRiskSecurityOrgDao.IndicatorValueRow>> grouped =
            (rows == null ? Collections.<TechRiskSecurityOrgDao.IndicatorValueRow>emptyList() : rows).stream()
                .filter(Objects::nonNull).filter(r -> TechRiskMetricHandlerUtils.hasText(r.getOrgCode()))
                .collect(Collectors.groupingBy(r -> r.getOrgCode().trim(), LinkedHashMap::new, Collectors.toList()));
        List<TechRiskMetricValueVo> result = new ArrayList<>();
        for (TechRiskObject object : objects) {
            List<TechRiskSecurityOrgDao.IndicatorValueRow> objectRows = grouped.get(
                TechRiskMetricHandlerUtils.resolveOrgCode(object));
            if (objectRows == null) {
                objectRows = Collections.emptyList();
            }
            if (objectRows.isEmpty()) {
                continue;
            }
            Map<String, List<TechRiskSecurityOrgDao.IndicatorValueRow>> valuesByMetric =
                new LinkedHashMap<>();
            for (TechRiskSecurityOrgDao.IndicatorValueRow row : objectRows) {
                if (!TechRiskMetricHandlerUtils.hasText(row.getMetricCode())
                    || !TechRiskMetricHandlerUtils.hasText(row.getIndicatorValue())) {
                    continue;
                }
                for (TechRiskMetric metric : metrics) {
                    String code = metric.getMetricCode().trim();
                    if (matchesCode(code, row.getMetricCode())) {
                        valuesByMetric.computeIfAbsent(code, ignored -> new ArrayList<>()).add(row);
                    }
                }
            }
            for (TechRiskMetric metric : metrics) {
                String code = metric.getMetricCode().trim();
                List<TechRiskSecurityOrgDao.IndicatorValueRow> values =
                    valuesByMetric.getOrDefault(code, Collections.emptyList());
                AggregatedValues aggregated = aggregate(values);
                result.add(TechRiskMetricHandlerUtils.value(object.getId(), metric,
                    aggregated.value(), "一对多明细聚合", aggregated.rawValues()));
            }
        }
        return result;
    }

    /** DAO允许指标编码带两位明细后缀，聚合时将这些明细归入其基础评分指标。 */
    private boolean matchesCode(String code, String rowCode) {
        String baseCode = TechRiskMetricHandlerUtils.baseIndicatorCode(code);
        String actualCode = TechRiskMetricHandlerUtils.trimToNull(rowCode);
        return baseCode != null && actualCode != null
            && (baseCode.equals(actualCode) || (actualCode.startsWith(baseCode)
            && actualCode.length() == baseCode.length() + 2
            && actualCode.substring(baseCode.length()).chars().allMatch(Character::isDigit)));
    }

    private AggregatedValues aggregate(List<TechRiskSecurityOrgDao.IndicatorValueRow> rows) {
        List<String> rawValues = new ArrayList<>(rows.size());
        if (operation == Operation.COUNT) {
            for (TechRiskSecurityOrgDao.IndicatorValueRow row : rows) {
                rawValues.add(row.getIndicatorValue().trim());
            }
            return new AggregatedValues(Long.toString(rawValues.size()), rawValues);
        }
        if (operation == Operation.DISTINCT_COUNT) {
            Set<String> distinctValues = new LinkedHashSet<>();
            for (TechRiskSecurityOrgDao.IndicatorValueRow row : rows) {
                String value = row.getIndicatorValue().trim();
                rawValues.add(value);
                distinctValues.add(value);
            }
            return new AggregatedValues(Long.toString(distinctValues.size()), rawValues);
        }
        BigDecimal sum = BigDecimal.ZERO;
        for (TechRiskSecurityOrgDao.IndicatorValueRow row : rows) {
            String value = row.getIndicatorValue().trim();
            rawValues.add(value);
            try { sum = sum.add(new BigDecimal(value)); }
            catch (NumberFormatException e) { throw new IllegalArgumentException("指标数值格式非法"); }
        }
        return new AggregatedValues(sum.stripTrailingZeros().toPlainString(), rawValues);
    }

    /** 一次遍历同时产出机构聚合值和原始明细。 */
    private record AggregatedValues(String value, List<String> rawValues) { }

    protected enum Operation { SUM, COUNT, DISTINCT_COUNT }
}
