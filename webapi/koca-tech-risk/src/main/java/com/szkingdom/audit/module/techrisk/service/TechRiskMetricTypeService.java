/*
 * <p>文件名称: TechRiskMetricTypeService.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricTypeAddVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricTypeDelVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricTypeModifyVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricTypeQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricTypeSortVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricTypeVo;

import java.util.List;

/** 科技风险指标分类服务。 */
public interface TechRiskMetricTypeService {

    List<TechRiskMetricTypeVo> query(TechRiskMetricTypeQueryVo queryVo);

    TechRiskMetricTypeVo queryById(String id);

    String add(TechRiskMetricTypeAddVo addVo);

    void modify(TechRiskMetricTypeModifyVo modifyVo);

    void sort(TechRiskMetricTypeSortVo sortVo);

    void remove(TechRiskMetricTypeDelVo delVo);
}
