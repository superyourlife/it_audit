package com.szkingdom.module.warnNotice.service.impl;

import com.szkingdom.module.dataReport.util.DocUtil;
import com.szkingdom.module.warnNotice.dao.WarnNoticeDao;
import com.szkingdom.module.warnNotice.dto.*;
import com.szkingdom.module.warnNotice.model.NoticeForm;
import com.szkingdom.module.warnNotice.model.WarnNotice;
import com.szkingdom.module.warnNotice.model.WarnSchedule;
import com.szkingdom.module.warnNotice.service.WarnNoticeService;
import com.szkingdom.module.warnNotice.util.RichText;
import com.szkingdom.module.warnNotice.vo.*;
import com.alibaba.fastjson.JSON;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static com.szkingdom.module.warnNotice.service.impl.WarnNoticeFlow.requireText;
import static com.szkingdom.module.warnNotice.util.WarnNoticeRules.*;

@Service
@RequiredArgsConstructor
public class WarnNoticeServiceImpl implements WarnNoticeService {

    private static final int BATCH = 200;
    private static final int MAX_RECOGNIZE = 2000;

    private final WarnNoticeDao dao;
    private final WarnNoticeAccess access;
    private final WarnNoticeFiles files;
    private final WarnNoticeFlow flow;
    private final WarnNoticeFeedbackFlow feedbackFlow;
    private final WarnNoticeScheduler scheduler;

    @Override
    public WarnNoticeProfileVo profile() {
        WarnNoticeProfileVo vo = new WarnNoticeProfileVo();
        List<String> units = access.units();
        vo.setUnits(units);
        vo.setUnitName(units.isEmpty() ? null : unitName(units.get(0)));
        vo.setReceiverCode(access.receiverCode());
        WarnNoticeContactVo contact = access.contact();
        vo.setContactName(contact.getName());
        vo.setContactPhone(contact.getPhone());
        vo.setMainSite(access.mainSite());
        return vo;
    }

    @Override
    public void requireRegulator() {
        access.requireUnits();
    }

    // ------------------------------------------------------------------ 监管端

    @Override
    public WarnNoticeSubmitResultVo send(WarnNoticeSendDto request) {
        return request != null && request.getSchedule() != null ? scheduler.create(request) : flow.send(request);
    }

    @Override
    public List<WarnNoticeListVo> queryRegulatorPage(WarnNoticePageDto request) {
        WarnNoticePageDto query = prepare(request, false);
        List<String> units = access.requireUnits();
        query.setOwnUnits(units);
        query.setViewerUnit(isBureau(units.get(0)) ? units.get(0) : null);
        return dao.selectRegulatorPage(query);
    }

    @Override
    public WarnNoticeDetailVo regulatorDetail(String noticeId) {
        WarnNotice n = flow.require(noticeId);
        access.requireView(n);
        WarnNoticeDetailVo vo = new WarnNoticeDetailVo();
        vo.setNotice(n);
        vo.setPublisherName(unitName(n.getPublisherUnit()));
        vo.setManageable(access.manages(n));
        vo.setAuditable(PENDING_AUDIT.equals(n.getNoticeStatus()) && access.units().contains(KJS));
        vo.setReissuable(vo.isManageable() && TRADE_RISK.equals(n.getNoticeType()) && n.getSourceType() == null
            && (COMPLETED.equals(n.getNoticeStatus()) || PUBLISHED.equals(n.getNoticeStatus()) && OPTIONAL.equals(n.getFeedbackRequired())));
        vo.setProgress(dao.selectListItem(noticeId));
        vo.setNoticeAttachments(dao.selectAttachments(noticeId, WarnNoticeFiles.NOTICE));
        vo.setAudits(dao.selectAudits(noticeId, "TECH", null));
        vo.setCcs(dao.selectCcs(noticeId));
        if (n.getSourceNoticeId() != null) vo.setSource(dao.selectListItem(n.getSourceNoticeId()));
        vo.setChildren(dao.selectChildren(List.of(noticeId)));
        return vo;
    }

