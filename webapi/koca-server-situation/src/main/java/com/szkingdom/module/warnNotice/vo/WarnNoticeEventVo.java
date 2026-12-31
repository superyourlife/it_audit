package com.szkingdom.module.warnNotice.vo;

import lombok.Data;

import java.time.LocalDateTime;

/** 反馈流水 */
@Data
public class WarnNoticeEventVo {

    /** SUBMIT-提交 RESUBMIT-驳回后重新提交 PASS-审核通过 REJECT-驳回 */
    private String type;
    private String actor;
    private String opinion;
    /** 提交时的完整内容。 */
    private String content;
    private LocalDateTime eventTime;
}
