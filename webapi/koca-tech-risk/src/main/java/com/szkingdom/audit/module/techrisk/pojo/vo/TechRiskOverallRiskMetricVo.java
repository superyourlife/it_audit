/*
 * <p>文件名称: TechRiskOverallRiskMetricVo.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/** 整体风险情况的一行指标：模型版本快照元数据 + 当前范围（或单机构）的重算结果。 */
@Data
public class TechRiskOverallRiskMetricVo {
    private String modelMetricId;
    private String metricCode;
    private String metricName;
    @ApiModelProperty("统计大类（统计页签指标分类）")
    private String categoryName;
    private Integer categorySortNo;
    private Integer sortNo;
    @ApiModelProperty("统计值说明（指标描述快照）")
    private String metricDesc;
    @ApiModelProperty("计算方式")
    private String calcDesc;
    @ApiModelProperty("合规要求")
    private String complianceRequirement;
    private String displayUnit;
    private Integer decimalScale;
    @ApiModelProperty("聚合方式：SUM、RATIO、MATCH_COUNT、UNION_DISTINCT 等")
    private String aggregationType;
    @ApiModelProperty("结果类型：NUMBER；BOOLEAN 表示机构层按“是 / 否”展示")
    private String resultType;
    @ApiModelProperty("结果值；比例且单位为%时已是百分数")
    private BigDecimal resultValue;
    private BigDecimal numeratorValue;
    private BigDecimal denominatorValue;
    @ApiModelProperty("SUCCESS、PARTIAL_SUCCESS、EMPTY（空值 / 不适用）、FAILED")
    private String resultStatus;
    private String errorMessage;
    @ApiModelProperty("范围内有效（成功）机构数")
    private Integer validCount;
    @ApiModelProperty("范围内空值 / 不适用 / 未报送机构数")
    private Integer emptyCount;
    @ApiModelProperty("范围内取数失败机构数")
    private Integer failedCount;
    @ApiModelProperty("单机构模式且结果类型为 BOOLEAN：是 / 否")
    private String flagValue;
}
