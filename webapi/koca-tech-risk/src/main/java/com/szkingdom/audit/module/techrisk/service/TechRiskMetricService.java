/*
 * <p>文件名称: TechRiskMetricService.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.*;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricFormulaTestResultVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricBatchDataTestResultVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricDataTestResultVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricHandlerVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricMutationResultVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricVo;
import com.szkingdom.koca.core.protocol.PageListResult;

import java.util.List;

/** 科技风险指标服务。 */
public interface TechRiskMetricService {

    List<TechRiskMetricVo> query(TechRiskMetricQueryVo queryVo);

    PageListResult<TechRiskMetricVo> queryPage(TechRiskMetricPageQueryVo queryVo);

    TechRiskMetricVo queryById(String id);

    /**
     * 查询全局固定指标处理 Bean，最多返回10条。
     *
     * @param queryVo 关键词与返回数量
     * @return 排序并筛选后的处理 Bean
     */
    List<TechRiskMetricHandlerVo> queryHandlers(TechRiskMetricHandlerQueryVo queryVo);

    /**
     * 查询当前领域可用的统计指标处理器，最多返回10条。
     *
     * @param queryVo 领域、关键词与返回数量
     * @return 排序并筛选后的统计处理器
     */
    List<TechRiskMetricHandlerVo> queryStatHandlers(TechRiskStatHandlerQueryVo queryVo);

    String add(TechRiskMetricAddVo addVo);

    TechRiskMetricMutationResultVo modify(TechRiskMetricModifyVo modifyVo);

    void validateFormula(TechRiskMetricFormulaValidateVo validateVo);

    /**
     * 执行科技风险指标公式试算。
     *
     * @param testVo 公式和手工变量
     * @return 强类型试算结果
     */
    TechRiskMetricFormulaTestResultVo testFormula(TechRiskMetricFormulaTestVo testVo);

    /** 使用真实领域对象和时间策略验证指标取值。 */
    TechRiskMetricDataTestResultVo testData(TechRiskMetricDataTestVo testVo);

    /** 使用同一对象和时间策略批量验证指标取值。 */
    TechRiskMetricBatchDataTestResultVo testDataBatch(TechRiskMetricBatchDataTestVo testVo);

    TechRiskMetricMutationResultVo remove(TechRiskMetricDelVo delVo);

    /** 恢复作废指标，恢复后必须重新完成真实数据验证。 */
    TechRiskMetricMutationResultVo restore(TechRiskMetricDelVo delVo);
}
