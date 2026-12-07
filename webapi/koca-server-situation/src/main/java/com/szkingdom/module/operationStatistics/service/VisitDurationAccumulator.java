package com.szkingdom.module.operationStatistics.service;

import com.szkingdom.module.operationStatistics.model.AuthVisitEvent;
import com.szkingdom.module.operationStatistics.model.StatisticsPeriod;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;
import java.util.function.BiConsumer;

/** 输入必须按用户、时间排序；无会话编号时按最近一次未配对登录匹配登出。 */
public class VisitDurationAccumulator {
    private final StatisticsPeriod period;
    private final Deque<LocalDateTime> pendingLogins = new ArrayDeque<>();
    private String currentUser;
    private BigDecimal totalSeconds = BigDecimal.ZERO;
    private long sessionCount;
    private final BiConsumer<LocalDateTime, Duration> sessionConsumer;

    public VisitDurationAccumulator(StatisticsPeriod period) {
        this(period, (logoutTime, duration) -> { });
    }

    /** 工作台复用同一次会话配对，将完整会话按登出日分桶。 */
    public VisitDurationAccumulator(StatisticsPeriod period, BiConsumer<LocalDateTime, Duration> sessionConsumer) {
        this.period = period;
        this.sessionConsumer = sessionConsumer;
    }

    public void accept(AuthVisitEvent event) {
        if (!Objects.equals(currentUser, event.getUserNo())) {
            pendingLogins.clear();
            currentUser = event.getUserNo();
        }
        LocalDateTime time = event.getOperateDate();
        if (time == null || !time.isBefore(period.endExclusive())) {
            return;
        }
        if ("/auth/login".equals(event.getApiCode())) {
            pendingLogins.push(time);
        } else if ("/auth/logout".equals(event.getApiCode()) && !pendingLogins.isEmpty()) {
            LocalDateTime login = pendingLogins.pop();
            // 区间外的登出也要消费登录，防止同一次登录被区间内的登出重复使用。
            if (!time.isBefore(period.start()) && !time.isBefore(login)) {
                Duration duration = Duration.between(login, time);
                totalSeconds = totalSeconds.add(BigDecimal.valueOf(duration.getSeconds()))
                    .add(BigDecimal.valueOf(duration.getNano(), 9));
                sessionCount++;
                sessionConsumer.accept(time, duration);
            }
        }
    }

    public BigDecimal averageMinutes() {
        return sessionCount == 0 ? new BigDecimal("0.00")
            : totalSeconds.divide(BigDecimal.valueOf(sessionCount).multiply(BigDecimal.valueOf(60)),
                2, RoundingMode.HALF_UP);
    }
}
