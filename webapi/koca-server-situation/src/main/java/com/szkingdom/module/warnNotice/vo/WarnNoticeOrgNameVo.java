package com.szkingdom.module.warnNotice.vo;

import lombok.Data;

@Data
public class WarnNoticeOrgNameVo {

    private String orgCode;
    private String orgName;
    private String orgFullName;
    private String orgType;
    private String csrcRegionName;
    /** 机构类型的上级，HXJG 为核心机构（会管单位）。 */
    private String parentType;
}
