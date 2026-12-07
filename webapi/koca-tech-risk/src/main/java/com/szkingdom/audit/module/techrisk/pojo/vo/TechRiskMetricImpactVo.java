/*
 * <p>文件名称: TechRiskMetricImpactVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/** 激活模型版本受指标失效影响的明细。 */
@Data
@ApiModel("科技风险指标失效影响")
public class TechRiskMetricImpactVo {
    @ApiModelProperty("模型主键") private String modelId;
    @ApiModelProperty("模型名称") private String modelName;
    @ApiModelProperty("模型编码") private String modelCode;
    @ApiModelProperty("激活版本主键") private String versionId;
    @ApiModelProperty("激活版本号") private String versionNo;
    @ApiModelProperty("激活版本名称") private String versionName;
    @ApiModelProperty("受影响指标主键") private String metricId;
    @ApiModelProperty("受影响指标编码") private String metricCode;
    @ApiModelProperty("受影响指标名称") private String metricName;
}
