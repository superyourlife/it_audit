package com.szkingdom.module.dataReport.vo.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class IndicatorInfoVo {

    @Schema(description = "指标代码")
    private String indicatorCode;

    @Schema(description = "指标名称")
    private String indicatorName;

    @Schema(description = "更新频率（实时/日/周/月/季度/年）")
    private String updateFrequency;

    @Schema(description = "指标值")
    private String indicatorValue;

    @com.fasterxml.jackson.annotation.JsonIgnore
    private String reportVersion;
}