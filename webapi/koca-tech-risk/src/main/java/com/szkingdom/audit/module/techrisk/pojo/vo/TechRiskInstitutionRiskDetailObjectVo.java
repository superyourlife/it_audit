/*
 * <p>文件名称: TechRiskInstitutionRiskDetailObjectVo.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import lombok.Data;

/** 机构风险详情：批次内成功机构的快照（同时作为机构下拉选项）。 */
@Data
public class TechRiskInstitutionRiskDetailObjectVo {
    /** 批次对象主键。 */
    private String runObjectId;
    /** 机构对象主键。 */
    private String objectId;
    private String objectCode;
    private String objectName;
    /** 机构类型（对象分类叶子）主键与快照名称。 */
    private String institutionTypeId;
    private String institutionTypeName;
    /** 执行时固化的证监局。 */
    private String regionCode;
    private String regionName;
}
