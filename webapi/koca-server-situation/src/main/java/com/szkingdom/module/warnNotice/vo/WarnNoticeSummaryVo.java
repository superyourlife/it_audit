package com.szkingdom.module.warnNotice.vo;

import lombok.Data;

@Data
public class WarnNoticeSummaryVo {

    private int totalCount;
    private int unreadCount;
    private int pendingCount;
    private int overdueCount;
    private int rejectCount;
    private int reviewCount;
    private int doneCount;
    private int archivedCount;
}
