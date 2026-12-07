/*
 * <p>文件名称: TechRiskAnnualRealtimeTimeStrategyHandler.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.handler.time.report;

import com.szkingdom.audit.module.techrisk.handler.time.TechRiskTimeStrategyHandler;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeRangeVo;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.time.LocalDateTime;

/** 执行时以去年读取年报、以当前年读取实时数据的动态时间策略。 */
@Component("techRiskAnnualRealtimeTimeStrategyHandler")
public class TechRiskAnnualRealtimeTimeStrategyHandler implements TechRiskTimeStrategyHandler {

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return "年报+实时";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        return 30;
    }

    /** {@inheritDoc} */
    @Override
    public TechRiskTimeRangeVo calculate(LocalDateTime executionTime) {
        // 第一步：使用同一个执行时刻计算两类指标年度，避免跨年边界出现不一致。
        String annualYear = resolveAnnualReportYear(executionTime);
        String realtimeYear = resolveRealtimeReportYear(executionTime);
        // 第二步：以结构化时间结果返回，供年报和实时指标处理器分别读取。
        return TechRiskTimeRangeVo.reportYears(annualYear, realtimeYear);
    }

    /**
     * 计算年报指标使用的报送年度。
     *
     * @param executionTime 本次模型执行时间
     * @return 模型执行年度的上一年
     */
    public String resolveAnnualReportYear(LocalDateTime executionTime) {
        // 年报字段代表上一年度经营数据，取模型执行年度的上一年。
        Assert.notNull(executionTime, "时间策略执行时间不能为空");
        return String.valueOf(executionTime.getYear() - 1);
    }

    /**
     * 计算实时指标使用的报送年度。
     *
     * @param executionTime 本次模型执行时间
     * @return 模型执行年度
     */
    public String resolveRealtimeReportYear(LocalDateTime executionTime) {
        // 实时数据按模型执行当年查询。
        Assert.notNull(executionTime, "时间策略执行时间不能为空");
        return String.valueOf(executionTime.getYear());
    }
}
