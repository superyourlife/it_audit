package com.szkingdom.module.warnNotice.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.szkingdom.module.dataReport.util.DocUtil;
import com.szkingdom.module.warnNotice.model.NoticeForm;
import com.szkingdom.module.warnNotice.model.WarnNotice;
import com.szkingdom.module.warnNotice.util.RichText;
import com.szkingdom.module.warnNotice.vo.WarnNoticeAttachmentVo;
import com.szkingdom.module.warnNotice.vo.WarnNoticeCcVo;
import com.szkingdom.module.warnNotice.vo.WarnNoticeListVo;
import com.szkingdom.module.warnNotice.vo.WarnNoticeReceiptVo;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.szkingdom.module.warnNotice.util.WarnNoticeRules.*;

/** 导出通报详情和全部机构的反馈（阅读）记录：每条明细一行，序号按机构编，机构按规定的类型顺序排列。 */
final class WarnNoticeExport {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final int MAX_CELL = 32_000;
    private static final Map<String, String> NOTICE_STATUS = Map.of(DRAFT, "草稿", PENDING_AUDIT, "待科技司审核", AUDIT_REJECTED, "已驳回",
        PUBLISHED, "已发布", COMPLETED, "已完成", ARCHIVED, "已归档");
    private static final Map<String, String> WORK_STATUS = Map.of(PENDING, "待处理", OVERDUE, "已逾期", REVIEW, "待审核", REJECT, "被驳回", DONE, "已完成", ARCHIVED, "已归档");

    private WarnNoticeExport() {
    }

    static DocUtil.DownloadFile build(WarnNotice n, WarnNoticeListVo progress, List<WarnNoticeReceiptVo> receipts, List<WarnNoticeCcVo> ccs) {
        List<WarnNoticeReceiptVo> sorted = new ArrayList<>(receipts);
        sorted.sort(Comparator.comparingInt((WarnNoticeReceiptVo r) -> orgRank(r.getOrgCode(), r.getOrgType(), r.getOrgName()))
            .thenComparing(r -> StringUtils.defaultString(r.getOrgCode())));
        String name = StringUtils.left(("通报详情_" + n.getNoticeNo()).replaceAll("[\\\\/:*?\"<>|]+", "_"), 80) + ".xlsx";
        return DocUtil.buildXlsxDownloadFile(name, List.of(notice(n, progress, ccs), records(n, sorted).withMultilineCells()));
    }

    private static DocUtil.SheetData notice(WarnNotice n, WarnNoticeListVo p, List<WarnNoticeCcVo> ccs) {
        boolean required = REQUIRED.equals(n.getFeedbackRequired());
        int total = p.getTargetOrgCount();
        List<List<String>> rows = new ArrayList<>();
        rows.add(List.of("通报编号", dash(n.getNoticeNo())));
        rows.add(List.of("通报类型", dash(TYPES.get(n.getNoticeType()))));
        if (NETWORK_EMERGENCY.equals(n.getNoticeType())) rows.add(List.of("预警等级", dash(LEVELS.get(StringUtils.defaultString(n.getUrgencyLevel())))));
        rows.add(List.of("通报状态", dash(NOTICE_STATUS.get(n.getNoticeStatus()))));
        rows.add(List.of("下发单位", dash(unitName(n.getPublisherUnit()))));
        rows.add(List.of("下发时间", dash(time(n.getPublishTime()))));
        rows.add(List.of("是否要求机构反馈", required ? "必须反馈" : "无需反馈"));
        if (required) {
            rows.add(List.of("反馈截止时间", "1".equals(n.getLongTermFlag()) ? "长期有效" : dash(time(n.getDeadlineTime()))));
            rows.add(List.of("是否审核机构反馈", "1".equals(n.getFeedbackAuditRequired()) ? "是" : "否"));
        }
        rows.add(List.of("是否需要科技司审核", "1".equals(n.getTechAuditRequired()) ? "是" : "否"));
        rows.add(List.of("下发机构", total + " 家"));
        rows.add(List.of("抄送对象", dash(ccs.stream().map(WarnNoticeCcVo::getTargetName).collect(Collectors.joining("、")))));
        rows.add(List.of("状态进度", "已读 " + p.getReadCount() + "/" + total
            + (required ? " · 已反馈 " + p.getFeedbackCount() + "/" + total + " · 逾期 " + p.getOverdueCount() : "")));
        rows.add(List.of("通报正文", StringUtils.left(dash(RichText.plain(n.getContent())), MAX_CELL)));
        return new DocUtil.SheetData("通报详情", List.of("通报标题", dash(n.getTitle())), rows).withMultilineCells();
    }

