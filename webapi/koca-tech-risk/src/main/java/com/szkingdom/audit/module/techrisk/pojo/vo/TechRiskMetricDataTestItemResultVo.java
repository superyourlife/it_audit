package com.szkingdom.audit.module.techrisk.pojo.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/** 批量指标真实数据测试单项结果。 */
@Data
@ApiModel("批量指标真实数据测试单项结果")
public class TechRiskMetricDataTestItemResultVo {
    @ApiModelProperty("指标主键") private String metricId;
    @ApiModelProperty("指标代码") private String metricCode;
    @ApiModelProperty("指标名称") private String metricName;
    @ApiModelProperty("指标数据类型") private String dataType;
    @ApiModelProperty("本次真实数据值") private String rawValue;
    @ApiModelProperty("本次真实数据值说明") private String valueDescription;
    @ApiModelProperty("验证状态") private String verifyStatus;
    @ApiModelProperty("更新后的乐观锁版本") private Integer revision;
    @ApiModelProperty("是否测试通过") private boolean success;
    @ApiModelProperty("失败原因") private String errorMessage;
    @ApiModelProperty("评分与统计用途的独立取值结果")
    private List<TechRiskMetricDataTestPurposeResultVo> purposeResults;
}
