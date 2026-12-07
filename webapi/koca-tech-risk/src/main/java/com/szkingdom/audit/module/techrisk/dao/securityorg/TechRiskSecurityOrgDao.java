package com.szkingdom.audit.module.techrisk.dao.securityorg;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskOrganizationSourceItem;
import lombok.Data;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/** 证券机构领域的数据访问接口。 */
public interface TechRiskSecurityOrgDao {

    /**
     * 查询统一社会信用代码有效的正式机构，并解析机构类型字典名称。
     *
     * @return 待同步的证券机构数据
     */
    List<TechRiskOrganizationSourceItem> selectSyncOrganizations();

    /**
     * 按机构编码批量查询关键信息基础设施单位标识。
     *
     * @param orgCodes 机构编码集合
     * @return 已存在机构的关基单位标识
     */
    List<CiUnitFlagRow> selectCiUnitFlags(@Param("orgCodes") List<String> orgCodes);

    /**
     * 按机构和发生时间范围批量统计未删除的安全事件数量。
     *
     * @param orgCodes 机构编码集合
     * @param startTime 开始时间，包含边界
     * @param endTime 结束时间
     * @param endExclusive true表示不包含结束边界
     * @return 有安全事件的机构及对应数量
     */
    List<SecurityEventCountRow> selectSecurityEventCounts(
        @Param("orgCodes") List<String> orgCodes,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime,
        @Param("endExclusive") boolean endExclusive);

    /**
     * 按机构、报送年度和指标编码批量查询指标明细。
     *
     * @param orgCodes 机构编码集合
     * @param reportYear 报送年度
     * @param indicatorCodes 指标编码集合
     * @return 证券机构指标明细
     */
    List<IndicatorValueRow> selectValues(@Param("orgCodes") List<String> orgCodes,
        @Param("reportYear") String reportYear,
        @Param("indicatorCodes") List<String> indicatorCodes);

    /**
     * 按机构KV 年报周期的最新年度批量查询指标明细。
     *
     * @param orgCodes 机构编码集合
     * @param indicatorCodes 指标编码集合
     * @return 各机构最新有效报送年度的指标明细
     */
    List<IndicatorValueRow> selectLatestAnnualValues(@Param("orgCodes") List<String> orgCodes,
        @Param("indicatorCodes") List<String> indicatorCodes);

    /**
     * 按机构在 KV 年报周期中的最大报送年度批量查询实时指标明细。
     *
     * @param orgCodes 机构编码集合
     * @param indicatorCodes 指标编码集合
     * @return 各机构最新 KV 年度的指标明细
     */
    List<IndicatorValueRow> selectLatestRealtimeValues(@Param("orgCodes") List<String> orgCodes,
        @Param("indicatorCodes") List<String> indicatorCodes);

    /** 证券机构指标明细查询结果。 */
    @Data
    class IndicatorValueRow {
        private String orgCode;
        private String reportYear;
        private String parentId;
        private String metricCode;
        private String indicatorValue;
    }

    /** 证券机构关基单位标识查询结果。 */
    @Data
    class CiUnitFlagRow {
        private String orgCode;
        private String ciUnitFlag;
    }

    /** 证券机构安全事件数量查询结果。 */
    @Data
    class SecurityEventCountRow {
        private String orgCode;
        private Long eventCount;
    }
}
