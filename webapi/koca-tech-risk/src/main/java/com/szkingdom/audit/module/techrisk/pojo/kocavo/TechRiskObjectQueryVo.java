/*
 * <p>文件名称: TechRiskObjectQueryVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import jakarta.validation.constraints.Pattern;

@Data
@ApiModel("科技风险对象查询入参")
public class TechRiskObjectQueryVo {

    @ApiModelProperty("领域主键")
    private String domainId;

    @ApiModelProperty("对象分类主键")
    private String categoryId;

    @ApiModelProperty("关键词")
    private String keyword;

    @ApiModelProperty("状态")
    @Pattern(regexp = "[01]", message = "状态只能是0或1")
    private String state;

}
