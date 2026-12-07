/*
 * <p>文件名称: TechRiskLatestReportTimeStrategyHandlerTest.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.handler.time.report;

import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeRangeVo;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** 最新有效报送时间策略测试。 */
class TechRiskLatestReportTimeStrategyHandlerTest {

    /** 最新策略必须返回报送最新模式，不能生成所有机构共用的固定年份。 */
    @Test
    void latestStrategyReturnsLatestReportMode() {
        Object handler = assertDoesNotThrow(() -> Class.forName(
                "com.szkingdom.audit.module.techrisk.handler.time.report."
                    + "TechRiskLatestReportTimeStrategyHandler")
            .getDeclaredConstructor().newInstance());

        TechRiskTimeRangeVo result = assertDoesNotThrow(() ->
            (TechRiskTimeRangeVo) handler.getClass()
                .getMethod("calculate", LocalDateTime.class)
                .invoke(handler, LocalDateTime.of(2026, 8, 28, 10, 0)));

        assertEquals("LATEST", assertDoesNotThrow(() -> result.getClass()
            .getMethod("getReportTimeMode").invoke(result)));
    }
}
