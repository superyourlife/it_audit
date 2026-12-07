/*
 * <p>文件名称: TechRiskRatingSegmentAddVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Data
@ApiModel("新增科技风险评级分段入参")
public class TechRiskRatingSegmentAddVo {

    @NotBlank(message = "评级标准主键不能为空")
    @ApiModelProperty(value = "评级标准主键", required = true)
    private String standardId;

    @NotBlank(message = "评级名称不能为空")
    @Size(max = 30, message = "评级名称不能超过30个字符")
    @ApiModelProperty(value = "评级名称", required = true)
    private String gradeName;

    @Digits(integer = 14, fraction = 4, message = "分数下限最多14位整数和4位小数")
    @ApiModelProperty("分数下限；空值表示负无穷（-∞），且下限必须不包含")
    private BigDecimal lowerScore;

    @NotNull(message = "下限包含标志不能为空")
    @ApiModelProperty(value = "下限是否包含", required = true)
    private Boolean lowerInclusive;

    @Digits(integer = 14, fraction = 4, message = "分数上限最多14位整数和4位小数")
    @ApiModelProperty("分数上限；空值表示正无穷（+∞），且上限必须不包含")
    private BigDecimal upperScore;

    @NotNull(message = "上限包含标志不能为空")
    @ApiModelProperty(value = "上限是否包含", required = true)
    private Boolean upperInclusive;

    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "评级颜色必须为六位十六进制色值")
    @ApiModelProperty("评级展示颜色，如 #D93026")
    private String colorValue;

}
