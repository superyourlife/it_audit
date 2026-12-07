/*
 * <p>文件名称: TechRiskModelQueryVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/** 模型列表查询条件。 */
@Data
@ApiModel("科技风险模型查询条件")
public class TechRiskModelQueryVo {
    @ApiModelProperty("模型主键") private String modelId;
    @ApiModelProperty("领域主键") private String domainId;
    @ApiModelProperty("模型名称或编码") private String keyword;
    @ApiModelProperty("版本状态：ALL、DRAFT、ACTIVE") private String state;
}
