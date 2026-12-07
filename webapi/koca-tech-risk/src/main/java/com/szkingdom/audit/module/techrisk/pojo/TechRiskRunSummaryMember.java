/*
 * <p>文件名称: TechRiskRunSummaryMember.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import lombok.Data;

import java.sql.Timestamp;

/** 批次汇总分组与运行对象交集的成员快照。 */
@Data
public class TechRiskRunSummaryMember {
    private String id;
    private String tenantId;
    private String batchId;
    private String summaryGroupId;
    private String runObjectId;
    private String objectId;
    private String objectCode;
    private String objectName;
    private String categoryCode;
    private String categoryName;
    private String regionCode;
    private String regionName;
    private Timestamp gmtCreated;

    //ManualAddContentB
    //ManualAddContentE
}
