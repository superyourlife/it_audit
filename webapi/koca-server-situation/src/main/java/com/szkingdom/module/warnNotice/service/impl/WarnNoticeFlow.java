package com.szkingdom.module.warnNotice.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.szkingdom.koca.idgenerator.IdGenerator;
import com.szkingdom.module.warnNotice.dao.WarnNoticeDao;
import com.szkingdom.module.warnNotice.dto.HuaqingNoticeDto;
import com.szkingdom.module.warnNotice.dto.WarnNoticeAuditDto;
import com.szkingdom.module.warnNotice.dto.WarnNoticeForwardDto;
import com.szkingdom.module.warnNotice.dto.WarnNoticeOrgDto;
import com.szkingdom.module.warnNotice.dto.WarnNoticeSendDto;
import com.szkingdom.module.warnNotice.model.NoticeForm;
import com.szkingdom.module.warnNotice.model.WarnNotice;
import com.szkingdom.module.warnNotice.model.WarnNoticeAudit;
import com.szkingdom.module.warnNotice.model.WarnNoticeCc;
import com.szkingdom.module.warnNotice.model.WarnNoticeReceipt;
import com.szkingdom.module.warnNotice.util.RichText;
import com.szkingdom.module.warnNotice.util.WarnNoticeContext;
import com.szkingdom.module.warnNotice.vo.WarnNoticeAttachmentVo;
import com.szkingdom.module.warnNotice.vo.WarnNoticeEventVo;
import com.szkingdom.module.warnNotice.vo.WarnNoticeListVo;
import com.szkingdom.module.warnNotice.vo.WarnNoticeReceiptVo;
import com.szkingdom.module.warnNotice.vo.WarnNoticeSubmitResultVo;
import com.szkingdom.module.warnNotice.vo.WarnNoticeWithdrawVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static com.szkingdom.module.warnNotice.util.WarnNoticeRules.*;

