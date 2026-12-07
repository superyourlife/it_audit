package com.szkingdom.module.warningnotice.vo.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.szkingdom.module.warningnotice.model.WarningNoticeAttachment;
import com.szkingdom.module.warningnotice.model.WarningNoticeOrg;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class NoticeSaveRequest {

    private String noticeId;
    private String title;
    private String noticeType;
    private String urgencyLevel;
    private String feedbackRequired;
    private String longTermFlag;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deadlineTime;
    private String ccTargets;
    private String importantFlag;
    private String remindNodes;
    private String customRemindType;
    private Integer customRemindValue;
    private String customRemindUnit;
    private String customRemindContent;
    private String content;
    private String publishOrg;
    private List<WarningNoticeOrg> targetOrgs = new ArrayList<>();
    private List<WarningNoticeAttachment> attachments = new ArrayList<>();
}
