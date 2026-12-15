package com.szkingdom.module.workbench.vo.response;

import com.szkingdom.module.warnNotice.vo.WarnNoticeListVo;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** 中证工作台只读概览协议。 */
public final class WorkbenchOverviewVo {
    private WorkbenchOverviewVo() { }

    @Data
    public static class WarningOverview {
        private List<String> categoryStatuses;
        private List<WarningCategory> categories;
        private List<WarnNoticeListVo> notices;
    }

    @Data
    public static class WarningCategory {
        private String noticeType;
        private String noticeTypeName;
        private long count;
        private long total;
    }

    @Data
    public static class Metrics {
        private long loginCount;
        private long visitorCount;
        private BigDecimal averageVisitMinutes = new BigDecimal("0.00");
        private BigDecimal visitFrequency = new BigDecimal("0.00");
    }

    @Data
    @EqualsAndHashCode(callSuper = true)
    public static class DailyMetrics extends Metrics {
        private LocalDate date;
    }

    @Data
    public static class AnalyticsOverview {
        private LocalDate startDate;
        private LocalDate endDate;
        private LocalDateTime generatedAt;
        private Metrics current;
        private Metrics previous;
        private Metrics today;
        private List<DailyMetrics> daily;
    }
}
