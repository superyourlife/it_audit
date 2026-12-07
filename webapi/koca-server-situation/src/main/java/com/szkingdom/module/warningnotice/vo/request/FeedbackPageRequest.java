package com.szkingdom.module.warningnotice.vo.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.szkingdom.koca.core.protocol.page.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
public class FeedbackPageRequest extends PageParam {

    private String tenantId;
    private String keyword;
    private String noticeType;
    private String urgencyLevel;
    private String feedbackStatus;
    private String auditStatus;
    private String orgCode;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
}
