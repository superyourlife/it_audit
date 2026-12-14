/*
 * <p>文件名称: OverallRiskStatHandlerTest.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.handler.stat;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual.AnnualLocalDisasterRecoveryCountStatHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual.AnnualSystemDeveloperDistinctStatHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual.OverallAnnualMatchStatHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual.OverallAnnualRatioStatHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.realtime.OverallRealtimeRatioStatHandler;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskOrganizationSourceItem;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeRangeVo;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/** 整体风险情况（行业关键指标）统计处理器的机构级度量（决策 B5、B7–B16）。 */
class OverallRiskStatHandlerTest {

    /** 1、3 号机构级比例给出分子分母；4 号非关基不适用，关基机构正常计算。 */
    @Test
    void organizationRatiosAndCiOnlyRatios() {
        FakeDao dao = new FakeDao(
            row("1020101", null, "763"), row("1020102", null, "128"), row("1020103", null, "23"),
            row("1020106", null, "47"));
        TechRiskStatMeasure staff = only(new OverallAnnualRatioStatHandler(dao), "OV_IT_STAFF_RATIO");
        assertEquals("SUCCESS", staff.getResultStatus());
        assertEquals(new BigDecimal("128"), staff.getNumeratorValue());
        assertEquals(new BigDecimal("763"), staff.getDenominatorValue());
        assertEquals("16.78", staff.getRawValue());

        TechRiskStatMeasure outsource = only(new OverallAnnualRatioStatHandler(dao), "OV_IT_OUTSOURCE_RATIO");
        assertEquals(new BigDecimal("47"), outsource.getNumeratorValue());
        assertEquals(new BigDecimal("175"), outsource.getDenominatorValue());

        TechRiskStatMeasure nonCi = only(new OverallAnnualRatioStatHandler(dao), "OV_CI_SEC_STAFF_RATIO");
        assertEquals("EMPTY", nonCi.getResultStatus());
        assertEquals("非关基机构，不适用", nonCi.getErrorMessage());

        dao.ciUnit = "Y";
        TechRiskStatMeasure ci = only(new OverallAnnualRatioStatHandler(dao), "OV_CI_SEC_STAFF_RATIO");
        assertEquals("SUCCESS", ci.getResultStatus());
        assertEquals(new BigDecimal("23"), ci.getNumeratorValue());
        assertEquals(new BigDecimal("128"), ci.getDenominatorValue());
    }

    /** 未填报分母字段时为空值，不是 0%。 */
    @Test
    void missingDenominatorIsEmpty() {
        TechRiskStatMeasure measure = only(new OverallAnnualRatioStatHandler(new FakeDao(
            row("1020102", null, "128"))), "OV_IT_STAFF_RATIO");
        assertEquals("EMPTY", measure.getResultStatus());
        assertNull(measure.getNumeratorValue());
    }

    /** 7、8、9 号按系统计数；9 号同城、异地有一项即可，两项都有只算一次，“无”不算。 */
    @Test
    void systemRatiosCountSystems() {
        FakeDao dao = new FakeDao(
            row("1060101", "106000001", "系统A"), row("1060108", "106000001", "外购"),
            row("1060603", "106000001", "3"), row("1060302", "106000001", "同城机房"),
            row("1060304", "106000001", "异地机房"),
            row("1060101", "106000002", "系统B"), row("1060108", "106000002", "完全自主开发"),
            row("1060603", "106000002", "0"), row("1060302", "106000002", "同城机房"),
            row("1060101", "106000003", "系统C"), row("1060603", "106000003", "无"),
            row("1060302", "106000003", "无"), row("1060304", "106000003", "无"));
        assertRatio(only(new OverallAnnualRatioStatHandler(dao), "OV_SYS_OUTSOURCED_RATIO"), "1", "3");
        assertRatio(only(new OverallAnnualRatioStatHandler(dao), "OV_SYS_STRESS_TEST_RATIO"), "1", "3");
        assertRatio(only(new OverallAnnualRatioStatHandler(dao), "OV_SYS_DR_RATIO"), "2", "3");
    }

