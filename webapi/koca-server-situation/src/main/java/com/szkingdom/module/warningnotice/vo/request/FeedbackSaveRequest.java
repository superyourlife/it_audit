package com.szkingdom.module.warningnotice.vo.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.szkingdom.module.warningnotice.model.WarningNoticeAttachment;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class FeedbackSaveRequest {

    private String receiptId;
    private String feedbackId;
    private String orgCode;
    private String activityId;
    private String disposeConclusion;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime finishTime;
    private String contactName;
    private String contactPhone;
    private String feedbackContent;
    private List<WarningNoticeAttachment> attachments = new ArrayList<>();
}
