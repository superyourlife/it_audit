/*
 * <p>文件名称: TechRiskLatestHalfYearTimeStrategyHandler.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.handler.time.common;

import com.szkingdom.audit.module.techrisk.handler.time.TechRiskTimeStrategyHandler;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeRangeVo;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** 计算执行时刻向前滚动六个月的时间范围。 */
@Component("techRiskLatestHalfYearTimeStrategyHandler")
public class TechRiskLatestHalfYearTimeStrategyHandler implements TechRiskTimeStrategyHandler {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern(
        "yyyy-MM-dd HH:mm:ss");

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return "最近半年";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        return 20;
    }

    /** {@inheritDoc} */
    @Override
    public TechRiskTimeRangeVo calculate(LocalDateTime executionTime) {
        return new TechRiskTimeRangeVo(executionTime.minusMonths(6).format(FORMATTER),
            executionTime.format(FORMATTER));
    }
}
