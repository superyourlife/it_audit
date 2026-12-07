package com.szkingdom.module.warningnotice.dao;

import com.szkingdom.module.warningnotice.model.WarningNotice;
import com.szkingdom.module.warningnotice.model.WarningNoticeAttachment;
import com.szkingdom.module.warningnotice.model.WarningNoticeReceipt;
import com.szkingdom.module.warningnotice.vo.request.NoticePageRequest;
import com.szkingdom.module.warningnotice.vo.response.NoticeListVo;
import com.szkingdom.module.warningnotice.vo.response.NoticeSummaryVo;
import com.szkingdom.module.warningnotice.vo.response.ReceiptListVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface WarningNoticeDao {

    /**
     * 查询监管端通报列表，并在 XML 中聚合接收机构数、反馈数、待审核数和逾期数。
     */
    List<NoticeListVo> selectNoticePage(NoticePageRequest request);

    /**
     * 查询监管端通报列表顶部统计，过滤条件与列表查询保持一致但不受分页影响。
     */
    NoticeSummaryVo selectNoticeSummary(NoticePageRequest request);

    /**
     * 按 noticeId 和 tenantId 查询通报主表；tenantId 为空时匹配 tenant_id is null。
     */
    WarningNotice selectNoticeById(@Param("noticeId") String noticeId, @Param("tenantId") String tenantId);

    /**
     * 新增通报主表记录，noticeId、noticeNo 由 service 层生成。
     */
    int insertNotice(WarningNotice notice);

    /**
     * 更新通报主表基本信息、状态和发布时间，不更新通报编号。
     */
    int updateNotice(WarningNotice notice);

    /**
     * 删除未发布草稿；SQL 中带 status='DRAFT' 条件，避免删除已发布通报。
     */
    int deleteDraft(@Param("noticeId") String noticeId, @Param("tenantId") String tenantId);

    /**
     * 删除指定通报下的机构接收明细，用于发布前重建目标机构接收数据。
     */
    int deleteReceipts(@Param("noticeId") String noticeId, @Param("tenantId") String tenantId);

    /**
     * 新增单个机构接收明细；一个目标机构对应一条 receipt。
     */
    int insertReceipt(WarningNoticeReceipt receipt);

    /**
     * 回写接收明细的流程实例 ID、流程状态和业务节点；processInstanceId 为空时 SQL 保留原值。
     */
    int updateReceiptWorkflow(@Param("receiptId") String receiptId,
                              @Param("processInstanceId") String processInstanceId,
                              @Param("workflowStatus") String workflowStatus,
                              @Param("workflowNode") String workflowNode,
                              @Param("tenantId") String tenantId);

    /**
     * 按流程实例 ID 兜底更新接收明细流程状态，用于流程结束回调缺少 businessKey 的场景。
     */
    int updateReceiptWorkflowByProcessInstance(@Param("processInstanceId") String processInstanceId,
                                               @Param("workflowStatus") String workflowStatus,
                                               @Param("workflowNode") String workflowNode);

    /**
     * 查询 workflow 当前运行任务 ID，退回或提交操作需要 taskId 精确定位待办。
     */
    String selectCurrentWorkflowTaskId(@Param("processInstanceId") String processInstanceId);

    /**
     * 查询 workflow 当前运行任务节点 ID，机构提交反馈时用于定位当前机构填报节点。
     */
    String selectCurrentWorkflowActivityId(@Param("processInstanceId") String processInstanceId);

    /**
     * 当指定通报下不存在未通过或未完成流程的接收明细时，将通报主表状态置为 COMPLETED。
     */
    int completeNoticeIfAllReceiptsDone(@Param("noticeId") String noticeId, @Param("tenantId") String tenantId);

    /**
     * 补偿历史通报状态：已启动流程的接收明细均完成时，将通报主表置为 COMPLETED。
     */
    int completeEligibleNotices(@Param("tenantId") String tenantId, @Param("creatorNo") String creatorNo);

    /**
     * 将机构接收明细从 UNREAD 标记为 READ，并记录阅读时间。
     */
    int markRead(@Param("receiptId") String receiptId, @Param("tenantId") String tenantId);

    /**
     * 记录催办动作，累加 urge_count 并更新 last_urge_time，不触发外部通知。
     */
    int urgeReceipt(@Param("receiptId") String receiptId, @Param("tenantId") String tenantId);

    /**
     * 查询指定通报下所有机构接收明细，并关联通报主表和最新反馈提交时间。
     */
    List<ReceiptListVo> selectReceipts(@Param("noticeId") String noticeId, @Param("tenantId") String tenantId);

    /**
     * 按 receiptId 查询单条接收明细详情，用于反馈保存、审核流转等服务端内部校验。
     */
    ReceiptListVo selectReceipt(@Param("receiptId") String receiptId, @Param("tenantId") String tenantId);

    /**
     * 按 receiptId 和 orgCode 查询接收明细，用于机构端详情防止跨机构访问。
     */
    ReceiptListVo selectReceiptByOrg(@Param("receiptId") String receiptId, @Param("orgCode") String orgCode, @Param("tenantId") String tenantId);

    /**
     * 删除业务附件关系；bizType 区分 NOTICE 通报附件和 FEEDBACK 反馈附件。
     */
    int deleteAttachments(@Param("bizId") String bizId, @Param("bizType") String bizType, @Param("tenantId") String tenantId);

    /**
     * 保存预警通报业务与文件管理模块文件之间的附件关系。
     */
    int insertAttachment(WarningNoticeAttachment attachment);

    /**
     * 查询指定业务对象的附件关系；文件本体仍由文件管理模块负责。
     */
    List<WarningNoticeAttachment> selectAttachments(@Param("bizId") String bizId, @Param("bizType") String bizType, @Param("tenantId") String tenantId);

}
