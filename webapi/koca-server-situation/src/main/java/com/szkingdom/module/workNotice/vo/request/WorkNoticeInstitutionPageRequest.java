package com.szkingdom.module.workNotice.vo.request;

import com.szkingdom.koca.core.protocol.page.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class WorkNoticeInstitutionPageRequest extends PageParam {

    // 机构代码
    private String orgCode;
    // 报送年度
    private String reportYear;
    // 通知类型
    private String noticeType;
    // 通知状态
    private String noticeStatus;
    // 关键字
    private String keyword;
    // 阅读状态：READ-已读，UNREAD-未读
    private String readStatus;
}
