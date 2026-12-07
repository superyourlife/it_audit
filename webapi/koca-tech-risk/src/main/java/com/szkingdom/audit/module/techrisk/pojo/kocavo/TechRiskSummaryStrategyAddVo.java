/*
 * <p>文件名称: TechRiskSummaryStrategyAddVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 新增科技风险汇总策略的强类型入参。 */
@Data
@ApiModel("新增科技风险汇总策略入参")
public class TechRiskSummaryStrategyAddVo {

    @Size(max = 64, message = "领域主键不能超过64个字符")
    @ApiModelProperty("所属领域主键；为空表示通用策略")
    private String domainId;

    @NotBlank(message = "汇总策略名称不能为空")
    @Size(max = 100, message = "汇总策略名称不能超过100个字符")
    @ApiModelProperty(value = "汇总策略名称", required = true)
    private String strategyName;

    @Size(max = 500, message = "汇总策略说明不能超过500个字符")
    @ApiModelProperty("汇总策略说明")
    private String strategyDesc;

    @NotBlank(message = "汇总策略Handler Bean Code不能为空")
    @Size(max = 100, message = "Handler Bean Code不能超过100个字符")
    @Pattern(regexp = "[A-Za-z][A-Za-z0-9_.-]*", message = "Handler Bean Code格式不合法")
    @ApiModelProperty(value = "汇总策略处理类Spring Bean Code", required = true)
    private String handlerCode;

    @NotNull(message = "排序号不能为空")
    @Min(value = 0, message = "排序号不能小于0")
    @ApiModelProperty(value = "排序号，数字越小越靠前", required = true)
    private Integer sortNo;

    @Pattern(regexp = "[01]", message = "状态只能是0或1")
    @ApiModelProperty("状态：1启用，0停用")
    private String state;
}
