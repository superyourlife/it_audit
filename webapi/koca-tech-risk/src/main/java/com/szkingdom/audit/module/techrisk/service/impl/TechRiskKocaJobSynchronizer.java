/*
 * <p>文件名称: TechRiskKocaJobSynchronizer.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.client.KocaJobKey;
import com.szkingdom.audit.module.techrisk.client.KocaJobRequest;
import com.szkingdom.audit.module.techrisk.client.KocaJobResult;
import com.szkingdom.audit.module.techrisk.client.KocaJobScheduleClient;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSchedule;
import com.szkingdom.audit.module.techrisk.pojo.constant.TechRiskSchedulePeriod;
import com.szkingdom.koca.core.util.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

import jakarta.annotation.Resource;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * 把科技风险定时任务同步为 KOCA 任务调度中的远程调用任务。
 *
 * <p>分工：KOCA 只负责“什么时候触发”，到点后按服务名回调本服务的 {@code /techRisk/schedule/fire}；
 * “触发后怎么跑”仍由科技风险模块决定。一个定时任务对应一个 KOCA 任务，任务名由主键确定性生成，
 * 因此不需要在本地表额外保存 KOCA 任务标识。</p>
 */
@Component("techRiskKocaJobSynchronizer")
public class TechRiskKocaJobSynchronizer {
    private static final Logger LOGGER = LoggerFactory.getLogger(TechRiskKocaJobSynchronizer.class);
    /** KOCA 调度固定使用的时区（koca-admin-jobschedule 中写死为 Asia/Shanghai）。 */
    public static final ZoneId SCHEDULE_ZONE = ZoneId.of("Asia/Shanghai");
    /** 回调参数：定时任务主键。 */
    public static final String PARAM_SCHEDULE_ID = "scheduleId";
    /** 回调参数：租户。 */
    public static final String PARAM_TENANT_ID = "tenantId";
    /** 回调参数：签名。 */
    public static final String PARAM_SIGN = "sign";
    private static final String JOB_NAME_PREFIX = "TR_";
    private static final int JOB_DESC_MAX_LENGTH = 250;

    @Resource private KocaJobScheduleClient client;
    @Value("${techrisk.schedule.koca-job.job-group:TECH_RISK}") private String jobGroup;
    @Value("${techrisk.schedule.koca-job.callback-service:${spring.application.name:koca-tech-risk}}")
    private String callbackService;
    @Value("${techrisk.schedule.koca-job.callback-api:/techRisk/schedule/fire}") private String callbackApi;
    @Value("${techrisk.schedule.koca-job.callback-secret:}") private String callbackSecret;
    @Value("${techrisk.schedule.koca-job.remote-timeout-ms:60000}") private Integer remoteTimeoutMs;
    @Value("${techrisk.schedule.koca-job.retry-count:0}") private Integer retryCount;

    /**
     * 为新任务创建 KOCA 任务，停用状态的任务创建后立即暂停。
     *
     * @param schedule 已持久化的定时任务
     */
    public void create(TechRiskSchedule schedule) {
        // 第一步：新主键对应的 KOCA 任务不可能已存在，直接新增。
        call("新增KOCA定时任务", () -> client.add(buildRequest(schedule)));
        // 第二步：按本地启停状态对齐 KOCA 任务状态。
        applyEnabled(schedule);
    }

    /**
     * 新增或更新 KOCA 任务并对齐启停状态，用于修改任务和历史任务补登记。
     *
     * @param schedule 已持久化的定时任务
     */
    public void upsert(TechRiskSchedule schedule) {
        // 第一步：优先更新；KOCA 在任务不存在时返回失败，此时改为新增（例如改造前创建的历史任务）。
        KocaJobRequest request = buildRequest(schedule);
        RuntimeException updateFailure = null;
        try {
            call("更新KOCA定时任务", () -> client.update(request));
        } catch (RuntimeException exception) {
            updateFailure = exception;
        }
        if (updateFailure != null) {
            LOGGER.info("KOCA定时任务更新失败，改为新增，jobName={} reason={}",
                request.getJobName(), updateFailure.getMessage());
            call("新增KOCA定时任务", () -> client.add(request));
        }
        // 第二步：KOCA 更新会保留原暂停状态，这里再以本地启停标志为准显式对齐。
        applyEnabled(schedule);
    }

    /**
     * 按本地启停标志暂停或恢复 KOCA 任务。
     *
     * @param schedule 定时任务
     */
    public void applyEnabled(TechRiskSchedule schedule) {
        List<KocaJobKey> keys = Collections.singletonList(jobKey(schedule));
        if ("1".equals(schedule.getEnabledFlag())) {
            call("恢复KOCA定时任务", () -> client.resume(keys));
        } else {
            call("暂停KOCA定时任务", () -> client.pause(keys));
        }
    }

    /**
     * 计算下一次触发时间，仅用于页面展示；实际触发以 KOCA 为准。
     *
     * @param schedule 定时任务
     * @param now 当前时间
     * @return 下一次触发时间；任务停用时返回 null
     */
    public Timestamp nextFireTime(TechRiskSchedule schedule, Timestamp now) {
        return nextFireTime(schedule.getPeriodType(), schedule.getFirstRunTime(),
            schedule.getEnabledFlag(), now);
    }

