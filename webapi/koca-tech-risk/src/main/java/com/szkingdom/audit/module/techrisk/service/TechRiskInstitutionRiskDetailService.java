/*
 * <p>文件名称: TechRiskInstitutionRiskDetailService.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskInstitutionRiskDetailQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskInstitutionRiskDetailVo;

/** 机构风险详情（指标 × 结果的原始值统计视图）。 */
public interface TechRiskInstitutionRiskDetailService {

    /**
     * 查询机构风险详情。
     *
     * @param vo 批次、统计大类、机构类型、证监局、机构等筛选条件
     * @return 按当前用户可见范围裁剪后的统计结果
     */
    TechRiskInstitutionRiskDetailVo query(TechRiskInstitutionRiskDetailQueryVo vo);
}
