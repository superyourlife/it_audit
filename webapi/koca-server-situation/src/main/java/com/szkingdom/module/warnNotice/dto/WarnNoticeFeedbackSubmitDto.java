package com.szkingdom.module.warnNotice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** 机构反馈：常规反馈和在线表单一起保存、提交。完成时间、联系人、联系电话由后端按提交账号填写 */
@Data
public class WarnNoticeFeedbackSubmitDto {

    private String receiptId;
    private Integer revision;
    private String disposeConclusion;
    @Schema(description = "处置情况")
    private String feedbackContent;
    @Schema(description = "重保零报告异常时：当事机构、应急联系人及联系方式")
    private String incidentContact;
    @Schema(description = "重保零报告异常时：事件发生时间、地点")
    private String incidentTimePlace;
    @Schema(description = "重保零报告异常时：事件简要经过")
    private String incidentSummary;
    @Schema(description = "在线表单明细")
    private List<Map<String, Object>> rows;
    private List<WarnNoticeAttachmentDto> attachments = new ArrayList<>();
}
