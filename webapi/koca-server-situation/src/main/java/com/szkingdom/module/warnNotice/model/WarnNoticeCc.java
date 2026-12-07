package com.szkingdom.module.warnNotice.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WarnNoticeCc {

    private String ccId;
    private String noticeId;
    private String ccTargetCode;
    private LocalDateTime createdAt;
}
