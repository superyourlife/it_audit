/*
 * <p>文件名称: TechRiskOrganizationSourceItem.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import lombok.Data;

/** 机构主数据转换为科技风险对象同步数据前的查询结果。 */
@Data
public class TechRiskOrganizationSourceItem {

    private String orgCode;
    private String orgName;
    private String orgFullName;
    private String categoryName;
    private String regionName;
}
