package com.szkingdom.module.warnNotice.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WarnNoticeRemindVo {

    private String remindId;
    private String noticeId;
    private String receiptId;
    private String noticeNo;
    private String title;
    private String remindType;
    private LocalDateTime deadlineTime;
    private LocalDateTime createdAt;
}