    @Override
    public List<WarnNoticeReceiptVo> queryRegulatorReceipts(WarnNoticeReceiptQueryDto request) {
        String noticeId = requireText(request == null ? null : request.getNoticeId(), "通报ID不能为空");
        access.requireView(flow.require(noticeId));
        request.setOrgName(StringUtils.trimToNull(request.getOrgName()));
        List<WarnNoticeReceiptVo> rows = dao.selectReceiptsByCondition(request);
        fill(noticeId, rows);
        return rows;
    }

    /** 补上附件和最近一次审核意见。只改行内字段，不能换列表，否则丢失分页信息。 */
    private void fill(String noticeId, List<WarnNoticeReceiptVo> rows) {
        if (rows.stream().noneMatch(r -> r.getSubmitTime() != null)) return;
        Map<String, List<WarnNoticeAttachmentVo>> attachments = dao.selectFeedbackAttachments(noticeId).stream()
            .collect(Collectors.groupingBy(WarnNoticeAttachmentVo::getBizId));
        Map<String, String> opinions = new HashMap<>();
        for (WarnNoticeAuditVo a : dao.selectAudits(noticeId, "FEEDBACK", null)) opinions.putIfAbsent(a.getReceiptId(), StringUtils.defaultString(a.getAuditOpinion()));
        for (WarnNoticeReceiptVo r : rows) {
            r.setAttachments(attachments.getOrDefault(r.getReceiptId(), List.of()));
            r.setAuditOpinion(StringUtils.trimToNull(opinions.get(r.getReceiptId())));
        }
    }

    @Override
    public WarnNoticeInstitutionDetailVo regulatorFeedbackDetail(String receiptId) {
        WarnNoticeReceiptVo r = dao.selectReceipt(requireText(receiptId, "机构反馈记录ID不能为空"));
        if (r == null) throw NoticeForm.error("机构反馈记录不存在或通报已撤回");
        WarnNotice n = flow.require(r.getNoticeId());
        access.requireView(n);
        r.setDraftJson(null);
        return receiptDetail(n, r);
    }

    @Override
    public DocUtil.DownloadFile export(String noticeId) {
        WarnNotice n = flow.require(noticeId);
        access.requireView(n);
        List<WarnNoticeReceiptVo> rows = dao.selectReceiptsForExport(noticeId);
        fill(noticeId, rows);
        return WarnNoticeExport.build(n, dao.selectListItem(noticeId), rows, dao.selectCcs(noticeId));
    }

    @Override
    public List<String> orgsWithoutAccount(WarnNoticeSendDto request) {
        String type = request == null ? null : request.getNoticeType();
        if (!DATA_QUALITY.equals(type) && !TRADE_RISK.equals(type) || request.getTargetOrgs() == null) return List.of();
        List<WarnNoticeOrgDto> orgs = flow.resolve(request.getTargetOrgs(), type, access.issueUnit(type), false);
        orgs.removeIf(o -> audience(type, o.getOrgCode(), o.getOrgType(), o.getOrgName()) == null);
        Set<String> ready = new HashSet<>();
        List<String> codes = orgs.stream().map(WarnNoticeOrgDto::getOrgCode).collect(Collectors.toList());
        for (int i = 0; i < codes.size(); i += BATCH) {
            List<String> part = codes.subList(i, Math.min(i + BATCH, codes.size()));
            ready.addAll(DATA_QUALITY.equals(type) ? dao.selectOrgsWithRole(part, WarnNoticeAccess.OPS_ROLES, null) : dao.selectOrgsWithRole(part, null, TRADE_ROLE_NAME));
        }
        return orgs.stream().filter(o -> !ready.contains(o.getOrgCode())).map(WarnNoticeOrgDto::getOrgName).collect(Collectors.toList());
    }

    /** 识别正文“涉及机构：”后面列出的机构。 */
    @Override
    public WarnNoticeRecognizeVo recognizeOrgs(String content) {
        String text = RichText.plain(content);
        int at = text.lastIndexOf("涉及机构");
        if (at < 0) return new WarnNoticeRecognizeVo();
        String list = text.substring(at + 4).replaceFirst("^[\\s　]*[：:]", "");
        return matchOrgs(Arrays.asList(list.split("[，,、；;。\\r\\n]+")));
    }

