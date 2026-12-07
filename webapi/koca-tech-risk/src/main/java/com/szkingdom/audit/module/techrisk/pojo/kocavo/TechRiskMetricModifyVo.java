/*
 * <p>文件名称: TechRiskMetricModifyVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("修改科技风险指标入参")
public class TechRiskMetricModifyVo extends TechRiskMetricAddVo {

    @NotBlank(message = "指标主键不能为空")
    @ApiModelProperty(value = "指标主键", required = true)
    private String id;

    @NotNull(message = "乐观锁版本不能为空")
    @ApiModelProperty(value = "乐观锁版本", required = true)
    private Integer revision;

    @ApiModelProperty("存在激活模型影响时是否强制修改")
    private Boolean force;

    /** 是否已获得客户对本次高影响修改的明确确认。 */
    public boolean isForced() {
        return Boolean.TRUE.equals(force);
    }

}
