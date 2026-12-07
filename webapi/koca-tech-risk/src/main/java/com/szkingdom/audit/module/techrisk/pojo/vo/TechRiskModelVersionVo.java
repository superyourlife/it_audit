/*
 * <p>文件名称: TechRiskModelVersionVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import lombok.Data;

import java.sql.Timestamp;
/** 模型历史版本展示对象。 */
@Data
public class TechRiskModelVersionVo {
    private String id;
    private String modelId;
    private String versionNo;
    private String versionName;
    private String versionState;
    private String timeStrategyId;
    private String timeStrategyName;
    private String ratingStandardId;
    private String ratingStandardName;
    private Boolean validated;
    private String createdUserNo;
    private Timestamp gmtCreated;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getModelId() { return modelId; }
    public void setModelId(String modelId) { this.modelId = modelId; }
    public String getVersionNo() { return versionNo; }
    public void setVersionNo(String versionNo) { this.versionNo = versionNo; }
    public String getVersionName() { return versionName; }
    public void setVersionName(String versionName) { this.versionName = versionName; }
    public String getVersionState() { return versionState; }
    public void setVersionState(String versionState) { this.versionState = versionState; }
    public String getTimeStrategyId() { return timeStrategyId; }
    public void setTimeStrategyId(String timeStrategyId) { this.timeStrategyId = timeStrategyId; }
    public String getTimeStrategyName() { return timeStrategyName; }
    public void setTimeStrategyName(String timeStrategyName) { this.timeStrategyName = timeStrategyName; }
    public String getRatingStandardId() { return ratingStandardId; }
    public void setRatingStandardId(String ratingStandardId) { this.ratingStandardId = ratingStandardId; }
    public String getRatingStandardName() { return ratingStandardName; }
    public void setRatingStandardName(String ratingStandardName) { this.ratingStandardName = ratingStandardName; }
    public Boolean getValidated() { return validated; }
    public void setValidated(Boolean validated) { this.validated = validated; }
    public String getCreatedUserNo() { return createdUserNo; }
    public void setCreatedUserNo(String createdUserNo) { this.createdUserNo = createdUserNo; }
    public Timestamp getGmtCreated() { return gmtCreated; }
    public void setGmtCreated(Timestamp gmtCreated) { this.gmtCreated = gmtCreated; }


}
