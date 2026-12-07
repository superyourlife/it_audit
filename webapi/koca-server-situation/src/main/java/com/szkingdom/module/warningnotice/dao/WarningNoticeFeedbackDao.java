package com.szkingdom.module.warningnotice.dao;

import com.szkingdom.module.warningnotice.model.WarningNoticeAudit;
import com.szkingdom.module.warningnotice.model.WarningNoticeFeedback;
import com.szkingdom.module.warningnotice.vo.request.AuditPageRequest;
import com.szkingdom.module.warningnotice.vo.request.FeedbackPageRequest;
import com.szkingdom.module.warningnotice.vo.response.AuditListVo;
import com.szkingdom.module.warningnotice.vo.response.ReceiptListVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface WarningNoticeFeedbackDao {

    /**
     * 查询反馈审核列表；XML 限定 submit_status=SUBMITTED，并关联通报、接收明细和最新审核记录。
     */
    List<AuditListVo> selectAuditPage(AuditPageRequest request);

    /**
     * 查询某个通报下所有已提交反馈和最新审核结果，用于监管端通报详情。
     */
    List<AuditListVo> selectAuditByNoticeId(@Param("noticeId") String noticeId, @Param("tenantId") String tenantId);

    /**
     * 查询某条接收明细下的反馈审核记录，用于机构端详情。
     */
    List<AuditListVo> selectAuditByReceiptId(@Param("receiptId") String receiptId, @Param("tenantId") String tenantId);

    /**
     * 按 receiptId 和 orgCode 查询反馈审核记录，用于机构端防止跨机构查看。
     */
    List<AuditListVo> selectAuditByReceiptIdAndOrg(@Param("receiptId") String receiptId, @Param("orgCode") String orgCode, @Param("tenantId") String tenantId);

    /**
     * 查询机构端“我的通报”列表；以接收明细为主，关联非草稿通报和最新反馈。
     */
    List<ReceiptListVo> selectInstitutionPage(FeedbackPageRequest request);

    /**
     * 按 feedbackId 查询反馈主记录，用于编辑反馈或监管审核。
     */
    WarningNoticeFeedback selectFeedback(@Param("feedbackId") String feedbackId, @Param("tenantId") String tenantId);

    /**
     * 查询某条接收明细最近一次反馈；被退回后再次提交时 service 层会据此新建反馈版本。
     */
    WarningNoticeFeedback selectLatestByReceipt(@Param("receiptId") String receiptId, @Param("tenantId") String tenantId);

    /**
     * 新增机构反馈记录，feedbackId 由 service 层通过 KOCA IdGenerator 生成。
     */
    int insertFeedback(WarningNoticeFeedback feedback);

    /**
     * 更新机构反馈内容、提交状态、审核状态和流程节点。
     */
    int updateFeedback(WarningNoticeFeedback feedback);

    /**
     * 同步接收明细上的反馈状态和审核状态，供列表页直接展示当前处理进度。
     */
    int updateReceiptStatus(@Param("receiptId") String receiptId, @Param("feedbackStatus") String feedbackStatus, @Param("auditStatus") String auditStatus, @Param("tenantId") String tenantId);

    /**
     * 新增监管审核流水；每次审核通过或退回都会插入一条记录。
     */
    int insertAudit(WarningNoticeAudit audit);
}
