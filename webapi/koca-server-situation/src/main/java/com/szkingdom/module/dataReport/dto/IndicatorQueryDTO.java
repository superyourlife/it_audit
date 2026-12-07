package com.szkingdom.module.dataReport.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class IndicatorQueryDTO {

    @Schema(description = "指标等级（1=一级，2=二级...）")
    private String indicatorLevel;

    @Schema(description = "更新频率（定期、变更、混合）；单值参数保持兼容")
    private String updateFrequency;

    @Schema(description = "指标层级集合；优先于单值参数")
    private List<String> indicatorLevels;

    @Schema(description = "更新频率集合（定期、变更、混合）；优先于单值参数")
    private List<String> updateFrequencies;
}
