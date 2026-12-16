package com.szkingdom.module.workbench.service.impl;

import com.szkingdom.module.workbench.dao.WorkbenchDao.IndicatorValueRow;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * 工作台“科技资产底数”卡片里按指标值求和的两项：信息科技人员数、年度信息技术投入。
 *
 * <p>原来在 SQL 里 {@code cast(INDICATOR_VALUE as decimal)} 求和；互联网的指标值落库是密文（12-16 确认指标明细同步到
 * 互联网并加密），SQL 里转不了，改为查出明文后在这里求和。口径和原 SQL 一致：每个值去掉首尾空白，空值不计，
 * 人员数按整数、投入按两位小数四舍五入后再相加。不是数字的值不计入并记日志（原 SQL 在 MySQL 上按 0 计，在金仓上会报错）。</p>
 */
@Slf4j
final class WorkbenchIndicatorSums {

    /** 信息科技人员数。 */
    static final String IT_PERSONNEL_CODE = "1020102";
    /** 年度信息技术投入（万元）。 */
    static final String IT_INVESTMENT_CODE = "1030101";

    private final long itPersonnelCount;
    private final BigDecimal annualItInvestmentAmount;

    private WorkbenchIndicatorSums(long itPersonnelCount, BigDecimal annualItInvestmentAmount) {
        this.itPersonnelCount = itPersonnelCount;
        this.annualItInvestmentAmount = annualItInvestmentAmount;
    }

    static WorkbenchIndicatorSums of(List<IndicatorValueRow> rows) {
        BigDecimal personnel = BigDecimal.ZERO;
        BigDecimal investment = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        int invalid = 0;
        if (rows != null) {
            for (IndicatorValueRow row : rows) {
                if (row == null) {
                    continue;
                }
                boolean isPersonnel = IT_PERSONNEL_CODE.equals(row.getIndicatorCode());
                if (!isPersonnel && !IT_INVESTMENT_CODE.equals(row.getIndicatorCode())) {
                    continue;
                }
                String text = StringUtils.trimToNull(row.getIndicatorValue());
                if (text == null) {
                    continue;
                }
                BigDecimal value;
                try {
                    value = new BigDecimal(text);
                } catch (NumberFormatException e) {
                    invalid++;
                    continue;
                }
                if (isPersonnel) {
                    personnel = personnel.add(value.setScale(0, RoundingMode.HALF_UP));
                } else {
                    investment = investment.add(value.setScale(2, RoundingMode.HALF_UP));
                }
            }
        }
        if (invalid > 0) {
            log.warn("工作台科技资产底数：{} 个人员数或投入指标值不是数字，未计入", invalid);
        }
        return new WorkbenchIndicatorSums(personnel.longValue(), investment);
    }

    long itPersonnelCount() {
        return itPersonnelCount;
    }

    BigDecimal annualItInvestmentAmount() {
        return annualItInvestmentAmount;
    }
}