/**
 * 通报主流程：草稿 → 待科技司审核 / 已驳回 → 已发布 → 已完成 → 已归档，以及撤回、再次下发、证监局转发。
 *
 * <p>草稿和待审核时只保存下发、抄送名单，实际下发时才生成机构回执，机构不会提前看到。</p>
 *
 * <p>双网：撤回、转发、归档只在证联网做，通报是否完成也只在证联网判断。互联网提交反馈时不改通报状态，
 * 否则两边合并时会用“已完成”覆盖证联网刚做的撤回或归档。</p>
 *
 * <p>先锁主单再读数据，所以用读已提交：锁等到之后要能看到前一个操作写入的内容。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WarnNoticeFlow {

    private static final DateTimeFormatter NO_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final int BATCH = 200;
    private static final int MAX_CONTENT = 2_000_000;
    public static final int ARCHIVE_DAYS = 30;

    private final WarnNoticeDao dao;
    private final WarnNoticeAccess access;
    private final WarnNoticeFiles files;
    private final IdGenerator idGenerator;

    // ------------------------------------------------------------------ 草稿、发送

    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public WarnNoticeSubmitResultVo saveDraft(WarnNoticeSendDto request) {
        return result(store(request, false));
    }

    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public WarnNoticeSubmitResultVo send(WarnNoticeSendDto request) {
        WarnNotice n = store(request, true);
        launch(n);
        return result(require(n.getNoticeId()));
    }

    private WarnNotice store(WarnNoticeSendDto request, boolean strict) {
        LocalDateTime now = dao.databaseTime();
        WarnNotice old = lockDraft(request);
        WarnNotice n = build(request, old, strict, now, now);
        if (request.getSchedule() != null) n.setScheduleJson(JSON.toJSONString(request.getSchedule()));
        if (old == null) dao.insertNotice(n);
        else if (dao.updateDraft(n) != 1) throw changed();
        files.save(n.getNoticeId(), WarnNoticeFiles.NOTICE, request.getAttachments(), now, false);
        return n;
    }

    /** 正在编辑的草稿或被驳回的通报，新建时返回 null。 */
    public WarnNotice lockDraft(WarnNoticeSendDto request) {
        if (request == null) throw NoticeForm.error("通报参数不能为空");
        if (StringUtils.isBlank(request.getNoticeId())) return null;
        String status = dao.lockNotice(request.getNoticeId());
        WarnNotice old = require(request.getNoticeId());
        access.requireManage(old);
        if (!editable(status)) throw NoticeForm.error("只有草稿和被驳回的通报可以编辑");
        return old;
    }

    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public void deleteDraft(String noticeId) {
        WarnNoticeSendDto key = new WarnNoticeSendDto();
        key.setNoticeId(requireText(noticeId, "通报ID不能为空"));
        lockDraft(key);
        files.remove(noticeId, WarnNoticeFiles.NOTICE);
        dao.deleteAudits(noticeId);
        if (dao.deleteNotice(noticeId) != 1) throw changed();
    }

    /**
     * 按各类型的规则整理通报内容。strict 为 false 时（存草稿）只检查标题、类型和权限。
     *
     * @param base 下发时间，用来检查截止时间和提醒时点；定时任务为首次执行时间
     */
    public WarnNotice build(WarnNoticeSendDto q, WarnNotice old, boolean strict, LocalDateTime base, LocalDateTime now) {
        String type = requireText(q.getNoticeType(), "请选择通报类型");
        if (!TYPES.containsKey(type)) throw NoticeForm.error("不支持的通报类型");
        String unit = access.issueUnit(type);
        WarnNotice n = new WarnNotice();
        n.setNoticeId(old == null ? idGenerator.getId("TSGZ_WARN_NOTICE") : old.getNoticeId());
        n.setNoticeNo(old == null ? nextNo(now) : old.getNoticeNo());
        n.setNoticeStatus(old == null ? DRAFT : old.getNoticeStatus());
        n.setTitle(requireText(q.getTitle(), "请填写通报标题"));
        if (n.getTitle().length() > 200) throw NoticeForm.error("通报标题不能超过 200 字");
        n.setNoticeType(type);
        n.setPublisherUnit(unit);
        n.setPublisherRoleType(isBureau(unit) ? "证监局" : "监管端");
        n.setPublisherAgencyName(unitName(unit));
        n.setImportantFlag(flag(q.getImportantFlag()));
        // 交易运行风险发布不需要科技司审核
        n.setTechAuditRequired(TRADE_RISK.equals(type) ? "0" : flag(q.getTechAuditRequired()));
        n.setContent(RichText.clean(q.getContent()));
        if (n.getContent() != null && n.getContent().length() > MAX_CONTENT) throw NoticeForm.error("通报正文过长，请减少图片或改用附件");
        if (strict && RichText.isBlank(n.getContent())) throw NoticeForm.error("请填写通报正文");
        if (NETWORK_EMERGENCY.equals(type)) {
            n.setUrgencyLevel(LEVELS.containsKey(StringUtils.defaultString(q.getUrgencyLevel())) ? q.getUrgencyLevel() : null);
            if (strict && n.getUrgencyLevel() == null) throw NoticeForm.error("请选择预警等级");
        }
        feedbackSettings(n, q, strict, base);
        source(n, q, old);

        List<WarnNoticeOrgDto> targets = resolve(q.getTargetOrgs(), type, unit, false);
        Set<String> codes = targets.stream().map(WarnNoticeOrgDto::getOrgCode).collect(Collectors.toSet());
        List<WarnNoticeOrgDto> ccs = resolve(q.getCcOrgs(), type, unit, true);
        ccs.removeIf(cc -> codes.contains(cc.getOrgCode()));
        if (strict && targets.isEmpty()) throw NoticeForm.error("请选择下发对象");
        n.setTargetJson(JSON.toJSONString(targets));
        n.setCcJson(JSON.toJSONString(ccs));
        n.setTargetOrgCount(targets.size());
        n.setTargetScopeDesc(StringUtils.left(StringUtils.trimToNull(q.getTargetScopeDesc()), 500));

        n.setDataSource(old == null ? "MANUAL" : old.getDataSource());
        n.setCreatedUserId(old == null ? WarnNoticeContext.currentUserId() : old.getCreatedUserId());
        n.setCreatedUserName(old == null ? WarnNoticeContext.currentUserName() : old.getCreatedUserName());
        n.setCreatedAt(old == null ? now : old.getCreatedAt());
        n.setUpdatedAt(now);
        return n;
    }

    private void feedbackSettings(WarnNotice n, WarnNoticeSendDto q, boolean strict, LocalDateTime base) {
        boolean required = !OPTIONAL.equals(q.getFeedbackRequired());
        n.setFeedbackRequired(required ? REQUIRED : OPTIONAL);
        n.setLongTermFlag("0");
        n.setFeedbackAuditRequired("0");
        // 无需反馈：清空截止时间、提醒、在线表单和审核选项
        if (!required) return;

        boolean formType = OTHER.equals(n.getNoticeType()), hasForm = formType || NETWORK_EMERGENCY.equals(n.getNoticeType());
        if (hasForm && q.getCustomForm() != null) {
            if (strict) q.getCustomForm().validate();
            n.setCustomFormJson(JSON.toJSONString(q.getCustomForm()));
        } else if (formType && strict) {
            throw NoticeForm.error("请上传 Excel 模板并确认在线填报表单");
        }
        n.setFeedbackAuditRequired(StringUtils.isBlank(q.getFeedbackAuditRequired())
            ? n.getCustomFormJson() != null ? "1" : "0" : flag(q.getFeedbackAuditRequired()));
        n.setLongTermFlag(flag(q.getLongTermFlag()));
        if ("1".equals(n.getLongTermFlag())) return;

        n.setDeadlineTime(q.getDeadlineTime() == null ? null : q.getDeadlineTime().withSecond(0).withNano(0));
        List<String> reminds = Arrays.stream(StringUtils.split(StringUtils.defaultString(q.getRemindNodes()), ","))
            .map(String::trim).filter(FEEDBACK_REMINDS::contains).distinct().collect(Collectors.toList());
        n.setRemindNodes(reminds.isEmpty() ? null : String.join(",", reminds));
        if (!strict) return;
        LocalDateTime due = n.getDeadlineTime();
        if (due == null) throw NoticeForm.error("请选择反馈截止时间，或勾选长期有效");
        if (!due.isAfter(base)) throw NoticeForm.error("反馈截止时间要晚于下发时间");
        if (reminds.contains(BEFORE_24H) && !due.minusHours(24).isAfter(base)) throw NoticeForm.error("距截止时间不足 24 小时，不能设置截止前 24 小时提醒");
        if (reminds.contains(BEFORE_1H) && !due.minusHours(1).isAfter(base)) throw NoticeForm.error("距截止时间不足 1 小时，不能设置截止前 1 小时提醒");
    }

    private void source(WarnNotice n, WarnNoticeSendDto q, WarnNotice old) {
        if (old != null && old.getSourceNoticeId() != null) {
            n.setSourceNoticeId(old.getSourceNoticeId());
            n.setSourceType(old.getSourceType());
        } else if (StringUtils.isNotBlank(q.getSourceNoticeId())) {
            n.setSourceNoticeId(q.getSourceNoticeId().trim());
            n.setSourceType(REISSUE);
        } else {
            return;
        }
        WarnNotice source = require(n.getSourceNoticeId());
        if (!n.getNoticeType().equals(source.getNoticeType())) throw NoticeForm.error("再次下发和转发不能修改通报类型");
        if (REISSUE.equals(n.getSourceType())) {
            access.requireManage(source);
            if (!TRADE_RISK.equals(source.getNoticeType())) throw NoticeForm.error("只有交易运行风险可以再次下发");
            if (REISSUE.equals(source.getSourceType())) throw NoticeForm.error("请从首次下发的通报上再次下发");
        }
    }

    // ------------------------------------------------------------------ 下发对象

    /** 按编码从机构表取名称、类型、辖区，去重并检查范围；不使用前端传来的名称。 */
    public List<WarnNoticeOrgDto> resolve(List<WarnNoticeOrgDto> selected, String type, String unit, boolean cc) {
        Set<String> codes = new LinkedHashSet<>();
        if (selected != null) {
            for (WarnNoticeOrgDto org : selected) {
                String code = org == null ? null : StringUtils.trimToNull(org.getOrgCode());
                if (code == null) throw NoticeForm.error(cc ? "抄送对象编码不能为空" : "下发对象编码不能为空");
                codes.add(code);
            }
        }
        Map<String, WarnNoticeOrgDto> found = new LinkedHashMap<>();
        List<String> orgCodes = codes.stream().filter(code -> !isUnit(code)).collect(Collectors.toList());
        for (int i = 0; i < orgCodes.size(); i += BATCH) {
            for (WarnNoticeOrgDto org : dao.selectOrgs(orgCodes.subList(i, Math.min(i + BATCH, orgCodes.size())))) {
                found.put(org.getOrgCode().toUpperCase(), org);
            }
        }
        List<String> bureaus = codes.stream().anyMatch(code -> isBureau(code)) ? access.bureaus() : List.of();
        List<WarnNoticeOrgDto> result = new ArrayList<>();
        List<String> unknown = new ArrayList<>(), outside = new ArrayList<>();
        for (String code : codes) {
            if (isUnit(code)) {
                if (code.equals(unit)) continue;
                if (ZZJS.equals(code) || KJS.equals(code) && !cc) throw NoticeForm.error("不能选择" + unitName(code));
                if (isBureau(code)) {
                    if (!bureaus.contains(code)) throw NoticeForm.error(unitName(code) + "没有可用账号，请先在系统中配置");
                    if (!cc && isBureau(unit)) throw NoticeForm.error("证监局只能选择本辖区的机构");
                    if (!cc && DATA_QUALITY.equals(type)) throw NoticeForm.error("数据质量问题通知只能发给核心机构和经营机构");
                }
                WarnNoticeOrgDto dto = new WarnNoticeOrgDto();
                dto.setOrgCode(code);
                dto.setOrgName(unitName(code));
                if (isBureau(code)) {
                    dto.setOrgType("证监局");
                    dto.setCsrcRegionName(code.substring(BUREAU_PREFIX.length()));
                }
                result.add(dto);
                continue;
            }
            WarnNoticeOrgDto org = found.get(code.toUpperCase());
            if (org == null) unknown.add(code);
            else if (isBureau(unit) && !inRegion(org.getCsrcRegionName(), unit)) outside.add(org.getOrgName());
            else result.add(org);
        }
        if (!unknown.isEmpty()) throw NoticeForm.error("机构不存在：" + String.join("、", unknown));
        if (!outside.isEmpty()) throw NoticeForm.error("不属于本辖区的机构：" + String.join("、", outside));
        return result;
    }

    // ------------------------------------------------------------------ 审核、下发

    /** 发送：需要科技司审核的先进入待审核，否则直接下发。 */
    public void launch(WarnNotice n) {
        LocalDateTime now = dao.databaseTime();
        if ("1".equals(n.getTechAuditRequired())) {
            checkSource(n, targets(n.getTargetJson()));
            if (dao.changeStatus(n.getNoticeId(), n.getNoticeStatus(), PENDING_AUDIT, now) != 1) throw changed();
        } else {
            dispatch(n, now);
        }
    }

    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public void audit(WarnNoticeAuditDto request) {
        if (request == null) throw NoticeForm.error("审核参数不能为空");
        if (!access.requireUnits().contains(KJS)) throw NoticeForm.error("只有科技司可以审核");
        boolean pass = "PASS".equals(request.getAuditResult());
        if (!pass && !"REJECT".equals(request.getAuditResult())) throw NoticeForm.error("请选择审核结果");
        String opinion = StringUtils.trimToNull(request.getAuditOpinion());
        if (!pass && opinion == null) throw NoticeForm.error("请填写驳回原因");
        if (StringUtils.length(opinion) > 1000) throw NoticeForm.error("审核意见最多 1000 字");
        String status = dao.lockNotice(requireText(request.getNoticeId(), "通报ID不能为空"));
        WarnNotice n = require(request.getNoticeId());
        if (!PENDING_AUDIT.equals(status)) throw NoticeForm.error("该通报不在待审核状态，请刷新后查看");
        LocalDateTime now = dao.databaseTime();
        WarnNoticeAudit audit = new WarnNoticeAudit();
        audit.setAuditId(idGenerator.getId("TSGZ_WARN_AUDIT"));
        audit.setNoticeId(n.getNoticeId());
        audit.setAuditType("TECH");
        audit.setAuditResult(request.getAuditResult());
        audit.setAuditOpinion(opinion);
        audit.setAuditorUserId(WarnNoticeContext.currentUserId());
        audit.setAuditorRole("科技司");
        audit.setAuditorAgencyCode(KJS);
        audit.setAuditorAgencyName(StringUtils.left(WarnNoticeContext.currentUserName(), 100));
        audit.setAuditTime(now);
        dao.insertAudit(audit);
        if (pass) dispatch(n, now);
        else if (dao.changeStatus(n.getNoticeId(), PENDING_AUDIT, AUDIT_REJECTED, now) != 1) throw changed();
    }

    /** 实际下发：定下截止时间，生成回执和抄送。 */
    private void dispatch(WarnNotice n, LocalDateTime now) {
        List<WarnNoticeOrgDto> targets = targets(n.getTargetJson());
        if (targets.isEmpty()) throw NoticeForm.error("请选择下发对象");
        checkSource(n, targets);
        // 定时任务生成的通报，截止时间从实际下发时算起
        LocalDateTime due = n.getDeadlineMinutes() == null ? n.getDeadlineTime() : now.plusMinutes(n.getDeadlineMinutes());
        if (REQUIRED.equals(n.getFeedbackRequired()) && !"1".equals(n.getLongTermFlag()) && !FORWARD.equals(n.getSourceType())
            && (due == null || !due.isAfter(now))) {
            throw NoticeForm.error("反馈截止时间已过，请修改截止时间后再下发");
        }
        if (dao.publishNotice(n.getNoticeId(), due, targets.size(), now) != 1) throw changed();

        List<WarnNoticeReceipt> receipts = new ArrayList<>();
        for (WarnNoticeOrgDto org : targets) {
            WarnNoticeReceipt r = new WarnNoticeReceipt();
            r.setReceiptId(idGenerator.getId("TSGZ_WARN_RECEIPT"));
            r.setNoticeId(n.getNoticeId());
            r.setOrgCode(org.getOrgCode());
            r.setOrgName(org.getOrgName());
            r.setOrgType(org.getOrgType());
            r.setCsrcRegionName(org.getCsrcRegionName());
            r.setAudience(audience(n.getNoticeType(), org.getOrgCode(), org.getOrgType(), org.getOrgName()));
            r.setCreatedAt(now);
            receipts.add(r);
        }
        for (int i = 0; i < receipts.size(); i += BATCH) dao.insertReceipts(receipts.subList(i, Math.min(i + BATCH, receipts.size())));

        List<WarnNoticeCc> ccs = new ArrayList<>();
        for (WarnNoticeOrgDto org : targets(n.getCcJson())) {
            WarnNoticeCc cc = new WarnNoticeCc();
            cc.setCcId(idGenerator.getId("TSGZ_WARN_CC"));
            cc.setNoticeId(n.getNoticeId());
            cc.setTargetCode(org.getOrgCode());
            cc.setTargetName(org.getOrgName());
            cc.setAudience(audience(n.getNoticeType(), org.getOrgCode(), org.getOrgType(), org.getOrgName()));
            cc.setCreatedAt(now);
            ccs.add(cc);
        }
        for (int i = 0; i < ccs.size(); i += BATCH) dao.insertCcs(ccs.subList(i, Math.min(i + BATCH, ccs.size())));
        log.info("预警通报已下发，noticeId={}, 下发单位={}, 机构数={}", n.getNoticeId(), n.getPublisherUnit(), targets.size());
    }

    /** 再次下发、转发：原通报仍有效，且对象没有收到过。定时任务每次发给同样的对象，不查重复。 */
    public void checkSource(WarnNotice n, List<WarnNoticeOrgDto> targets) {
        if (n.getSourceNoticeId() == null) return;
        boolean reissue = REISSUE.equals(n.getSourceType());
        String status = dao.lockNotice(n.getSourceNoticeId());
        if (!live(status)) throw NoticeForm.error("原通报已撤回或归档，不能" + (reissue ? "再次下发" : "转发"));
        if (reissue && REQUIRED.equals(require(n.getSourceNoticeId()).getFeedbackRequired()) && !COMPLETED.equals(status)) {
            throw NoticeForm.error("首次下发的机构全部完成反馈后才能再次下发");
        }
        if (n.getScheduleId() != null) return;
        Set<String> issued = new HashSet<>(dao.selectIssuedOrgCodes(n.getSourceNoticeId(), n.getSourceType(), reissue ? null : n.getPublisherUnit()));
        List<String> repeated = targets.stream().filter(t -> issued.contains(t.getOrgCode())).map(WarnNoticeOrgDto::getOrgName).collect(Collectors.toList());
        if (!repeated.isEmpty()) throw NoticeForm.error("以下单位已收到过该通报，不能重复下发：" + String.join("、", repeated));
    }

    // ------------------------------------------------------------------ 证监局转发

    /** 证监局把收到的通报转发给本辖区机构：另建一条通报，由证监局跟进和审核，反馈要求、截止时间沿用原通报。 */
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public WarnNoticeSubmitResultVo forward(WarnNoticeForwardDto request) {
        access.requireMainSite("转发");
        String unit = access.requireUnits().get(0);
        if (!isBureau(unit)) throw NoticeForm.error("只有证监局可以转发通报");
        WarnNotice source = require(request == null ? null : request.getNoticeId());
        if (dao.selectReceiptIdByOrg(source.getNoticeId(), unit) == null || !live(source.getNoticeStatus())) throw NoticeForm.error("只能转发下发给本单位且未归档的通报");
        if (DATA_QUALITY.equals(source.getNoticeType())) throw NoticeForm.error("数据质量问题通知不能转发");
        List<WarnNoticeOrgDto> targets = resolve(request.getTargetOrgs(), source.getNoticeType(), unit, false);
        if (targets.isEmpty()) throw NoticeForm.error("请选择转发对象");
        LocalDateTime now = dao.databaseTime();
        WarnNotice n = new WarnNotice();
        n.setNoticeId(idGenerator.getId("TSGZ_WARN_NOTICE"));
        n.setNoticeNo(nextNo(now));
        n.setNoticeStatus(DRAFT);
        n.setTitle(source.getTitle());
        n.setNoticeType(source.getNoticeType());
        n.setUrgencyLevel(source.getUrgencyLevel());
        n.setContent(source.getContent());
        n.setImportantFlag(source.getImportantFlag());
        n.setCustomFormJson(source.getCustomFormJson());
        n.setFeedbackRequired(source.getFeedbackRequired());
        n.setFeedbackAuditRequired(source.getFeedbackAuditRequired());
        n.setLongTermFlag(source.getLongTermFlag());
        n.setDeadlineTime(source.getDeadlineTime());
        n.setRemindNodes(source.getRemindNodes());
        n.setTechAuditRequired("0");
        n.setPublisherUnit(unit);
        n.setPublisherRoleType("证监局");
        n.setPublisherAgencyName(unitName(unit));
        n.setTargetJson(JSON.toJSONString(targets));
        n.setCcJson("[]");
        n.setTargetOrgCount(targets.size());
        n.setSourceNoticeId(source.getNoticeId());
        n.setSourceType(FORWARD);
        n.setDataSource("MANUAL");
        n.setCreatedUserId(WarnNoticeContext.currentUserId());
        n.setCreatedUserName(WarnNoticeContext.currentUserName());
        n.setCreatedAt(now);
        n.setUpdatedAt(now);
        dao.insertNotice(n);
        files.share(source.getNoticeId(), WarnNoticeFiles.NOTICE, n.getNoticeId(), WarnNoticeFiles.NOTICE, now);
        dispatch(n, now);
        return result(require(n.getNoticeId()));
    }

    // ------------------------------------------------------------------ 华清推送

    /** 华清推送的预警信息存为中证技术的草稿，每推一次新建一条；下发对象在编辑时从正文识别。 */
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public WarnNotice receiveHuaqing(HuaqingNoticeDto request) {
        access.requireMainSite("华清推送");
        if (request == null) throw NoticeForm.error("请求内容不能为空");
        String title = requireText(request.getTitle(), "title 不能为空"), name = requireText(request.getNoticeType(), "noticeType 不能为空");
        if (title.length() > 200) throw NoticeForm.error("title 不能超过 200 字");
        String type = TYPES.entrySet().stream().filter(e -> e.getValue().equals(name) || e.getKey().equals(name)).map(Map.Entry::getKey).findFirst()
            .orElseThrow(() -> NoticeForm.error("不支持的 noticeType：" + StringUtils.left(name, 50)));
        String content = RichText.fromPlain(requireText(request.getContent(), "content 不能为空"));
        if (content.length() > MAX_CONTENT) throw NoticeForm.error("content 过长");
        LocalDateTime now = dao.databaseTime();
        WarnNotice n = new WarnNotice();
        n.setNoticeId(idGenerator.getId("TSGZ_WARN_NOTICE"));
        n.setNoticeNo(nextNo(now));
        n.setNoticeStatus(DRAFT);
        n.setTitle(title);
        n.setNoticeType(type);
        n.setContent(content);
        n.setImportantFlag("0");
        n.setFeedbackRequired(REQUIRED);
        n.setFeedbackAuditRequired("0");
        n.setLongTermFlag("0");
        n.setTechAuditRequired("0");
        n.setPublisherUnit(ZZJS);
        n.setPublisherRoleType("监管端");
        n.setPublisherAgencyName(unitName(ZZJS));
        n.setTargetOrgCount(0);
        n.setDataSource("HUAQING");
        n.setCreatedUserId("huaqing");
        n.setCreatedUserName("华清大屏");
        n.setCreatedAt(now);
        n.setUpdatedAt(now);
        dao.insertNotice(n);
        return n;
    }

    // ------------------------------------------------------------------ 撤回、归档、完成

    /** 撤回的影响范围，用于确认提示。 */
    public WarnNoticeWithdrawVo withdrawPreview(String noticeId) {
        WarnNotice n = require(noticeId);
        access.requireManage(n);
        List<String> ids = family(noticeId);
        WarnNoticeWithdrawVo vo = new WarnNoticeWithdrawVo();
        vo.setChildCount(ids.size() - 1);
        for (String id : ids) {
            for (WarnNoticeReceiptVo r : dao.selectReceiptsForExport(id)) {
                vo.setOrgCount(vo.getOrgCount() + 1);
                if (r.getSubmitTime() != null) vo.setFeedbackCount(vo.getFeedbackCount() + 1);
            }
        }
        return vo;
    }

    /** 撤回：回执、反馈、审核意见全部清除，通报回到草稿；已再次下发、转发出去的一起撤回，已归档的不动。 */
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public void withdraw(String noticeId) {
        access.requireMainSite("撤回");
        String status = dao.lockNotice(requireText(noticeId, "通报ID不能为空"));
        access.requireManage(require(noticeId));
        if (!live(status)) throw NoticeForm.error("只能撤回已下发且未归档的通报");
        LocalDateTime now = dao.databaseTime();
        for (String id : family(noticeId)) {
            if (!live(dao.lockNotice(id))) continue;
            Set<String> fileIds = new LinkedHashSet<>();
            for (WarnNoticeAttachmentVo a : dao.selectFeedbackAttachments(id)) fileIds.add(a.getFileId());
            for (WarnNoticeReceiptVo r : dao.selectReceiptsForExport(id)) {
                if (r.getSubmitTime() == null) continue;
                for (WarnNoticeEventVo e : dao.selectEvents(r.getReceiptId())) fileIds.addAll(fileIds(e.getContent()));
            }
            // 流水、附件按回执删除，要在删回执之前
            dao.deleteOpinions(id);
            dao.deleteFeedbackAudits(id);
            dao.deleteReminds(id);
            dao.deleteEvents(id);
            dao.deleteFeedbackAttachments(id);
            dao.deleteCcs(id);
            dao.deleteReceipts(id);
            if (dao.withdrawNotice(id, now) != 1) throw changed();
            files.deleteFiles(fileIds);
            log.info("预警通报已撤回，noticeId={}, 连带于={}, 操作人={}", id, id.equals(noticeId) ? "-" : noticeId, WarnNoticeContext.currentUserId());
        }
    }

    /** 人工关闭流程：不要求全部反馈，归档后不能再反馈和审核。 */
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public void archive(String noticeId) {
        access.requireMainSite("关闭流程");
        WarnNotice n = require(noticeId);
        access.requireManage(n);
        if (dao.archiveNotice(noticeId, "MANUAL", StringUtils.left(n.getPublisherAgencyName() + " " + WarnNoticeContext.currentUserName(), 200), dao.databaseTime()) != 1) {
            throw NoticeForm.error("只能关闭已下发且未归档的通报");
        }
    }

    /** 机构全部办完的通报改为已完成。noticeId 为空时检查全部，由证联网的定时任务调用。 */
    public int complete(String noticeId) {
        if (!access.mainSite()) return 0;
        int count = 0;
        for (WarnNotice n : dao.selectFinished(noticeId)) {
            LocalDateTime now = dao.databaseTime();
            count += dao.completeNotice(n.getNoticeId(), n.getCompletedAt() == null ? now : n.getCompletedAt(), now);
        }
        return count;
    }

    /** 完成满 30 天自动归档。 */
    public int archiveExpired() {
        LocalDateTime now = dao.databaseTime();
        int count = 0;
        for (String id : dao.selectArchivable(now.minusDays(ARCHIVE_DAYS))) count += dao.archiveNotice(id, "AUTO", "系统", now);
        return count;
    }

    /** 清掉撤回后又从互联网同步回来的回执。 */
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public int purgeStaleReceipts() {
        List<String> ids = dao.selectStaleReceipts();
        for (String id : ids) {
            dao.deleteEventsByReceipt(id);
            dao.deleteAttachments(id, WarnNoticeFiles.FEEDBACK, null);
            dao.deleteReceiptById(id);
        }
        return ids.size();
    }

    // ------------------------------------------------------------------ 公用

    /** 通报本身和由它再次下发、转发的后续通报，不含已归档的。 */
    private List<String> family(String noticeId) {
        List<String> all = new ArrayList<>(List.of(noticeId)), level = List.of(noticeId);
        while (!level.isEmpty()) {
            level = dao.selectChildren(level).stream().filter(c -> live(c.getNoticeStatus())).map(WarnNoticeListVo::getNoticeId)
                .filter(id -> !all.contains(id)).collect(Collectors.toList());
            all.addAll(level);
        }
        return all;
    }

    /** 编号到秒；同一秒内的后续通报加序号，如 TB-20261231093000-2。 */
    public synchronized String nextNo(LocalDateTime now) {
        String base = "TB-" + now.format(NO_FORMAT), no = base;
        for (int i = 2; dao.countNoticeNo(no) > 0; i++) no = base + "-" + i;
        return no;
    }

    public WarnNotice require(String noticeId) {
        WarnNotice n = dao.selectNoticeById(requireText(noticeId, "通报ID不能为空"));
        if (n == null) throw NoticeForm.error("通报不存在");
        return n;
    }

    public static List<WarnNoticeOrgDto> targets(String json) {
        return StringUtils.isBlank(json) ? new ArrayList<>() : JSON.parseArray(json, WarnNoticeOrgDto.class);
    }

    private static List<String> fileIds(String content) {
        JSONObject json = StringUtils.isBlank(content) ? null : JSON.parseObject(content);
        JSONArray list = json == null ? null : json.getJSONArray("attachments");
        List<String> ids = new ArrayList<>();
        for (int i = 0; list != null && i < list.size(); i++) ids.add(list.getJSONObject(i).getString("fileId"));
        return ids;
    }

    private static WarnNoticeSubmitResultVo result(WarnNotice n) {
        WarnNoticeSubmitResultVo vo = new WarnNoticeSubmitResultVo();
        vo.setNoticeId(n.getNoticeId());
        vo.setNoticeNo(n.getNoticeNo());
        vo.setNoticeStatus(n.getNoticeStatus());
        vo.setTargetOrgCount(n.getTargetOrgCount());
        return vo;
    }

    private static String flag(String value) {
        return "1".equals(value) ? "1" : "0";
    }

    static String requireText(String value, String message) {
        if (StringUtils.isBlank(value)) throw NoticeForm.error(message);
        return value.trim();
    }

    static RuntimeException changed() {
        return NoticeForm.error("通报状态已变化，请刷新后重试");
    }
}
