/*
 * <p>文件名称: KocaJobRequest.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.client;

import lombok.Data;

import java.util.Map;

/**
 * KOCA 任务新增、修改入参，字段与 koca-admin-jobschedule 7.0.1 的 JobInfoRequestVo 一致。
 *
 * <p>KOCA 服务端会把部分包装类型直接拆箱，因此数值字段都给出默认值，避免空指针。</p>
 */
@Data
public class KocaJobRequest {
    /** 任务类型：远程调用。 */
    public static final String JOB_TYPE_REMOTE = "1";
    /** 触发器类型：Cron 表达式。 */
    public static final String TRIGGER_TYPE_CRON = "1";
    /** 路由策略：分布式竞争，多节点只有一个执行。 */
    public static final String ROUTE_STRATEGY_DISTRIBUTED = "1";

    private String jobName;
    private String jobGroup;
    private String jobDesc;
    private String jobType = JOB_TYPE_REMOTE;
    private String triggerType = TRIGGER_TYPE_CRON;
    private String beanName = "";
    private long intervalInSeconds;
    private Integer repeatCount = 0;
    private String cronExpr;
    /** 开始时间，格式与 KOCA DateUtils.DEFAULT_DATE_TIME_FORMAT 一致。 */
    private String startTimeStr;
    private String endTimeStr = "";
    private String serviceName;
    private String api;
    private String executorPath = "";
    private Map<String, Object> executeData;
    private int executeTime;
    private String executeStartMoment;
    private String executeEndMoment;
    /** 1 表示禁止同一任务并发执行。 */
    private int concurrentExecutionDisallowed = 1;
    private Integer retryCount = 0;
    private String routeStrategy = ROUTE_STRATEGY_DISTRIBUTED;
    private String tenantId;
    private int isTradeDay;
    /** 远程调用超时毫秒数。 */
    private Integer remoteTimeout;
}
