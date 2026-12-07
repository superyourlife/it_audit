/*
 * <p>文件名称: TechRiskTimeStrategyAddVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import jakarta.validation.constraints.*;

@Data
@ApiModel("新增科技风险时间策略入参")
public class TechRiskTimeStrategyAddVo {

    @NotBlank(message = "领域主键不能为空")
    @ApiModelProperty(value = "领域主键", required = true)
    private String domainId;

    @NotBlank(message = "策略名称不能为空")
    @Size(max = 100, message = "策略名称不能超过100个字符")
    @ApiModelProperty(value = "策略名称", required = true)
    private String strategyName;

    @NotBlank(message = "策略类型不能为空")
    @Pattern(regexp = "FIXED|DYNAMIC", message = "策略类型只能是FIXED或DYNAMIC")
    @ApiModelProperty(value = "策略类型：FIXED、DYNAMIC", required = true)
    private String strategyType;

    @Size(max = 500, message = "策略说明不能超过500个字符")
    @ApiModelProperty("策略说明")
    private String strategyDesc;

    @Pattern(regexp = "RANGE|POINT", message = "固定日期模式只能是RANGE或POINT")
    @ApiModelProperty("固定日期模式：RANGE、POINT")
    private String fixedMode;

    @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}",
        message = "开始时间格式必须为yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("时间范围开始时间，精确到秒")
    private String startTime;

    @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}",
        message = "结束时间格式必须为yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("时间范围结束时间，精确到秒")
    private String endTime;

    @Pattern(regexp = "\\d{4}(?:-\\d{2}(?:-\\d{2})?)?",
        message = "固定时间点格式必须为yyyy、yyyy-MM或yyyy-MM-dd")
    @ApiModelProperty("固定时间点：年、年月或日期")
    private String timePoint;

    @Size(max = 100, message = "Handler Bean Code不能超过100个字符")
    @Pattern(regexp = "[A-Za-z][A-Za-z0-9_.-]*", message = "Handler Bean Code格式不合法")
    @ApiModelProperty("动态计算处理类 Spring Bean Code")
    private String handlerCode;

    @NotNull(message = "排序号不能为空")
    @Min(value = 0, message = "排序号不能小于0")
    @ApiModelProperty(value = "排序号，数字越小越靠前", required = true)
    private Integer sortNo;

    @Pattern(regexp = "[01]", message = "状态只能是0或1")
    @ApiModelProperty("状态：1启用，0停用")
    private String state;

    @AssertTrue(message = "时间策略配置与策略类型不匹配")
    @ApiModelProperty(hidden = true)
    public boolean isConfigurationComplete() {
        if ("DYNAMIC".equals(strategyType)) {
            return handlerCode != null && !handlerCode.trim().isEmpty();
        }
        if ("FIXED".equals(strategyType) && "RANGE".equals(fixedMode)) {
            return startTime != null && !startTime.trim().isEmpty()
                && endTime != null && !endTime.trim().isEmpty();
        }
        if ("FIXED".equals(strategyType) && "POINT".equals(fixedMode)) {
            return timePoint != null && !timePoint.trim().isEmpty();
        }
        return false;
    }

}
