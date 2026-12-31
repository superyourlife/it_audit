package com.szkingdom.module.warnNotice.dao;

import com.szkingdom.module.warnNotice.dto.WarnNoticeOrgDto;
import com.szkingdom.module.warnNotice.dto.WarnNoticePageDto;
import com.szkingdom.module.warnNotice.dto.WarnNoticeReceiptQueryDto;
import com.szkingdom.module.warnNotice.model.*;
import com.szkingdom.module.warnNotice.vo.*;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface WarnNoticeDao {

    LocalDateTime databaseTime();

    // ===== 通报 =====
    WarnNotice selectNoticeById(@Param("noticeId") String noticeId);

    /** 锁住主单并返回当前状态，不存在返回 null。 */
    String lockNotice(@Param("noticeId") String noticeId);

    int countNoticeNo(@Param("noticeNo") String noticeNo);

    int insertNotice(WarnNotice notice);

    int updateDraft(WarnNotice notice);

    int publishNotice(@Param("noticeId") String noticeId, @Param("deadlineTime") LocalDateTime deadlineTime,
                      @Param("targetCount") int targetCount, @Param("now") LocalDateTime now);

    int changeStatus(@Param("noticeId") String noticeId, @Param("from") String from, @Param("to") String to, @Param("now") LocalDateTime now);

    int withdrawNotice(@Param("noticeId") String noticeId, @Param("now") LocalDateTime now);

    int archiveNotice(@Param("noticeId") String noticeId, @Param("archiveType") String archiveType,
                      @Param("archivedBy") String archivedBy, @Param("now") LocalDateTime now);

    int completeNotice(@Param("noticeId") String noticeId, @Param("completedAt") LocalDateTime completedAt, @Param("now") LocalDateTime now);

    int deleteNotice(@Param("noticeId") String noticeId);

    List<WarnNotice> selectFinished(@Param("noticeId") String noticeId);

    List<String> selectArchivable(@Param("before") LocalDateTime before);

    WarnNoticeListVo selectListItem(@Param("noticeId") String noticeId);

    List<WarnNoticeListVo> selectChildren(@Param("noticeIds") List<String> noticeIds);

    List<WarnNoticeListVo> selectRegulatorPage(WarnNoticePageDto request);

    // ===== 机构、账号 =====
    List<WarnNoticeOrgDto> selectOrgs(@Param("codes") List<String> codes);

    List<WarnNoticeOrgNameVo> selectOrgsByName(@Param("names") List<String> names);

    List<WarnNoticeOrgNameVo> selectAllOrgs();

    WarnNoticeContactVo selectContact(@Param("userNo") String userNo);

    List<String> selectOrgsWithRole(@Param("codes") List<String> codes, @Param("roleNos") List<String> roleNos, @Param("roleName") String roleName);

    // ===== 回执 =====
    int insertReceipts(@Param("list") List<WarnNoticeReceipt> list);

    List<String> selectIssuedOrgCodes(@Param("sourceId") String sourceId, @Param("sourceType") String sourceType, @Param("publisherUnit") String publisherUnit);

    List<WarnNoticeReceiptVo> selectReceiptsByCondition(WarnNoticeReceiptQueryDto request);

    List<WarnNoticeReceiptVo> selectReceiptsForExport(@Param("noticeId") String noticeId);

    WarnNoticeReceiptVo selectReceipt(@Param("receiptId") String receiptId);

    String selectReceiptIdByOrg(@Param("noticeId") String noticeId, @Param("orgCode") String orgCode);

    int markRead(@Param("receiptId") String receiptId, @Param("name") String name, @Param("phone") String phone,
                 @Param("finish") boolean finish, @Param("now") LocalDateTime now);

    int saveFeedbackDraft(@Param("receiptId") String receiptId, @Param("revision") int revision, @Param("json") String json, @Param("now") LocalDateTime now);

    int submitFeedback(WarnNoticeFeedback feedback);

    int reviewReceipt(@Param("receiptId") String receiptId, @Param("status") String status,
                      @Param("doneTime") LocalDateTime doneTime, @Param("now") LocalDateTime now);

    int markUrged(@Param("receiptId") String receiptId, @Param("now") LocalDateTime now);

    List<WarnNoticeReceiptVo> selectInstitutionPage(WarnNoticePageDto request);

    WarnNoticeSummaryVo selectReceiverSummary(@Param("receiverCode") String receiverCode, @Param("audiences") List<String> audiences);

    List<WarnNoticeTypeSummaryVo> selectReceiverTypeSummary(@Param("receiverCode") String receiverCode, @Param("audiences") List<String> audiences);

    // ===== 反馈流水 =====
    int insertEvent(@Param("eventId") String eventId, @Param("receiptId") String receiptId, @Param("type") String type,
                    @Param("actor") String actor, @Param("opinion") String opinion, @Param("revision") int revision,
                    @Param("content") String content, @Param("now") LocalDateTime now);

    List<WarnNoticeEventVo> selectEvents(@Param("receiptId") String receiptId);

    // ===== 附件 =====
    int insertAttachment(WarnNoticeAttachment attachment);

    /** fileIds 为空表示删除该业务的全部附件记录。 */
    int deleteAttachments(@Param("bizId") String bizId, @Param("bizType") String bizType, @Param("fileIds") List<String> fileIds);

    List<String> selectFilesInUse(@Param("fileIds") List<String> fileIds);

    List<WarnNoticeAttachmentVo> selectAttachments(@Param("bizId") String bizId, @Param("bizType") String bizType);

    List<WarnNoticeAttachmentVo> selectFeedbackAttachments(@Param("noticeId") String noticeId);

    // ===== 审核 =====
    int insertAudit(WarnNoticeAudit audit);

    List<WarnNoticeAuditVo> selectAudits(@Param("noticeId") String noticeId, @Param("auditType") String auditType, @Param("receiptId") String receiptId);

    int insertOpinion(@Param("opinionId") String opinionId, @Param("audit") WarnNoticeAudit audit, @Param("orgName") String orgName,
                      @Param("senderName") String senderName, @Param("receiverCode") String receiverCode);

    List<WarnNoticeOpinionVo> selectOpinionPage(WarnNoticePageDto request);

    int markOpinionRead(@Param("opinionId") String opinionId, @Param("receiverCode") String receiverCode, @Param("now") LocalDateTime now);

    String selectOpinionReceipt(@Param("opinionId") String opinionId, @Param("receiverCode") String receiverCode);

    // ===== 抄送 =====
    int insertCcs(@Param("list") List<WarnNoticeCc> list);

    List<WarnNoticeListVo> selectCcPage(WarnNoticePageDto request);

    List<WarnNoticeCcVo> selectCcs(@Param("noticeId") String noticeId);

    int countCc(@Param("noticeId") String noticeId, @Param("receiverCode") String receiverCode, @Param("audiences") List<String> audiences);

    int markCcRead(@Param("noticeId") String noticeId, @Param("receiverCode") String receiverCode,
                   @Param("name") String name, @Param("phone") String phone, @Param("now") LocalDateTime now);

    // ===== 撤回清除，都是单表删除，供双网同步记录删除日志 =====
    int deleteEvents(@Param("noticeId") String noticeId);

    int deleteFeedbackAttachments(@Param("noticeId") String noticeId);

    int deleteFeedbackAudits(@Param("noticeId") String noticeId);

    int deleteAudits(@Param("noticeId") String noticeId);

    int deleteOpinions(@Param("noticeId") String noticeId);

    int deleteReminds(@Param("noticeId") String noticeId);

    int deleteCcs(@Param("noticeId") String noticeId);

    int deleteReceipts(@Param("noticeId") String noticeId);

    List<String> selectStaleReceipts();

    int deleteReceiptById(@Param("receiptId") String receiptId);

    int deleteEventsByReceipt(@Param("receiptId") String receiptId);

    // ===== 提醒 =====
    int insertRemind(@Param("remindId") String remindId, @Param("noticeId") String noticeId, @Param("receiptId") String receiptId,
                     @Param("orgCode") String orgCode, @Param("type") String type, @Param("key") String key, @Param("now") LocalDateTime now);

    List<WarnNoticeReceiptVo> selectDueReminds(@Param("type") String type, @Param("threshold") LocalDateTime threshold, @Param("now") LocalDateTime now);

    List<WarnNoticeReceiptVo> selectUrgeable(@Param("noticeId") String noticeId, @Param("receiptIds") List<String> receiptIds);

    int countRemind(@Param("receiptId") String receiptId, @Param("type") String type, @Param("key") String key);

    List<WarnNoticeRemindVo> selectReceiverReminds(@Param("receiverCode") String receiverCode, @Param("audiences") List<String> audiences);

    int markRemindsRead(@Param("receiptId") String receiptId, @Param("receiverCode") String receiverCode, @Param("now") LocalDateTime now);

    // ===== 定时任务 =====
    int insertSchedule(WarnSchedule schedule);

    int updateSchedule(WarnSchedule schedule);

    List<WarnSchedule> selectSchedulePage(WarnNoticePageDto request);

    WarnSchedule selectSchedule(@Param("scheduleId") String scheduleId);

    List<WarnNoticeListVo> selectScheduleRuns(@Param("scheduleId") String scheduleId);

    List<String> selectDueSchedules(@Param("now") LocalDateTime now);

    int claimSchedule(@Param("scheduleId") String scheduleId, @Param("expected") LocalDateTime expected, @Param("next") LocalDateTime next,
                      @Param("status") String status, @Param("now") LocalDateTime now);

    int failSchedule(@Param("scheduleId") String scheduleId, @Param("error") String error, @Param("now") LocalDateTime now);

    int terminateSchedule(@Param("scheduleId") String scheduleId, @Param("by") String by, @Param("now") LocalDateTime now);
}
