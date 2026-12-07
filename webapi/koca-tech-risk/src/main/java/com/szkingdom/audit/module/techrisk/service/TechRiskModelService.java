/*
 * <p>文件名称: TechRiskModelService.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskModel;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskModelAddVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskModelQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskModelListVo;

import java.util.List;

/** 科技风险模型服务。 */
public interface TechRiskModelService {
    /** 查询当前租户模型。 */
    List<TechRiskModelListVo> query(TechRiskModelQueryVo queryVo);
    /** 新增模型并创建初始草稿。 */
    String add(TechRiskModelAddVo addVo);
    /** 按可信租户上下文查询启用模型。 */
    TechRiskModel queryActiveById(String tenantId, String modelId);
}
