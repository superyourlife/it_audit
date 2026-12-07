package com.szkingdom.module.dataReport.vo.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "填报方式")
public class ReportModelVo {

    @Schema(description = "机构代码")
    private String orgCode;

    @Schema(description = "是否独立填报，Y-独立填报，N-合并填报")
    private String isSelf;


}