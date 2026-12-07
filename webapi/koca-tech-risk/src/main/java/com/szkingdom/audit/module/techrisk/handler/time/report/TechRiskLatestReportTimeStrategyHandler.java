/*
 * <p>文件名称: TechRiskLatestReportTimeStrategyHandler.java</p>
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

/** 按各证券机构最新 KV 年度取数的动态时间策略。 */
@Component("techRiskLatestReportTimeStrategyHandler")
public class TechRiskLatestReportTimeStrategyHandler implements TechRiskTimeStrategyHandler {

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return "最新有效报送";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        return 35;
    }

    /** {@inheritDoc} */
    @Override
    public TechRiskTimeRangeVo calculate(LocalDateTime executionTime) {
        Assert.notNull(executionTime, "时间策略执行时间不能为空");
        return TechRiskTimeRangeVo.latestReport();
    }
}
