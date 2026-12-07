package com.szkingdom.module.dataReport.vo.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(name = "ReportFormQuery", description = "可报送表单查询对象")
public class ReportFormQuery {

    @Schema(description = "通知id")
    private String noticeId;



}
