package com.szkingdom.module.dataReport.dao;

import com.szkingdom.module.dataReport.dto.AnnualReportVersion;
import com.szkingdom.module.dataReport.model.AnnualIndicatorReportRecord;
import com.szkingdom.module.dataReport.model.RealtimeIndicatorReportRecord;
import com.szkingdom.module.dataReport.vo.request.RegulatorAuditOrgRequest;
import com.szkingdom.module.dataReport.vo.response.IndicatorInfoVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author wenyiwu
 * @description: 指标报送记录mapper层
 */
public interface IndicatorReportRecordDao {
    /**
     * 查询最新版本的实时更新报送指标
     *
     * @param orgCode    机构代码
     * @param reportYear 报送年份
     * @return 返回值
     */
    RealtimeIndicatorReportRecord getRealtimeIndicatorByMaxVersion(@Param("orgCode") String orgCode, @Param("reportYear") String reportYear);

    /**
     * 查询指定机构最新一条 主动报送任务的 实时报送记录的审批状态、版本号。
     *
     * @param orgCode 机构代码
     * @return 审批状态，无记录时返回空
     */
    RealtimeIndicatorReportRecord selectLatestRealtimeAuditStatus(@Param("orgCode") String orgCode);

    /**
     * 查询指定机构、年度 主动报送任务 最新一条实时报送记录的通知id、任务标题、年度。
     *
     * @param orgCode    机构代码
     * @param reportYear 报送年度
     * @return 包含通知id和任务标题的最新实时报送记录，无记录时返回空
     */
    RealtimeIndicatorReportRecord selectLatestRealtimeNoticeAndTitle(@Param("orgCode") String orgCode,
                                                                     @Param("reportYear") String reportYear);

    /**
     * 查询指定通知id对应的实时报送任务标题、年度。
     *
     * @param noticeId 通知id
     * @return 任务标题，无记录时返回空
     */
    RealtimeIndicatorReportRecord selectRealtimeTitleByNoticeId(@Param("noticeId") String noticeId);

    /**
     * 统计指定机构、年度下使用相同任务标题的实时报送记录数量。
     *
     * @param orgCode    机构代码
     * @param reportYear 报送年度
     * @param title      任务标题
     * @return 相同任务标题的记录数量
     */
    int countRealtimeTaskByTitle(@Param("orgCode") String orgCode, @Param("reportYear") String reportYear,
                                 @Param("title") String title);

    RealtimeIndicatorReportRecord getRealtimeIndicatorByVersion(@Param("orgCode") String orgCode, @Param("reportVersion") String reportVersion);

    /**
     * 查询指定机构已通过/已封版的最新实时报送记录。
     *
     * @param orgCode 机构代码
     * @return 最新实时报送记录
     */
    RealtimeIndicatorReportRecord selectLatestRealtimeIndicator(@Param("orgCode") String orgCode);

    void saveRealtimeIndicator(@Param("realtimeIndicator") RealtimeIndicatorReportRecord realtimeIndicator);

    /**
     * 查询最新版本的年度更新报送指标
     *
     * @param orgCode  机构代码
     * @param noticeId 通知id
     * @return 返回值
     */
    AnnualIndicatorReportRecord getAnnualIndicatorMaxByNoticeId(@Param("orgCode") String orgCode, @Param("noticeId") String noticeId);

    AnnualIndicatorReportRecord getAnnualIndicatorByVersion(@Param("orgCode") String orgCode, @Param("reportVersion") String reportVersion);

    /**
     * 查询指定机构已通过/已封版的最新年度报送记录。
     *
     * @param orgCode 机构代码
     * @return 最新年度报送记录
     */
    AnnualIndicatorReportRecord selectLatestAnnualIndicator(@Param("orgCode") String orgCode);

    /** 按机构和任务 ID 查询主动报送任务的最新记录。 */
    RealtimeIndicatorReportRecord selectOwnedRealtimeTask(@Param("orgCode") String orgCode, @Param("noticeId") String noticeId);

    void saveAnnualIndicator(@Param("annualIndicator") AnnualIndicatorReportRecord annualIndicator);

    /**
     * 查询待审核状、已通过、已封版态的实时更新报送记录数量
     *
     * @return 返回值
     */
    int getRealtimeSubmittedCount(@Param("orgCode") String orgCode);

