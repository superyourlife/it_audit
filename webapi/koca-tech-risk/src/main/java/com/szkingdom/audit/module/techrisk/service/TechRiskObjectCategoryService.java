/*
 * <p>文件名称: TechRiskObjectCategoryService.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskObjectCategoryAddVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskObjectCategoryDelVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskObjectCategoryModifyVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskObjectCategoryQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskObjectCategoryVo;

import java.util.List;

/** 科技风险对象分类服务。 */
public interface TechRiskObjectCategoryService {

    List<TechRiskObjectCategoryVo> query(TechRiskObjectCategoryQueryVo queryVo);

    /**
     * 查询领域全部对象分类，包括已停用的历史分类。
     *
     * @param domainId 领域主键
     * @return 领域对象分类
     */
    List<TechRiskObjectCategoryVo> queryAllByDomain(String domainId);

    TechRiskObjectCategoryVo queryById(String id);

    String add(TechRiskObjectCategoryAddVo addVo);

    List<TechRiskObjectCategoryVo> ensureSyncCategories(String domainId,
        List<String> categoryNames);

    /** 停用本次来源中已消失且不再被启用对象引用的同步分类。 */
    void invalidateMissingSyncCategories(String domainId, List<String> retainedCategoryNames);

    void modify(TechRiskObjectCategoryModifyVo modifyVo);

    void remove(TechRiskObjectCategoryDelVo delVo);
}
