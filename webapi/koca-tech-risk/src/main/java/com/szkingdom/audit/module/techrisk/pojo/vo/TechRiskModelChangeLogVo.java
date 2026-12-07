/*
 * <p>文件名称: TechRiskModelChangeLogVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import lombok.Data;

import java.sql.Timestamp;
/** 模型变更日志展示对象。 */
@Data
public class TechRiskModelChangeLogVo {
    private String id;
    private String modelId;
    private String versionId;
    private String versionNo;
    private String changeType;
    private String changeDetail;
    private String operatorNo;
    private Timestamp gmtCreated;
}
