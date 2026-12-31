package com.szkingdom.module.warnNotice.service.impl;

import com.alibaba.fastjson.JSON;
import com.szkingdom.koca.idgenerator.IdGenerator;
import com.szkingdom.module.warnNotice.dao.WarnNoticeDao;
import com.szkingdom.module.warnNotice.dto.WarnNoticeAttachmentDto;
import com.szkingdom.module.warnNotice.dto.WarnNoticeFeedbackSubmitDto;
import com.szkingdom.module.warnNotice.dto.WarnNoticeReviewDto;
import com.szkingdom.module.warnNotice.model.NoticeForm;
import com.szkingdom.module.warnNotice.model.WarnNotice;
import com.szkingdom.module.warnNotice.model.WarnNoticeAudit;
import com.szkingdom.module.warnNotice.model.WarnNoticeFeedback;
import com.szkingdom.module.warnNotice.util.WarnNoticeContext;
import com.szkingdom.module.warnNotice.vo.WarnNoticeContactVo;
import com.szkingdom.module.warnNotice.vo.WarnNoticeReceiptVo;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.szkingdom.module.warnNotice.service.impl.WarnNoticeFlow.requireText;
import static com.szkingdom.module.warnNotice.util.WarnNoticeRules.*;

/** 接收方阅读、反馈，下发单位审核反馈。常规反馈和在线表单一次保存、一次提交。 */
@Service
@RequiredArgsConstructor
public class WarnNoticeFeedbackFlow {

    private static final int MAX_TEXT = 10_000;
    private static final int MAX_BATCH = 500;

    private final WarnNoticeDao dao;
    private final WarnNoticeAccess access;
    private final WarnNoticeFiles files;
    private final WarnNoticeFlow flow;
    private final IdGenerator idGenerator;

    // ------------------------------------------------------------------ 阅读

    /** 接收方打开详情：记首次阅读，无需反馈的读过即完成。 */
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public WarnNoticeReceiptVo read(String receiptId) {
        WarnNoticeReceiptVo r = dao.selectReceipt(requireText(receiptId, "通报记录ID不能为空"));
        access.requireReceiver(r);
        LocalDateTime now = dao.databaseTime();
        dao.markRemindsRead(receiptId, r.getOrgCode(), now);
        // 归档后打开只记阅读，不再改变办理状态
        if (r.getReadTime() != null || !live(r.getNoticeStatus())) return r;
        WarnNoticeContactVo contact = access.contact();
        boolean finish = OPTIONAL.equals(r.getFeedbackRequired());
        if (dao.markRead(receiptId, contact.getName(), contact.getPhone(), finish, now) == 1 && finish) flow.complete(r.getNoticeId());
        return dao.selectReceipt(receiptId);
    }

    // ------------------------------------------------------------------ 草稿、提交

    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public void saveDraft(WarnNoticeFeedbackSubmitDto request) {
        WarnNoticeReceiptVo r = editable(request);
        check(request, notice(r), false);
        if (dao.saveFeedbackDraft(r.getReceiptId(), request.getRevision(), JSON.toJSONString(request), dao.databaseTime()) != 1) throw stale();
    }

    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public void submit(WarnNoticeFeedbackSubmitDto request) {
        WarnNoticeReceiptVo r = editable(request);
        WarnNotice n = notice(r);
        check(request, n, true);
        LocalDateTime now = dao.databaseTime();
        boolean review = "1".equals(n.getFeedbackAuditRequired());
        WarnNoticeContactVo contact = access.contact();

        WarnNoticeFeedback f = new WarnNoticeFeedback();
        f.setReceiptId(r.getReceiptId());
        f.setRevision(request.getRevision());
        f.setDisposeConclusion(request.getDisposeConclusion());
        f.setFeedbackContent(request.getFeedbackContent());
        f.setIncidentContact(request.getIncidentContact());
        f.setIncidentTimePlace(request.getIncidentTimePlace());
        f.setIncidentSummary(request.getIncidentSummary());
        f.setCustomRowsJson(request.getRows() == null ? null : JSON.toJSONString(request.getRows()));
        f.setContactName(contact.getName());
        f.setContactPhone(contact.getPhone());
        f.setSubmitUserId(WarnNoticeContext.currentUserId());
        f.setSubmitUserName(StringUtils.left(WarnNoticeContext.currentUserName(), 100));
        f.setSubmitTime(now);
        f.setFeedBackStatus(review ? REVIEW : DONE);
        f.setDoneTime(review ? null : now);
        if (dao.submitFeedback(f) != 1) throw stale();
        // 历次提交的附件在流水里还能打开，所以替换附件时不删文件
        files.save(r.getReceiptId(), WarnNoticeFiles.FEEDBACK, request.getAttachments(), now, true);

        SubmittedContent content = new SubmittedContent();
        content.feedback = f;
        content.attachments = request.getAttachments();
        event(r, REJECT.equals(r.getFeedbackStatus()) ? "RESUBMIT" : "SUBMIT", contact.getName(), null, request.getRevision() + 1, JSON.toJSONString(content), now);
        dao.markRemindsRead(r.getReceiptId(), r.getOrgCode(), now);
        if (!review) flow.complete(n.getNoticeId());
    }

