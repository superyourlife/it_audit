package com.szkingdom.module.warnNotice.dto;

import com.szkingdom.koca.core.protocol.page.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class WarnNoticeOrgSearchDto extends PageParam {

    private String keyword;
    private String orgType;
    private String roleType;
    private String idIssAgcy;
}
