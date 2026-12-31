package com.szkingdom.module.warnNotice.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WarnNoticeCcVo {

    private String targetCode;
    private String targetName;
    private LocalDateTime readTime;
    private String readUserName;
    private String readUserPhone;
}
