package com.szkingdom.module.workNotice.dao;

import com.szkingdom.module.dataReport.vo.request.RegulatorAuditOrgRequest;
import com.szkingdom.module.dataReport.vo.response.AuditVo;
import com.szkingdom.module.dataReport.vo.response.RegulatorReportListVo;
import com.szkingdom.module.dataReport.vo.response.ReportVersionVo;
import com.szkingdom.module.dataReport.vo.response.ReportYearVo;
import com.szkingdom.module.workNotice.vo.response.WorkNoticeFormOccupancyVo;
import com.szkingdom.module.workNotice.model.WorkNoticeInfo;
import com.szkingdom.module.workNotice.model.WorkNoticeOrgInfo;
import com.szkingdom.module.workNotice.vo.request.WorkNoticeInstitutionPageRequest;
import com.szkingdom.module.workNotice.vo.request.WorkNoticeOrgPageRequest;
import com.szkingdom.module.workNotice.vo.request.WorkNoticePageRequest;
import com.szkingdom.module.workNotice.vo.response.WorkNoticeListVo;
import com.szkingdom.module.workNotice.vo.response.WorkNoticeOrgVo;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface WorkNoticeDao {

    List<WorkNoticeListVo> selectRegulatorPage(WorkNoticePageRequest request);

    WorkNoticeInfo selectNoticeById(@Param("noticeId") String noticeId);

    /**
     * 统计指定通知id在通知信息表中的记录数量。
     *
     * @param noticeId 通知id
     * @return 记录数量
     */
    int countNoticeById(@Param("noticeId") String noticeId);

    /**
     * 查询指定通知id对应的报送年度。
     *
     * @param noticeId 通知id
     * @return 报送年度，无记录时返回空
     */
    String selectReportYearByNoticeId(@Param("noticeId") String noticeId);

    int insertNotice(WorkNoticeInfo notice);

    int updateNotice(WorkNoticeInfo notice);

    int closeExpiredNotices(@Param("now") LocalDateTime now);

    int deleteOrgInfoByNoticeId(@Param("noticeId") String noticeId);

    int insertOrgInfo(WorkNoticeOrgInfo orgInfo);

    int insertOrgInfoBatch(@Param("orgInfos") List<WorkNoticeOrgInfo> orgInfos);

    List<WorkNoticeOrgVo> selectOrgInfoByNoticeId(@Param("noticeId") String noticeId);

    List<WorkNoticeOrgVo> selectRegulatorOrgPage(WorkNoticeOrgPageRequest request);

    int updateLastUrgeTime(@Param("noticeId") String noticeId,
                           @Param("orgCodes") List<String> orgCodes,
                           @Param("lastUrgeTime") LocalDateTime lastUrgeTime);

    List<WorkNoticeListVo> selectInstitutionPage(WorkNoticeInstitutionPageRequest request);

    WorkNoticeOrgVo selectOrgInfo(@Param("noticeId") String noticeId, @Param("orgCode") String orgCode);

    int markRead(@Param("noticeId") String noticeId,
                 @Param("orgCode") String orgCode,
                 @Param("readTime") LocalDateTime readTime,
                 @Param("updatedAt") LocalDateTime updatedAt);

    List<ReportYearVo> getReportYearByOrgCode(@Param("orgCode") String orgCode);


    int updateSealStatus(@Param("noticeId") String noticeId);
    List<WorkNoticeOrgInfo> getOrgAuditStatusByYear(@Param("noticeId") String noticeId);

    int updateAuditStatus(@Param("noticeIds") List<String> noticeIds);

    void updateSubmitStatus(@Param("reportYear") String reportYear, @Param("orgCode") String orgCode);

    int batchUpdateRegulatorAuditStatus(@Param("auditList") List<RegulatorAuditOrgRequest> auditList,
                                        @Param("auditStatus") String auditStatus,
                                        @Param("opinion") String opinion,
                                        @Param("userId") String userId);

    void batchUpdateUrge(@Param("auditList") List<RegulatorAuditOrgRequest> auditList);

    void batchUpdateSealByVersion(@Param("tableName")String tableName,@Param("auditList") List<RegulatorReportListVo> auditList);

    String selectAuditStatus(@Param("reportYear")String reportYear, @Param("orgCode")String orgCode);

    List<String> getAllReportYear();

    List<String> selectExpiredNoticeId(@Param("now") LocalDateTime now);

    AuditVo selectRejectReason(@Param("reportYear")String reportYear, @Param("orgCode")String orgCode);

    void updateOrgSealStatus(@Param("noticeId") String noticeId);

    List<WorkNoticeFormOccupancyVo> selectNoticeInfoByForm(@Param("reportYear") String reportYear,
                                              @Param("excludeNoticeId") String excludeNoticeId,
                                              @Param("orgCodes") List<String> orgCodes);

    List<ReportVersionVo> getReportVersionList(@Param("queryType") String queryType);

    void updateAuditStatusByNoticeId(@Param("noticeId") String noticeId, @Param("orgCode")String orgCode);

    List<ReportVersionVo>  getReportList();

    /**
     * 查询指标同步所需的通知 ID、下发表单代码，省略通知正文等无关字段。
     *
     * @param noticeIds 通知 ID 列表
     * @return 仅填充 noticeId、selectedForm 的通知配置
     */
    List<WorkNoticeInfo> selectNoticeFormsByIds(@Param("noticeIds") List<String> noticeIds);

    /**
     * 查询月度任务的通知 ID。
     *
     * @return 月度任务通知 ID 列表
     */
    List<String> selectMonthlyNoticeIds();

    String getAuditStatus(@Param("noticeId") String noticeId, @Param("orgCode")String orgCode);

    List<String> getNoticeIdByForm(@Param("orgCode")String orgCode, @Param("formCode") String formCode);

    List<ReportVersionVo> getReportVersionListByOrg(@Param("orgCode")String orgCode);
}
