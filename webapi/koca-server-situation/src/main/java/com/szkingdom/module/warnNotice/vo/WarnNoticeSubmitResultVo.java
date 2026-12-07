package com.szkingdom.module.warnNotice.vo;

import lombok.Data;

@Data
public class WarnNoticeSubmitResultVo {

    private String noticeId;
    private String noticeNo;
    private String noticeStatus;
    private Integer targetOrgCount;
}
