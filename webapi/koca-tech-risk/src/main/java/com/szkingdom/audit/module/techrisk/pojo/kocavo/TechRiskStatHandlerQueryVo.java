/*
 * <p>文件名称: TechRiskStatHandlerQueryVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 统计指标处理器目录的远程筛选入参。 */
@Data
@ApiModel("科技风险统计指标处理器查询入参")
public class TechRiskStatHandlerQueryVo {

    @NotBlank(message = "领域主键不能为空")
    @ApiModelProperty(value = "领域主键", required = true)
    private String domainId;

    @Size(max = 100, message = "统计处理器筛选关键词不能超过100个字符")
    @ApiModelProperty("关键词，匹配处理器名称或 Bean Code")
    private String keyword;

    @Min(value = 1, message = "查询数量不能小于1")
    @Max(value = 10, message = "每次最多查询10个统计处理器")
    @ApiModelProperty("返回数量，最大为10")
    private Integer limit = 10;
}
