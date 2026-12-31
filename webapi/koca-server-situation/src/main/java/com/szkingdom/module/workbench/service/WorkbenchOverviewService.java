package com.szkingdom.module.workbench.service;

import com.szkingdom.module.operationStatistics.dao.OperationStatisticsDao;
import com.szkingdom.module.operationStatistics.model.StatisticsPeriod;
import com.szkingdom.module.operationStatistics.model.StatisticsScope;
import com.szkingdom.module.operationStatistics.service.VisitDurationAccumulator;
import com.szkingdom.module.softwarevulnerability.util.VulnContext;
import com.szkingdom.module.workbench.dao.WorkbenchOverviewDao;
import com.szkingdom.module.workbench.vo.response.WorkbenchOverviewVo.*;
import com.szkingdom.module.workNotice.vo.response.WorkNoticeListVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.util.*;

@Service
public class WorkbenchOverviewService {
    private final WorkbenchOverviewDao dao;
    private final OperationStatisticsDao statisticsDao;
    private final Clock clock;
    private static final StatisticsScope ALL_INSTITUTIONS = new StatisticsScope(false, null, null);
    private static final Map<String, String> TYPES = new LinkedHashMap<>();
    static {
        TYPES.put("NETWORK_RISK", "日常网络安全风险");
        TYPES.put("NETWORK_EMERGENCY", "网络安全应急指挥");
        TYPES.put("THREAT_INTEL", "威胁情报");
        TYPES.put("SOFTWARE_VULN", "行业专用软件漏洞");
        TYPES.put("MINISTRY_NOTICE", "其他部委通报事项");
        TYPES.put("TRADE_RISK", "交易运行风险");
        TYPES.put("APP_SECURITY", "APP合规安全");
        TYPES.put("ZERO_REPORT", "重保零报告");
        TYPES.put("OTHER", "其他事项");
    }

    @Autowired
    public WorkbenchOverviewService(WorkbenchOverviewDao dao, OperationStatisticsDao statisticsDao) {
        this(dao, statisticsDao, Clock.system(ZoneId.of("Asia/Shanghai")));
    }

    public WorkbenchOverviewService(WorkbenchOverviewDao dao, OperationStatisticsDao statisticsDao, Clock clock) {
        this.dao = dao;
        this.statisticsDao = statisticsDao;
        this.clock = clock;
    }

    private void requireViewer() {
        VulnContext.requireAnyRole("中证技术", "科技司");
    }

    public WarningOverview warnings() {
        requireViewer();
        var counts = new LinkedHashMap<String, WarningCategory>();
        TYPES.forEach((code, name) -> {
            var category = new WarningCategory();
            category.setNoticeType(code);
            category.setNoticeTypeName(name);
            counts.put(code, category);
        });
        long total = 0;
        var statuses = WarningCardStatuses.forCurrentUser();
        for (var row : dao.selectWarningCategories(statuses)) {
            total += row.getCount();
            var category = counts.computeIfAbsent(row.getNoticeType(), code -> {
                var extra = new WarningCategory();
                extra.setNoticeType(code);
                extra.setNoticeTypeName(code);
                return extra;
            });
            category.setCount(row.getCount());
        }
        for (var category : counts.values()) category.setTotal(total);
        var overview = new WarningOverview();
        overview.setCategoryStatuses(statuses);
        overview.setCategories(List.copyOf(counts.values()));
        overview.setNotices(dao.selectLatestWarnings());
        return overview;
    }

    public List<WorkNoticeListVo> fillNotices() {
        requireViewer();
        return dao.selectLatestFillNotices();
    }

    public AnalyticsOverview analytics() {
        requireViewer();
        LocalDateTime now = LocalDateTime.now(clock);
        LocalDate today = now.toLocalDate();
        LocalDate firstDay = today.minusDays(29);
        LocalDateTime currentStart = firstDay.atStartOfDay();
        LocalDateTime previousStart = currentStart.minusDays(30);
        var currentPeriod = period(currentStart, now);
        var previousPeriod = period(previousStart, currentStart);
        Metrics current = counts(currentPeriod);
        Metrics previous = counts(previousPeriod);
        Map<LocalDate, DailyMetrics> daily = new LinkedHashMap<>();
        for (LocalDate date = firstDay; !date.isAfter(today); date = date.plusDays(1)) {
            var day = new DailyMetrics();
            day.setDate(date);
            daily.put(date, day);
        }
        for (var row : dao.selectDailyAuditCounts(currentPeriod, ALL_INSTITUTIONS)) {
            var day = daily.get(row.getDate());
            if (day != null) {
                day.setLoginCount(row.getLoginCount());
                day.setVisitorCount(row.getVisitorCount());
                day.setVisitFrequency(BigDecimal.valueOf(row.getLoginCount()).setScale(2));
            }
        }
        var currentDuration = new DurationTotal();
        var previousDuration = new DurationTotal();
        Map<LocalDate, DurationTotal> dayDurations = new HashMap<>();
        // 60天区间只进行一次历史认证扫描，按登出日归属会话，保留完整跨日时长。
        var accumulator = new VisitDurationAccumulator(period(previousStart, now), (logout, duration) -> {
            if (logout.isBefore(currentStart)) {
                previousDuration.add(duration);
            } else {
                currentDuration.add(duration);
                dayDurations.computeIfAbsent(logout.toLocalDate(), key -> new DurationTotal()).add(duration);
            }
        });
        statisticsDao.scanSuccessfulAuthEvents(ALL_INSTITUTIONS, period(previousStart, now),
            context -> accumulator.accept(context.getResultObject()));
        current.setAverageVisitMinutes(currentDuration.average());
        previous.setAverageVisitMinutes(previousDuration.average());
        dayDurations.forEach((date, duration) -> daily.get(date).setAverageVisitMinutes(duration.average()));
        var overview = new AnalyticsOverview();
        overview.setStartDate(firstDay);
        overview.setEndDate(today);
        overview.setGeneratedAt(now);
        overview.setCurrent(current);
        overview.setPrevious(previous);
        overview.setToday(daily.get(today));
        overview.setDaily(List.copyOf(daily.values()));
        return overview;
    }

    private Metrics counts(StatisticsPeriod period) {
        var row = statisticsDao.selectAuditCounts(ALL_INSTITUTIONS, period);
        var metrics = new Metrics();
        metrics.setLoginCount(row.getLoginCount());
        metrics.setVisitorCount(row.getVisitorCount());
        metrics.setVisitFrequency(BigDecimal.valueOf(row.getLoginCount())
            .divide(BigDecimal.valueOf(30), 2, RoundingMode.HALF_UP));
        return metrics;
    }

    private static StatisticsPeriod period(LocalDateTime start, LocalDateTime end) {
        return new StatisticsPeriod(start, end, null, null);
    }

    private static class DurationTotal {
        private BigDecimal seconds = BigDecimal.ZERO;
        private long count;
        void add(Duration duration) {
            seconds = seconds.add(BigDecimal.valueOf(duration.getSeconds()))
                .add(BigDecimal.valueOf(duration.getNano(), 9));
            count++;
        }
        BigDecimal average() {
            return count == 0 ? new BigDecimal("0.00") : seconds.divide(
                BigDecimal.valueOf(count).multiply(BigDecimal.valueOf(60)), 2, RoundingMode.HALF_UP);
        }
    }
}
