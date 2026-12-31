package com.szkingdom.module.warnNotice.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WarnNoticeCc {

    private String ccId;
    private String noticeId;
    /** 抄送单位：KJS、ZJJ_辖区或机构编码。 */
    private String targetCode;
    private String targetName;
    private String audience;
    private LocalDateTime createdAt;
}
