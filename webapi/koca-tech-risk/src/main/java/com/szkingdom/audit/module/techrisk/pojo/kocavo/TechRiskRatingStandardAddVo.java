/*
 * <p>文件名称: TechRiskRatingStandardAddVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskRatingSegment;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

@Data
@ApiModel("新增科技风险评级标准入参")
public class TechRiskRatingStandardAddVo {

    @NotBlank(message = "领域主键不能为空")
    @ApiModelProperty(value = "领域主键", required = true)
    private String domainId;

    @NotBlank(message = "评级标准名称不能为空")
    @Size(max = 100, message = "评级标准名称不能超过100个字符")
    @ApiModelProperty(value = "评级标准名称", required = true)
    private String standardName;

    @Size(max = 500, message = "评级标准说明不能超过500个字符")
    @ApiModelProperty("评级标准说明")
    private String standardDesc;

    @Valid
    @NotEmpty(message = "评级分段不能为空")
    @ApiModelProperty(value = "评级分段", required = true)
    private List<TechRiskRatingSegment> segments;

    @Pattern(regexp = "[01]", message = "状态只能是0或1")
    @ApiModelProperty("状态：1启用，0停用")
    private String state;

}
