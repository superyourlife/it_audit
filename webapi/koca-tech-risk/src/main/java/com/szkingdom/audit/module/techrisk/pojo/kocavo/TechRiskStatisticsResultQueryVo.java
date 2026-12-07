package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;

/** 查询批次汇总结果快照入参。 */
@Data @ApiModel("查询批次汇总结果快照入参")
public class TechRiskStatisticsResultQueryVo {
    @NotBlank @ApiModelProperty("批次主键") private String batchId;
    @NotBlank @ApiModelProperty("批次汇总策略快照主键") private String strategyId;
    @NotBlank @ApiModelProperty("批次汇总分组快照主键") private String groupId;
}
