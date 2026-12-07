package com.szkingdom.module.workNotice.vo.request;

import com.szkingdom.koca.core.protocol.page.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class WorkNoticeOrgPageRequest extends PageParam {

    // 通知ID
    private String noticeId;
    // 机构名称
    private String orgName;
    // 机构类型
    private String orgType;
}