    /** 流水里保存的提交内容。 */
    @lombok.Data
    public static class SubmittedContent {
        private WarnNoticeFeedback feedback;
        private List<WarnNoticeAttachmentDto> attachments;
    }

    /** 先锁通报再读回执，避免和撤回、归档同时进行。 */
    private WarnNoticeReceiptVo editable(WarnNoticeFeedbackSubmitDto request) {
        if (request == null) throw NoticeForm.error("反馈参数不能为空");
        String receiptId = requireText(request.getReceiptId(), "通报记录ID不能为空");
        WarnNoticeReceiptVo r = dao.selectReceipt(receiptId);
        access.requireReceiver(r);
        String status = dao.lockNotice(r.getNoticeId());
        r = dao.selectReceipt(receiptId);
        if (r == null) throw NoticeForm.error("该通报已撤回，不能反馈");
        if (ARCHIVED.equals(status)) throw NoticeForm.error("该通报已归档，不能再反馈");
        if (!live(status)) throw NoticeForm.error("该通报已撤回，不能反馈");
        if (!REQUIRED.equals(r.getFeedbackRequired())) throw NoticeForm.error("该通报无需反馈");
        if (REVIEW.equals(r.getFeedbackStatus()) || DONE.equals(r.getFeedbackStatus())) throw NoticeForm.error("该通报已提交反馈，不能重复提交");
        if (request.getRevision() == null || !request.getRevision().equals(r.getCustomRevision())) throw stale();
        return r;
    }

    private WarnNotice notice(WarnNoticeReceiptVo r) {
        return flow.require(r.getNoticeId());
    }

    private static void check(WarnNoticeFeedbackSubmitDto q, WarnNotice n, boolean submit) {
        q.setDisposeConclusion(StringUtils.trimToNull(q.getDisposeConclusion()));
        q.setFeedbackContent(text(q.getFeedbackContent(), MAX_TEXT, "处置情况"));
        q.setIncidentContact(text(q.getIncidentContact(), 500, "当事机构、应急联系人及联系方式"));
        q.setIncidentTimePlace(text(q.getIncidentTimePlace(), 500, "事件发生时间、地点"));
        q.setIncidentSummary(text(q.getIncidentSummary(), 2000, "事件简要经过"));
        if (q.getAttachments() == null) q.setAttachments(new ArrayList<>());

        var conclusions = conclusions(n.getNoticeType());
        if (conclusions.isEmpty()) {
            // 其他事项只填在线表单
            q.setDisposeConclusion(null);
            q.setFeedbackContent(null);
            q.setAttachments(new ArrayList<>());
        } else if (q.getDisposeConclusion() == null ? submit : !conclusions.containsKey(q.getDisposeConclusion())) {
            throw NoticeForm.error("请选择反馈结论");
        }
        boolean abnormal = ZERO_REPORT.equals(n.getNoticeType()) && ABNORMAL.equals(q.getDisposeConclusion());
        if (!abnormal) {
            q.setIncidentContact(null);
            q.setIncidentTimePlace(null);
            q.setIncidentSummary(null);
        } else if (submit) {
            if (q.getIncidentContact() == null) throw NoticeForm.error("请填写当事机构、应急联系人及联系方式");
            if (q.getIncidentTimePlace() == null) throw NoticeForm.error("请填写事件发生时间、地点");
            if (q.getIncidentSummary() == null) throw NoticeForm.error("请填写事件简要经过");
        }
        if (n.getCustomFormJson() == null) q.setRows(null);
        else JSON.parseObject(n.getCustomFormJson(), NoticeForm.class).validateRows(q.getRows(), submit);
    }

    private static String text(String value, int max, String name) {
        String text = StringUtils.trimToNull(value);
        if (StringUtils.length(text) > max) throw NoticeForm.error(name + "不能超过 " + max + " 字");
        return text;
    }

    // ------------------------------------------------------------------ 审核反馈

