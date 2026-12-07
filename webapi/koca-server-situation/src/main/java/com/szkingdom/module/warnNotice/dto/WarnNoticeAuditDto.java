package com.szkingdom.module.warnNotice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "审核操作对象")
public class WarnNoticeAuditDto {

    @Schema(description = "通知ID")
    private String noticeId;
    @Schema(description = "机构代码")
    private String orgCode;
    @Schema(description = "审核结果")
    private String auditResult;
    @Schema(description = "审核意见")
    private String auditOpinion;

}
