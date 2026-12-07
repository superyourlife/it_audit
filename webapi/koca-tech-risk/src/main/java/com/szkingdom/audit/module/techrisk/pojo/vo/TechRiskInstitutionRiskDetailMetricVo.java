/*
 * <p>文件名称: TechRiskInstitutionRiskDetailMetricVo.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;

/** 机构风险详情的一行：指标元数据快照 + 当前范围的统计结果。 */
@Data
public class TechRiskInstitutionRiskDetailMetricVo {
    // ---------- 元数据（来自模型版本快照） ----------
    private String modelMetricId;
    private String metricCode;
    private String metricName;
    private String dataType;
    @ApiModelProperty("一级分类名称与排序号")
    private String parentCategoryName;
    private Integer parentCategorySortNo;
    @ApiModelProperty("二级分类名称与排序号")
    private String categoryName;
    private Integer categorySortNo;
    private Integer sortNo;
    @ApiModelProperty("结果类型：NUMBER、BOOLEAN、ENUM、NUMBER_BINNED")
    private String resultType;
    private String displayUnit;
    private String calcDesc;
    private String complianceRequirement;
    @ApiModelProperty("合规取值，为空时前端显示“原表未填写”")
    private String complianceValue;
    @ApiModelProperty("枚举字典项JSON数组（数据库原文）")
    private String enumOptions;

    // ---------- 样本计数 ----------
    @ApiModelProperty("参照范围：单机构时为全行业，多机构时为当前筛选范围")
    private String referenceScope;
    @ApiModelProperty("参照范围内的机构数")
    private Integer objectCount;
    @ApiModelProperty("有效样本数")
    private Integer validCount;
    @ApiModelProperty("值为空（含不适用、分母为0）的机构数")
    private Integer emptyCount;
    @ApiModelProperty("取数失败的机构数")
    private Integer failedCount;

    // ---------- 单机构 ----------
    @ApiModelProperty("本机构值：数值为纯数字文本，是否型为“是/否”，枚举型见enumCounts")
    private String currentValue;
    @ApiModelProperty("只展示单机构最小记录值")
    private String singleValue;
    @ApiModelProperty("本机构值状态：VALID、EMPTY、FAILED")
    private String currentStatus;
    @ApiModelProperty("本机构在全行业的百分位（0～100），仅数值型")
    private BigDecimal percentile;

    // ---------- 多机构：数值型五数 / 分档边界 ----------
    private BigDecimal min;
    private BigDecimal q1;
    private BigDecimal median;
    private BigDecimal q3;
    private BigDecimal max;
    @ApiModelProperty("仅NUMBER_BINNED：[最小值,Q1)、[Q1,中位数)、[中位数,Q3)、[Q3,最大值] 四档的机构数")
    private List<Long> binCounts;

    // ---------- 多机构：是否型 ----------
    private Long yesCount;
    private Long noCount;

    // ---------- 枚举型 ----------
    @ApiModelProperty("按字典顺序的计数；单机构为本机构系统数，多机构为范围内系统数之和")
    private LinkedHashMap<String, Long> enumCounts;

    /** 复制元数据，统计字段留空，避免改动缓存中的共享对象。 */
    public TechRiskInstitutionRiskDetailMetricVo copyMetadata() {
        TechRiskInstitutionRiskDetailMetricVo copy = new TechRiskInstitutionRiskDetailMetricVo();
        copy.modelMetricId = modelMetricId; copy.metricCode = metricCode; copy.metricName = metricName;
        copy.dataType = dataType; copy.parentCategoryName = parentCategoryName;
        copy.parentCategorySortNo = parentCategorySortNo; copy.categoryName = categoryName;
        copy.categorySortNo = categorySortNo; copy.sortNo = sortNo; copy.resultType = resultType;
        copy.displayUnit = displayUnit; copy.calcDesc = calcDesc;
        copy.complianceRequirement = complianceRequirement; copy.complianceValue = complianceValue;
        copy.enumOptions = enumOptions;
        return copy;
    }
}
