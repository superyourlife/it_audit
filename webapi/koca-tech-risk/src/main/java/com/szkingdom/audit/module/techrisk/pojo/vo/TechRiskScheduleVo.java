/*
 * <p>文件名称: TechRiskScheduleVo.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import lombok.Data;

import java.sql.Timestamp;
/** 科技风险定时任务列表项。 */
@Data
public class TechRiskScheduleVo {
    private String id;
    private String modelId;
    private String modelName;
    private String activeVersionNo;
    private String scheduleName;
    private String timeStrategyId;
    private String timeStrategyName;
    private String periodType;
    private Timestamp firstRunTime;
    private Timestamp nextRunTime;
    private String scopeId;
    private TechRiskScopeVo scope;
    private String enabledFlag;
    private Integer revision;
}
