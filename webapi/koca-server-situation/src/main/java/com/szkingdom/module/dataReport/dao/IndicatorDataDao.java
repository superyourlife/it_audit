package com.szkingdom.module.dataReport.dao;

import com.szkingdom.module.dataReport.dto.IndicatorDataDTO;
import com.szkingdom.module.dataReport.dto.IndicatorDataDeleteCondition;
import com.szkingdom.module.dataReport.dto.form.OrgBasicInfoDTO;
import com.szkingdom.module.dataReport.model.IndicatorData;
import com.szkingdom.module.dataReport.vo.request.ReportListQuery;
import com.szkingdom.module.dataReport.vo.request.RegulatorAuditOrgRequest;
import com.szkingdom.module.dataReport.vo.request.RegulatorReportListQuery;
import com.szkingdom.module.dataReport.vo.response.DictItemInfo;
import com.szkingdom.module.dataReport.vo.response.OrgBasicInfoVo;
import com.szkingdom.module.dataReport.vo.response.RegulatorReportListVo;
import com.szkingdom.module.dataReport.vo.response.ReportListVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface IndicatorDataDao {
    List<OrgBasicInfoVo> selectAllOrg();

    OrgBasicInfoDTO selectOrgInfoByUserNo(@Param("userNo") String userNo);

    String selectOrgCodeByUserNo(@Param("userNo") String userNo);

    /** 按机构适用范围批量查询导入涉及的字典项及父项信息。 */
    List<DictItemInfo> selectImportDictionaries(@Param("orgCode") String orgCode,
                                                   @Param("codes") java.util.Set<String> codes);

    List<DictItemInfo> selectDictByCategoryCode(@Param("userOrgCode") String userOrgCode, @Param("categoryCode") String categoryCode,
                                                @Param("parentItem") String parentItem);

    /**
     * 批量保存
     *
     * @param list 数据
     * @return 保存条数
     */
    int saveBatch(@Param("list") List<IndicatorData> list);

    /**
     * 删除机构的数据，年份、一级分类
     *
     * @param orgCode              机构代码
     * @param reportYear           报送年份
     * @param indicatorCodePattern 一级分类代码和指标代码的匹配条件 '101%'
     * @param reportPeriod         报送类型：年报、季报
     */
    void deleteByOrg(@Param("orgCode") String orgCode, @Param("reportYear") String reportYear,
                     @Param("indicatorCodePattern") String indicatorCodePattern, @Param("reportPeriod") String reportPeriod);

    /**
     * 通过机构代码查询机构是否为关基单位
     *
     * @param userNo 用户id
     * @return Y-是、N-否
     */
    String getCritical(@Param("userNo") String userNo);

    /**
     * 通过：机构代码、报送年度、指标代码 查询指标值
     *
     * @param orgCode       机构代码
     * @param reportYear    报送年度
     * @param indicatorCode 指标代码
     * @param reportPeriod  报送类型：年报、季报
     * @return 指标值
     */
    List<String> selectIndicatorValue(@Param("orgCode") String orgCode, @Param("reportYear") String reportYear,
                                      @Param("indicatorCode") String indicatorCode, @Param("reportPeriod") String reportPeriod);

    List<String> selectRoomName(@Param("orgCode") String orgCode, @Param("reportYear") String reportYear, @Param("roomType") String roomType);

    List<IndicatorDataDTO> selectByCategoryCode(@Param("orgCode") String orgCode, @Param("reportYear") String reportYear,@Param("indicatorCodePattern") String indicatorCodePattern);

    String selectMaxYear(@Param("orgCode") String orgCode, @Param("indicatorCodePattern") String indicatorCodePattern);

    List<ReportListVo> selectReportList(@Param("query") ReportListQuery query);

    List<ReportListVo> selectReportSubList(
            @Param("noticeIds") List<String> noticeIds,
            @Param("realtimeNoticeIds") List<String> realtimeNoticeIds,
            @Param("orgCode") String orgCode,
            @Param("reportYear") String reportYear
    );

    List<String> getCsrcRegionName(@Param("idIssAgcy") String idIssAgcy);

    List<RegulatorReportListVo> selectRegulatorReportList(@Param("query") RegulatorReportListQuery query);

    int batchUpdateAnnualReportAuditStatus(@Param("tableName") String tableName,
                                           @Param("auditList") List<RegulatorAuditOrgRequest> auditList,
                                           @Param("auditStatus") String auditStatus,
                                           @Param("opinion") String opinion);

    int batchUpdateRealtimeReportAuditStatus(@Param("auditList") List<RegulatorAuditOrgRequest> auditList,
                                             @Param("auditStatus") String auditStatus,
                                             @Param("opinion") String opinion);

    List<DictItemInfo> getDictItemByDictCode(@Param("dictCode") String dictCode);

    String selectReportMode(@Param("reportYear")String reportYear, @Param("orgCode")String orgCode);

    OrgBasicInfoDTO selectOrgBasicInfoByOrgCode(@Param("orgCode")String orgCode);

    /**
     * 查询本次候选版本中已写入指标明细表的版本，避免读取全部历史版本。
     *
     * @param versionList 候选报送版本号
     * @return 已存在的报送版本号，结果去重
     */
    List<String> selectExistingReportVersions(@Param("versionList") List<String> versionList);

    int deleteByConditions(@Param("list") List<IndicatorDataDeleteCondition> list);

    /**
     * 通过数据名称查询数据分类
     * @param dataName 数据名称 dict_item_name
     * @return 数据分类
     */
    String getDictDataTypeByName(@Param("dataName")String dataName);

    String selectOrgTypeParent(@Param("orgCode") String orgCode);
}
