/*
 * <p>文件名称: TechRiskMetricQueryVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.util.List;

@Data
@ApiModel("科技风险指标查询入参")
public class TechRiskMetricQueryVo implements TechRiskMetricQuery {

    @ApiModelProperty("所属领域主键")
    private String domainId;

    @ApiModelProperty("指标类型主键")
    private String typeId;

    @ApiModelProperty("指标类型主键集合，包含选中分类及其后代")
    private List<String> typeIds;

    @ApiModelProperty("关键词，匹配指标名称或编码")
    private String keyword;

    @ApiModelProperty("状态：1启用，0停用")
    private String state;

    @ApiModelProperty("验证状态：PENDING待验证、NORMAL正常")
    private String verifyStatus;

    @Min(value = 1, message = "指标用途查询条件不合法")
    @Max(value = 2, message = "指标用途查询条件不合法")
    @ApiModelProperty("用途能力位：1参与评分、2参与统计")
    private Integer usageMask;

}