    /**
     * 计算下一次触发时间，仅用于页面展示；实际触发以 KOCA 为准。
     *
     * @param periodType 周期
     * @param firstRunTime 首次执行时间
     * @param enabledFlag 启用标志
     * @param now 当前时间
     * @return 下一次触发时间；任务停用或参数不完整时返回 null
     */
    public Timestamp nextFireTime(String periodType, Timestamp firstRunTime, String enabledFlag,
        Timestamp now) {
        if (!"1".equals(enabledFlag) || firstRunTime == null || !StringUtils.hasText(periodType)
            || now == null) {
            return null;
        }
        // 第一步：与 KOCA 一致，在调度时区内解析同一个 Cron 表达式。
        ZonedDateTime anchor = firstRunTime.toInstant().atZone(SCHEDULE_ZONE);
        CronExpression cron = CronExpression.parse(
            TechRiskSchedulePeriod.valueOf(periodType).toCron(anchor.toLocalDateTime()));
        // 第二步：KOCA 以首次执行时间作为触发器开始时间，因此从“首次时间前一秒”和“当前时间”中较晚者往后找。
        ZonedDateTime current = now.toInstant().atZone(SCHEDULE_ZONE);
        ZonedDateTime from = anchor.minusSeconds(1).isAfter(current) ? anchor.minusSeconds(1) : current;
        ZonedDateTime next = cron.next(from);
        return next == null ? null : Timestamp.from(next.toInstant());
    }

    /**
     * 校验回调签名；未配置密钥时跳过校验并记录告警。
     *
     * @param tenantId 租户
     * @param scheduleId 定时任务主键
     * @param sign 回调携带的签名
     * @return 签名是否有效
     */
    public boolean verify(String tenantId, String scheduleId, String sign) {
        if (!StringUtils.hasText(callbackSecret)) {
            LOGGER.warn("未配置 techrisk.schedule.koca-job.callback-secret，跳过定时任务回调签名校验");
            return true;
        }
        if (!StringUtils.hasText(sign)) {
            return false;
        }
        // 使用常量时间比较，避免通过响应时间猜测签名。
        return MessageDigest.isEqual(sign(tenantId, scheduleId).getBytes(StandardCharsets.UTF_8),
            sign.getBytes(StandardCharsets.UTF_8));
    }

    /** 由定时任务主键生成确定的 KOCA 任务名。 @param scheduleId 主键 @return 任务名 */
    public String jobName(String scheduleId) {
        return JOB_NAME_PREFIX + scheduleId;
    }

    /** 当前配置的 KOCA 任务分组。 @return 任务分组 */
    public String getJobGroup() {
        return jobGroup;
    }

    KocaJobRequest buildRequest(TechRiskSchedule schedule) {
        // 第一步：校验生成 Cron 所需字段。
        Assert.notNull(schedule, "定时任务不能为空");
        Assert.hasText(schedule.getId(), "定时任务主键不能为空");
        Assert.hasText(schedule.getPeriodType(), "定时任务周期不能为空");
        Assert.notNull(schedule.getFirstRunTime(), "首次执行时间不能为空");
        LocalDateTime anchor = schedule.getFirstRunTime().toInstant().atZone(SCHEDULE_ZONE)
            .toLocalDateTime();
        // 第二步：组装远程调用任务；回调参数只带主键和租户，执行时再读取最新任务配置。
        KocaJobRequest request = new KocaJobRequest();
        request.setJobName(jobName(schedule.getId()));
        request.setJobGroup(jobGroup);
        request.setJobDesc(limit("科技风险跑分：" + schedule.getScheduleName()));
        request.setCronExpr(TechRiskSchedulePeriod.valueOf(schedule.getPeriodType()).toCron(anchor));
        request.setStartTimeStr(anchor.format(DateTimeFormatter.ofPattern(DateUtils.DEFAULT_DATE_TIME_FORMAT)));
        request.setServiceName(callbackService);
        request.setApi(callbackApi);
        request.setExecuteData(executeData(schedule));
        request.setRetryCount(retryCount == null ? 0 : retryCount);
        request.setRemoteTimeout(remoteTimeoutMs);
        request.setTenantId(schedule.getTenantId());
        return request;
    }

    private Map<String, Object> executeData(TechRiskSchedule schedule) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put(PARAM_SCHEDULE_ID, schedule.getId());
        data.put(PARAM_TENANT_ID, schedule.getTenantId());
        if (StringUtils.hasText(callbackSecret)) {
            data.put(PARAM_SIGN, sign(schedule.getTenantId(), schedule.getId()));
        }
        return data;
    }

    private KocaJobKey jobKey(TechRiskSchedule schedule) {
        return new KocaJobKey(jobName(schedule.getId()), jobGroup, schedule.getTenantId());
    }

    private String sign(String tenantId, String scheduleId) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(callbackSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            String payload = (tenantId == null ? "" : tenantId) + "|" + scheduleId;
            return HexFormat.of().formatHex(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("定时任务回调签名计算失败", exception);
        }
    }

    private void call(String action, Supplier<KocaJobResult> invocation) {
        // KOCA 业务失败可能以非 0 返回码或 HTTP 异常两种形式出现，统一转换为带上下文的异常。
        KocaJobResult result;
        try {
            result = invocation.get();
        } catch (RuntimeException exception) {
            throw new IllegalStateException(action + "失败：" + exception.getMessage(), exception);
        }
        if (result == null || !result.isSuccess()) {
            throw new IllegalStateException(action + "失败："
                + (result == null ? "无返回" : result.getCode() + " " + result.getMsg()));
        }
    }

    private String limit(String value) {
        return value.length() <= JOB_DESC_MAX_LENGTH ? value : value.substring(0, JOB_DESC_MAX_LENGTH);
    }
}
