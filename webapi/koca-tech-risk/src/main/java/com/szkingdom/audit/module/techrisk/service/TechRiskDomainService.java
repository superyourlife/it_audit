/*
 * <p>文件名称: TechRiskDomainService.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskDomainAddVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskDomainDelVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskDomainModifyVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskDomainQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskDomainVo;

import java.util.List;

/** 科技风险评价领域服务。 */
public interface TechRiskDomainService {

    List<TechRiskDomainVo> query(TechRiskDomainQueryVo queryVo);

    TechRiskDomainVo queryById(String id);

    String add(TechRiskDomainAddVo addVo);

    void modify(TechRiskDomainModifyVo modifyVo);

    void remove(TechRiskDomainDelVo delVo);

    void updateDefaultTimeStrategy(String domainId, String strategyId);
}
