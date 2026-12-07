package com.szkingdom.module.warningnotice.vo.response;

import lombok.Data;

@Data
public class NoticeSummaryVo {

    private Integer total = 0;
    private Integer completed = 0;
    private Integer pendingFeedback = 0;
    private Integer pendingAudit = 0;
    private Integer overdue = 0;
}
