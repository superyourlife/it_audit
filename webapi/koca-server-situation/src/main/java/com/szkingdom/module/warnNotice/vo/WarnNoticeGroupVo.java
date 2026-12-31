package com.szkingdom.module.warnNotice.vo;

import com.szkingdom.module.warnNotice.dto.WarnNoticeOrgDto;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/** 系统默认的机构分组。 */
@Data
@AllArgsConstructor
public class WarnNoticeGroupVo {

    private String groupName;
    private List<WarnNoticeOrgDto> orgs;
}