    /** 下发单位审核机构反馈，可以批量。任何一家状态不对，整批不处理。 */
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public void review(WarnNoticeReviewDto request) {
        if (request == null || request.getReceiptIds() == null || request.getReceiptIds().isEmpty()) throw NoticeForm.error("请选择要审核的机构");
        Set<String> ids = new LinkedHashSet<>(request.getReceiptIds());
        if (ids.size() > MAX_BATCH) throw NoticeForm.error("一次最多审核 " + MAX_BATCH + " 家机构");
        boolean pass = "PASS".equals(request.getAuditResult());
        if (!pass && !"REJECT".equals(request.getAuditResult())) throw NoticeForm.error("请选择审核结果");
        String opinion = text(request.getAuditOpinion(), 1000, "审核意见");
        if (!pass && opinion == null) throw NoticeForm.error("请填写驳回原因");
        Set<String> receivers = new LinkedHashSet<>(pass && request.getReceivers() != null ? request.getReceivers() : List.of());
        if (!receivers.isEmpty() && opinion == null) throw NoticeForm.error("发送审核意见时，请填写审核意见");

        String status = dao.lockNotice(requireText(request.getNoticeId(), "通报ID不能为空"));
        WarnNotice n = flow.require(request.getNoticeId());
        access.requireManage(n);
        if (!live(status)) throw NoticeForm.error("该通报已撤回或归档，不能再审核");
        List<WarnNoticeReceiptVo> receipts = new ArrayList<>();
        for (String id : ids) {
            WarnNoticeReceiptVo r = dao.selectReceipt(id);
            if (r == null || !n.getNoticeId().equals(r.getNoticeId())) throw NoticeForm.error("机构反馈记录不存在，请刷新后重试");
            if (!REVIEW.equals(r.getFeedbackStatus())) throw NoticeForm.error(r.getOrgName() + "的反馈不在待审核状态，请刷新后重试");
            receipts.add(r);
        }
        for (String receiver : receivers) {
            if (receiver.equals(n.getPublisherUnit()) || !KJS.equals(receiver) && receipts.stream().noneMatch(r -> receiver.equals(bureau(r)))) {
                throw NoticeForm.error("审核意见只能发送给科技司和被审核机构所属的证监局");
            }
        }

        LocalDateTime now = dao.databaseTime();
        String actor = unitName(n.getPublisherUnit()) + " " + WarnNoticeContext.currentUserName();
        for (WarnNoticeReceiptVo r : receipts) {
            if (dao.reviewReceipt(r.getReceiptId(), pass ? DONE : REJECT, pass ? now : null, now) != 1) throw stale();
            WarnNoticeAudit audit = new WarnNoticeAudit();
            audit.setAuditId(idGenerator.getId("TSGZ_WARN_AUDIT"));
            audit.setNoticeId(n.getNoticeId());
            audit.setReceiptId(r.getReceiptId());
            audit.setAuditType("FEEDBACK");
            audit.setAuditResult(request.getAuditResult());
            audit.setAuditOpinion(opinion);
            audit.setAuditorUserId(WarnNoticeContext.currentUserId());
            audit.setAuditorRole(unitName(n.getPublisherUnit()));
            audit.setAuditorAgencyCode(n.getPublisherUnit());
            audit.setAuditorAgencyName(StringUtils.left(WarnNoticeContext.currentUserName(), 100));
            audit.setAuditTime(now);
            dao.insertAudit(audit);
            event(r, request.getAuditResult(), actor, opinion, r.getCustomRevision() + 1, null, now);
            for (String receiver : receivers) {
                if (KJS.equals(receiver) || receiver.equals(bureau(r))) {
                    dao.insertOpinion(uuid(), audit, r.getOrgName(), StringUtils.left(actor, 200), receiver);
                }
            }
        }
        if (pass) flow.complete(n.getNoticeId());
    }

    /** 机构所属的证监局，没有维护辖区的返回空。 */
    static String bureau(WarnNoticeReceiptVo r) {
        if (isBureau(r.getOrgCode())) return r.getOrgCode();
        return region(r.getCsrcRegionName()).isEmpty() ? null : bureauCode(r.getCsrcRegionName());
    }

    private void event(WarnNoticeReceiptVo r, String type, String actor, String opinion, int revision, String content, LocalDateTime now) {
        dao.insertEvent(uuid(), r.getReceiptId(), type, StringUtils.left(StringUtils.defaultString(actor, "--"), 200), opinion, revision, content, now);
    }

    static String uuid() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private static RuntimeException stale() {
        return NoticeForm.error("内容已被更新，请刷新后重试");
    }
}
