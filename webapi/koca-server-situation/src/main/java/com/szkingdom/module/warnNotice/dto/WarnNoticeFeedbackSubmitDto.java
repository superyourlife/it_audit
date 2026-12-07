package com.szkingdom.module.warnNotice.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class WarnNoticeFeedbackSubmitDto {

    private String noticeId;
    private String receiptId;
    private String orgCode;
    private String disposeConclusion;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime finishTime;
    private String contactName;
    private String contactPhone;
    private String feedbackContent;
    private List<WarnNoticeAttachmentDto> attachments = new ArrayList<>();
}
