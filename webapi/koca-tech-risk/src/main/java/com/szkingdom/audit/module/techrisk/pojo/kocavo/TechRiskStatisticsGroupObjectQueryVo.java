package com.szkingdom.audit.module.techrisk.pojo.kocavo;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
/** 汇总分组对象选项查询入参。 */
@Data
public class TechRiskStatisticsGroupObjectQueryVo {
    @NotBlank private String batchId;
    @NotBlank private String strategyId;
    @NotBlank private String groupId;
}
