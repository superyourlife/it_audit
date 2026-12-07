package com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import org.springframework.stereotype.Component;

/**
 * 统计一年内完成测试的重要信息系统数量。
 *
 * <p>新版1060603为“本年压力测试次数”（非负整数），不再是日期；
 * 因此按1060604“最近一次测试时间”（YYYY-MM）判断是否在一年内，按系统（PARENT_ID）去重计数。</p>
 */
@Component("annualImportantSystemTestedStatHandler")
public class AnnualImportantSystemTestedStatHandler
    extends AbstractSingleSourceAnnualStatMetricHandler {

    /** 1060604 最近一次测试时间。 */
    static final String LATEST_TEST_TIME_CODE = "1060604";

    /** 创建重要信息系统测试数量统计处理器。 */
    public AnnualImportantSystemTestedStatHandler(TechRiskSecurityOrgDao securityOrgDao) {
        super(securityOrgDao, "重要系统一年内测试的数量", 110, LATEST_TEST_TIME_CODE,
            SecurityOrgAnnualStatOperation.COUNT_DATES);
    }
}