    /** 灾备系统数按系统计（决策 B9）：两个系统共用一个同城机房算 2 个，不再按机房名称去重成 1。 */
    @Test
    void disasterRecoveryCountCountsSystemsNotRooms() {
        FakeDao dao = new FakeDao(row("1060302", "106000001", "浦东机房"), row("1060302", "106000002", "浦东机房"),
            row("1060302", "106000003", "无"));
        TechRiskStatMeasure measure = only(new AnnualLocalDisasterRecoveryCountStatHandler(dao), "1060302_SUM");
        assertEquals(new BigDecimal("2"), measure.getNumericValue());
    }

    /** 20、24 号国产化率：机构内按“名称 + 版本”去重；云平台按云平台表 1120200（第 5 版），排除“无”，服务商名单优先、“其他”读 1120205。 */
    @Test
    void supplyChainRatiosDeduplicateWithinInstitution() {
        FakeDao dao = new FakeDao(
            row("1060403", "106040301", "达梦数据库管理系统"), row("1060404", "106040301", "V8.1"),
            row("1060403", "106040302", "达梦数据库管理系统"), row("1060404", "106040302", "V8.1"),
            row("1060403", "106040303", "Oracle Database"), row("1060404", "106040303", "19c"),
            row("1060403", "106040304", "其他"), row("1060404", "106040304", "1.0"),
            row("1060412", "106040304", "是"),
            row("1120201", "112020001", "私有云"), row("1120203", "112020001", "华为云"),
            row("1120201", "112020002", "私有云"), row("1120203", "112020002", "其他"),
            row("1120205", "112020002", "否"),
            row("1120201", "112020003", "海外云"), row("1120203", "112020003", "其他"),
            row("1120201", "112020004", "无"));
        // 达梦 V8.1 两个实例算 1 个；“其他”且是否国产 = 是 算国产：国产 2 / 共 3。
        assertRatio(only(new OverallAnnualRatioStatHandler(dao), "OV_DB_GC_RATIO"), "2", "3");
        // 同名云平台去重后 2 个（私有云、海外云），私有云任一实例认定国产即国产；“无”不计。
        assertRatio(only(new OverallAnnualRatioStatHandler(dao), "OV_CLOUD_GC_RATIO"), "1", "2");
    }

    /** 6 号关基近 12 个月评估、15 号本年度攻防演练（不限级别）、11/12 号人工智能比例。 */
    @Test
    void realtimeRatios() {
        FakeDao dao = new FakeDao(
            row("2010303", "201030001", "2026-01"),
            row("2010401", "201040001", "市级"), row("2010402", "201040001", "2026-07-20-2026-07-23"),
            row("1090101", "109000001", "模型A"), row("1090102", "109000001", "自研"), row("1090301", "109000001", "是"),
            row("1090101", "109000002", "模型B"), row("1090102", "109000002", "外购"), row("1090113", "109000002", "否"),
            row("1090101", "109000003", "模型C"), row("1090102", "109000003", "自研"), row("1090113", "109000003", "否"));
        OverallRealtimeRatioStatHandler handler = realtime(dao, YearMonth.of(2026, 11));
        assertEquals("EMPTY", only(handler, "OV_CI_ASSESSED_ORG_RATIO").getResultStatus());
        dao.ciUnit = "Y";
        assertRatio(only(handler, "OV_CI_ASSESSED_ORG_RATIO"), "1", "1");
        assertEquals("EMPTY", only(realtime(dao, YearMonth.of(2027, 2)), "OV_CI_ASSESSED_ORG_RATIO").getResultStatus());
        FakeDao noAssessment = new FakeDao();
        noAssessment.ciUnit = "Y";
        assertEquals("EMPTY", only(realtime(noAssessment, YearMonth.of(2026, 11)),
            "OV_CI_ASSESSED_ORG_RATIO").getResultStatus());
        assertRatio(only(handler, "OV_DRILL_ORG_RATIO"), "1", "1");
        assertRatio(only(realtime(dao, YearMonth.of(2027, 1)), "OV_DRILL_ORG_RATIO"), "0", "1");
        assertRatio(only(handler, "OV_AI_FILED_RATIO"), "1", "3");
        // 自研且没填 1090113 算国产；1090113 填了“否”以填报为准，即使是自研。
        assertRatio(only(handler, "OV_AI_DOMESTIC_RATIO"), "1", "3");
    }