    private static DocUtil.SheetData records(WarnNotice n, List<WarnNoticeReceiptVo> receipts) {
        List<String> headers = new ArrayList<>(List.of("序号", "机构名称", "机构类型", "辖区", "阅读状态"));
        if (!REQUIRED.equals(n.getFeedbackRequired())) {
            headers.addAll(List.of("阅读时间", "阅读人", "联系电话"));
            List<List<String>> rows = new ArrayList<>();
            for (WarnNoticeReceiptVo r : receipts) {
                List<String> row = base(rows.size() + 1, r);
                row.addAll(Arrays.asList(time(r.getReadTime()), read(r, r.getReadUserName()), read(r, r.getReadUserPhone())));
                rows.add(row);
            }
            return new DocUtil.SheetData("机构阅读记录", headers, rows);
        }
        Map<String, String> conclusions = conclusions(n.getNoticeType());
        boolean zero = ZERO_REPORT.equals(n.getNoticeType());
        NoticeForm form = n.getCustomFormJson() == null ? null : JSON.parseObject(n.getCustomFormJson(), NoticeForm.class);
        headers.addAll(List.of("反馈状态", "反馈时间"));
        if (!conclusions.isEmpty()) headers.add("反馈结论");
        headers.addAll(List.of("完成时间", "联系人", "联系电话"));
        if (!conclusions.isEmpty()) headers.addAll(List.of("处置情况", "处置附件"));
        if (zero) headers.addAll(List.of("当事机构、应急联系人及联系方式", "事件发生时间、地点", "事件简要经过"));
        if (form != null) form.getFields().forEach(f -> headers.add(f.getLabel()));
        headers.add("审核意见");

        List<List<String>> rows = new ArrayList<>();
        int index = 0;
        for (WarnNoticeReceiptVo r : receipts) {
            boolean submitted = r.getSubmitTime() != null;
            List<String> common = base(++index, r);
            common.add(StringUtils.defaultString(WORK_STATUS.get(r.getFeedbackStatus())));
            common.add(time(r.getSubmitTime()));
            if (!conclusions.isEmpty()) common.add(StringUtils.defaultString(conclusions.get(StringUtils.defaultString(r.getDisposeConclusion()))));
            common.addAll(Arrays.asList(time(r.getFinishTime()), submitted ? dash(r.getContactName()) : "", submitted ? dash(r.getContactPhone()) : ""));
            if (!conclusions.isEmpty()) {
                common.add(StringUtils.defaultString(r.getFeedbackContent()));
                common.add(r.getAttachments() == null ? "" : r.getAttachments().stream().map(WarnNoticeAttachmentVo::getFileName).collect(Collectors.joining("、")));
            }
            if (zero) common.addAll(Arrays.asList(StringUtils.defaultString(r.getIncidentContact()), StringUtils.defaultString(r.getIncidentTimePlace()), StringUtils.defaultString(r.getIncidentSummary())));
            List<JSONObject> details = form == null || r.getCustomRowsJson() == null ? List.of() : JSON.parseArray(r.getCustomRowsJson(), JSONObject.class);
            for (JSONObject detail : details.isEmpty() ? List.of(new JSONObject()) : details) {
                List<String> row = new ArrayList<>(common);
                if (form != null) {
                    for (NoticeForm.Field f : form.getFields()) {
                        Object value = detail.get(f.getId());
                        row.add(value instanceof Collection ? StringUtils.join((Collection<?>) value, "、") : Objects.toString(value, ""));
                    }
                }
                row.add(StringUtils.defaultString(r.getAuditOpinion()));
                rows.add(row);
            }
        }
        return new DocUtil.SheetData("机构反馈记录", headers, rows);
    }

    private static List<String> base(int index, WarnNoticeReceiptVo r) {
        return new ArrayList<>(Arrays.asList(String.valueOf(index), r.getOrgName(), StringUtils.defaultString(r.getOrgType()),
            StringUtils.defaultString(r.getCsrcRegionName()), r.getReadTime() == null ? "未读" : "已读"));
    }

    private static String read(WarnNoticeReceiptVo r, String value) {
        return r.getReadTime() == null ? "" : dash(value);
    }

    private static String time(LocalDateTime value) {
        return value == null ? "" : value.format(TIME);
    }

    private static String dash(String value) {
        return StringUtils.defaultIfBlank(value, "--");
    }
}
