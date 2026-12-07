package com.szkingdom.audit.module.techrisk.pojo.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/** 工作台行业指标：一个批次、一个ALL分组的持久化结果，不现场重算。 */
@Data
public class TechRiskWorkbenchIndicatorsVo {
    private String batchId;
    private String strategyId;
    private String groupId;
    private Date generatedAt;
    private List<Metric> metrics = new ArrayList<>();

    @Data
    @EqualsAndHashCode(callSuper = true)
    public static class Metric extends TechRiskStatisticsMetricVo {
        /** 服务端按结果精度格式化，避免浏览器Number丢失大数精度。 */
        private String displayValue;
    }
}
