/*
 * <p>文件名称: TechRiskScheduleToggleVo.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
/** 启停科技风险定时任务入参。 */
@Data @ApiModel("启停科技风险定时任务入参")
public class TechRiskScheduleToggleVo {
    @NotBlank @ApiModelProperty("任务主键") private String id;
    @NotNull @ApiModelProperty("是否启用") private Boolean enabled;
    @ApiModelProperty("乐观锁版本，可选，缺省时以服务端当前版本为准") private Integer revision;
}
