package com.szkingdom.module.dataReport.vo.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "可报送版本列表Vo对象")
public class ReportVersionVo {

    @Schema(description = "通知id")
    private String noticeId;

    @Schema(description = "通知标题")
    private String noticeTitle;


}