/*
 * <p>文件名称: TechRiskRunProgressVo.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import lombok.Data;

import java.sql.Timestamp;
/** 模型运行进度。 */
@Data
public class TechRiskRunProgressVo {
    private String batchId;
    private String batchStatus;
    private String status;
    private Integer objectCount;
    private Integer totalCount;
    private Integer progress;
    private Integer completedCount;
    private Integer successCount;
    private Integer failureCount;
    private Boolean terminationRequested;
    private String errorSummary;
    private Timestamp gmtStarted;
    private Timestamp gmtFinished;
}
