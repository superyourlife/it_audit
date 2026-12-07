/*
 * <p>文件名称: TechRiskInstitutionRiskDetailOptionVo.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import lombok.Data;

/** 机构风险详情筛选项（机构类型、证监局）。 */
@Data
public class TechRiskInstitutionRiskDetailOptionVo {
    private String id;
    /** 展示名称；机构类型为完整路径。 */
    private String name;
    /** 上级主键，仅机构类型使用。 */
    private String parentId;

    /** 创建筛选项。 */
    public static TechRiskInstitutionRiskDetailOptionVo of(String id, String name, String parentId) {
        TechRiskInstitutionRiskDetailOptionVo option = new TechRiskInstitutionRiskDetailOptionVo();
        option.id = id;
        option.name = name;
        option.parentId = parentId;
        return option;
    }
}
