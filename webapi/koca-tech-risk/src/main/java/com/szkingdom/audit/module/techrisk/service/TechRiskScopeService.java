/*
 * <p>文件名称: TechRiskScopeService.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.constant.TechRiskRunScopeType;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRunScopeVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskScopeVo;

import java.util.List;

/** 科技风险统一运行范围创建、查询和动态解析边界。 */
public interface TechRiskScopeService {

    /**
     * 复用相同的已有规则，或校验引用后创建新的不可变范围。
     *
     * @param tenantId 可信租户主键
     * @param domainId 所属领域主键
     * @param existingScopeId 可选的已有范围主键
     * @param input 待保存的嵌套范围规则
     * @param userNo 可信创建人
     * @return 复用或新建的范围
     */
    TechRiskScopeVo resolveOrCreate(String tenantId, String domainId, String existingScopeId,
        TechRiskRunScopeVo input, String userNo);

    /**
     * 按可信租户查询一个完整范围。
     *
     * @param tenantId 可信租户主键
     * @param scopeId 范围主键
     * @return 完整范围
     */
    TechRiskScopeVo queryById(String tenantId, String scopeId);

    /**
     * 按可信租户批量查询并装配完整范围。
     *
     * @param tenantId 可信租户主键
     * @param scopeIds 范围主键集合
     * @return 完整范围集合
     */
    List<TechRiskScopeVo> queryByIds(String tenantId, List<String> scopeIds);

    /**
     * 按租户、领域和类型查询完整范围。
     *
     * @param tenantId 可信租户主键
     * @param domainId 所属领域主键
     * @param type 范围类型
     * @return 完整范围集合
     */
    List<TechRiskScopeVo> queryByType(String tenantId, String domainId,
        TechRiskRunScopeType type);

    /**
     * 在每次执行时按当前有效关系动态解析对象。
     *
     * @param tenantId 可信租户主键
     * @param domainId 所属领域主键
     * @param scopeId 范围主键
     * @return 当前有效对象，按首次查询顺序去重
     */
    List<TechRiskObject> resolveObjects(String tenantId, String domainId, String scopeId);
}
