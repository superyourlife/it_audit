/*
 * <p>文件名称: TechRiskMetricValueVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/** 客户指标原始值。 */
@Data
@ApiModel("科技风险指标值")
public class TechRiskMetricValueVo {
    @ApiModelProperty("对象主键") private String objectId;
    @ApiModelProperty("指标编码") private String metricCode;
    @ApiModelProperty("指标数据类型") private String dataType;
    @ApiModelProperty("原始值，空值用null") private String rawValue;
    /** 单机构详情的最小记录值，独立于汇总原始值。 */
    private String singleValue;
    @ApiModelProperty("Java处理器取得的原始明细") private List<String> rawValues;
    @ApiModelProperty("指标取值说明") private String valueDescription;
}
