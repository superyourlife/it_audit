/*
 * <p>文件名称: TechRiskScheduleQueryVo.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import jakarta.validation.constraints.Pattern;
/** 查询科技风险定时任务入参。 */
@Data @ApiModel("查询科技风险定时任务入参")
public class TechRiskScheduleQueryVo {
    @ApiModelProperty("模型主键") private String modelId;
    @ApiModelProperty("任务名称关键词") private String keyword;
    @Pattern(regexp="[01]") @ApiModelProperty("启用标记") private String enabledFlag;
}