    /** 没有任何演练记录的机构是“未参加”（0/1），不是空值。 */
    @Test
    void noDrillRecordMeansNotParticipated() {
        assertRatio(only(realtime(new FakeDao(), YearMonth.of(2026, 11)), "OV_DRILL_ORG_RATIO"), "0", "1");
    }

    /** 16、17、18 号：没报年报为空值；没有重要数据时 16 号为否、17/18 号不涉及；17 号要求近 12 个月且 1100401 = 是。 */
    @Test
    void dataSecurityMatches() {
        assertEquals("EMPTY", only(new OverallAnnualMatchStatHandler(new FakeDao()), "OV_CORE_DATA_ORG_COUNT")
            .getResultStatus());
        FakeDao noData = new FakeDao(row("1020101", null, "100"));
        assertEquals(Boolean.FALSE, only(new OverallAnnualMatchStatHandler(noData), "OV_CORE_DATA_ORG_COUNT")
            .getMatchedFlag());
        assertEquals("EMPTY", only(new OverallAnnualMatchStatHandler(noData), "OV_DATA_EXPORT_ASSESSED_ORG_COUNT")
            .getResultStatus());

        FakeDao data = new FakeDao(
            row("1100101", "110000001", "数据A"), row("1100401", "110000001", "是"), row("1100402", "110000001", "2025-01"),
            row("1100301", "110000001", "否"), row("1100302", "110000001", "2026-05"),
            row("1100101", "110000002", "数据B"), row("1100401", "110000002", "否"), row("1100402", "110000002", "2026-05"),
            row("1100301", "110000002", "是"));
        assertEquals(Boolean.TRUE, only(new OverallAnnualMatchStatHandler(data), "OV_CORE_DATA_ORG_COUNT")
            .getMatchedFlag());
        assertEquals(Boolean.TRUE, only(new OverallAnnualMatchStatHandler(data), "OV_DATA_RISK_ASSESSED_ORG_COUNT")
            .getMatchedFlag());
        // A 有日期但未申报，B 已申报但没有日期。
        assertEquals(Boolean.FALSE, only(new OverallAnnualMatchStatHandler(data), "OV_DATA_EXPORT_ASSESSED_ORG_COUNT")
            .getMatchedFlag());
        FakeDao allNo = new FakeDao(row("1100301", "110000001", "否"));
        assertEquals("不涉及", only(new OverallAnnualMatchStatHandler(allNo), "OV_DATA_EXPORT_ASSESSED_ORG_COUNT")
            .getErrorMessage());
        FakeDao declared = new FakeDao(row("1100101", "110000001", "数据A"),
            row("1100301", "110000001", "是"), row("1100302", "110000001", "2026-05"));
        assertEquals(Boolean.TRUE, only(new OverallAnnualMatchStatHandler(declared), "OV_DATA_EXPORT_ASSESSED_ORG_COUNT")
            .getMatchedFlag());
    }

    /** 19 号开发商按统一社会信用代码去重；缺码记录不计。 */
    @Test
    void developersDeduplicateByCreditCode() {
        FakeDao dao = new FakeDao(
            row("1060109", "106000001", "腾讯"), row("1060110", "106000001", "91440300708461136T"),
            row("1060109", "106000002", "深圳市腾讯计算机系统有限公司"), row("1060110", "106000002", " 91440300708461136t "),
            row("1060109", "106000003", "恒生电子"), row("1060110", "106000003", "无"),
            row("1060109", "106000004", "无"), row("1060110", "106000004", "无"));
        TechRiskStatMeasure measure = only(new AnnualSystemDeveloperDistinctStatHandler(dao), "1060109_DISCOUNT_P");
        assertEquals(List.of("91440300708461136T"), measure.getDistinctValues());
        assertEquals(BigDecimal.ONE, measure.getNumericValue());
    }

