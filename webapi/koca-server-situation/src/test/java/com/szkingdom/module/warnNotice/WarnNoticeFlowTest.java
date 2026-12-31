package com.szkingdom.module.warnNotice;

import com.szkingdom.module.warnNotice.dto.*;
import com.szkingdom.module.warnNotice.model.NoticeForm;
import com.szkingdom.module.warnNotice.model.WarnScheduleSetting;
import com.szkingdom.module.warnNotice.vo.WarnNoticeInstitutionDetailVo;
import com.szkingdom.module.warnNotice.vo.WarnNoticeReceiptVo;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class WarnNoticeFlowTest extends WarnNoticeTestBase {

    // ===== 下发、反馈、完成 =====

    @Test
    void 必须反馈的通报_全部反馈后完成() {
        loginZzjs();
        WarnNoticeSendDto q = notice("NETWORK_RISK", "ZQ1", "ZJJ_北京", "ZQ1");
        q.setUrgencyLevel("RED");
        q.setContent("<p onclick=\"x()\">正文<script>alert(1)</script></p>");
        q.setAttachments(List.of(file("n1")));
        q.setCcOrgs(orgs("KJS", "JJ1", "ZQ1"));
        String id = flow.send(q).getNoticeId();
        var n = dao.selectNoticeById(id);
        assertEquals("PUBLISHED", n.getNoticeStatus());
        assertEquals("ZZJS", n.getPublisherUnit());
        assertNull(n.getUrgencyLevel(), "只有应急指挥有等级");
        assertEquals("<p>正文</p>", n.getContent());
        assertEquals(2, n.getTargetOrgCount(), "机构去重");
        assertEquals(2, count("TSGZ_WARN_CC"), "已是下发对象的不再抄送");

        loginOrg("zq1", "ZQ1");
        assertEquals(1, service.institutionSummary().getUnreadCount());
        assertEquals(1, service.institutionSummary().getPendingCount());
        submit(id, "FIXED", "f1");
        assertEquals("DONE", work(id, "ZQ1"));
        assertEquals("PUBLISHED", status(id));
        WarnNoticeReceiptVo r = dao.selectReceipt(receipt(id, "ZQ1"));
        assertEquals("赵一", r.getContactName());
        assertEquals("13800000001", r.getContactPhone());
        assertNotNull(r.getFinishTime());
        fails("不能重复提交", () -> submit(id, "FIXED"));

        loginBureau("北京");
        submit(id, "NO_RISK");
        assertEquals("COMPLETED", status(id));
        assertNotNull(dao.selectNoticeById(id).getCompletedAt());

        loginKjs();
        assertEquals(1, service.queryCcPage(new WarnNoticePageDto()).size());
        assertNull(service.ccDetail(id).getReceipt());
        assertEquals("READ", service.queryCcPage(new WarnNoticePageDto()).get(0).getReadStatus());
        loginOrg("x", "ZQ2");
        fails("不存在或已撤回", () -> service.ccDetail(id));
        fails("不存在或已撤回", () -> service.institutionDetail(key(id)));
    }

    @Test
    void 无需反馈的通报_读过即完成_归档后不再改变() {
        loginKjs();
        WarnNoticeSendDto q = notice("THREAT_INTEL", "ZQ1", "ZQ2");
        q.setFeedbackRequired("OPTIONAL");
        q.setFeedbackAuditRequired("1");
        q.setRemindNodes("BEFORE_24H");
        String id = flow.send(q).getNoticeId();
        assertNull(dao.selectNoticeById(id).getDeadlineTime());
        assertNull(dao.selectNoticeById(id).getRemindNodes());
        assertEquals("0", dao.selectNoticeById(id).getFeedbackAuditRequired());
        loginOrg("zq1", "ZQ1");
        assertEquals("DONE", service.institutionDetail(key(id)).getReceipt().getFeedbackStatus());
        fails("无需反馈", () -> submit(id, "FIXED"));
        assertEquals("PUBLISHED", status(id));
        loginKjs();
        flow.archive(id);
        assertEquals("ARCHIVED", status(id));
        loginOrg("b", "ZQ2");
        assertEquals("PENDING", service.institutionDetail(key(id)).getReceipt().getFeedbackStatus());
        assertNull(dao.selectReceipt(receipt(id, "ZQ2")).getReadTime(), "归档后打开不再记阅读");
        assertEquals("ARCHIVED", service.queryInstitutionPage(new WarnNoticePageDto()).get(0).getFeedbackStatus());
        assertEquals(0, flow.complete(null));
    }

    @Test
    void 审核反馈_驳回重提_意见发送给证监局和科技司() {
        loginZzjs();
        WarnNoticeSendDto q = notice("APP_SECURITY", "ZQ1", "ZQ2");
        q.setFeedbackAuditRequired("1");
        String id = flow.send(q).getNoticeId();
        loginOrg("zq1", "ZQ1");
        submit(id, "UNFIXED", "f1");
        assertEquals("REVIEW", work(id, "ZQ1"));
        loginOrg("zq2", "ZQ2");
        submit(id, "NO_RISK");

        WarnNoticeReviewDto review = new WarnNoticeReviewDto();
        review.setNoticeId(id);
        review.setReceiptIds(List.of(receipt(id, "ZQ1")));
        review.setAuditResult("REJECT");
        loginKjs();
        review.setAuditOpinion("请补充");
        fails("只有下发单位", () -> feedback.review(review));
        loginZzjs();
        review.setAuditOpinion(" ");
        fails("请填写驳回原因", () -> feedback.review(review));
        review.setAuditOpinion("请补充");
        feedback.review(review);
        assertEquals("REJECT", work(id, "ZQ1"));
        fails("不在待审核状态", () -> feedback.review(review));

        loginOrg("zq1", "ZQ1");
        submit(id, "FIXED", "f2");
        assertTrue(deletedFiles.isEmpty(), "历次提交的附件要保留");
        WarnNoticeInstitutionDetailVo detail = service.institutionDetail(key(id));
        assertEquals(List.of("SUBMIT", "REJECT", "RESUBMIT"), detail.getEvents().stream().map(e -> e.getType()).collect(Collectors.toList()));
        assertEquals(1, detail.getFeedbackAttachments().size());
        assertTrue(detail.getEvents().get(0).getContent().contains("f1"));
        WarnNoticePageDto history = new WarnNoticePageDto();
        history.setSubmitted(true);
        var record = service.queryInstitutionPage(history);
        assertEquals(1, record.size());
        assertNull(record.get(0).getAuditOpinion(), "重新提交后不再显示上次的驳回原因");
        assertNotNull(record.get(0).getUpdateTime());

        loginZzjs();
        review.setAuditResult("PASS");
        review.setReceiptIds(List.of(receipt(id, "ZQ1"), receipt(id, "ZQ2")));
        review.setReceivers(List.of("KJS", "ZJJ_北京", "ZJJ_天津"));
        fails("所属的证监局", () -> feedback.review(review));
        review.setReceivers(List.of("KJS", "ZJJ_北京"));
        feedback.review(review);
        assertEquals("COMPLETED", status(id));
        assertEquals(3, count("TSGZ_WARN_AUDIT"));

        loginBureau("北京");
        var opinions = service.queryOpinionPage(new WarnNoticePageDto());
        assertEquals(List.of("首创证券"), opinions.stream().map(o -> o.getOrgName()).collect(Collectors.toList()), "证监局只收到本辖区机构的意见");
        assertEquals("FIXED", service.opinionDetail(opinions.get(0).getOpinionId()).getReceipt().getDisposeConclusion());
        assertNotNull(service.queryOpinionPage(new WarnNoticePageDto()).get(0).getReadTime());
        loginBureau("上海");
        assertEquals(0, service.queryOpinionPage(new WarnNoticePageDto()).size());
        fails("不存在", () -> service.opinionDetail(opinions.get(0).getOpinionId()));
        loginKjs();
        assertEquals(2, service.queryOpinionPage(new WarnNoticePageDto()).size());
    }

    @Test
    void 科技司审核_驳回后修改重发() {
        loginBureau("上海");
        WarnNoticeSendDto q = notice("NETWORK_RISK", "ZQ2");
        q.setTechAuditRequired("1");
        String id = flow.send(q).getNoticeId();
        assertEquals("PENDING_AUDIT", status(id));
        assertEquals(0, count("TSGZ_WARN_RECEIPT"), "审核前机构看不到");
        WarnNoticeAuditDto audit = new WarnNoticeAuditDto();
        audit.setNoticeId(id);
        audit.setAuditResult("REJECT");
        fails("只有科技司", () -> flow.audit(audit));
        loginZzjs();
        fails("只有科技司", () -> flow.audit(audit));
        loginKjs();
        fails("请填写驳回原因", () -> flow.audit(audit));
        audit.setAuditOpinion("标题不清楚");
        flow.audit(audit);
        assertEquals("AUDIT_REJECTED", status(id));
        loginBureau("上海");
        assertEquals("标题不清楚", service.regulatorDetail(id).getAudits().get(0).getAuditOpinion());
        q.setNoticeId(id);
        q.setTitle("新标题");
        flow.send(q);
        loginKjs();
        assertTrue(service.regulatorDetail(id).isAuditable());
        audit.setAuditResult("PASS");
        flow.audit(audit);
        assertEquals("PUBLISHED", status(id));
        assertEquals("新标题", dao.selectNoticeById(id).getTitle());
        assertEquals(1, count("TSGZ_WARN_RECEIPT"));
        fails("不在待审核状态", () -> flow.audit(audit));
    }

    @Test
    void 下发范围和下发权限() {
        loginBureau("北京");
        fails("只能由中证技术", () -> flow.send(notice("TRADE_RISK", "ZQ1")));
        fails("不属于本辖区", () -> flow.send(notice("NETWORK_RISK", "ZQ1", "ZQ2")));
        fails("只能选择本辖区", () -> flow.send(notice("NETWORK_RISK", "ZJJ_上海")));
        loginZzjs();
        fails("不能选择科技司", () -> flow.send(notice("NETWORK_RISK", "KJS")));
        fails("没有可用账号", () -> flow.send(notice("NETWORK_RISK", "ZJJ_天津")));
        fails("只能发给核心机构", () -> flow.send(notice("DATA_QUALITY", "ZJJ_北京")));
        fails("机构不存在", () -> flow.send(notice("NETWORK_RISK", "NOPE")));
        fails("请选择下发对象", () -> flow.send(notice("NETWORK_RISK")));
        fails("请选择预警等级", () -> flow.send(notice("NETWORK_EMERGENCY", "ZQ1")));
        fails("请上传 Excel 模板", () -> flow.send(notice("OTHER", "ZQ1")));
        WarnNoticeSendDto late = notice("NETWORK_RISK", "ZQ1");
        late.setDeadlineTime(LocalDateTime.now().minusHours(1));
        fails("晚于下发时间", () -> flow.send(late));
        late.setDeadlineTime(LocalDateTime.now().plusHours(3));
        late.setRemindNodes("BEFORE_24H,BEFORE_1H");
        fails("不足 24 小时", () -> flow.send(late));
        loginOrg("zq1", "ZQ1");
        fails("仅监管端", () -> flow.send(notice("NETWORK_RISK", "ZQ1")));
        fails("仅监管端", () -> service.queryRegulatorPage(null));
        assertEquals(0, count("TSGZ_WARN_NOTICE"));
    }

    @Test
    void 草稿只有本单位可见_证监局只看本单位通报() {
        loginBureau("北京");
        WarnNoticeSendDto q = notice("NETWORK_RISK", "ZQ1");
        String draft = flow.saveDraft(q).getNoticeId();
        String sent = flow.send(notice("NETWORK_RISK", "ZQ1")).getNoticeId();
        assertEquals(2, service.queryRegulatorPage(new WarnNoticePageDto()).size());
        loginKjs();
        assertEquals(List.of(sent), service.queryRegulatorPage(new WarnNoticePageDto()).stream().map(x -> x.getNoticeId()).collect(Collectors.toList()));
        fails("无权查看", () -> service.regulatorDetail(draft));
        assertFalse(service.regulatorDetail(sent).isManageable());
        fails("只有下发单位", () -> flow.archive(sent));
        fails("只有下发单位", () -> flow.withdraw(sent));
        loginBureau("上海");
        assertEquals(0, service.queryRegulatorPage(new WarnNoticePageDto()).size());
        fails("无权查看", () -> service.regulatorDetail(sent));
        fails("无权查看", () -> service.export(sent));
        loginBureau("北京");
        flow.deleteDraft(draft);
        fails("只有草稿", () -> flow.deleteDraft(sent));
    }

    // ===== 角色限制 =====

    @Test
    void 数据质量通知只有运维人员可见_交易风险发交易所只有交易监测运维可见() {
        loginZzjs();
        WarnNoticeSendDto dq = notice("DATA_QUALITY", "ZQ1", "ZQ2");
        assertEquals(List.of("国泰海通"), service.orgsWithoutAccount(dq));
        String quality = flow.send(dq).getNoticeId();
        WarnNoticeSendDto tr = notice("TRADE_RISK", "SSE", "ZQ1");
        assertEquals(List.of("上交所"), service.orgsWithoutAccount(tr));
        String trade = flow.send(tr).getNoticeId();
        loginOrg("sse", "SSE");
        assertEquals(0, service.queryInstitutionPage(new WarnNoticePageDto()).size());
        fails("交易监测运维", () -> service.institutionDetail(key(trade)));
        loginOrg("sse", "SSE", "交易监测运维");
        assertEquals(1, service.queryInstitutionPage(new WarnNoticePageDto()).size());
        submit(trade, "TRUE");
        loginOrg("zq1", "ZQ1");
        assertEquals(List.of(trade), service.queryInstitutionPage(new WarnNoticePageDto()).stream().map(x -> x.getNoticeId()).collect(Collectors.toList()));
        fails("运维人员", () -> service.institutionDetail(key(quality)));
        loginOrg("zq1", "ZQ1", "20260714");
        assertEquals(2, service.institutionSummary().getTotalCount());
        submit(quality, "FIXED");
    }

    // ===== 再次下发、转发、撤回 =====

    @Test
    void 再次下发_必须反馈的要先完成_排除已下发单位_撤回时连带撤回() {
        loginZzjs();
        WarnNoticeSendDto q = notice("TRADE_RISK", "SSE");
        q.setAttachments(List.of(file("a1")));
        String first = flow.send(q).getNoticeId();
        WarnNoticeSendDto again = notice("TRADE_RISK", "ZQ1");
        again.setSourceNoticeId(first);
        again.setFeedbackRequired("OPTIONAL");
        again.setAttachments(List.of(file("a1")));
        fails("全部完成反馈后", () -> flow.send(again));
        assertFalse(service.regulatorDetail(first).isReissuable());
        loginOrg("sse", "SSE", "交易监测运维");
        submit(first, "TRUE", "f1");
        loginZzjs();
        assertTrue(service.regulatorDetail(first).isReissuable());
        String second = flow.send(again).getNoticeId();
        assertNotEquals(dao.selectNoticeById(first).getNoticeNo(), dao.selectNoticeById(second).getNoticeNo());
        fails("已收到过", () -> flow.send(again));
        assertEquals(1, service.regulatorDetail(first).getChildren().size());
        assertEquals(first, service.regulatorDetail(second).getSource().getNoticeId());

        assertEquals(1, flow.withdrawPreview(first).getChildCount());
        assertEquals(2, flow.withdrawPreview(first).getOrgCount());
        assertEquals(1, flow.withdrawPreview(first).getFeedbackCount());
        flow.withdraw(first);
        assertEquals("DRAFT", status(first));
        assertEquals("DRAFT", status(second));
        for (String table : List.of("TSGZ_WARN_RECEIPT", "TSGZ_WARN_FORM_EVENT", "TSGZ_WARN_CC")) assertEquals(0, count(table), table);
        assertEquals(List.of("f1"), deletedFiles, "通报附件还要用，反馈附件删除");
        again.setNoticeId(second);
        fails("原通报已撤回", () -> flow.send(again));
        q.setNoticeId(first);
        flow.send(q);
        assertEquals("PENDING", work(first, "SSE"));
        flow.deleteDraft(second);
        assertEquals(List.of("f1"), deletedFiles, "两条通报共用的附件不能删");
    }

    @Test
    void 证监局转发_由证监局审核_原通报进度不受影响() {
        loginKjs();
        WarnNoticeSendDto q = notice("NETWORK_RISK", "ZJJ_北京");
        q.setFeedbackAuditRequired("1");
        q.setAttachments(List.of(file("a1")));
        String source = flow.send(q).getNoticeId();
        WarnNoticeForwardDto f = new WarnNoticeForwardDto();
        f.setNoticeId(source);
        f.setTargetOrgs(orgs("ZQ1"));
        fails("只有证监局", () -> flow.forward(f));
        loginBureau("上海");
        fails("下发给本单位", () -> flow.forward(f));
        loginBureau("北京");
        f.setTargetOrgs(orgs("ZQ2"));
        fails("不属于本辖区", () -> flow.forward(f));
        f.setTargetOrgs(orgs("ZQ1"));
        String child = flow.forward(f).getNoticeId();
        fails("已收到过", () -> flow.forward(f));
        assertEquals(1, service.institutionDetail(key(source)).getForwards().size());
        assertTrue(service.institutionDetail(key(source)).isForwardable());
        assertEquals("ZJJ_北京", dao.selectNoticeById(child).getPublisherUnit());
        assertEquals("1", dao.selectNoticeById(child).getFeedbackAuditRequired());
        loginOrg("zq1", "ZQ1");
        assertEquals("北京证监局", service.institutionDetail(key(child)).getPublisherName());
        submit(child, "FIXED");
        loginBureau("北京");
        WarnNoticeReviewDto review = new WarnNoticeReviewDto();
        review.setNoticeId(child);
        review.setReceiptIds(List.of(receipt(child, "ZQ1")));
        review.setAuditResult("PASS");
        feedback.review(review);
        assertEquals("COMPLETED", status(child));
        assertEquals("PUBLISHED", status(source));
        loginKjs();
        assertEquals(1, service.regulatorDetail(source).getChildren().size());
        flow.withdraw(source);
        assertEquals("DRAFT", status(child));
        assertEquals(1, service.queryRegulatorPage(new WarnNoticePageDto()).size(), "撤回后证监局的草稿其他单位看不到");
    }

    // ===== 逾期、归档 =====

    @Test
    void 逾期实时判断_逾期仍可提交_人工归档后不能提交() {
        loginZzjs();
        String id = flow.send(notice("NETWORK_RISK", "ZQ1", "ZQ2")).getNoticeId();
        jdbc.update("update TSGZ_WARN_NOTICE set deadline_time = ? where notice_id = ?", LocalDateTime.now().minusMinutes(1), id);
        assertEquals("OVERDUE", work(id, "ZQ1"));
        assertEquals(2, service.queryRegulatorPage(new WarnNoticePageDto()).get(0).getOverdueCount());
        loginOrg("zq1", "ZQ1");
        assertEquals(1, service.institutionSummary().getOverdueCount());
        assertEquals(0, service.institutionSummary().getPendingCount());
        assertEquals(1, service.institutionTypeSummary().get(0).getTodoCount());
        submit(id, "FIXED");
        loginZzjs();
        flow.archive(id);
        loginOrg("zq2", "ZQ2");
        fails("已归档", () -> submit(id, "FIXED"));
        assertEquals(1, service.institutionSummary().getArchivedCount());
        loginZzjs();
        fails("未归档", () -> flow.withdraw(id));
        WarnNoticeReceiptQueryDto query = new WarnNoticeReceiptQueryDto();
        query.setNoticeId(id);
        query.setFeedbackStatus("OVERDUE");
        assertEquals(1, service.queryRegulatorReceipts(query).size(), "归档后监管端仍能看出谁没反馈");
    }

    @Test
    void 完成满30天自动归档() {
        loginZzjs();
        String id = flow.send(notice("NETWORK_RISK", "ZQ1")).getNoticeId();
        loginOrg("zq1", "ZQ1");
        submit(id, "FIXED");
        assertEquals(0, flow.archiveExpired());
        jdbc.update("update TSGZ_WARN_NOTICE set completed_at = ? where notice_id = ?", LocalDateTime.now().minusDays(30).minusMinutes(1), id);
        assertEquals(1, flow.archiveExpired());
        assertEquals("AUTO", dao.selectNoticeById(id).getArchiveType());
    }

    // ===== 在线表单、重保零报告 =====

    @Test
    void 应急指挥_表单和常规反馈一起暂存和提交() {
        loginKjs();
        WarnNoticeSendDto q = notice("NETWORK_EMERGENCY", "ZQ1");
        q.setUrgencyLevel("ORANGE");
        q.setCustomForm(form());
        String id = flow.send(q).getNoticeId();
        assertEquals("1", dao.selectNoticeById(id).getFeedbackAuditRequired(), "带表单默认需要审核");
        loginOrg("zq1", "ZQ1");
        WarnNoticeFeedbackSubmitDto f = new WarnNoticeFeedbackSubmitDto();
        f.setReceiptId(service.institutionDetail(key(id)).getReceipt().getReceiptId());
        f.setRevision(0);
        f.setRows(rows("系统甲", ""));
        feedback.saveDraft(f);
        assertTrue(service.institutionDetail(key(id)).getReceipt().getDraftJson().contains("系统甲"));
        fails("内容已被更新", () -> feedback.saveDraft(f));
        f.setRevision(1);
        fails("请选择反馈结论", () -> feedback.submit(f));
        f.setDisposeConclusion("FIXED");
        fails("必填", () -> feedback.submit(f));
        f.setRows(rows("系统甲", "3"));
        feedback.submit(f);
        WarnNoticeReceiptVo r = service.institutionDetail(key(id)).getReceipt();
        assertEquals("REVIEW", r.getFeedbackStatus());
        assertNull(r.getDraftJson());
        assertTrue(r.getCustomRowsJson().contains("系统甲"));
    }

    @Test
    void 重保零报告异常时三项事件信息必填() {
        loginKjs();
        String id = flow.send(notice("ZERO_REPORT", "ZQ1")).getNoticeId();
        loginOrg("zq1", "ZQ1");
        fails("请选择反馈结论", () -> submit(id, "FIXED"));
        fails("当事机构", () -> submit(id, "ABNORMAL"));
        WarnNoticeFeedbackSubmitDto f = new WarnNoticeFeedbackSubmitDto();
        f.setReceiptId(receipt(id, "ZQ1"));
        f.setRevision(0);
        f.setDisposeConclusion("ABNORMAL");
        f.setIncidentContact("首创证券 赵一");
        f.setIncidentTimePlace("今天 北京");
        f.setIncidentSummary("经过");
        feedback.submit(f);
        assertEquals("经过", dao.selectReceipt(receipt(id, "ZQ1")).getIncidentSummary());
    }

    // ===== 导出 =====

    @Test
    void 导出_按机构类型排序_每条明细一行_序号按机构编() throws Exception {
        loginKjs();
        WarnNoticeSendDto q = notice("NETWORK_EMERGENCY", "QH1", "JJ1", "ZQ1", "CSDC", "SSE", "ZJJ_上海");
        q.setUrgencyLevel("BLUE");
        q.setCustomForm(form());
        String id = flow.send(q).getNoticeId();
        loginOrg("zq1", "ZQ1");
        service.institutionDetail(key(id));
        WarnNoticeFeedbackSubmitDto f = new WarnNoticeFeedbackSubmitDto();
        f.setReceiptId(receipt(id, "ZQ1"));
        f.setRevision(0);
        f.setDisposeConclusion("NO_RISK");
        List<Map<String, Object>> rows = rows("甲", "1");
        rows.addAll(rows("乙", "2"));
        f.setRows(rows);
        f.setAttachments(List.of(file("处置")));
        feedback.submit(f);
        loginKjs();
        try (XSSFWorkbook book = new XSSFWorkbook(new ByteArrayInputStream(service.export(id).getContent()))) {
            List<String> orgs = new ArrayList<>(), index = new ArrayList<>();
            for (Row row : book.getSheetAt(1)) {
                index.add(row.getCell(0).toString());
                orgs.add(row.getCell(1).toString());
            }
            assertEquals(List.of("机构名称", "上海证监局", "上交所", "中国结算", "首创证券", "首创证券", "华安基金", "国信期货"), orgs);
            assertEquals(List.of("序号", "1", "2", "3", "4", "4", "5", "6"), index);
            List<String> header = new ArrayList<>(), detail = new ArrayList<>();
            book.getSheetAt(1).getRow(0).forEach(c -> header.add(c.toString()));
            book.getSheetAt(1).getRow(5).forEach(c -> detail.add(c.toString()));
            assertEquals("乙", detail.get(header.indexOf("系统名称")));
            assertEquals("处置.pdf", detail.get(header.indexOf("处置附件")));
            assertEquals("无相关风险", detail.get(header.indexOf("反馈结论")));
        }
    }

    // ===== 定时 =====

    @Test
    void 定时任务到点新建通报_到期结束() {
        loginZzjs();
        LocalDateTime now = LocalDateTime.now();
        WarnNoticeSendDto q = notice("NETWORK_RISK", "ZQ1");
        q.setAttachments(List.of(file("a1")));
        String draft = flow.saveDraft(q).getNoticeId();
        q.setNoticeId(draft);
        q.setSchedule(setting("DAY", 1, "09:00", LocalDate.now().plusDays(1), LocalDate.now().plusDays(3)));
        q.setDeadlineTime(LocalDate.now().plusDays(1).atTime(17, 0));
        var created = service.send(q);
        assertEquals(LocalDate.now().plusDays(1).atTime(9, 0), created.getNextRunAt());
        assertEquals(0, count("TSGZ_WARN_NOTICE"), "草稿转成定时任务");
        assertTrue(deletedFiles.isEmpty());
        assertEquals(0, scheduler.runDue());
        jdbc.update("update TSGZ_WARN_SCHEDULE set next_run_at = ?", now.minusMinutes(1).withNano(0));
        assertEquals(1, scheduler.runDue());
        assertEquals(0, scheduler.runDue());
        var n = service.queryRegulatorPage(new WarnNoticePageDto()).get(0);
        assertEquals("PUBLISHED", n.getNoticeStatus());
        assertEquals("SCHEDULE", n.getDataSource());
        assertEquals(8 * 60, java.time.Duration.between(n.getPublishTime(), n.getDeadlineTime()).toMinutes());
        assertEquals(1, dao.selectAttachments(n.getNoticeId(), "NOTICE").size());
        var detail = service.scheduleDetail(created.getScheduleId());
        assertEquals(1, detail.getRuns().size());
        assertEquals(1, detail.getSchedule().getRunCount());

        // 撤回其中一条不影响任务；撤回后的草稿可以单独再发
        flow.withdraw(n.getNoticeId());
        assertNull(dao.selectNoticeById(n.getNoticeId()).getScheduleId());
        assertEquals("ACTIVE", service.scheduleDetail(created.getScheduleId()).getSchedule().getStatus());

        // 执行失败只记原因，不影响下一次
        jdbc.update("update TSGZ_WARN_SCHEDULE set next_run_at = ?, content_json = ?", now.minusMinutes(1).withNano(0), "{\"title\":\"没有下发对象\"}");
        assertEquals(0, scheduler.runDue());
        assertEquals(0, scheduler.runDue());
        var failed = service.scheduleDetail(created.getScheduleId()).getSchedule();
        assertTrue(failed.getLastError().contains("执行失败"));
        assertEquals("ACTIVE", failed.getStatus());
    }

    @Test
    void 定时任务的修改和终止_限创建单位() {
        loginZzjs();
        WarnNoticeSendDto q = notice("NETWORK_RISK", "ZQ1");
        q.setTechAuditRequired("1");
        q.setSchedule(setting("WEEK", 1, "09:00", LocalDate.now().plusDays(1), LocalDate.now().plusDays(1)));
        q.setDeadlineTime(LocalDate.now().plusDays(2).atStartOfDay());
        String id = service.send(q).getScheduleId();
        loginKjs();
        fails("只有创建单位", () -> scheduler.terminate(id));
        assertEquals(0, service.querySchedulePage(new WarnNoticePageDto()).size());
        loginZzjs();
        WarnScheduleSaveDto save = new WarnScheduleSaveDto();
        save.setScheduleId(id);
        q.setTitle("改后标题");
        save.setNotice(q);
        scheduler.update(save);
        assertEquals("改后标题", service.querySchedulePage(new WarnNoticePageDto()).get(0).getTitle());
        // 结束日期内的最后一次执行后，任务结束；需要审核的停在待审核
        jdbc.update("update TSGZ_WARN_SCHEDULE set next_run_at = ?, start_date = ?, end_date = ?", LocalDateTime.now().minusMinutes(2).withNano(0), LocalDate.now().minusDays(7), LocalDate.now().minusDays(1));
        assertEquals(1, scheduler.runDue());
        assertEquals("COMPLETED", service.scheduleDetail(id).getSchedule().getStatus());
        assertEquals("PENDING_AUDIT", service.queryRegulatorPage(new WarnNoticePageDto()).get(0).getNoticeStatus());
        fails("已结束", () -> scheduler.terminate(id));
    }

    // ===== 提醒 =====

    @Test
    void 提醒和催办() {
        loginZzjs();
        WarnNoticeSendDto q = notice("NETWORK_RISK", "ZQ1", "ZQ2");
        q.setRemindNodes("BEFORE_24H,BEFORE_1H");
        String id = flow.send(q).getNoticeId();
        assertEquals(0, reminder.remindDue());
        LocalDateTime now = LocalDateTime.now().withNano(0);
        jdbc.update("update TSGZ_WARN_NOTICE set publish_time = ?, deadline_time = ?", now.minusHours(25), now.plusHours(23));
        jdbc.update("update TSGZ_WARN_RECEIPT set created_at = ?", now.minusHours(25));
        assertEquals(4, reminder.remindDue());
        assertEquals(0, reminder.remindDue());
        loginOrg("zq1", "ZQ1");
        assertEquals(2, service.reminds().size());
        service.institutionDetail(key(id));
        assertEquals(0, service.reminds().size());

        loginKjs();
        WarnNoticeUrgeDto urge = new WarnNoticeUrgeDto();
        urge.setNoticeId(id);
        fails("只有下发单位", () -> reminder.urge(urge));
        loginOrg("zq1", "ZQ1");
        submit(id, "FIXED");
        loginZzjs();
        assertEquals(1, reminder.urge(urge), "已反馈的不催办");
        fails("最多催办一次", () -> reminder.urge(urge));
        jdbc.update("update TSGZ_WARN_REMIND set remind_key = '2026-01-01' where remind_type = 'URGE'");
        assertEquals(1, reminder.urge(urge));
    }

    // ===== 华清、识别机构 =====

    @Test
    void 华清推送存为草稿_编辑时识别机构() {
        HuaqingNoticeDto h = new HuaqingNoticeDto();
        h.setTitle("【大屏监测】风险");
        h.setNoticeType("日常网络安全风险");
        h.setContent("发现<b>风险</b>。\n涉及机构：\n首创证券股份有限公司，国信期货有限责任公司，某某有限公司。");
        String id = flow.receiveHuaqing(h).getNoticeId();
        loginKjs();
        assertEquals(0, service.queryRegulatorPage(new WarnNoticePageDto()).size());
        loginZzjs();
        var n = service.regulatorDetail(id).getNotice();
        assertEquals("HUAQING", n.getDataSource());
        assertEquals("华清大屏", n.getCreatedUserName());
        assertTrue(n.getContent().contains("&lt;b&gt;"));
        var found = service.recognizeOrgs(n.getContent());
        assertEquals(List.of("ZQ1", "QH1"), found.getOrgs().stream().map(o -> o.getOrgCode()).collect(Collectors.toList()));
        assertEquals(List.of("某某有限公司"), found.getUnmatched());
        WarnNoticeSendDto q = notice("NETWORK_RISK", "ZQ1", "QH1");
        q.setNoticeId(id);
        flow.send(q);
        assertEquals("HUAQING", dao.selectNoticeById(id).getDataSource());
        h.setNoticeType("不存在");
        fails("不支持的 noticeType", () -> flow.receiveHuaqing(h));
    }

    @Test
    void 默认分组和名单匹配() {
        loginKjs();
        var groups = service.defaultGroups().stream().collect(Collectors.toMap(g -> g.getGroupName(), g -> g.getOrgs().stream().map(o -> o.getOrgCode()).collect(Collectors.toList())));
        assertEquals(7, groups.size());
        assertEquals(List.of("ZJJ_北京", "ZJJ_上海"), groups.get("所有证监局"));
        assertEquals(List.of("CSDC", "SSE"), groups.get("所有会管单位"));
        assertEquals(List.of("SSE"), groups.get("所有交易所"));
        assertEquals(4, groups.get("所有经营机构").size());
        assertEquals(List.of("ZQ1", "ZQ2"), groups.get("所有证券公司"));
        var match = service.matchOrgs(List.of(" 首创证券 ", "ZQ1", "JJ1", "上海证监局", "未知"));
        assertEquals(List.of("ZQ1", "JJ1", "ZJJ_上海"), match.getOrgs().stream().map(o -> o.getOrgCode()).collect(Collectors.toList()));
        assertEquals(List.of("未知"), match.getUnmatched());
        loginBureau("北京");
        assertEquals(6, service.defaultGroups().size());
        assertEquals(List.of("国泰海通"), service.matchOrgs(List.of("首创证券", "国泰海通")).getUnmatched());
    }

    // ===== 双网 =====

    @Test
    void 互联网不判断完成_不能撤回转发归档定时_证联网补判完成并清理残留回执() throws Exception {
        var ds = jdbc.getDataSource();
        loginZzjs();
        String id = flow.send(notice("NETWORK_RISK", "ZQ1")).getNoticeId();
        connect(ds, Map.of("sync.enabled", "true", "sync.role", "internet"));
        assertFalse(service.profile().isMainSite());
        fails("证联网", () -> flow.withdraw(id));
        fails("证联网", () -> flow.archive(id));
        fails("证联网", () -> flow.forward(new WarnNoticeForwardDto()));
        fails("证联网", () -> flow.receiveHuaqing(new HuaqingNoticeDto()));
        WarnNoticeSendDto q = notice("NETWORK_RISK", "ZQ1");
        q.setSchedule(new WarnScheduleSetting());
        fails("证联网", () -> service.send(q));
        loginOrg("zq1", "ZQ1");
        submit(id, "FIXED");
        assertEquals("PUBLISHED", status(id));
        connect(ds, Map.of("sync.enabled", "true", "sync.role", "zlw"));
        assertEquals(1, flow.complete(null));
        assertEquals("COMPLETED", status(id));

        // 撤回后，互联网晚到的提交把旧回执又同步回来
        List<Map<String, Object>> old = jdbc.queryForList("select receipt_id, notice_id, org_code, created_at from TSGZ_WARN_RECEIPT");
        loginZzjs();
        flow.withdraw(id);
        Map<String, Object> row = old.get(0);
        jdbc.update("insert into TSGZ_WARN_RECEIPT(receipt_id, notice_id, org_code, feedback_status, created_at) values (?,?,?,?,?)",
            row.get("receipt_id"), row.get("notice_id"), row.get("org_code"), "DONE", row.get("created_at"));
        assertEquals(1, flow.purgeStaleReceipts());
        assertEquals(0, count("TSGZ_WARN_RECEIPT"));
    }

    private static WarnNoticeIdDto key(String noticeId) {
        WarnNoticeIdDto key = new WarnNoticeIdDto();
        key.setNoticeId(noticeId);
        return key;
    }

    private static WarnScheduleSetting setting(String unit, int interval, String time, LocalDate start, LocalDate end) {
        WarnScheduleSetting s = new WarnScheduleSetting();
        s.setPeriodUnit(unit);
        s.setPeriodInterval(interval);
        s.setRunTime(time);
        s.setStartDate(start.toString());
        s.setEndDate(end.toString());
        return s;
    }

    private static NoticeForm form() {
        NoticeForm form = new NoticeForm();
        form.setMultiple(true);
        form.setFilename("模板.xlsx");
        NoticeForm.Field name = new NoticeForm.Field(), count = new NoticeForm.Field();
        name.setId("f1");
        name.setLabel("系统名称");
        name.setType("text");
        count.setId("f2");
        count.setLabel("影响数量");
        count.setType("integer");
        count.setRequired(true);
        form.setFields(new ArrayList<>(List.of(name, count)));
        return form;
    }

    private static List<Map<String, Object>> rows(String name, String count) {
        Map<String, Object> row = new HashMap<>();
        row.put("f1", name);
        row.put("f2", count);
        return new ArrayList<>(List.of(row));
    }
}
