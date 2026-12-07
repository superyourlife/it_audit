package com.szkingdom.module.warningnotice.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WarningNoticeOrg {

    private String tenantId;
    private String orgCode;
    private String orgName;
    private String orgType;

    /**
     * 标签/分组名称，来自 TSGZ_ORG_TAG_REL.org_tag。
     */
    private String orgTag;

    /**
     * 上级机构编码，来自 koca_org_info_base.parent_org。
     */
    private String parentOrg;
    private String regionCode;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    private String socialCode;//统一社会信用代码
}