    /** 按全称、简称或机构编码匹配机构和证监局，匹配不到或不在本辖区的列在 unmatched。 */
    @Override
    public WarnNoticeRecognizeVo matchOrgs(List<String> input) {
        String unit = access.requireUnits().get(0);
        WarnNoticeRecognizeVo vo = new WarnNoticeRecognizeVo();
        Set<String> names = input.stream().map(s -> StringUtils.strip(StringUtils.defaultString(s), " \t　\u00a0.")).filter(s -> !s.isEmpty() && s.length() <= 100)
            .collect(Collectors.toCollection(LinkedHashSet::new));
        if (names.isEmpty()) return vo;
        if (names.size() > MAX_RECOGNIZE) throw NoticeForm.error("一次最多识别 " + MAX_RECOGNIZE + " 家机构");
        Map<String, WarnNoticeOrgDto> found = new HashMap<>();
        List<String> all = new ArrayList<>(names);
        for (int i = 0; i < all.size(); i += BATCH) {
            for (WarnNoticeOrgNameVo org : dao.selectOrgsByName(all.subList(i, Math.min(i + BATCH, all.size())))) {
                if (isBureau(unit) && !inRegion(org.getCsrcRegionName(), unit)) continue;
                // 全称优先：有的机构简称和另一家的全称相同
                found.put(org.getOrgFullName(), org(org));
                found.putIfAbsent(org.getOrgName(), org(org));
                found.putIfAbsent(org.getOrgCode(), org(org));
            }
        }
        if (!isBureau(unit)) for (WarnNoticeOrgDto bureau : bureaus()) found.putIfAbsent(bureau.getOrgName(), bureau);
        Set<String> codes = new HashSet<>();
        for (String name : names) {
            WarnNoticeOrgDto org = found.get(name);
            if (org == null) vo.getUnmatched().add(name);
            else if (codes.add(org.getOrgCode())) vo.getOrgs().add(org);
        }
        return vo;
    }

    /** 需求清单第 21 项的 7 个分组。证监局账号只有本辖区的机构，没有“所有证监局”。 */
    @Override
    public List<WarnNoticeGroupVo> defaultGroups() {
        String unit = access.requireUnits().get(0);
        List<WarnNoticeOrgNameVo> all = dao.selectAllOrgs();
        if (isBureau(unit)) all.removeIf(o -> !inRegion(o.getCsrcRegionName(), unit));
        List<WarnNoticeGroupVo> groups = new ArrayList<>();
        if (!isBureau(unit)) groups.add(new WarnNoticeGroupVo("所有证监局", bureaus()));
        groups.add(group("所有会管单位", all, o -> "HXJG".equals(o.getParentType())));
        groups.add(group("所有交易所", all, o -> isExchange(o.getOrgType(), o.getOrgName()) || isExchange(o.getOrgType(), o.getOrgFullName())));
        groups.add(group("所有经营机构", all, o -> OPERATING.stream().anyMatch(StringUtils.defaultString(o.getOrgType())::contains)));
        for (String type : OPERATING) groups.add(group("所有" + type, all, o -> StringUtils.contains(o.getOrgType(), type)));
        return groups;
    }

    private static WarnNoticeGroupVo group(String name, List<WarnNoticeOrgNameVo> all, Predicate<WarnNoticeOrgNameVo> filter) {
        return new WarnNoticeGroupVo(name, all.stream().filter(filter).map(WarnNoticeServiceImpl::org).collect(Collectors.toList()));
    }

    private static WarnNoticeOrgDto org(WarnNoticeOrgNameVo o) {
        WarnNoticeOrgDto dto = new WarnNoticeOrgDto();
        dto.setOrgCode(o.getOrgCode());
        dto.setOrgName(o.getOrgName());
        dto.setOrgType(o.getOrgType());
        dto.setCsrcRegionName(o.getCsrcRegionName());
        return dto;
    }

