package com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasure;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMetricLoadContext;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.AbstractSecurityOrgAnnualStatMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.TechRiskSecurityOrgStatHandlerUtils;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** 单一底层年报指标的标准计数、求和和日期计数模板。 */
abstract class AbstractSingleSourceAnnualStatMetricHandler
    extends AbstractSecurityOrgAnnualStatMetricHandler {

    private final String displayName;
    private final int sortNo;
    private final String sourceCode;
    private final SecurityOrgAnnualStatOperation operation;
    private final Set<String> placeholderValues;

    /**
     * 创建单一数据源年报统计处理器。
     *
     * @param securityOrgDao 证券机构数据访问对象
     * @param displayName 处理器展示名称
     * @param sortNo 下拉排序号
     * @param sourceCode 底层年报指标编码
     * @param operation 标准统计操作
     */
    protected AbstractSingleSourceAnnualStatMetricHandler(
        TechRiskSecurityOrgDao securityOrgDao, String displayName, int sortNo,
        String sourceCode, SecurityOrgAnnualStatOperation operation) {
        this(securityOrgDao, displayName, sortNo, sourceCode, operation, new String[0]);
    }

    /**
     * 创建单一数据源年报统计处理器，并声明表示“没有”的占位取值。
     *
     * <p>新版填报中部分字段在不存在时要求填写“无”等占位文本（例如1060304无异地灾备时填“无”），
     * 这些值不代表实际对象，统计前需排除，否则会被当作一条有效明细计数。</p>
     *
     * @param securityOrgDao 证券机构数据访问对象
     * @param displayName 处理器展示名称
     * @param sortNo 下拉排序号
     * @param sourceCode 底层年报指标编码
     * @param operation 标准统计操作
     * @param placeholderValues 统计前排除的占位取值
     */
    protected AbstractSingleSourceAnnualStatMetricHandler(
        TechRiskSecurityOrgDao securityOrgDao, String displayName, int sortNo,
        String sourceCode, SecurityOrgAnnualStatOperation operation, String... placeholderValues) {
        super(securityOrgDao);
        this.displayName = displayName;
        this.sortNo = sortNo;
        this.sourceCode = TechRiskSecurityOrgStatHandlerUtils.baseIndicatorCode(sourceCode);
        this.operation = operation;
        this.placeholderValues = Arrays.stream(placeholderValues)
            .map(TechRiskSecurityOrgStatHandlerUtils::trimToNull)
            .filter(value -> value != null).collect(Collectors.toUnmodifiableSet());
    }

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return displayName;
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        return sortNo;
    }

    /** {@inheritDoc} */
    @Override
    protected List<String> sourceCodes() {
        return List.of(sourceCode);
    }

    /** {@inheritDoc} */
    @Override
    protected TechRiskStatMeasure calculate(String objectId, TechRiskMetric metric,
        List<TechRiskSecurityOrgDao.IndicatorValueRow> rows,
        TechRiskStatMetricLoadContext context) {
        // 第一步：排除“无”等占位取值，避免把“没有”统计成一条明细。
        List<TechRiskSecurityOrgDao.IndicatorValueRow> effectiveRows = excludePlaceholders(rows);
        // 第二步：根据声明的标准操作复用统一统计算法，具体处理器不再重复样板方法。
        return switch (operation) {
            case COUNT -> count(objectId, metric, effectiveRows, sourceCode);
            case SUM -> sum(objectId, metric, effectiveRows, sourceCode);
            case COUNT_DATES -> countDates(objectId, metric, effectiveRows, sourceCode,
                TechRiskSecurityOrgStatHandlerUtils.oneYearAgoDate(context));
            case COUNT_PARENTS -> countParents(objectId, metric, effectiveRows, sourceCode);
        };
    }

    private List<TechRiskSecurityOrgDao.IndicatorValueRow> excludePlaceholders(
        List<TechRiskSecurityOrgDao.IndicatorValueRow> rows) {
        if (rows == null || placeholderValues.isEmpty()) {
            return rows;
        }
        return rows.stream().filter(row -> row == null || !placeholderValues.contains(
            TechRiskSecurityOrgStatHandlerUtils.trimToNull(row.getIndicatorValue())))
            .collect(Collectors.toList());
    }
}
