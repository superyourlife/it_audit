/*
 * <p>文件名称: TechRiskMetricDependencyService.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;

import java.util.List;

/** 科技风险指标公式反向依赖服务。 */
public interface TechRiskMetricDependencyService {

    /**
     * 查询指定指标失效时应同步失效的直接和间接运算指标。
     *
     * @param domainId 领域主键
     * @param changedMetric 发生失效的指标
     * @return 去重且按领域指标原始顺序排列的依赖指标
     */
    List<TechRiskMetric> resolveInvalidatedMetrics(String domainId,
        TechRiskMetric changedMetric);
}
