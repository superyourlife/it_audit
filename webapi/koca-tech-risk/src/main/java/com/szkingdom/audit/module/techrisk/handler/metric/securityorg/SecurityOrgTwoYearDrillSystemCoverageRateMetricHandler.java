/*
 * <p>文件名称: SecurityOrgTwoYearDrillSystemCoverageRateMetricHandler.java</p>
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
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Year;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/** 计算证券机构近两年应急演练覆盖的重要信息系统比例。 */
@Component("securityOrgTwoYearDrillSystemCoverageRateMetricHandler")
public class SecurityOrgTwoYearDrillSystemCoverageRateMetricHandler
    implements TechRiskMetricHandler {

    private static final String TARGET_METRIC_CODE = "TWO_YEAR_DRILL_SYS_COVERAGE_RATE";
    // 重要信息系统
    private static final String IMPORTANT_SYSTEM_NAME_CODE = "1060101";
    // 应急演练日期
    private static final String DRILL_DATE_CODE = "1060801";

    private final TechRiskSecurityOrgDao securityOrgDao;

    /**
     * 创建近两年应急演练系统覆盖率处理器。
     *
     * @param securityOrgDao 证券机构指标明细数据访问对象
     */
    public SecurityOrgTwoYearDrillSystemCoverageRateMetricHandler(
        TechRiskSecurityOrgDao securityOrgDao) {
        this.securityOrgDao = securityOrgDao;
    }

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        // 当前暂按固定指标处理器接入，名称显式标记为后台运算类指标。
        return "（运算）近两年应急演练重要信息系统覆盖率";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        // 排在证券机构通用取数和等保定级覆盖处理器之后。
        return 40;
    }

    /** {@inheritDoc} */
    @Override
    public Set<String> getSupportedDomainCodes() {
        // 该指标依赖证券机构年报中的重要信息系统明细。
        return Collections.singleton("SECURITY_ORG");
    }

    /**
     * 批量计算各证券机构近两年应急演练的重要信息系统覆盖率。
     *
     * <p>计算公式为：近两年内至少演练一次的重要信息系统数 ÷ 重要信息系统总数 × 100。
     * 没有重要信息系统时返回0；各机构之间的数据完全隔离。</p>
     *
     * @param context 指标、领域对象和时间策略解析结果
     * @return 按对象和目标指标展开的数值型覆盖率
     */
    @Override
    public List<TechRiskMetricValueVo> batchLoad(TechRiskMetricLoadContext context) {
        // 第一步：校验采集上下文，只保留本处理器负责的指标和具有机构编码的对象。
        TechRiskMetricHandlerUtils.validateContextWithTimeRange(context,
            "模型运行时间范围不能为空");
        List<TechRiskMetric> metrics = TechRiskMetricHandlerUtils.validMetrics(context.getMetrics()).stream()
            .filter(metric -> TARGET_METRIC_CODE.equalsIgnoreCase(metric.getMetricCode()))
            .collect(Collectors.toList());
        List<TechRiskObject> objects = TechRiskMetricHandlerUtils.validObjects(context.getObjects());
        if (metrics.isEmpty() || objects.isEmpty()) {
            return Collections.emptyList();
        }

        // 第二步：按报告年度构造两个自然年度窗口，并批量读取系统名称和演练日期。
        boolean latestReport = context.getTimeRange().isLatestReport();
        String reportYear = latestReport ? null : resolveReportYear(context.getTimeRange());
        if (!latestReport) {
            TechRiskMetricHandlerUtils.requireText(reportYear,
                "重要信息系统应急演练报告年度不能为空");
        }
        List<String> orgCodes = objects.stream().map(TechRiskMetricHandlerUtils::resolveOrgCode).distinct()
            .collect(Collectors.toList());
        List<TechRiskSecurityOrgDao.IndicatorValueRow> rows = latestReport
            ? securityOrgDao.selectLatestAnnualValues(orgCodes,
                List.of(IMPORTANT_SYSTEM_NAME_CODE, DRILL_DATE_CODE))
            : securityOrgDao.selectValues(orgCodes, reportYear,
                List.of(IMPORTANT_SYSTEM_NAME_CODE, DRILL_DATE_CODE));
        Map<String, Map<String, SystemDrillRecord>> recordsByOrg = indexRecords(rows);

        // 第三步：按机构分别统计系统总数和已覆盖数，计算0至100之间的覆盖率。
        List<TechRiskMetricValueVo> results = new ArrayList<>();
        for (TechRiskObject object : objects) {
            String objectReportYear = latestReport ? resolveLatestReportYear(rows,
                TechRiskMetricHandlerUtils.resolveOrgCode(object)) : reportYear;
            LocalDate windowStart = objectReportYear == null ? null
                : parseReportYear(objectReportYear).minusYears(1).atDay(1);
            LocalDate windowEnd = objectReportYear == null ? null
                : parseReportYear(objectReportYear).atMonth(12).atEndOfMonth();
            Map<String, SystemDrillRecord> records = recordsByOrg.getOrDefault(
                TechRiskMetricHandlerUtils.resolveOrgCode(object), Collections.emptyMap());
            long systemCount = records.values().stream().filter(SystemDrillRecord::hasSystem)
                .count();
            long coveredCount = records.values().stream()
                .filter(SystemDrillRecord::hasSystem)
                .filter(record -> windowStart != null && record.hasDrillWithin(windowStart, windowEnd))
                .count();
            String rate = calculateRate(coveredCount, systemCount);
            List<String> details = records.values().stream()
                .filter(SystemDrillRecord::hasSystem)
                .map(record -> record.systemName).collect(Collectors.toList());
            for (TechRiskMetric metric : metrics) {
                results.add(TechRiskMetricHandlerUtils.value(object.getId(), metric, rate,
                    describe(records, windowStart, windowEnd), details));
            }
        }
        return results;
    }

    /** 查找指定机构在最新有效报送查询结果中的年度。 */
    private String resolveLatestReportYear(
        List<TechRiskSecurityOrgDao.IndicatorValueRow> rows, String orgCode) {
        if (rows == null || orgCode == null) {
            return null;
        }
        return rows.stream().filter(Objects::nonNull)
            .filter(row -> orgCode.equals(row.getOrgCode()))
            .map(TechRiskSecurityOrgDao.IndicatorValueRow::getReportYear)
            .filter(TechRiskMetricHandlerUtils::hasText).findFirst().orElse(null);
    }

    /**
     * 按机构编码和父级记录标识组织重要系统名称与演练日期。
     *
     * <p>同一个重要信息系统表单块内的1060101和1060801拥有相同PARENT_ID，
     * 因此使用PARENT_ID关联可避免依赖系统名称或数据库返回顺序。</p>
     *
     * @param rows 系统名称和演练日期指标明细
     * @return 机构编码到父级记录及其系统演练信息的两级索引
     */
    private Map<String, Map<String, SystemDrillRecord>> indexRecords(
        List<TechRiskSecurityOrgDao.IndicatorValueRow> rows) {
        Map<String, Map<String, SystemDrillRecord>> recordsByOrg = new HashMap<>();
        for (TechRiskSecurityOrgDao.IndicatorValueRow row : rows == null
            ? Collections.<TechRiskSecurityOrgDao.IndicatorValueRow>emptyList() : rows) {
            if (row == null || !TechRiskMetricHandlerUtils.hasText(row.getOrgCode())
                || !TechRiskMetricHandlerUtils.hasText(row.getParentId())) {
                continue;
            }
            SystemDrillRecord record = recordsByOrg
                .computeIfAbsent(row.getOrgCode().trim(), ignored -> new HashMap<>())
                .computeIfAbsent(row.getParentId().trim(), ignored -> new SystemDrillRecord());
            if (IMPORTANT_SYSTEM_NAME_CODE.equalsIgnoreCase(
                TechRiskMetricHandlerUtils.trimToEmpty(row.getMetricCode()))) {
                record.systemName = TechRiskMetricHandlerUtils.trimToNull(row.getIndicatorValue());
            } else if (DRILL_DATE_CODE.equalsIgnoreCase(
                TechRiskMetricHandlerUtils.trimToEmpty(row.getMetricCode()))) {
                LocalDate drillDate = parseDate(row.getIndicatorValue());
                if (drillDate != null) {
                    record.drillDates.add(drillDate);
                }
            }
        }
        return recordsByOrg;
    }

    /**
     * 将已覆盖数换算为百分制数值。
     *
     * @param coveredCount 近两年内完成演练的重要信息系统数
     * @param systemCount 重要信息系统总数
     * @return 0至100的十进制文本，最多保留6位小数并去除末尾零；没有重要信息系统时返回null
     */
    private String calculateRate(long coveredCount, long systemCount) {
        // 决策I：分母为0（没有重要信息系统）时返回空值，按缺失处理，不计入有效样本。
        if (systemCount == 0) {
            return null;
        }
        return BigDecimal.valueOf(coveredCount).multiply(BigDecimal.valueOf(100))
            .divide(BigDecimal.valueOf(systemCount), 6, RoundingMode.HALF_UP)
            .stripTrailingZeros().toPlainString();
    }

    /**
     * 将报告年度转换为年份对象。
     *
     * @param reportYear yyyy格式的报告年度
     * @return 可用于计算自然年度边界的年份
     */
    private Year parseReportYear(String reportYear) {
        try {
            return Year.parse(reportYear.trim());
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException("重要信息系统应急演练报告年度格式必须为yyyy", exception);
        }
    }

    /**
     * 解析应急演练时间。
     *
     * <p>新版1060801格式为“无/YYYY-MM”，只精确到月；为兼容历史年报，仍接受yyyy-MM-dd。
     * 年月按当月1日参与窗口判断，由于近两年窗口以自然年为边界，按月精度不会改变判断结果。</p>
     *
     * @param value YYYY-MM或yyyy-MM-dd格式时间，或年报中表示未演练的“无”等文本
     * @return 合法日期；空值、“无”或格式错误时返回null并按未覆盖处理
     */
    private LocalDate parseDate(String value) {
        if (!TechRiskMetricHandlerUtils.hasText(value)) {
            return null;
        }
        String text = value.trim().replace('/', '-');
        try {
            return LocalDate.parse(text);
        } catch (DateTimeParseException ignored) {
            // 继续按年月解析。
        }
        try {
            return YearMonth.parse(text).atDay(1);
        } catch (DateTimeParseException ignored) {
            return null;
        }
    }

    /**
     * 解析本次计算使用的年报年度。
     *
     * @param timeRange 时间策略解析结果
     * @return 固定年份优先，否则使用年报年度
     */
    private String resolveReportYear(TechRiskTimeRangeVo timeRange) {
        return TechRiskMetricHandlerUtils.hasText(timeRange.getTimePoint())
            ? timeRange.getTimePoint().trim()
            : TechRiskMetricHandlerUtils.trimToNull(timeRange.getAnnualReportYear());
    }

    /** 解释近两年演练覆盖率并列出未满足窗口要求的重要系统。 */
    private String describe(Map<String, SystemDrillRecord> records, LocalDate windowStart,
        LocalDate windowEnd) {
        List<String> uncovered = records.values().stream()
            .filter(SystemDrillRecord::hasSystem)
            .filter(record -> windowStart == null || !record.hasDrillWithin(windowStart, windowEnd))
            .map(record -> record.systemName)
            .sorted()
            .collect(Collectors.toList());
        if (uncovered.isEmpty()) {
            long total = records.values().stream().filter(SystemDrillRecord::hasSystem).count();
            return total == 0 ? "没有重要信息系统数据，覆盖率按0计算"
                : "重要信息系统共" + total + "个，均在近两年内完成应急演练";
        }
        return "近两年未满足演练要求的重要信息系统：" + String.join("、", uncovered);
    }

    /** 同一父级记录下的重要系统名称和演练日期。 */
    private static class SystemDrillRecord {
        private String systemName;
        private final List<LocalDate> drillDates = new ArrayList<>();

        /** @return 是否存在有效的重要信息系统名称 */
        private boolean hasSystem() {
            return systemName != null;
        }

        /**
         * 判断该系统是否存在落入闭区间的演练日期。
         *
         * @param start 近两年窗口起始日，包含当天
         * @param end 近两年窗口结束日，包含当天
         * @return true表示该系统已被近两年应急演练覆盖
         */
        private boolean hasDrillWithin(LocalDate start, LocalDate end) {
            return drillDates.stream().anyMatch(date -> !date.isBefore(start) && !date.isAfter(end));
        }
    }
}
