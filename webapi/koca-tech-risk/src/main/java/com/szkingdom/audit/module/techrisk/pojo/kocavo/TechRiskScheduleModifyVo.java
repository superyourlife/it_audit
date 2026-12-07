/*
 * <p>文件名称: TechRiskScheduleModifyVo.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
/** 修改科技风险定时任务入参。 */
@Data @EqualsAndHashCode(callSuper=true) @ApiModel("修改科技风险定时任务入参")
public class TechRiskScheduleModifyVo extends TechRiskScheduleSaveVo {
    @NotBlank @ApiModelProperty("任务主键") private String id;
    @NotNull @ApiModelProperty("乐观锁版本") private Integer revision;
}
