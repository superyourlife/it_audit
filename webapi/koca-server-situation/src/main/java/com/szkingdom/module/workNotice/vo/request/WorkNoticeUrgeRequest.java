package com.szkingdom.module.workNotice.vo.request;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class WorkNoticeUrgeRequest {

    // 通知ID
    private String noticeId;
    // 催办机构代码列表，为空时催办该通知下全部机构
    private List<String> orgCodes = new ArrayList<>();
    //报送年份
    private String reportYear;
}
