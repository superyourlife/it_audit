/*
 * <p>文件名称: TechRiskModelDraftVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskModelMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSummaryStrategy;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** 模型草稿完整展示对象。 */
@Data
public class TechRiskModelDraftVo {
    private String modelId;
    private String modelName;
    private String modelCode;
    private String modelDesc;
    private String domainId;
    private String versionId;
    private String versionNo;
    private String versionName;
    private String versionState;
    private String timeStrategyId;
    private String ratingStandardId;
    private BigDecimal totalScore;
    private boolean validated;
    /** 模型版本统一配置的有序汇总策略服务器快照。 */
    private List<TechRiskSummaryStrategy> summaryStrategies = new ArrayList<>();
    private List<TechRiskModelMetric> metrics = new ArrayList<>();
}
