package com.szkingdom.module.warnNotice.vo;

import lombok.Data;

@Data
public class WarnNoticeTypeSummaryVo {

    private String noticeType;
    /** 全部数量。 */
    private Integer typeCount;
    /** 待处理、已逾期、被驳回之和。 */
    private Integer todoCount;
}
