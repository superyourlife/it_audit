/*
 * <p>文件名称: TechRiskSummaryStrategyQueryVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/** 查询科技风险汇总策略的强类型入参。 */
@Data
@ApiModel("科技风险汇总策略查询入参")
public class TechRiskSummaryStrategyQueryVo {

    @ApiModelProperty("模型所属领域主键；查询结果同时包含通用策略")
    private String domainId;

    @ApiModelProperty("名称或说明关键词")
    private String keyword;

    @Pattern(regexp = "[01]", message = "状态只能是0或1")
    @ApiModelProperty("状态：1启用，0停用")
    private String state;
}
