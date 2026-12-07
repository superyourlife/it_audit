package com.szkingdom.audit.module.techrisk.pojo.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/** 按可信用户权限裁剪后的批次统计结果。 */
@Data
public class TechRiskStatisticsResultVo {
    private String batchId;
    private String statisticsStatus;
    private String errorSummary;
    private String scopeType;
    private String scopeCode;
    private String scopeName;
    private Boolean canDrillDown;
    private List<TechRiskStatisticsMetricVo> metrics = new ArrayList<>();
    private List<TechRiskStatisticsOrganizationResultVo> organizations = new ArrayList<>();
}
