/*
 * <p>文件名称: TechRiskOverallRiskService.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskOverallRiskQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskOverallRiskVo;

/** 整体风险情况（行业关键指标）：按任意筛选范围重算批次统计结果。 */
public interface TechRiskOverallRiskService {

    /**
     * 查询整体风险情况。
     *
     * @param vo 批次、证监局、机构类型、机构筛选条件
     * @return 按当前用户可见范围裁剪并按筛选范围重算的结果
     */
    TechRiskOverallRiskVo query(TechRiskOverallRiskQueryVo vo);
}
