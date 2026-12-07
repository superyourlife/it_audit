/*
 * <p>文件名称: TechRiskMetricHandler.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.handler.metric;

import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricLoadContext;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricValueVo;

import java.util.List;
import java.util.Set;

/** 固定指标批量取数处理 Bean 的注册契约。 */
public interface TechRiskMetricHandler {

    /**
     * 返回客户在下拉框中看到的名称。
     *
     * @return 处理类名称
     */
    String getDisplayName();

    /**
     * 返回下拉排序号，数字越小越靠前。
     *
     * @return 排序号
     */
    int getSortNo();

    /**
     * 返回采集器支持的领域编码。
     *
     * @return 领域编码集合
     */
    Set<String> getSupportedDomainCodes();

    /**
     * 按对象、指标和模型时间范围批量采集原始指标值。
     *
     * @param context 批量采集上下文
     * @return 对象指标原始值
     */
    List<TechRiskMetricValueVo> batchLoad(TechRiskMetricLoadContext context);
}