    private static OverallRealtimeRatioStatHandler realtime(FakeDao dao, YearMonth month) {
        return new OverallRealtimeRatioStatHandler(dao) {
            @Override
            protected YearMonth currentMonth() {
                return month;
            }
        };
    }

    private static void assertRatio(TechRiskStatMeasure measure, String numerator, String denominator) {
        assertEquals("SUCCESS", measure.getResultStatus(), measure.getErrorMessage());
        assertEquals(new BigDecimal(numerator), measure.getNumeratorValue());
        assertEquals(new BigDecimal(denominator), measure.getDenominatorValue());
    }

    private static TechRiskStatMeasure only(TechRiskStatMetricHandler handler, String code) {
        TechRiskObject object = new TechRiskObject();
        object.setId("OBJ1");
        object.setObjectCode("ORG1");
        object.setSourceId("ORG1");
        TechRiskMetric metric = new TechRiskMetric();
        metric.setMetricCode(code);
        metric.setMetricName(code);
        List<TechRiskStatMeasure> measures = handler.batchLoad(new TechRiskStatMetricLoadContext("h",
            List.of(object), List.of(metric), TechRiskTimeRangeVo.latestReport()));
        assertEquals(1, measures.size());
        return measures.get(0);
    }

    private static TechRiskSecurityOrgDao.IndicatorValueRow row(String code, String parentId, String value) {
        TechRiskSecurityOrgDao.IndicatorValueRow row = new TechRiskSecurityOrgDao.IndicatorValueRow();
        row.setOrgCode("ORG1");
        row.setReportYear("2026");
        row.setMetricCode(code);
        row.setParentId(parentId);
        row.setIndicatorValue(value);
        return row;
    }

    /** 按 DAO 的编码匹配规则（等于编码，或编码后跟两位）过滤固定数据。 */
    private static final class FakeDao implements TechRiskSecurityOrgDao {
        private final List<IndicatorValueRow> rows = new ArrayList<>();
        private String ciUnit = "N";

        private FakeDao(IndicatorValueRow... rows) {
            this.rows.addAll(List.of(rows));
        }

        private List<IndicatorValueRow> select(List<String> codes) {
            List<IndicatorValueRow> result = new ArrayList<>();
            for (IndicatorValueRow row : rows) {
                for (String code : codes) {
                    String base = code.replace("%", "");
                    String actual = row.getMetricCode();
                    if (code.endsWith("%") ? actual.startsWith(base) : actual.equals(base)
                        || actual.startsWith(base) && actual.length() == base.length() + 2) {
                        result.add(row);
                        break;
                    }
                }
            }
            return result;
        }

        @Override
        public List<TechRiskOrganizationSourceItem> selectSyncOrganizations() {
            return List.of();
        }

        @Override
        public List<CiUnitFlagRow> selectCiUnitFlags(List<String> orgCodes) {
            CiUnitFlagRow flag = new CiUnitFlagRow();
            flag.setOrgCode("ORG1");
            flag.setCiUnitFlag(ciUnit);
            return List.of(flag);
        }

        @Override
        public List<SecurityEventCountRow> selectSecurityEventCounts(List<String> orgCodes, LocalDateTime startTime,
            LocalDateTime endTime, boolean endExclusive) {
            return List.of();
        }

        @Override
        public List<IndicatorValueRow> selectValues(List<String> orgCodes, String reportYear,
            List<String> indicatorCodes) {
            return select(indicatorCodes);
        }

        @Override
        public List<IndicatorValueRow> selectLatestAnnualValues(List<String> orgCodes, List<String> indicatorCodes) {
            return select(indicatorCodes);
        }

        @Override
        public List<IndicatorValueRow> selectLatestRealtimeValues(List<String> orgCodes, List<String> indicatorCodes) {
            return select(indicatorCodes);
        }
    }
}