    /**
     * 查询已通过/封版状态中最新的版本号
     *
     * @param orgCode    机构代码
     * @param reportYear 报送年度
     * @param queryType  annual-年度表 realtime-实时表
     * @return 版本号
     */
    String selectMaxVersion(@Param("orgCode") String orgCode, @Param("reportYear") String reportYear, @Param("queryType") String queryType);

    String selectMaxVersionByStatus(@Param("orgCode") String orgCode, @Param("tableName") String tableName);

    String selectRealTimeAllMaxVersion(@Param("orgCode") String orgCode);

    String selectRelatedAnnualVersion(@Param("version") String version);

    String selectRelatedRealTimeVersion(@Param("version") String version);

    String selectFormData(@Param("tableName") String tableName, @Param("filedName") String filedName, @Param("version") String version, @Param("orgCode") String orgCode);

    String selectLatestLevelProtectionData(@Param("orgCode") String orgCode,
                                           @Param("categoryCode") String categoryCode);

    /**
     * 查询实时表单的最新指标值。
     *
     * @param orgCode 机构代码
     * @param year    报送年份，为空时不限年份
     * @return 指标值列表
     */
    List<IndicatorInfoVo> selectRealtimeValue(@Param("orgCode") String orgCode, @Param("year") String year);

    /**
     * 查询年度表单的最新指标值。
     *
     * @param orgCode 机构代码
     * @param year    报送年份，为空时不限年份
     * @return 指标值列表
     */
    List<IndicatorInfoVo> selectAnnualValue(@Param("orgCode") String orgCode, @Param("year") String year);

    String selectValue(@Param("orgCode") String orgCode, @Param("filedName") String filedName, @Param("tableName") String tableName);

    String selectValueByYear(@Param("orgCode") String orgCode, @Param("filedName") String filedName,
                             @Param("tableName") String tableName, @Param("year") String year);

    boolean existsLedgerRegion(@Param("orgCode") String orgCode, @Param("year") String year,
                               @Param("regionName") String regionName);

    void saveSnapshotAnnualIndicator(@Param("orgCode") String orgCode, @Param("newVersion") String newVersion,
                                     @Param("newNoticeId") String newNoticeId, @Param("newReportYear") String newReportYear,
                                     @Param("selectVersion") String selectVersion);

    void updateAuditStatus(@Param("tableName") String tableName, @Param("orgCode") String orgCode, @Param("version") String version, @Param("auditStstus") String auditStstus);

    String selectMaxVersionByNoticeId(@Param("tableName") String tableName, @Param("orgCode") String orgCode, @Param("noticeId") String noticeId);

    String selecAllMaxVersion(@Param("orgCode") String orgCode, @Param("tableName") String tableName);

    List<AnnualIndicatorReportRecord> selectAnnualByVersions(@Param("versionList") List<String> versionList);

    List<RealtimeIndicatorReportRecord> selectRealTimeByVersions(@Param("versionList") List<String> versionList);


    List<RegulatorAuditOrgRequest> getVersionByNoticeId(@Param("noticeId") String noticeId);


    int selectYearFormCount(@Param("orgCode") String userOrgCode);


    List<AnnualReportVersion> selectMergeVersion(@Param("orgCode") String orgCode, @Param("categoryCode") String categoryCode);

    String selectMaxVersionByNoticeIds(@Param("orgCode") String orgCode, @Param("noticeIds") List<String> noticeIds);

    void insertTest(@Param("record") AnnualIndicatorReportRecord record);

    String selectMaxVersionByFormCode(@Param("tableName") String tableName, @Param("filedName") String filedName,
                                      @Param("orgCode") String orgCode);

    String selectReportVersionByNoticeId(@Param("tableName") String tableName, @Param("orgCode") String orgCode, @Param("noticeId") String noticeId);

    void saveSnapshotRealIndicator(@Param("orgCode") String orgCode, @Param("newVersion") String newVersion,
                                   @Param("newNoticeId") String newNoticeId, @Param("newReportYear") String newReportYear,
                                   @Param("selectVersion") String selectVersion);

    RealtimeIndicatorReportRecord selectRealtimeByNoticeId(@Param("noticeId")String noticeId);
}
