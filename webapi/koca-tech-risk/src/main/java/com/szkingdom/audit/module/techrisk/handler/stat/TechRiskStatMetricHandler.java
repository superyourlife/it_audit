/*
 * <p>文件名称: TechRiskStatMetricHandler.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.handler.stat;

import java.util.List;
import java.util.Set;

/** 统计指标按机构批量取值处理器的扩展契约。 */
public interface TechRiskStatMetricHandler {

    /**
     * 返回客户在下拉框中看到的名称。
     *
     * @return 处理器名称
     */
    String getDisplayName();

    /**
     * 返回下拉排序号，数字越小越靠前。
     *
     * @return 排序号
     */
    int getSortNo();

    /**
     * 返回处理器支持的领域编码。
     *
     * @return 领域编码集合
     */
    Set<String> getSupportedDomainCodes();

    /**
     * 返回机构级度量类型。
     *
     * @return 度量类型
     */
    TechRiskStatMeasureType getMeasureType();

    /**
     * 按批次机构、指标和时间范围批量加载机构级度量。
     *
     * @param context 统计取值上下文
     * @return 机构级统计度量
     */
    List<TechRiskStatMeasure> batchLoad(TechRiskStatMetricLoadContext context);
}
