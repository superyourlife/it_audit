/*
 * <p>文件名称: TechRiskMetricMutationResultVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Collections;
import java.util.List;

/** 指标修改或作废的结构化执行结果。 */
@Data
@ApiModel("科技风险指标修改结果")
public class TechRiskMetricMutationResultVo {
    @ApiModelProperty("是否已完成修改") private boolean changed;
    @ApiModelProperty("是否需要客户确认") private boolean confirmationRequired;
    @ApiModelProperty("受影响激活模型版本")
    private List<TechRiskMetricImpactVo> impacts = Collections.emptyList();

    /** 创建已执行结果。 */
    public static TechRiskMetricMutationResultVo changed() {
        TechRiskMetricMutationResultVo result = new TechRiskMetricMutationResultVo();
        result.changed = true;
        return result;
    }

    /** 创建需要客户确认且未执行写入的结果。 */
    public static TechRiskMetricMutationResultVo confirmation(
        List<TechRiskMetricImpactVo> impacts) {
        TechRiskMetricMutationResultVo result = new TechRiskMetricMutationResultVo();
        result.confirmationRequired = true;
        result.impacts = impacts == null ? Collections.emptyList() : impacts;
        return result;
    }
}
