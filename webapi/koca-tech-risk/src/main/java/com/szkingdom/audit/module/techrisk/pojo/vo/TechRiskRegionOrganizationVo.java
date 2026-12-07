package com.szkingdom.audit.module.techrisk.pojo.vo;

import lombok.Data;

/** 证监局名称到可信机构编码的主档候选项。 */
@Data
public class TechRiskRegionOrganizationVo {
    private String orgCode;
    private String orgName;
}
