/*
 * <p>文件名称: SecurityOrgSecurityEventCountMetricHandler.java</p>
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.Year;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/** 按机构统计指定时间范围内的安全事件数量。 */
@Component("securityOrgSecurityEventCountMetricHandler")
public class SecurityOrgSecurityEventCountMetricHandler implements TechRiskMetricHandler {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern(
        "yyyy-MM-dd HH:mm:ss");
    private final TechRiskSecurityOrgDao securityOrgDao;
    private final Clock clock;

    /**
     * 创建使用系统时钟的安全事件数量处理器。
     *
     * @param securityOrgDao 证券机构数据访问对象
     */
    @Autowired
    public SecurityOrgSecurityEventCountMetricHandler(TechRiskSecurityOrgDao securityOrgDao) {
        this(securityOrgDao, Clock.systemDefaultZone());
    }

    /**
     * 创建使用指定时钟的安全事件数量处理器。
     *
     * @param securityOrgDao 证券机构数据访问对象
     * @param clock 当前时间来源
     */
    SecurityOrgSecurityEventCountMetricHandler(TechRiskSecurityOrgDao securityOrgDao,
        Clock clock) {
        this.securityOrgDao = securityOrgDao;
        this.clock = clock;
    }

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        // 在固定指标处理器下拉中明确该处理器的数据含义。
        return "机构安全事件数量获取类";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        // 排在现有证券机构主档和运算处理器之后。
        return 50;
    }

    /** {@inheritDoc} */
    @Override
    public Set<String> getSupportedDomainCodes() {
        // 安全事件台账按证券机构编码归属。
        return Collections.singleton("SECURITY_ORG");
    }

    /** {@inheritDoc} */
    @Override
    public List<TechRiskMetricValueVo> batchLoad(TechRiskMetricLoadContext context) {
        // 第一步：校验上下文并筛选具备机构编码的对象和有效指标。
        TechRiskMetricHandlerUtils.validateContextWithTimeRange(context,
            "安全事件统计时间范围不能为空");
        List<TechRiskObject> objects = TechRiskMetricHandlerUtils.validObjects(context.getObjects());
        List<TechRiskMetric> metrics = TechRiskMetricHandlerUtils.validMetrics(context.getMetrics());
        if (objects.isEmpty() || metrics.isEmpty()) {
            return Collections.emptyList();
        }

        // 第二步：解析固定年份、最新一年或普通时间范围，并批量统计各机构事件数量。
        EventTimeRange timeRange = resolveTimeRange(context.getTimeRange());
        List<String> orgCodes = objects.stream().map(TechRiskMetricHandlerUtils::resolveOrgCode).distinct()
            .collect(Collectors.toList());
        List<TechRiskSecurityOrgDao.SecurityEventCountRow> rows =
            securityOrgDao.selectSecurityEventCounts(orgCodes, timeRange.startTime(),
                timeRange.endTime(), timeRange.endExclusive());
        Map<String, TechRiskSecurityOrgDao.SecurityEventCountRow> countIndex =
            (rows == null
                ? Collections.<TechRiskSecurityOrgDao.SecurityEventCountRow>emptyList() : rows)
                .stream()
                .filter(Objects::nonNull)
                .filter(row -> TechRiskMetricHandlerUtils.hasText(row.getOrgCode()))
                .collect(Collectors.toMap(row -> row.getOrgCode().trim(), Function.identity(),
                    (first, ignored) -> first));

        // 第三步：为每个机构构建数值结果，没有事件记录时明确返回零。
        List<TechRiskMetricValueVo> values = new ArrayList<>();
        for (TechRiskObject object : objects) {
            TechRiskSecurityOrgDao.SecurityEventCountRow row = countIndex.get(
                TechRiskMetricHandlerUtils.resolveOrgCode(object));
            long eventCount = row == null || row.getEventCount() == null
                ? 0L : row.getEventCount();
            for (TechRiskMetric metric : metrics) {
                values.add(TechRiskMetricHandlerUtils.value(object.getId(), metric,
                    Long.toString(eventCount)));
            }
        }
        return values;
    }

    /**
     * 解析安全事件统计时间范围。
     *
     * @param timeRange 模型时间策略结果
     * @return 可直接用于查询的时间范围
     */
    private EventTimeRange resolveTimeRange(TechRiskTimeRangeVo timeRange) {
        // 固定年份使用左闭右开自然年范围，避免遗漏年末包含毫秒的事件。
        if (TechRiskMetricHandlerUtils.hasText(timeRange.getTimePoint())) {
            try {
                Year year = Year.parse(timeRange.getTimePoint().trim());
                return new EventTimeRange(year.atDay(1).atStartOfDay(),
                    year.plusYears(1).atDay(1).atStartOfDay(), true);
            } catch (DateTimeParseException exception) {
                throw new IllegalArgumentException("安全事件固定时间必须为四位年份", exception);
            }
        }

        // 最新有效模式不依赖报送记录，以当前执行时刻向前滚动一年。
        if (timeRange.isLatestReport()) {
            LocalDateTime endTime = LocalDateTime.now(clock);
            return new EventTimeRange(endTime.minusYears(1), endTime, false);
        }

        // 普通时间策略直接使用已解析的开始和结束时间，并包含两端边界。
        TechRiskMetricHandlerUtils.requireText(timeRange.getStartTime(),
            "安全事件统计开始时间不能为空");
        TechRiskMetricHandlerUtils.requireText(timeRange.getEndTime(),
            "安全事件统计结束时间不能为空");
        try {
            return new EventTimeRange(
                LocalDateTime.parse(timeRange.getStartTime().trim(), DATE_TIME_FORMATTER),
                LocalDateTime.parse(timeRange.getEndTime().trim(), DATE_TIME_FORMATTER), false);
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException("安全事件统计时间格式必须为yyyy-MM-dd HH:mm:ss",
                exception);
        }
    }

    /** 安全事件查询时间范围。 */
    private record EventTimeRange(LocalDateTime startTime, LocalDateTime endTime,
                                  boolean endExclusive) {
    }
}
