/*
 * <p>文件名称: TechRiskMetricDataTestService.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricDataTestVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricBatchDataTestVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricBatchDataTestResultVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricDataTestResultVo;

/** 指标真实对象和时间策略数据测试服务。 */
public interface TechRiskMetricDataTestService {
    /** 使用指定领域对象和时间策略执行真实取数验证。 */
    TechRiskMetricDataTestResultVo testData(TechRiskMetricDataTestVo testVo);

    /** 使用同一领域对象和时间策略统一执行多个指标的真实取数验证。 */
    TechRiskMetricBatchDataTestResultVo testDataBatch(TechRiskMetricBatchDataTestVo testVo);
}
