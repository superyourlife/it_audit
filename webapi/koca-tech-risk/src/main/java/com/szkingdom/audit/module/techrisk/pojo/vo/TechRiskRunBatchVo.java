/*
 * <p>文件名称: TechRiskRunBatchVo.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import lombok.Data;

import java.sql.Timestamp;
/** 运行批次列表项。 */
@Data public class TechRiskRunBatchVo {
    private String id; private String modelId; private String modelName; private String modelCode; private String domainName;
    private String versionNo; private String triggerType; private String timeStrategyName; private Integer objectCount;
    private String status; private Integer completedCount; private Integer progress; private String executeUserNo;
    private Timestamp gmtCreated; private String errorSummary;
}