    private List<WarnNoticeOrgDto> bureaus() {
        return access.bureaus().stream().map(code -> {
            WarnNoticeOrgDto dto = new WarnNoticeOrgDto();
            dto.setOrgCode(code);
            dto.setOrgName(unitName(code));
            dto.setOrgType("证监局");
            dto.setCsrcRegionName(code.substring(BUREAU_PREFIX.length()));
            return dto;
        }).collect(Collectors.toList());
    }

    // ------------------------------------------------------------------ 定时任务

    @Override
    public List<WarnSchedule> querySchedulePage(WarnNoticePageDto request) {
        WarnNoticePageDto query = prepare(request, false);
        query.setOwnUnits(access.requireUnits());
        return dao.selectSchedulePage(query);
    }

    @Override
    public WarnScheduleDetailVo scheduleDetail(String scheduleId) {
        WarnSchedule s = scheduler.require(scheduleId);
        WarnScheduleDetailVo vo = new WarnScheduleDetailVo();
        vo.setNotice(JSON.parseObject(s.getContentJson(), WarnNotice.class));
        s.setContentJson(null);
        vo.setSchedule(s);
        vo.setPublisherName(unitName(s.getPublisherUnit()));
        vo.setAttachments(dao.selectAttachments(scheduleId, WarnNoticeFiles.SCHEDULE));
        vo.setRuns(dao.selectScheduleRuns(scheduleId));
        return vo;
    }

    // ------------------------------------------------------------------ 接收方

    @Override
    public List<WarnNoticeReceiptVo> queryInstitutionPage(WarnNoticePageDto request) {
        return dao.selectInstitutionPage(prepare(request, true));
    }

    @Override
    public WarnNoticeSummaryVo institutionSummary() {
        return dao.selectReceiverSummary(access.receiverCode(), access.audiences());
    }

