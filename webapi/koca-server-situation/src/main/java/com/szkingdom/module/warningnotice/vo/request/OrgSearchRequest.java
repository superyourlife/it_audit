package com.szkingdom.module.warningnotice.vo.request;

import com.szkingdom.koca.core.protocol.page.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class OrgSearchRequest extends PageParam {

    private String tenantId;
    private String keyword;
    private String orgType;
    private String idIssAgcy;//所属辖区
    private String hxOrg;//检索核心机构
}
