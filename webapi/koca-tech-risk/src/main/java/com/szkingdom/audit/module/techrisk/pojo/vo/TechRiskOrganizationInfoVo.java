package com.szkingdom.audit.module.techrisk.pojo.vo;

import lombok.Data;

/** 当前登录用户对应的可信组织主档信息。 */
@Data
public class TechRiskOrganizationInfoVo {
    private String orgCode;
    private String orgName;
}
