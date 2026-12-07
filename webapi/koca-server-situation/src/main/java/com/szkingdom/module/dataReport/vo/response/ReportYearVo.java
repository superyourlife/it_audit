package com.szkingdom.module.dataReport.vo.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "报送年度本信息Vo对象")
public class ReportYearVo {

    @Schema(description = "报送年度")
    private String reportYear;


}