    @Override
    public List<WarnNoticeTypeSummaryVo> institutionTypeSummary() {
        return dao.selectReceiverTypeSummary(access.receiverCode(), access.audiences());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WarnNoticeInstitutionDetailVo institutionDetail(WarnNoticeIdDto request) {
        String receiptId = request == null ? null : StringUtils.trimToNull(request.getReceiptId());
        if (receiptId == null) {
            receiptId = dao.selectReceiptIdByOrg(requireText(request == null ? null : request.getNoticeId(), "通报ID不能为空"), access.receiverCode());
            if (receiptId == null) throw NoticeForm.error("该通报不存在或已撤回");
        }
        WarnNoticeReceiptVo r = feedbackFlow.read(receiptId);
        WarnNotice n = flow.require(r.getNoticeId());
        WarnNoticeInstitutionDetailVo vo = receiptDetail(n, r);
        hideTargets(n);
        List<String> units = access.units();
        if (!units.isEmpty() && isBureau(units.get(0))) {
            vo.setForwards(dao.selectChildren(List.of(n.getNoticeId())).stream()
                .filter(c -> FORWARD.equals(c.getSourceType()) && units.get(0).equals(c.getPublisherUnit())).collect(Collectors.toList()));
            vo.setForwardable(access.mainSite() && live(n.getNoticeStatus()) && !DATA_QUALITY.equals(n.getNoticeType()));
        }
        return vo;
    }

    @Override
    public List<WarnNoticeRemindVo> reminds() {
        return dao.selectReceiverReminds(access.receiverCode(), access.audiences());
    }

    @Override
    public List<WarnNoticeListVo> queryCcPage(WarnNoticePageDto request) {
        return dao.selectCcPage(prepare(request, true));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WarnNoticeInstitutionDetailVo ccDetail(String noticeId) {
        WarnNotice n = flow.require(noticeId);
        String code = access.receiverCode();
        if (!live(n.getNoticeStatus()) && !ARCHIVED.equals(n.getNoticeStatus()) || dao.countCc(noticeId, code, access.audiences()) == 0) {
            throw NoticeForm.error("该抄送通报不存在或已撤回");
        }
        WarnNoticeContactVo contact = access.contact();
        dao.markCcRead(noticeId, code, contact.getName(), contact.getPhone(), dao.databaseTime());
        hideTargets(n);
        return noticeDetail(n);
    }

    @Override
    public List<WarnNoticeOpinionVo> queryOpinionPage(WarnNoticePageDto request) {
        access.requireUnits();
        return dao.selectOpinionPage(prepare(request, true));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WarnNoticeInstitutionDetailVo opinionDetail(String opinionId) {
        access.requireUnits();
        String code = access.receiverCode(), receiptId = dao.selectOpinionReceipt(requireText(opinionId, "审核意见ID不能为空"), code);
        WarnNoticeReceiptVo r = receiptId == null ? null : dao.selectReceipt(receiptId);
        if (r == null) throw NoticeForm.error("审核意见不存在或通报已撤回");
        dao.markOpinionRead(opinionId, code, dao.databaseTime());
        r.setDraftJson(null);
        WarnNotice n = flow.require(r.getNoticeId());
        WarnNoticeInstitutionDetailVo vo = receiptDetail(n, r);
        hideTargets(n);
        return vo;
    }

    private WarnNoticeInstitutionDetailVo noticeDetail(WarnNotice n) {
        WarnNoticeInstitutionDetailVo vo = new WarnNoticeInstitutionDetailVo();
        vo.setNotice(n);
        vo.setPublisherName(unitName(n.getPublisherUnit()));
        vo.setNoticeAttachments(dao.selectAttachments(n.getNoticeId(), WarnNoticeFiles.NOTICE));
        return vo;
    }

    private WarnNoticeInstitutionDetailVo receiptDetail(WarnNotice n, WarnNoticeReceiptVo r) {
        WarnNoticeInstitutionDetailVo vo = noticeDetail(n);
        vo.setReceipt(r);
        vo.setFeedbackAttachments(dao.selectAttachments(r.getReceiptId(), WarnNoticeFiles.FEEDBACK));
        vo.setEvents(dao.selectEvents(r.getReceiptId()));
        r.setAuditOpinion(vo.getEvents().stream().filter(e -> "PASS".equals(e.getType()) || "REJECT".equals(e.getType()))
            .reduce((a, b) -> b).map(WarnNoticeEventVo::getOpinion).orElse(null));
        return vo;
    }

    /** 接收方不应看到其他下发对象和抄送对象。 */
    private static void hideTargets(WarnNotice n) {
        n.setTargetJson(null);
        n.setCcJson(null);
        n.setTargetScopeDesc(null);
        n.setTargetOrgCount(null);
        n.setCreatedUserId(null);
        n.setCreatedUserName(null);
    }

    // ------------------------------------------------------------------ 公用

    private WarnNoticePageDto prepare(WarnNoticePageDto request, boolean receiver) {
        WarnNoticePageDto q = request == null ? new WarnNoticePageDto() : request;
        String keyword = StringUtils.trimToNull(q.getKeyword());
        q.setKeyword(keyword == null ? null : "%" + keyword.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%");
        String type = StringUtils.trimToNull(q.getNoticeType());
        // 接收方看到的“日常网络安全风险”包含其他部委通报事项
        q.setNoticeTypes(type == null ? null : receiver && NETWORK_RISK.equals(type) ? List.of(NETWORK_RISK, MINISTRY_NOTICE) : List.of(type));
        q.setViewerUnit(null);
        q.setOwnUnits(null);
        if (q.getFeedbackStatus() != null) q.getFeedbackStatus().removeIf(((Predicate<String>) StringUtils::isBlank));
        if (receiver) {
            q.setReceiverCode(access.receiverCode());
            q.setAudiences(access.audiences());
        }
        return q;
    }

    @Override
    public void saveAttachments(String bizId, String bizType, List<WarnNoticeAttachmentDto> newAttachments, LocalDateTime now) {
        files.save(bizId, bizType, newAttachments, now, false);
    }

    @Override
    public List<WarnNoticeAttachmentVo> selectAttachments(String id, String bizType) {
        return dao.selectAttachments(id, bizType);
    }
}
