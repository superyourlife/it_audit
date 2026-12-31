package com.szkingdom.module.warnNotice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/** 下发单位审核机构反馈 */
@Data
public class WarnNoticeReviewDto {

    private String noticeId;
    @Schema(description = "要审核的机构回执，可多选")
    private List<String> receiptIds = new ArrayList<>();
    @Schema(description = "PASS/REJECT")
    private String auditResult;
    private String auditOpinion;
    @Schema(description = "审核意见发送给：KJS、ZJJ_辖区，仅审核通过时可选")
    private List<String> receivers = new ArrayList<>();
}
