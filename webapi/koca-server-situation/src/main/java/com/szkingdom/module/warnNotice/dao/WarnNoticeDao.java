package com.szkingdom.module.warnNotice.dao;

import com.szkingdom.module.warnNotice.dto.WarnNoticePageDto;
import com.szkingdom.module.warnNotice.dto.WarnNoticeReceiptQueryDto;
import com.szkingdom.module.warnNotice.model.*;
import com.szkingdom.module.warnNotice.vo.*;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface WarnNoticeDao {
    LocalDateTime databaseTime();
    int assignedCc(@Param("id") String id,@Param("user") String user);
    String lockFormNotice(@Param("id") String noticeId);
    String formDraft(@Param("id") String receiptId);
    java.util.List<java.util.Map<String,Object>> formEvents(@Param("id") String receiptId);
    int writeForm(@Param("id") String id, @Param("revision") int revision, @Param("action") String action,
                  @Param("json") String json, @Param("actor") String actor, @Param("userId") String userId, @Param("org") String org);
    int formEvent(@Param("eventId") String eventId, @Param("id") String id, @Param("node") String node,
                  @Param("actor") String actor, @Param("opinion") String opinion, @Param("revision") int revision);
    int completeForm(@Param("id") String noticeId);

    List<WarnNoticeListVo> selectRegulatorPage(WarnNoticePageDto request);

    List<WarnNoticeReceiptVo> selectInstitutionPage(WarnNoticePageDto request);

    List<WarnNoticeTypeSummaryVo> selectInstitutionTypeSummary(WarnNoticePageDto request);

    WarnNotice selectNoticeById(@Param("noticeId") String noticeId);

    WarnNotice lockNoticeForForward(@Param("noticeId") String noticeId);

    List<String> selectReceiptOrgCodes(@Param("noticeId") String noticeId);

    int insertNotice(WarnNotice notice);

    int updateNoticeForAudit(WarnNotice notice);

    int updateNoticeAuditResult(@Param("noticeId") String noticeId,
                                @Param("noticeStatus") String noticeStatus,
                                @Param("publishTime") LocalDateTime publishTime,
                                @Param("updatedAt") LocalDateTime updatedAt);

    int updateNoticeCompleted(@Param("noticeId") String noticeId, @Param("updatedAt") LocalDateTime updatedAt);

    int insertReceipt(@Param("list") List<WarnNoticeReceipt> list);

    int deleteReceipts(@Param("noticeId") String noticeId);

    List<WarnNoticeReceiptVo> selectReceipts(@Param("noticeId") String noticeId);

    List<WarnNoticeReceiptVo> selectReceiptsByCondition(WarnNoticeReceiptQueryDto request);

    List<WarnNoticeReceiptVo> selectReceiptsForExport(@Param("noticeId") String noticeId,@Param("isForWard") String isForWard);

    WarnNoticeReceiptVo selectReceipt(@Param("receiptId") String receiptId);

    WarnNoticeReceiptVo selectReceiptByOrg(@Param("receiptId") String receiptId);

    int markRead(@Param("receiptId") String receiptId);

    int updateUrgeTimeByNotice(@Param("noticeId") String noticeId);

    int updateReceiptFeedback(WarnNoticeFeedback feedback);

    WarnNoticeFeedback selectFeedbackByReceipt(@Param("receiptId") String receiptId);

    List<WarnNoticeFeedbackVo> selectFeedbacksByNotice(@Param("noticeId") String noticeId);

    int updateOverdueReceipts();

    int insertAttachment(WarnNoticeAttachment attachment);

    int deleteAttachments(@Param("bizId") String bizId, @Param("bizType") String bizType);

    List<WarnNoticeAttachmentVo> selectAttachments(@Param("bizId") String bizId, @Param("bizType") String bizType);

    int insertAudit(WarnNoticeAudit audit);

    List<WarnNoticeAuditVo> selectAudits(@Param("noticeId") String noticeId,@Param("orgCode") String orgCode);

    int deleteCc(@Param("noticeId") String noticeId);

    int countUnsubmittedReceipts(@Param("noticeId") String noticeId);

    List<WarnNoticeTypeSummaryVo> selectTypeSummary(WarnNoticePageDto query);

    void batchInsertCc(@Param("ccList") List<WarnNoticeCc> ccList);

    List<WarnNoticeListVo> queryCCPage(WarnNoticePageDto request);

    void markccRead(@Param("noticeId") String noticeId);

    int searchUrgeInfoById(@Param("noticeId") String noticeId);

    void updateReceiptFeedbackStatus(@Param("noticeId") String noticeId,@Param("orgCode") String orgCode,@Param("auditStatus") String auditStatus);

    void delAudit(@Param("noticeId") String noticeId,@Param("orgCode") String orgCode);
}
