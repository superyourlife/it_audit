package com.szkingdom.module.warningnotice.service.impl;

import com.szkingdom.koca.admin.user.service.UserInfoService;
import com.szkingdom.koca.auth.bean.AuthRole;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.koca.core.protocol.PageListResult;
import com.szkingdom.koca.idgenerator.IdGenerator;
import com.szkingdom.module.warnNotice.util.WarnNoticeContext;
import com.szkingdom.module.warningnotice.dao.WarningNoticeDao;
import com.szkingdom.module.warningnotice.dao.WarningNoticeFeedbackDao;
import com.szkingdom.module.warningnotice.dao.WarningNoticeOrgDao;
import com.szkingdom.module.warningnotice.model.*;
import com.szkingdom.module.warningnotice.service.WarningNoticeService;
import com.szkingdom.module.warningnotice.service.WarningNoticeWorkflowService;
import com.szkingdom.module.warningnotice.util.WarningNoticeContext;
import com.szkingdom.module.warningnotice.vo.request.*;
import com.szkingdom.module.warningnotice.vo.response.*;
import com.szkingdom.workflow.model.vo.ProcessInstanceVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class WarningNoticeServiceImpl implements WarningNoticeService {

    private static final String STATUS_DRAFT = "DRAFT";
    private static final String STATUS_FEEDBACKING = "FEEDBACKING";
    private static final String READ_UNREAD = "UNREAD";
    private static final String FEEDBACK_PENDING = "PENDING";
    private static final String FEEDBACK_SUBMITTED = "SUBMITTED";
    private static final String FEEDBACK_DRAFT = "DRAFT";
    private static final String AUDIT_NONE = "NONE";
    private static final String AUDIT_AUDITING = "AUDITING";
    private static final String AUDIT_PASSED = "PASSED";
    private static final String AUDIT_REJECTED = "REJECTED";
    private static final String ID_NOTICE = "TB_IT_AUDIT_WN_NOTICE";
    private static final String ID_RECEIPT = "TB_IT_AUDIT_WN_RECEIPT";
    private static final String ID_FEEDBACK = "TB_IT_AUDIT_WN_FEEDBACK";
    private static final String ID_AUDIT = "TB_IT_AUDIT_WN_AUDIT";
    private static final String ID_ATTACHMENT = "TB_IT_AUDIT_WN_ATTACH";
    private static final DateTimeFormatter NOTICE_NO_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final WarningNoticeDao noticeDao;
    private final WarningNoticeFeedbackDao feedbackDao;
    private final WarningNoticeOrgDao warningNoticeOrgDao;
    private final WarningNoticeWorkflowService workflowService;
    private final IdGenerator idGenerator;

    @Autowired
    private UserInfoService userInfoService;

    /**
     * 查询监管端通报列表，按当前租户和查询条件返回通报汇总、反馈数、待审核数等统计信息。
     * <p>逻辑思路：
     * 1. currentTenantId() 统一解析租户；解析不到时保持 null，SQL 中会走 tenant_id is null；
     * 2. likeKeyword() 只在有关键字时拼接 %，避免空关键字影响索引和查询条件；
     * 3. noticeDao.selectNoticePage() 由 MyBatis XML 聚合接收机构数、反馈数、待审核数、逾期数。
     * <p>该方法不做状态更新，也不触发 workflow。
     */
    @Override
    public List<NoticeListVo> queryRegulatorPage(NoticePageRequest request) {
        fillRegulatorNoticeQuery(request);
        noticeDao.completeEligibleNotices(request.getTenantId(), request.getCreatorNo());
        log.debug("查询监管端通报列表，tenantId={}, creatorNo={}, status={}, noticeType={}",
            request.getTenantId(), request.getCreatorNo(), request.getStatus(), request.getNoticeType());
        return noticeDao.selectNoticePage(request);
    }

    @Override
    public NoticeSummaryVo queryRegulatorSummary(NoticePageRequest request) {
        fillRegulatorNoticeQuery(request);
        noticeDao.completeEligibleNotices(request.getTenantId(), request.getCreatorNo());
        NoticeSummaryVo summary = noticeDao.selectNoticeSummary(request);
        return summary == null ? new NoticeSummaryVo() : summary;
    }

    /**
     * 保存监管端通报草稿，落库通报主信息、附件和已选机构明细，但不启动流程。
     * <p>逻辑思路：
     * 1. 委托 saveNotice() 处理新增/编辑差异，状态传 DRAFT；
     * 2. saveNotice() 会重建 NOTICE 类型附件关系；
     * 3. saveDraftReceipts() 重建草稿已选机构明细，供详情接口回显；
     * 4. 草稿保存完成后返回 noticeId，供前端继续编辑。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String saveDraft(NoticeSaveRequest request) {
        validateNoticeRequest(request, false);
        String tenantId = currentTenantId();
        validateDraftEditable(request, tenantId);
        String noticeId = saveNotice(request, STATUS_DRAFT);
        int targetOrgCount = saveDraftReceipts(noticeId, request.getTargetOrgs(), tenantId);
        log.info("保存通报草稿完成，noticeId={}, tenantId={}, targetOrgCount={}", noticeId, tenantId, targetOrgCount);
        return noticeId;
    }

    /**
     * 发布通报，保存通报信息后按目标机构生成接收明细，并为每个机构启动独立流程实例。
     * <p>逻辑思路：
     * 1. 先调用 saveNotice() 保存通报主表和附件，并将状态置为 FEEDBACKING；
     * 2. deleteReceipts() 清理当前通报旧接收明细，支持编辑后重新选择下发机构；
     * 3. 每个目标机构生成一条 TB_IT_AUDIT_WN_RECEIPT，初始为未读、待反馈、未审核、流程处理中；
     * 4. workflowService.startProcess() 按 receiptId 启动独立流程实例，bizType 固定 WARNING_NOTICE；
     * 5. updateReceiptWorkflow() 将流程实例 ID 回写到接收明细，后续反馈和审核都靠该明细继续流转。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public NoticePublishResultVo publish(NoticeSaveRequest request) {
        validateNoticeRequest(request, true);
        String noticeId = saveNotice(request, STATUS_FEEDBACKING);
        String tenantId = currentTenantId();
        int targetOrgCount = request.getTargetOrgs() == null ? 0 : request.getTargetOrgs().size();
        NoticePublishResultVo result = new NoticePublishResultVo();
        result.setNoticeId(noticeId);
        result.setTargetOrgCount(targetOrgCount);
        log.info("开始发布通报，noticeId={}, tenantId={}, targetOrgCount={}", noticeId, tenantId, targetOrgCount);
        int deletedReceiptCount = noticeDao.deleteReceipts(noticeId, tenantId);
        log.debug("发布通报前已清理旧接收明细，noticeId={}, tenantId={}, deletedReceiptCount={}",
            noticeId, tenantId, deletedReceiptCount);
        if (!CollectionUtils.isEmpty(request.getTargetOrgs())) {
            LocalDateTime now = LocalDateTime.now();
            WarningNotice notice = noticeDao.selectNoticeById(noticeId, tenantId);
            for (WarningNoticeOrg org : request.getTargetOrgs()) {
                List<OrgUserVo> orgUsers = queryOrgUsers(org);
                boolean hasOrgUsers = !CollectionUtils.isEmpty(orgUsers);
                WarningNoticeReceipt receipt = new WarningNoticeReceipt();
                receipt.setReceiptId(nextId(ID_RECEIPT));
                receipt.setTenantId(tenantId);
                receipt.setNoticeId(noticeId);
                receipt.setOrgCode(org.getOrgCode());
                receipt.setOrgName(org.getOrgName());
                receipt.setOrgType(org.getOrgType());
                receipt.setReadStatus(READ_UNREAD);
                receipt.setFeedbackStatus(FEEDBACK_PENDING);
                receipt.setAuditStatus(AUDIT_NONE);
                receipt.setOverdueFlag("0");
                receipt.setUrgeCount(0);
                receipt.setWorkflowStatus(hasOrgUsers ? WarningNoticeWorkflowService.WORKFLOW_STATUS_RUNNING : null);
                receipt.setWorkflowNode(WarningNoticeWorkflowService.WORKFLOW_NODE_PROCESS);
                receipt.setCreateTime(now);
                receipt.setUpdateTime(now);
                noticeDao.insertReceipt(receipt);
                log.debug("发布通报已生成机构接收明细，noticeId={}, receiptId={}, orgCode={}, tenantId={}",
                    noticeId, receipt.getReceiptId(), org.getOrgCode(), tenantId);
                if (!hasOrgUsers) {
                    result.getSkippedOrgs().add(org);
                    log.warn("发布通报跳过流程启动，机构未配置关联人员，noticeId={}, receiptId={}, orgCode={}, orgName={}",
                        noticeId, receipt.getReceiptId(), org.getOrgCode(), org.getOrgName());
                    continue;
                }
                ProcessInstanceVO processInstanceVO = workflowService.startProcess(WarningNoticeContext.currentUserNo(), notice, receipt, orgUsers);
                noticeDao.updateReceiptWorkflow(receipt.getReceiptId(),
                    processInstanceVO == null ? null : processInstanceVO.getProcessInstanceId(),
                    WarningNoticeWorkflowService.WORKFLOW_STATUS_RUNNING,
                    WarningNoticeWorkflowService.WORKFLOW_NODE_PROCESS, tenantId);
                result.setSentOrgCount(result.getSentOrgCount() + 1);
                log.debug("发布通报已回写流程实例，noticeId={}, receiptId={}, processInstanceId={}, tenantId={}",
                    noticeId, receipt.getReceiptId(),
                    processInstanceVO == null ? null : processInstanceVO.getProcessInstanceId(), tenantId);
            }
        }
        result.setSkippedOrgCount(result.getSkippedOrgs().size());
        result.setWarningMessage(buildNoUserWarning(result.getSkippedOrgs()));
        log.info("发布通报完成，noticeId={}, tenantId={}, targetOrgCount={}, sentOrgCount={}, skippedOrgCount={}",
            noticeId, tenantId, targetOrgCount, result.getSentOrgCount(), result.getSkippedOrgCount());
        return result;
    }

    /**
     * 查询监管端通报详情，组装主表、通报附件、机构接收明细和反馈审核记录。
     * <p>逻辑思路：
     * 1. selectNoticeById() 查询通报主表；
     * 2. selectAttachments() 按 bizType=NOTICE 查询通报附件；
     * 3. selectReceipts() 查询所有下发机构接收明细；
     * 4. selectAuditByNoticeId() 查询该通报下所有反馈和最新审核记录；
     * 5. 页面当前只展示一组反馈附件，因此有反馈时取首条反馈的 FEEDBACK 附件。
     */
    @Override
    public NoticeDetailVo detail(String noticeId) {
        String tenantId = currentTenantId();
        log.debug("查询通报详情，noticeId={}, tenantId={}", noticeId, tenantId);
        NoticeDetailVo detail = new NoticeDetailVo();
        detail.setNotice(noticeDao.selectNoticeById(noticeId, tenantId));
        detail.setNoticeAttachments(noticeDao.selectAttachments(noticeId, "NOTICE", tenantId));
        detail.setReceipts(noticeDao.selectReceipts(noticeId, tenantId));
        detail.setFeedbacks(feedbackDao.selectAuditByNoticeId(noticeId, tenantId));
        if (!CollectionUtils.isEmpty(detail.getFeedbacks())) {
            detail.setFeedbackAttachments(noticeDao.selectAttachments(detail.getFeedbacks().get(0).getFeedbackId(), "FEEDBACK", tenantId));
        }
        return detail;
    }

    /**
     * 删除未发布草稿，清理草稿通报、附件和可能残留的接收明细。
     * <p>逻辑思路：
     * 1. 先删除 NOTICE 附件关系，避免草稿主表删除后附件关系残留；
     * 2. 再删除接收明细，兼容编辑或异常情况下草稿残留接收数据；
     * 3. deleteDraft() 的 SQL 带 status='DRAFT' 条件，防止误删已发布通报。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDraft(String noticeId) {
        String tenantId = currentTenantId();
        log.info("删除通报草稿，noticeId={}, tenantId={}", noticeId, tenantId);
        noticeDao.deleteAttachments(noticeId, "NOTICE", tenantId);
        noticeDao.deleteReceipts(noticeId, tenantId);
        noticeDao.deleteDraft(noticeId, tenantId);
    }

    /**
     * 记录催办数据，只更新机构接收明细的催办次数和最近催办时间，不发送 MQ、邮件或短信。
     * <p>逻辑思路：
     * 1. receiptIds 不为空时按指定接收明细催办，适合页面勾选机构后批量催办；
     * 2. receiptIds 为空但 noticeId 不为空时，先查询通报下全部接收明细，再过滤仍需机构反馈的明细；
     * 3. urgeReceipt() 只累加 urge_count 和 last_urge_time，当前需求不接入外部通知通道。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void urge(UrgeRequest request) {
        String tenantId = currentTenantId();
        if (!CollectionUtils.isEmpty(request.getReceiptIds())) {
            request.getReceiptIds().stream()
                .map(receiptId -> noticeDao.selectReceipt(receiptId, tenantId))
                .filter(this::canUrgeReceipt)
                .forEach(row -> noticeDao.urgeReceipt(row.getReceiptId(), tenantId));
            log.info("按接收明细催办完成，tenantId={}, receiptCount={}", tenantId, request.getReceiptIds().size());
            return;
        }
        if (StringUtils.isNotBlank(request.getNoticeId())) {
            noticeDao.selectReceipts(request.getNoticeId(), tenantId).stream()
                .filter(this::canUrgeReceipt)
                .forEach(row -> noticeDao.urgeReceipt(row.getReceiptId(), tenantId));
            log.info("按通报催办完成，noticeId={}, tenantId={}", request.getNoticeId(), tenantId);
        }
    }

    /**
     * 查询监管端预警报送审核列表，返回机构反馈及最新审核意见。
     * <p>逻辑思路：
     * 1. 补齐 tenantId 和模糊查询关键字；
     * 2. feedbackDao.selectAuditPage() 只查询 submit_status=SUBMITTED 的反馈；
     * 3. XML 中关联通报、接收明细和最新审核记录，并按 tab/auditStatus 区分待审、通过、退回。
     */
    @Override
    public List<AuditListVo> queryAuditPage(AuditPageRequest request) {
        request.setTenantId(currentTenantId());
        request.setKeyword(likeKeyword(request.getKeyword()));
        log.debug("查询预警报送审核列表，tenantId={}, auditStatus={}, tab={}",
            request.getTenantId(), request.getAuditStatus(), request.getTab());
        return feedbackDao.selectAuditPage(request);
    }

    /**
     * 提交监管端审核结论：通过时推进流程到完成节点，退回时回到机构处理节点。
     * <p>逻辑思路：
     * 1. 以 feedbackId 查询反馈记录，并继续查询对应接收明细和通报主表；
     * 2. 将前端 PASS/非 PASS 转换为业务审核状态 PASSED/REJECTED；
     * 3. insertAudit() 保存审核流水，updateFeedback() 同步反馈当前审核状态；
     * 4. updateReceiptStatus() 同步接收明细反馈状态和审核状态；
     * 5. 审核通过时调用 workflow completeTask，完成后将接收明细 workflow_node 置 END；
     * 6. 审核退回时调用 workflow rollback，接收明细 workflow_node 回到 PROCESS；
     * 7. 每次审核通过后调用 completeNoticeIfAllReceiptsDone()，全部机构完成时通报状态置 COMPLETED。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitAudit(AuditSubmitRequest request) {
        validateAuditRequest(request);
        String tenantId = currentTenantId();
        WarningNoticeFeedback feedback = feedbackDao.selectFeedback(request.getFeedbackId(), tenantId);
        if (feedback == null) {
            log.warn("提交审核失败，反馈记录不存在，feedbackId={}, tenantId={}", request.getFeedbackId(), tenantId);
            throw new BizException("200001","反馈记录不存在");
        }
        String result = "PASS".equals(request.getAuditResult()) ? AUDIT_PASSED : AUDIT_REJECTED;
        ReceiptListVo receipt = noticeDao.selectReceipt(feedback.getReceiptId(), tenantId);
        WarningNotice notice = noticeDao.selectNoticeById(feedback.getNoticeId(), tenantId);
        log.info("提交预警反馈审核，feedbackId={}, receiptId={}, noticeId={}, result={}, tenantId={}",
            feedback.getFeedbackId(), feedback.getReceiptId(), feedback.getNoticeId(), result, tenantId);
        WarningNoticeAudit audit = new WarningNoticeAudit();
        audit.setAuditId(nextId(ID_AUDIT));
        audit.setTenantId(tenantId);
        audit.setFeedbackId(feedback.getFeedbackId());
        audit.setReceiptId(feedback.getReceiptId());
        audit.setNoticeId(feedback.getNoticeId());
        audit.setAuditResult(result);
        audit.setAuditOpinion(request.getAuditOpinion());
        audit.setProcessInstanceId(receipt == null ? feedback.getProcessInstanceId() : receipt.getProcessInstanceId());
        audit.setWorkflowNode(AUDIT_PASSED.equals(result)
            ? WarningNoticeWorkflowService.WORKFLOW_NODE_END
            : WarningNoticeWorkflowService.WORKFLOW_NODE_PROCESS);
        audit.setAuditorNo(WarningNoticeContext.currentUserNo());
        audit.setAuditorName(WarningNoticeContext.currentUserName());
        audit.setAuditTime(LocalDateTime.now());
        feedbackDao.insertAudit(audit);
        feedback.setAuditStatus(result);
        feedback.setProcessInstanceId(audit.getProcessInstanceId());
        feedback.setWorkflowNode(audit.getWorkflowNode());
        feedback.setUpdateTime(LocalDateTime.now());
        feedbackDao.updateFeedback(feedback);
        feedbackDao.updateReceiptStatus(feedback.getReceiptId(),
            AUDIT_PASSED.equals(result) ? AUDIT_PASSED : AUDIT_REJECTED, result, tenantId);
        if (receipt != null && notice != null) {
            WarningNoticeReceipt flowReceipt = toWorkflowReceipt(receipt, tenantId);
            if (AUDIT_PASSED.equals(result)) {
                log.info("监管审核通过，准备推进流程，feedbackId={}, receiptId={}, activityId={}, tenantId={}",
                    feedback.getFeedbackId(), feedback.getReceiptId(), request.getActivityId(), tenantId);
                ProcessInstanceVO processInstanceVO;
                try {
                    processInstanceVO = workflowService.completeProcess(WarningNoticeContext.currentUserNo(),
                        notice, flowReceipt, request.getActivityId(), WarningNoticeWorkflowService.WORKFLOW_NODE_END,
                        request.getAuditOpinion());
                } catch (RuntimeException ex) {
                    log.warn("监管审核推进流程失败，feedbackId={}, receiptId={}, noticeId={}, userNo={}, processInstanceId={}, workflowNode={}, workflowStatus={}, auditStatus={}",
                        feedback.getFeedbackId(), feedback.getReceiptId(), feedback.getNoticeId(),
                        WarningNoticeContext.currentUserNo(), receipt.getProcessInstanceId(), receipt.getWorkflowNode(),
                        receipt.getWorkflowStatus(), receipt.getAuditStatus(), ex);
                    throw new IllegalStateException("工作流不存在当前审核待办，请确认流程实例是否已结束或审核节点处理人是否包含当前用户", ex);
                }
                String workflowStatus = workflowService.isCompleted(processInstanceVO)
                    ? WarningNoticeWorkflowService.WORKFLOW_STATUS_COMPLETED
                    : WarningNoticeWorkflowService.WORKFLOW_STATUS_RUNNING;
                noticeDao.updateReceiptWorkflow(feedback.getReceiptId(),
                    processInstanceVO == null ? receipt.getProcessInstanceId() : processInstanceVO.getProcessInstanceId(),
                    workflowStatus, WarningNoticeWorkflowService.WORKFLOW_NODE_END, tenantId);
                noticeDao.completeNoticeIfAllReceiptsDone(feedback.getNoticeId(), tenantId);
                log.info("预警反馈审核通过并推进流程，feedbackId={}, receiptId={}, workflowStatus={}",
                    feedback.getFeedbackId(), feedback.getReceiptId(), workflowStatus);
            } else {
                String rollbackActivityId = request.getRollbackActivityId();
                String taskId = StringUtils.defaultIfBlank(request.getTaskId(),
                    noticeDao.selectCurrentWorkflowTaskId(receipt.getProcessInstanceId()));
                if (StringUtils.isBlank(taskId)) {
                    throw new IllegalStateException("工作流不存在当前审核待办，无法执行预警通报退回");
                }
                log.info("监管审核退回，准备退回流程，feedbackId={}, receiptId={}, processInstanceId={}, taskId={}, activityId={}, rollbackActivityId={}, userNo={}, tenantId={}",
                    feedback.getFeedbackId(), feedback.getReceiptId(), receipt.getProcessInstanceId(), taskId,
                    request.getActivityId(), rollbackActivityId, WarningNoticeContext.currentUserNo(), tenantId);
                List<OrgUserVo> orgUsers = queryOrgUsers(toWarningNoticeOrg(receipt));
                workflowService.rollbackProcess(WarningNoticeContext.currentUserNo(), notice, flowReceipt,
                    request.getActivityId(), taskId, rollbackActivityId, request.getAuditOpinion(), orgUsers);
                noticeDao.updateReceiptWorkflow(feedback.getReceiptId(), receipt.getProcessInstanceId(),
                    WarningNoticeWorkflowService.WORKFLOW_STATUS_RUNNING,
                    WarningNoticeWorkflowService.WORKFLOW_NODE_PROCESS, tenantId);
                log.info("预警反馈审核退回并回到机构处理，feedbackId={}, receiptId={}",
                    feedback.getFeedbackId(), feedback.getReceiptId());
            }
        } else {
            log.warn("提交审核时流程业务数据不完整，仅保存审核状态，feedbackId={}, receiptExists={}, noticeExists={}",
                feedback.getFeedbackId(), receipt != null, notice != null);
        }
    }

    /**
     * 查询当前用户维护的机构分组列表。
     * <p>逻辑思路：
     * 1. 本模块直接查询 TSGZ_ORG_TAG_REL，按 org_tag 聚合出标签列表；
     * 2. 页面可按分组名称关键字、标签过滤；
     * 3. 在本模块内组装分页结果，避免跨服务 Feign 调用。
     */
    @Override
    public PageListResult<GroupListVo> queryGroupPage(GroupPageRequest request) {
        request.setTenantId(currentTenantId());
        request.setOwnerNo(WarningNoticeContext.currentUserNo());
        request.setKeyword(likeKeyword(request.getKeyword()));
        log.debug("查询机构分组列表，tenantId={}, ownerNo={}", request.getTenantId(), request.getOwnerNo());
        List<GroupListVo> groups = warningNoticeOrgDao.selectGroupPage(request);
        fillComposition(groups);
        return new PageListResult<>(groups);
    }

    /**
     * 新增或更新机构分组，并重建分组下的机构明细。
     * <p>逻辑思路：
     * 1. 标签必填；
     * 2. 机构主数据仍来自 koca_org_info_base；
     * 3. 机构标签关系写入 TSGZ_ORG_TAG_REL；
     * 4. 编辑标签时，本模块会重建该标签下的机构关系。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String saveGroup(GroupSaveRequest request) {
        if (StringUtils.isBlank(request.getGroupTag())) {
            throw new BizException("200001","机构分组标签不能为空");
        }
        return saveGroupLocal(request);
    }

    /**
     * 查询机构分组详情，返回分组主信息和分组机构列表。
     * <p>逻辑思路：
     * 1. 本模块按 org_tag 聚合查询标签信息；
     * 2. 查询 TSGZ_ORG_TAG_REL 中该标签下的机构明细；
     * 3. 统一机构表当前不按 tenant_id 过滤。
     */
    @Override
    public GroupDetailVo groupDetail(String groupId) {
        String tenantId = currentTenantId();
        String ownerNo = WarningNoticeContext.currentUserNo();
        log.debug("查询机构分组详情，groupId={}, tenantId={}, ownerNo={}", groupId, tenantId, ownerNo);
        GroupDetailVo detail = new GroupDetailVo();
        detail.setGroup(warningNoticeOrgDao.selectGroup(groupId, ownerNo));
        if (detail.getGroup() != null) {
            detail.setOrgs(warningNoticeOrgDao.selectGroupOrgs(groupId, ownerNo));
        }
        return detail;
    }

    /**
     * 删除当前用户拥有的机构分组，并删除分组机构关系。
     * <p>逻辑思路：
     * 1. 本模块物理删除标签下机构关系；
     * 2. 不删除 koca_org_info_base 机构主数据；
     * 3. 该操作不影响已发布通报和接收明细。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteGroup(String groupId) {
        String tenantId = currentTenantId();
        String ownerNo = WarningNoticeContext.currentUserNo();
        warningNoticeOrgDao.deleteGroup(groupId, ownerNo);
        log.info("删除机构分组完成，groupId={}, tenantId={}, ownerNo={}",
            groupId, tenantId, ownerNo);
    }

    /**
     * 查询机构端我的通报列表，只返回当前机构编码对应的接收数据。
     * <p>逻辑思路：
     * 1. resolveOrgCode() 优先使用请求 orgCode，未传时从登录上下文解析机构编码；
     * 2. 机构编码为空时直接返回空列表，避免机构端看到跨机构数据；
     * 3. selectInstitutionPage() 以接收明细为主表，关联非草稿通报和最新反馈，支撑“我的通报”列表。
     */
    @Override
    public List<ReceiptListVo> queryInstitutionPage(FeedbackPageRequest request) {
        request.setTenantId(currentTenantId());
        request.setOrgCode(resolveOrgCode(request.getOrgCode()));
        request.setKeyword(likeKeyword(request.getKeyword()));
        if (StringUtils.isBlank(request.getOrgCode())) {
            log.warn("查询机构端通报列表失败，未解析到机构编码，tenantId={}", request.getTenantId());
            return Collections.emptyList();
        }
        log.debug("查询机构端通报列表，tenantId={}, orgCode={}", request.getTenantId(), request.getOrgCode());
        return feedbackDao.selectInstitutionPage(request);
    }

    /**
     * 查询机构端通报详情并标记已读，同时返回该机构的反馈和附件信息。
     * <p>逻辑思路：
     * 1. 先解析机构编码，解析不到直接返回空详情；
     * 2. selectReceiptByOrg() 用 receiptId + orgCode 双条件查询，保证机构只能查看自己的接收明细；
     * 3. markRead() 仅在 UNREAD 时更新已读状态和阅读时间；
     * 4. 查询通报主表、NOTICE 附件、机构反馈审核记录；
     * 5. 如已有反馈，查询首条反馈的 FEEDBACK 附件用于详情页展示。
     */
    @Override
    public NoticeDetailVo institutionDetail(String receiptId, String orgCode) {
        String tenantId = currentTenantId();
        String resolvedOrgCode = resolveOrgCode(orgCode);
        if (StringUtils.isBlank(resolvedOrgCode)) {
            log.warn("查询机构端通报详情失败，未解析到机构编码，receiptId={}, tenantId={}", receiptId, tenantId);
            return new NoticeDetailVo();
        }
        ReceiptListVo receipt = StringUtils.isBlank(resolvedOrgCode)
            ? noticeDao.selectReceipt(receiptId, tenantId)
            : noticeDao.selectReceiptByOrg(receiptId, resolvedOrgCode, tenantId);
        if (receipt != null) {
            noticeDao.markRead(receiptId, tenantId);
            log.debug("机构端通报详情已标记接收明细为已读，receiptId={}, orgCode={}, tenantId={}",
                receiptId, resolvedOrgCode, tenantId);
            NoticeDetailVo detail = new NoticeDetailVo();
            detail.setNotice(noticeDao.selectNoticeById(receipt.getNoticeId(), tenantId));
            detail.setNoticeAttachments(noticeDao.selectAttachments(receipt.getNoticeId(), "NOTICE", tenantId));
            detail.setReceipts(Collections.singletonList(receipt));
            detail.setFeedbacks(StringUtils.isBlank(resolvedOrgCode)
                ? feedbackDao.selectAuditByReceiptId(receiptId, tenantId)
                : feedbackDao.selectAuditByReceiptIdAndOrg(receiptId, resolvedOrgCode, tenantId));
            if (!CollectionUtils.isEmpty(detail.getFeedbacks())) {
                detail.setFeedbackAttachments(noticeDao.selectAttachments(detail.getFeedbacks().get(0).getFeedbackId(), "FEEDBACK", tenantId));
            }
            return detail;
        }
        log.warn("查询机构端通报详情未找到接收明细，receiptId={}, orgCode={}, tenantId={}",
            receiptId, resolvedOrgCode, tenantId);
        return new NoticeDetailVo();
    }

    /**
     * 保存机构反馈草稿，只保存反馈内容和附件，不推进流程。
     * <p>逻辑思路：
     * 1. 复用 saveFeedback() 完成接收明细校验、反馈新建/更新和附件保存；
     * 2. submitStatus 传 DRAFT，auditStatus 传 NONE；
     * 3. saveFeedback() 根据草稿状态不会调用 workflow completeTask。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String saveFeedbackDraft(FeedbackSaveRequest request) {
        return saveFeedback(request, FEEDBACK_DRAFT, AUDIT_NONE);
    }

    /**
     * 提交机构反馈，保存反馈内容后推进当前机构流程至监管审核节点。
     * <p>逻辑思路：
     * 1. 复用 saveFeedback() 保存反馈正文和附件；
     * 2. submitStatus 传 SUBMITTED，auditStatus 传 AUDITING；
     * 3. saveFeedback() 会调用 workflow completeTask，将当前 receipt 对应流程推到 AUDIT 节点。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String submitFeedback(FeedbackSaveRequest request) {
        validateFeedbackSubmitRequest(request);
        return saveFeedback(request, FEEDBACK_SUBMITTED, AUDIT_AUDITING);
    }

    /**
     * 查询机构端反馈历史，限定当前机构编码，返回已提交反馈及审核结果。
     * <p>逻辑思路：
     * 1. tenantId 和 orgCode 共同限定机构端数据范围；
     * 2. orgCode 解析不到时返回空列表，避免机构端越权查询；
     * 3. 复用 selectAuditPage() 查询已提交反馈及最新审核意见。
     */
    @Override
    public List<AuditListVo> queryFeedbackHistory(AuditPageRequest request) {
        request.setTenantId(currentTenantId());
        request.setOrgCode(resolveOrgCode(request.getOrgCode()));
        request.setKeyword(likeKeyword(request.getKeyword()));
        if (StringUtils.isBlank(request.getOrgCode())) {
            log.warn("查询机构反馈历史失败，未解析到机构编码，tenantId={}", request.getTenantId());
            return Collections.emptyList();
        }
        log.debug("查询机构反馈历史，tenantId={}, orgCode={}", request.getTenantId(), request.getOrgCode());
        return feedbackDao.selectAuditPage(request);
    }

    /**
     * 搜索可下发机构，默认限制返回前 20 条，供监管端选择下发对象或维护机构分组。
     * <p>逻辑思路：
     * 1. 本模块直接查询 koca_org_info_base；
     * 2. 空关键字转为 %% 以支持选择器默认加载；
     * 3. 强制 pageNum=1、pageSize=20，避免前端输入框首次渲染时拉取过多机构数据。
     */
    @Override
    public List<WarningNoticeOrg> searchOrg(OrgSearchRequest request) {
        request.setTenantId(currentTenantId());
        getCurrentUserRegionQuery(request);
        if(null==request.getPageNum()){
            request.setPageNum(1);
            request.setPageSize(20);
        }
        List<WarningNoticeOrg> orgList = warningNoticeOrgDao.searchOrg(request);
        if (CollectionUtils.isEmpty(orgList)) {
            return Collections.emptyList();
        }
        return orgList;
    }

    /**
     *若为证监局角色，则需要返回所属辖区
     **/
    private void getCurrentUserRegionQuery(OrgSearchRequest request) {
        TrustedPrincipal principal = currentPrincipal();
        String roleNames = currentRoleNames(principal);
        if(roleNames.contains("证监局")){
            request.setIdIssAgcy(currentIdIssAgcy(principal));
        }
    }

    private TrustedPrincipal currentPrincipal() {
        try {
            return AuthContextHolder.getPrincipal();
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private String currentRoleNames(TrustedPrincipal principal) {
        if (principal == null || CollectionUtils.isEmpty(principal.getAuthRoles())) {
            return "";
        }
        List<String> roleNames = new ArrayList<>();
        for (AuthRole role : principal.getAuthRoles()) {
            if (role == null) {
                continue;
            }
            String roleName = StringUtils.trimToEmpty(role.getRoleName());
            if (StringUtils.isNotBlank(roleName)) {
                roleNames.add(roleName);
            }
        }
        return StringUtils.join(roleNames, ",");
    }

    private String currentIdIssAgcy(TrustedPrincipal principal) {
        if (principal != null) {
            Map<String, Object> map = userInfoService.userDetail(principal.getUserNo());
                return (String) map.get("idIssAgcy");
        }
        return WarnNoticeContext.currentIdIssAgcy();
    }

    private synchronized String saveGroupLocal(GroupSaveRequest request) {
        if (StringUtils.isBlank(request.getGroupName())) {
            throw new BizException("200001","分组名称不能为空");
        }
        if (StringUtils.isBlank(request.getGroupTag())) {
            throw new BizException("200001","分组标签不能为空");
        }
        String groupName = request.getGroupName().trim();
        String groupTag = request.getGroupTag().trim();
        String oldGroupName = StringUtils.isBlank(request.getGroupId()) ? groupName : request.getGroupId().trim();
        //这里添加拦截，防止机构通过其他方式添加了不属于所属辖区的机构信息
        OrgSearchRequest request1 = new OrgSearchRequest();
        getCurrentUserRegionQuery(request1);
        if(StringUtils.isNotBlank(request1.getIdIssAgcy())){
            request1.setPageNum(1);
            request1.setPageSize(1000);
            Set<String> idSet = warningNoticeOrgDao.searchOrg(request1).stream().map(WarningNoticeOrg::getOrgCode).collect(Collectors.toSet());
            if(!idSet.isEmpty()){
                List<WarningNoticeOrg> orgList = request.getOrgs().stream().filter(t -> idSet.contains(t.getOrgCode())).collect(Collectors.toList());
                if(!CollectionUtils.isEmpty(orgList)){
                    request.setOrgs(orgList);
                }else {
                    throw new BizException("200001", "未匹配到所属机构信息，请检查机构信息配置");
                }
            }else {
                throw new BizException("200001", "未匹配到所属机构信息，请检查机构信息配置");
            }
        }

        WarningNoticeGroup group = new WarningNoticeGroup();
        group.setGroupId(groupName);
        group.setGroupName(groupName);
        group.setGroupTag(groupTag);
        group.setGroupDesc(request.getGroupDesc());
        group.setOwnerNo(WarningNoticeContext.currentUserNo());
        group.setOrgCount(request.getOrgs() == null ? 0 : request.getOrgs().size());

        int deletedOrgCount = warningNoticeOrgDao.deleteGroupOrgs(oldGroupName, group.getOwnerNo());
        if (!oldGroupName.equals(groupName)) {
            deletedOrgCount += warningNoticeOrgDao.deleteGroupOrgs(groupName, group.getOwnerNo());
        }
        log.debug("保存预警通报机构标签关系前清理旧数据，groupName={}, groupTag={}, deletedOrgCount={}",
            groupName, groupTag, deletedOrgCount);

        if (!CollectionUtils.isEmpty(request.getOrgs())) {
            request.getOrgs().forEach(org -> warningNoticeOrgDao.upsertGroupOrg(group, org));
        }
        return groupName;
    }

    private void fillComposition(List<GroupListVo> groups) {
        if (CollectionUtils.isEmpty(groups)) {
            return;
        }
        List<String> groupIds = groups.stream()
            .map(GroupListVo::getGroupId)
            .filter(StringUtils::isNotBlank)
            .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(groupIds)) {
            return;
        }
        List<OrgCompositionVo> compositions = warningNoticeOrgDao.selectGroupCompositions(groupIds,
            WarningNoticeContext.currentUserNo());
        Map<String, List<OrgCompositionVo>> compositionMap = compositions.stream()
            .collect(Collectors.groupingBy(OrgCompositionVo::getGroupId));
        groups.forEach(group -> group.setComposition(new ArrayList<>(
            compositionMap.getOrDefault(group.getGroupId(), new ArrayList<>())
        )));
    }

    /**
     * 重建草稿下发机构接收明细，仅用于监管端详情回显。
     * <p>草稿阶段不启动 workflow，也不写流程实例；发布时会再次删除并重建正式接收明细。</p>
     */
    private int saveDraftReceipts(String noticeId, List<WarningNoticeOrg> targetOrgs, String tenantId) {
        int deletedReceiptCount = noticeDao.deleteReceipts(noticeId, tenantId);
        log.debug("保存草稿前已清理旧接收明细，noticeId={}, tenantId={}, deletedReceiptCount={}",
            noticeId, tenantId, deletedReceiptCount);
        if (CollectionUtils.isEmpty(targetOrgs)) {
            return 0;
        }
        LocalDateTime now = LocalDateTime.now();
        Set<String> seenOrgCodes = new LinkedHashSet<>();
        int savedCount = 0;
        for (WarningNoticeOrg org : targetOrgs) {
            if (org == null || StringUtils.isBlank(org.getOrgCode()) || !seenOrgCodes.add(org.getOrgCode())) {
                continue;
            }
            WarningNoticeReceipt receipt = new WarningNoticeReceipt();
            receipt.setReceiptId(nextId(ID_RECEIPT));
            receipt.setTenantId(tenantId);
            receipt.setNoticeId(noticeId);
            receipt.setOrgCode(org.getOrgCode());
            receipt.setOrgName(org.getOrgName());
            receipt.setOrgType(org.getOrgType());
            receipt.setReadStatus(READ_UNREAD);
            receipt.setFeedbackStatus(FEEDBACK_PENDING);
            receipt.setAuditStatus(AUDIT_NONE);
            receipt.setOverdueFlag("0");
            receipt.setUrgeCount(0);
            receipt.setWorkflowStatus(null);
            receipt.setWorkflowNode(null);
            receipt.setCreateTime(now);
            receipt.setUpdateTime(now);
            noticeDao.insertReceipt(receipt);
            savedCount++;
        }
        return savedCount;
    }

    /**
     * 查询机构下配置的处理人员。
     * <p>用户模块 OrgController#userQuery 只需要机构编码即可返回该机构关联人员；withChildren 固定 false，
     * 避免误把下级机构人员纳入当前通报接收机构。</p>
     */
    private List<OrgUserVo> queryOrgUsers(WarningNoticeOrg org) {
        if (org == null || StringUtils.isBlank(org.getOrgCode())) {
            return Collections.emptyList();
        }
        OrgUserQueryRequest request = new OrgUserQueryRequest();
        request.setOrgCode(org.getOrgCode());
        request.setWithChildren(false);
        List<OrgUserVo> users = warningNoticeOrgDao.selectOrgUsers(request);
        if (CollectionUtils.isEmpty(users)) {
            return Collections.emptyList();
        }
        Set<String> seenUserNos = new LinkedHashSet<>();
        List<OrgUserVo> uniqueUsers = new ArrayList<>();
        for (OrgUserVo user : users) {
            if (user == null || StringUtils.isBlank(user.getUserNo()) || !seenUserNos.add(user.getUserNo())) {
                continue;
            }
            uniqueUsers.add(user);
        }
        log.debug("查询机构关联人员完成，orgCode={}, userCount={}", org.getOrgCode(), uniqueUsers.size());
        return uniqueUsers;
    }

    private List<OrgUserVo> buildAuditUsers(WarningNotice notice) {
        if (notice == null || StringUtils.isBlank(notice.getCreatorNo())) {
            return Collections.emptyList();
        }
        OrgUserVo user = new OrgUserVo();
        user.setUserNo(notice.getCreatorNo());
        user.setUserName(notice.getCreatorName());
        return Collections.singletonList(user);
    }

    private WarningNoticeOrg toWarningNoticeOrg(ReceiptListVo receipt) {
        WarningNoticeOrg org = new WarningNoticeOrg();
        org.setOrgCode(receipt.getOrgCode());
        org.setOrgName(receipt.getOrgName());
        org.setOrgType(receipt.getOrgType());
        return org;
    }

    private String buildNoUserWarning(List<WarningNoticeOrg> skippedOrgs) {
        if (CollectionUtils.isEmpty(skippedOrgs)) {
            return null;
        }
        List<String> orgNames = new ArrayList<>();
        for (WarningNoticeOrg org : skippedOrgs) {
            if (org == null) {
                continue;
            }
            orgNames.add(StringUtils.defaultIfBlank(org.getOrgName(), org.getOrgCode()));
        }
        if (orgNames.isEmpty()) {
            return null;
        }
        return "以下机构未配置关联人员，未启动通知流程：" + String.join("、", orgNames);
    }

    private boolean canUrgeReceipt(ReceiptListVo receipt) {
        if (receipt == null || StringUtils.isBlank(receipt.getReceiptId())) {
            return false;
        }
        if (!WarningNoticeWorkflowService.WORKFLOW_STATUS_RUNNING.equals(receipt.getWorkflowStatus())
            || !WarningNoticeWorkflowService.WORKFLOW_NODE_PROCESS.equals(receipt.getWorkflowNode())) {
            return false;
        }
        return FEEDBACK_PENDING.equals(receipt.getFeedbackStatus())
            || FEEDBACK_DRAFT.equals(receipt.getFeedbackStatus())
            || AUDIT_REJECTED.equals(receipt.getFeedbackStatus());
    }

    private void validateNoticeRequest(NoticeSaveRequest request, boolean publish) {
        if (request == null) {
            throw new BizException("200001","通报请求不能为空");
        }
        if (StringUtils.isBlank(request.getTitle())) {
            throw new BizException("200001","通报标题不能为空");
        }
        if (StringUtils.isBlank(request.getNoticeType())) {
            throw new BizException("200001","通报类型不能为空");
        }
        if (StringUtils.isBlank(request.getUrgencyLevel())) {
            throw new BizException("200001","紧急程度不能为空");
        }
        if (StringUtils.isBlank(request.getFeedbackRequired())) {
            throw new BizException("200001","反馈要求不能为空");
        }
        if (publish && CollectionUtils.isEmpty(request.getTargetOrgs())) {
            throw new BizException("200001","下发对象不能为空");
        }
        if (!isLongTerm(request.getLongTermFlag())) {
            if (publish && request.getDeadlineTime() == null) {
                throw new BizException("200001","反馈截止时间不能为空");
            }
            if (request.getDeadlineTime() != null && !request.getDeadlineTime().isAfter(LocalDateTime.now())) {
                throw new BizException("200001","反馈截止时间必须晚于当前时间");
            }
        }
    }

    private void validateDraftEditable(NoticeSaveRequest request, String tenantId) {
        if (request == null || StringUtils.isBlank(request.getNoticeId())) {
            return;
        }
        WarningNotice existNotice = noticeDao.selectNoticeById(request.getNoticeId(), tenantId);
        if (existNotice != null && !STATUS_DRAFT.equals(existNotice.getStatus())) {
            log.warn("保存草稿失败，已发布或已完成通报不能改回草稿，noticeId={}, status={}, tenantId={}",
                request.getNoticeId(), existNotice.getStatus(), tenantId);
            throw new IllegalStateException("已发布通报不能保存为草稿");
        }
    }

    private void validateFeedbackSubmitRequest(FeedbackSaveRequest request) {
        if (request == null) {
            throw new BizException("200001","反馈请求不能为空");
        }
        if (StringUtils.isBlank(request.getDisposeConclusion())) {
            throw new BizException("200001","处置结论不能为空");
        }
        if (request.getFinishTime() == null) {
            throw new BizException("200001","完成时间不能为空");
        }
        if (StringUtils.isBlank(request.getContactName())) {
            throw new BizException("200001","联系人不能为空");
        }
        if (StringUtils.isBlank(request.getContactPhone())) {
            throw new BizException("200001","联系电话不能为空");
        }
        if (StringUtils.isBlank(request.getFeedbackContent())) {
            throw new BizException("200001","反馈结论不能为空");
        }
    }

    private void validateAuditRequest(AuditSubmitRequest request) {
        if (request == null) {
            throw new BizException("200001","审核请求不能为空");
        }
        if (StringUtils.isBlank(request.getFeedbackId())) {
            throw new BizException("200001","反馈记录不能为空");
        }
        if (!"PASS".equals(request.getAuditResult()) && !"REJECT".equals(request.getAuditResult())) {
            throw new BizException("200001","审核结论不正确");
        }
        if (StringUtils.isBlank(request.getAuditOpinion())) {
            throw new BizException("200001","审核意见不能为空");
        }
    }

    private boolean isLongTerm(String longTermFlag) {
        return "1".equals(longTermFlag) || "Y".equalsIgnoreCase(longTermFlag);
    }

    /**
     * 保存通报主信息和通报附件；草稿仅保存，发布时写入发布时间和发布状态。
     * <p>逻辑思路：
     * 1. noticeId 为空表示新增，使用 KOCA IdGenerator 生成主键；否则按 noticeId 更新；
     * 2. 新增或原记录不存在时生成通报编号，编辑已有记录时沿用原 noticeNo；
     * 3. 将页面请求字段映射到 TB_IT_AUDIT_WN_NOTICE；
     * 4. 草稿状态不写 publishTime，发布状态写当前时间；
     * 5. insertNotice()/updateNotice() 保存主表后，saveAttachments() 重建 NOTICE 附件关系。
     */
    private String saveNotice(NoticeSaveRequest request, String status) {
        LocalDateTime now = LocalDateTime.now();
        String tenantId = currentTenantId();
        boolean isNew = StringUtils.isBlank(request.getNoticeId());
        WarningNotice notice = new WarningNotice();
        notice.setNoticeId(isNew ? nextId(ID_NOTICE) : request.getNoticeId());
        notice.setTenantId(tenantId);
        WarningNotice existNotice = isNew ? null : noticeDao.selectNoticeById(request.getNoticeId(), tenantId);
        if (!isNew && existNotice == null) {
            log.warn("编辑通报时未查询到原记录，将按请求 noticeId 更新并重新生成 noticeNo，noticeId={}, tenantId={}",
                request.getNoticeId(), tenantId);
        }
        notice.setNoticeNo(isNew || existNotice == null ? "TB-" + NOTICE_NO_FORMAT.format(now) : existNotice.getNoticeNo());
        notice.setTitle(request.getTitle());
        notice.setNoticeType(request.getNoticeType());
        notice.setUrgencyLevel(request.getUrgencyLevel());
        notice.setFeedbackRequired(request.getFeedbackRequired());
        notice.setLongTermFlag(request.getLongTermFlag());
        notice.setDeadlineTime(request.getDeadlineTime());
        notice.setCcTargets(request.getCcTargets());
        notice.setImportantFlag(request.getImportantFlag());
        notice.setRemindNodes(request.getRemindNodes());
        notice.setCustomRemindType(request.getCustomRemindType());
        notice.setCustomRemindValue(request.getCustomRemindValue());
        notice.setCustomRemindUnit(request.getCustomRemindUnit());
        notice.setCustomRemindContent(request.getCustomRemindContent());
        notice.setContent(request.getContent());
        notice.setStatus(status);
        notice.setPublishOrg(request.getPublishOrg());
        notice.setCreatorNo(WarningNoticeContext.currentUserNo());
        notice.setCreatorName(WarningNoticeContext.currentUserName());
        notice.setPublishTime(STATUS_DRAFT.equals(status) ? null : now);
        notice.setUpdateTime(now);
        if (isNew) {
            notice.setCreateTime(now);
            noticeDao.insertNotice(notice);
        } else {
            noticeDao.updateNotice(notice);
        }
        saveAttachments(notice.getNoticeId(), "NOTICE", request.getAttachments(), tenantId);
        log.info("保存通报主信息完成，noticeId={}, status={}, tenantId={}, isNew={}",
            notice.getNoticeId(), status, tenantId, isNew);
        return notice.getNoticeId();
    }

    /**
     * 保存机构反馈；草稿只落库，正式提交时同步接收明细状态并推进流程到审核节点。
     * <p>逻辑思路：
     * 1. selectReceipt() 校验 receiptId 是否存在；
     * 2. resolveOrgCode() 解析当前机构，并和接收明细 orgCode 比对，防止跨机构保存；
     * 3. 前端传 feedbackId 时查询指定反馈，否则查询该接收明细最近一次反馈；
     * 4. 无反馈或最近反馈被退回时新建反馈记录，其他情况更新原反馈；
     * 5. updateReceiptStatus() 同步接收明细反馈状态和审核状态；
     * 6. 正式提交时调用 workflow completeTask，流程从机构处理节点推进到监管审核节点；
     * 7. saveAttachments() 重建 FEEDBACK 附件关系。
     */
    private String saveFeedback(FeedbackSaveRequest request, String submitStatus, String auditStatus) {
        String tenantId = currentTenantId();
        ReceiptListVo receipt = noticeDao.selectReceipt(request.getReceiptId(), tenantId);
        if (receipt == null) {
            log.warn("保存反馈失败，接收明细不存在，receiptId={}, tenantId={}", request.getReceiptId(), tenantId);
            return null;
        }
        String resolvedOrgCode = resolveOrgCode(request.getOrgCode());
        if (StringUtils.isBlank(resolvedOrgCode) || !resolvedOrgCode.equals(receipt.getOrgCode())) {
            log.warn("保存反馈失败，机构编码不匹配，receiptId={}, requestOrgCode={}, receiptOrgCode={}, tenantId={}",
                request.getReceiptId(), resolvedOrgCode, receipt.getOrgCode(), tenantId);
            return null;
        }
        validateFeedbackEditable(receipt, submitStatus, tenantId);
        LocalDateTime now = LocalDateTime.now();
        WarningNoticeFeedback feedback = StringUtils.isNotBlank(request.getFeedbackId())
            ? feedbackDao.selectFeedback(request.getFeedbackId(), tenantId)
            : feedbackDao.selectLatestByReceipt(request.getReceiptId(), tenantId);
        boolean isNew = feedback == null || AUDIT_REJECTED.equals(feedback.getAuditStatus());
        log.debug("准备保存机构反馈，receiptId={}, requestFeedbackId={}, isNew={}, submitStatus={}, auditStatus={}, tenantId={}",
            request.getReceiptId(), request.getFeedbackId(), isNew, submitStatus, auditStatus, tenantId);
        if (isNew) {
            feedback = new WarningNoticeFeedback();
            feedback.setFeedbackId(nextId(ID_FEEDBACK));
            feedback.setTenantId(tenantId);
            feedback.setReceiptId(request.getReceiptId());
            feedback.setNoticeId(receipt.getNoticeId());
            feedback.setOrgCode(receipt.getOrgCode());
            feedback.setOrgName(receipt.getOrgName());
            feedback.setCreateTime(now);
        }
        feedback.setDisposeConclusion(request.getDisposeConclusion());
        feedback.setFinishTime(request.getFinishTime());
        feedback.setContactName(request.getContactName());
        feedback.setContactPhone(request.getContactPhone());
        feedback.setFeedbackContent(request.getFeedbackContent());
        feedback.setSubmitStatus(submitStatus);
        feedback.setAuditStatus(auditStatus);
        feedback.setProcessInstanceId(receipt.getProcessInstanceId());
        feedback.setWorkflowNode(FEEDBACK_SUBMITTED.equals(submitStatus)
            ? WarningNoticeWorkflowService.WORKFLOW_NODE_AUDIT
            : receipt.getWorkflowNode());
        feedback.setSubmitterNo(WarningNoticeContext.currentUserNo());
        feedback.setSubmitterName(WarningNoticeContext.currentUserName());
        feedback.setSubmitTime(FEEDBACK_SUBMITTED.equals(submitStatus) ? now : null);
        feedback.setUpdateTime(now);
        if (isNew) {
            feedbackDao.insertFeedback(feedback);
        } else {
            feedbackDao.updateFeedback(feedback);
        }
        feedbackDao.updateReceiptStatus(request.getReceiptId(), submitStatus, auditStatus, tenantId);
        if (FEEDBACK_SUBMITTED.equals(submitStatus)) {
            WarningNotice notice = noticeDao.selectNoticeById(receipt.getNoticeId(), tenantId);
            String taskId = noticeDao.selectCurrentWorkflowTaskId(receipt.getProcessInstanceId());
            String activityId = StringUtils.defaultIfBlank(request.getActivityId(),
                noticeDao.selectCurrentWorkflowActivityId(receipt.getProcessInstanceId()));
            if (StringUtils.isBlank(taskId)) {
                throw new IllegalStateException("工作流不存在当前机构填报待办，无法提交反馈");
            }
            if (StringUtils.isBlank(activityId)) {
                throw new IllegalStateException("工作流当前机构填报节点为空，无法提交反馈");
            }
            log.info("机构反馈提交，准备推进流程到监管审核，feedbackId={}, receiptId={}, noticeId={}, activityId={}, taskId={}, tenantId={}",
                feedback.getFeedbackId(), request.getReceiptId(), receipt.getNoticeId(), activityId, taskId, tenantId);
            ProcessInstanceVO processInstanceVO;
            try {
                processInstanceVO = workflowService.completeProcess(WarningNoticeContext.currentUserNo(),
                    notice, toWorkflowReceipt(receipt, tenantId), activityId, taskId,
                    WarningNoticeWorkflowService.WORKFLOW_NODE_AUDIT, "机构提交反馈", buildAuditUsers(notice));
            } catch (RuntimeException ex) {
                log.warn("机构反馈推进流程失败，receiptId={}, noticeId={}, userNo={}, processInstanceId={}, workflowNode={}, workflowStatus={}, feedbackStatus={}, auditStatus={}",
                    request.getReceiptId(), receipt.getNoticeId(), WarningNoticeContext.currentUserNo(),
                    receipt.getProcessInstanceId(), receipt.getWorkflowNode(), receipt.getWorkflowStatus(),
                    receipt.getFeedbackStatus(), receipt.getAuditStatus(), ex);
                throw new IllegalStateException("当前用户没有该通报的流程办理权限，请确认流程节点处理人配置或刷新后重试", ex);
            }
            if (workflowService.isCompleted(processInstanceVO)) {
                log.error("机构反馈提交后流程已结束，流程定义缺少监管审核节点或流转线配置错误，feedbackId={}, receiptId={}, noticeId={}, processInstanceId={}",
                    feedback.getFeedbackId(), request.getReceiptId(), receipt.getNoticeId(),
                    processInstanceVO == null ? receipt.getProcessInstanceId() : processInstanceVO.getProcessInstanceId());
                throw new IllegalStateException("预警通报流程定义缺少监管审核节点，请调整流程后重新下发");
            }
            noticeDao.updateReceiptWorkflow(request.getReceiptId(),
                processInstanceVO == null ? receipt.getProcessInstanceId() : processInstanceVO.getProcessInstanceId(),
                WarningNoticeWorkflowService.WORKFLOW_STATUS_RUNNING,
                WarningNoticeWorkflowService.WORKFLOW_NODE_AUDIT, tenantId);
            log.info("机构反馈提交并推进流程，feedbackId={}, receiptId={}, noticeId={}, tenantId={}",
                feedback.getFeedbackId(), request.getReceiptId(), receipt.getNoticeId(), tenantId);
        }
        saveAttachments(feedback.getFeedbackId(), "FEEDBACK", request.getAttachments(), tenantId);
        log.info("保存机构反馈完成，feedbackId={}, receiptId={}, submitStatus={}, auditStatus={}, tenantId={}",
            feedback.getFeedbackId(), request.getReceiptId(), submitStatus, auditStatus, tenantId);
        return feedback.getFeedbackId();
    }

    private void validateFeedbackEditable(ReceiptListVo receipt, String submitStatus, String tenantId) {
        if (!WarningNoticeWorkflowService.WORKFLOW_STATUS_RUNNING.equals(receipt.getWorkflowStatus())
            || StringUtils.isBlank(receipt.getProcessInstanceId())) {
            log.warn("保存反馈失败，接收明细未启动可办理流程，receiptId={}, workflowStatus={}, processInstanceId={}, tenantId={}",
                receipt.getReceiptId(), receipt.getWorkflowStatus(), receipt.getProcessInstanceId(), tenantId);
            throw new IllegalStateException("该通报未启动机构反馈流程，不能提交反馈");
        }
        if (!WarningNoticeWorkflowService.WORKFLOW_NODE_PROCESS.equals(receipt.getWorkflowNode())) {
            log.warn("保存反馈失败，接收明细当前不在机构处理节点，receiptId={}, workflowNode={}, feedbackStatus={}, auditStatus={}, tenantId={}",
                receipt.getReceiptId(), receipt.getWorkflowNode(), receipt.getFeedbackStatus(), receipt.getAuditStatus(), tenantId);
            throw new IllegalStateException("该通报当前不在机构处理节点，请刷新列表后再操作");
        }
        if (AUDIT_AUDITING.equals(receipt.getAuditStatus()) || AUDIT_PASSED.equals(receipt.getAuditStatus())
            || FEEDBACK_SUBMITTED.equals(receipt.getFeedbackStatus())) {
            log.warn("保存反馈失败，接收明细已提交或已审核，receiptId={}, feedbackStatus={}, auditStatus={}, tenantId={}",
                receipt.getReceiptId(), receipt.getFeedbackStatus(), receipt.getAuditStatus(), tenantId);
            throw new IllegalStateException("反馈已提交或已审核，不能重复提交");
        }
        if (FEEDBACK_SUBMITTED.equals(submitStatus)) {
            List<OrgUserVo> orgUsers = queryOrgUsers(toWarningNoticeOrg(receipt));
            String currentUserNo = WarningNoticeContext.currentUserNo();
            boolean currentUserMatched = orgUsers.stream()
                .anyMatch(user -> user != null && StringUtils.equals(currentUserNo, user.getUserNo()));
            if (!currentUserMatched) {
                log.warn("提交反馈失败，当前用户不是机构配置人员，receiptId={}, orgCode={}, userNo={}, orgUserCount={}, tenantId={}",
                    receipt.getReceiptId(), receipt.getOrgCode(), currentUserNo, orgUsers.size(), tenantId);
                throw new IllegalStateException("当前用户不是该机构配置的通报处理人员，不能提交反馈");
            }
        }
    }

    /**
     * 重建业务附件关系，先清理原有关联，再保存当前请求中的附件列表。
     * <p>逻辑思路：
     * 1. deleteAttachments() 按 bizId + bizType + tenantId 删除旧关系；
     * 2. 请求附件为空时表示清空附件，删除后直接返回；
     * 3. 请求附件不为空时为每条附件关系生成业务主键并写入 TB_IT_AUDIT_WN_ATTACH；
     * 4. 文件本体仍由文件管理模块维护，本表只保存预警通报业务和文件的关联关系。
     */
    private void saveAttachments(String bizId, String bizType, List<WarningNoticeAttachment> attachments, String tenantId) {
        noticeDao.deleteAttachments(bizId, bizType, tenantId);
        if (CollectionUtils.isEmpty(attachments)) {
            log.debug("业务附件为空，已清理原有关联，bizId={}, bizType={}, tenantId={}", bizId, bizType, tenantId);
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        for (WarningNoticeAttachment attachment : attachments) {
            attachment.setAttachmentId(nextId(ID_ATTACHMENT));
            attachment.setTenantId(tenantId);
            attachment.setBizId(bizId);
            attachment.setBizType(bizType);
            attachment.setCreateTime(now);
            noticeDao.insertAttachment(attachment);
        }
        log.debug("保存业务附件完成，bizId={}, bizType={}, tenantId={}, attachmentCount={}",
            bizId, bizType, tenantId, attachments.size());
    }

    /**
     * 通过 KOCA 统一 ID 生成器生成指定业务表主键。
     * <p>逻辑思路：所有预警通报业务主键统一走 IdGenerator，避免使用 UUID.randomUUID()
     * 造成编号来源不一致，也方便后续接入 KOCA 的分布式主键策略。
     */
    private String nextId(String idName) {
        return idGenerator.getId(idName);
    }

    /**
     * 将列表视图中的接收明细转换为流程服务需要的接收明细模型。
     * <p>逻辑思路：审核和反馈页面查询出来的是 ReceiptListVo，workflowService 需要
     * WarningNoticeReceipt 中的 receiptId、orgCode、processInstanceId、workflowNode 等字段，
     * 因此在调用流程 API 前做一次轻量转换，不重新查询接收明细主表。
     */
    private WarningNoticeReceipt toWorkflowReceipt(ReceiptListVo receipt, String tenantId) {
        WarningNoticeReceipt workflowReceipt = new WarningNoticeReceipt();
        workflowReceipt.setReceiptId(receipt.getReceiptId());
        workflowReceipt.setTenantId(tenantId);
        workflowReceipt.setNoticeId(receipt.getNoticeId());
        workflowReceipt.setOrgCode(receipt.getOrgCode());
        workflowReceipt.setOrgName(receipt.getOrgName());
        workflowReceipt.setOrgType(receipt.getOrgType());
        workflowReceipt.setProcessInstanceId(receipt.getProcessInstanceId());
        workflowReceipt.setWorkflowStatus(receipt.getWorkflowStatus());
        workflowReceipt.setWorkflowNode(receipt.getWorkflowNode());
        return workflowReceipt;
    }

    /**
     * 优先使用请求机构编码，未传时从当前登录上下文解析机构编码。
     * <p>逻辑思路：机构端页面有些入口会显式传 orgCode，有些依赖登录态；统一在服务层兜底解析，
     * 并在调用处对空 orgCode 做拦截，避免跨机构查询。
     */
    private String resolveOrgCode(String orgCode) {
        return StringUtils.defaultIfBlank(orgCode, WarningNoticeContext.currentOrgCode());
    }

    private void fillRegulatorNoticeQuery(NoticePageRequest request) {
        request.setTenantId(currentTenantId());
        request.setCreatorNo(WarningNoticeContext.currentUserNo());
        request.setKeyword(likeKeyword(request.getKeyword()));
    }

    /**
     * 将查询关键词转换为 SQL like 参数；空关键词不参与过滤。
     * <p>逻辑思路：列表查询的关键字为空时返回 null，让 XML 中的 if 条件不拼接 like，
     * 有关键字时 trim 后拼接前后百分号。
     */
    private String likeKeyword(String keyword) {
        return StringUtils.isBlank(keyword) ? null : "%" + StringUtils.trim(keyword) + "%";
    }

    /**
     * 获取当前租户，优先使用租户组件，其次从认证主体和请求头解析；解析不到时返回 null。
     * <p>逻辑思路：
     * 1. 先尝试 TenantIdHolder.getTenantId()，兼容 KOCA 多租户上下文；
     * 2. 为空时从 WarningNoticeContext 解析请求头；
     * 3. normalizeTenantId() 会把空串、"null"、"undefined"、"*" 等非真实租户归一为 null；
     * 4. MyBatis XML 收到 null 后统一查询 tenant_id is null，符合当前租户约定。
     */
    private String currentTenantId() {
        return WarningNoticeContext.normalizeTenantId(WarningNoticeContext.currentTenantId());
    }
}
