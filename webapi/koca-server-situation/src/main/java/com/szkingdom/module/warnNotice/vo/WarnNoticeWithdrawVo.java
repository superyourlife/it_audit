package com.szkingdom.module.warnNotice.vo;

import lombok.Data;

/** 撤回前的影响范围 */
@Data
public class WarnNoticeWithdrawVo {

    /** 连带撤回的后续通报数。 */
    private int childCount;
    /** 受影响的机构数，已反馈的机构数。 */
    private int orgCount;
    private int feedbackCount;
}
