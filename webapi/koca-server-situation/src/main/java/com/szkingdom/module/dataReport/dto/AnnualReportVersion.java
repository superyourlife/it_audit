package com.szkingdom.module.dataReport.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class AnnualReportVersion {

    @Schema(description = "表单代码")
    private String categoryCode;

    @Schema(description = "版本号")
    private String reportVersion;
}