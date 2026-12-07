package com.szkingdom.module.warnNotice.vo;

import lombok.Data;

@Data
public class WarnNoticeTypeSummaryVo {

    // 通报类型
    private String noticeType;
    // 当前类型数量
    private Integer typeCount;
    // 当前条件下通报总数
    private Integer totalCount;
}
