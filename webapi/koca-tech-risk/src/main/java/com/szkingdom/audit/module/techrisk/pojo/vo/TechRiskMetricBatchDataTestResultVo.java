package com.szkingdom.audit.module.techrisk.pojo.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/** 指标真实数据批量测试结果。 */
@Data
@ApiModel("科技风险指标真实数据批量测试结果")
public class TechRiskMetricBatchDataTestResultVo {
    @ApiModelProperty("逐项测试结果")
    private List<TechRiskMetricDataTestItemResultVo> results;
}
