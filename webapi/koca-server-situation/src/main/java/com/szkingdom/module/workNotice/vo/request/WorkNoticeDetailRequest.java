package com.szkingdom.module.workNotice.vo.request;

import lombok.Data;

@Data
public class WorkNoticeDetailRequest {

    // 通知ID
    private String noticeId;
    // 机构代码，机构端查看详情时使用
    private String orgCode;
}
