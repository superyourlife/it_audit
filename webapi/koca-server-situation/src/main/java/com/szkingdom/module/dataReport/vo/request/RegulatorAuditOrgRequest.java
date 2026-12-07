package com.szkingdom.module.dataReport.vo.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "监管端审核机构参数")
public class RegulatorAuditOrgRequest {

    @Schema(description = "版本类型：NOTICE-通知任务，REALTIME-实时更新")
    private String versionType;

    @Schema(description = "通知id，通知任务审核时必填(实时更新除外)")
    private String noticeId;

    @Schema(description = "报送年度")
    private String reportYear;

    @Schema(
            description = "机构代码"
    )
    private String orgCode;

    @Schema(description = "版本号，监管端审核时必填")
    private String reportVersion;
}
