package com.szkingdom.module.warnNotice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 科技司审核通报 */
@Data
public class WarnNoticeAuditDto {

    private String noticeId;
    @Schema(description = "PASS/REJECT")
    private String auditResult;
    private String auditOpinion;
}
