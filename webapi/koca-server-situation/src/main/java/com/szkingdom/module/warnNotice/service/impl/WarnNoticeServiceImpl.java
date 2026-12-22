package com.szkingdom.module.warnNotice.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.szkingdom.module.warnNotice.util.NoticeFormTemplate;
import com.szkingdom.koca.admin.file.service.FileInfoService;
import com.szkingdom.koca.admin.user.service.UserInfoService;
import com.szkingdom.koca.admin.user.service.UserRoleInfoService;
import com.szkingdom.koca.admin.user.vo.request.UserRoleQueryVo;
import com.szkingdom.koca.admin.user.vo.response.UserRoleInfoResultVo;
import com.szkingdom.koca.auth.bean.AuthRole;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.koca.idgenerator.IdGenerator;
import com.szkingdom.module.dataReport.util.DocUtil;
import com.szkingdom.module.warnNotice.dao.WarnNoticeDao;
import com.szkingdom.module.warnNotice.dto.*;
import com.szkingdom.module.warnNotice.model.*;
import com.szkingdom.module.warnNotice.service.WarnNoticeService;
import com.szkingdom.module.warnNotice.util.WarnNoticeContext;
import com.szkingdom.module.warnNotice.vo.*;
import com.szkingdom.module.warningnotice.dao.WarningNoticeOrgDao;
import com.szkingdom.module.warningnotice.model.WarningNoticeOrg;
import com.szkingdom.module.warningnotice.vo.request.OrgSearchRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class WarnNoticeServiceImpl implements WarnNoticeService {

    private static final String DATA_QUALITY = "DATA_QUALITY";
    private static final String CORE_OPERATIONS = "10006";
    private static final String INSTITUTION_OPERATIONS = "20260714";
    private static final String STATUS_PENDING_AUDIT = "PENDING_AUDIT";
    private static final String STATUS_AUDIT_REJECTED = "AUDIT_REJECTED";
    private static final String STATUS_PUBLISHED = "PUBLISHED";
    private static final String STATUS_COMPLETED = "COMPLETED";
    private static final String AUDIT_PASS = "PASS";
    private static final String AUDIT_REJECT = "REJECT";
    private static final String FEEDBACK_REQUIRED = "REQUIRED";
    private static final String FEEDBACK_OPTIONAL = "OPTIONAL";
    private static final String FEEDBACK_PENDING = "PENDING";
    private static final String FEEDBACK_SUBMITTED = "SUBMITTED";
    private static final String FEEDBACK_FORWARD = "FORWARD";
    private static final String FLAG_YES = "1";
    private static final String FLAG_NO = "0";
    private static final String BIZ_NOTICE = "NOTICE";
    private static final String BIZ_FEEDBACK = "FEEDBACK";
    private static final String ID_NOTICE = "TSGZ_WARN_NOTICE";
    private static final String ID_RECEIPT = "TSGZ_WARN_RECEIPT";
    private static final String ID_ATTACHMENT = "TSGZ_WARN_ATTACHMENT";
    private static final String ID_AUDIT = "TSGZ_WARN_AUDIT";
    private static final String ID_CC = "TSGZ_WARN_CC";
    private static final DateTimeFormatter NOTICE_NO_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final DateTimeFormatter EXPORT_DATETIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final WarnNoticeDao warnNoticeDao;
    private final WarningNoticeOrgDao noticeOrgDao;
    private final IdGenerator idGenerator;
    private final UserRoleInfoService userRoleInfoService;
    private final UserInfoService userInfoService;
    private final FileInfoService fileInfoService;

    @Override
    public List<WarnNoticeListVo> queryRegulatorPage(WarnNoticePageDto request) {
        WarnNoticePageDto query = request == null ? new WarnNoticePageDto() : request;
        query.setKeyword(likeKeyword(query.getKeyword()));
        query.setDataQualityAllowed(isRegulator());
        //新增辖区账号隔离，若角色为证监局，则只能查看所属辖区内的通报数据
        String userRegionQuery = getCurrentUserRegionQuery();
        if(!userRegionQuery.equals("0")){
            request.setAgencyName(userRegionQuery);
        }
        return warnNoticeDao.selectRegulatorPage(query);
    }

    /**
     *若为证监局角色，则需要返回所属辖区
     *
     * @return*/
    private String getCurrentUserRegionQuery() {
        TrustedPrincipal principal = currentPrincipal();
        String roleNames = currentRoleNames(principal);
        if(roleNames.contains("证监局")){
            return currentIdIssAgcy(principal);
        }
        return "0";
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
            return map == null ? null : (String) map.get("idIssAgcy");
        }
        return WarnNoticeContext.currentIdIssAgcy();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WarnNoticeSubmitResultVo send(WarnNoticeSendDto request) {
        if (request != null) request.setNoticeType(StringUtils.trim(request.getNoticeType()));
        if (request != null && DATA_QUALITY.equals(request.getNoticeType())) requireRegulator();
        if (request != null && "OTHER".equals(request.getNoticeType())) {
            requireRegulator();
            request.setFeedbackRequired(FEEDBACK_REQUIRED);
            if (request.getCustomForm() == null) request.setCustomForm(NoticeFormTemplate.defaults());
            request.getCustomForm().validate();
        }
        validateSendRequest(request);
        LocalDateTime now = warnNoticeDao.databaseTime();
        boolean isNew = StringUtils.isBlank(request.getNoticeId());
        WarnNotice existing = isNew ? null : requireNotice(request.getNoticeId());
        if (!isNew && !STATUS_AUDIT_REJECTED.equals(existing.getNoticeStatus())) {
            throw new IllegalStateException("仅审核驳回的通报允许重新编辑发送");
        }

        if (existing != null && DATA_QUALITY.equals(existing.getNoticeType())) requireRegulator();
        if (existing != null && existing.getCustomFormJson() != null) checkFormScope(existing,true);
        WarnNotice notice = buildNotice(request, existing, now);
        if ("OTHER".equals(notice.getNoticeType())) notice.setCustomFormJson(JSON.toJSONString(request.getCustomForm()));
        if (isNew) {
            warnNoticeDao.insertNotice(notice);
        } else {
            int updated = warnNoticeDao.updateNoticeForAudit(notice);
            if (updated == 0) {
                throw new IllegalStateException("通报状态已变化，请刷新后重试");
            }
        }
        rebuildNoticeRelations(notice.getNoticeId(), request, now);

        WarnNoticeSubmitResultVo result = new WarnNoticeSubmitResultVo();
        result.setNoticeId(notice.getNoticeId());
        result.setNoticeNo(notice.getNoticeNo());
        result.setNoticeStatus(notice.getNoticeStatus());
        result.setTargetOrgCount(notice.getTargetOrgCount());
        log.info("新预警通报发送完成，noticeId={}, status={}, targetOrgCount={}",
            notice.getNoticeId(), notice.getNoticeStatus(), notice.getTargetOrgCount());
        return result;
    }

    @Override
    public WarnNoticeDetailVo regulatorDetail(String noticeId) {
        WarnNotice notice = requireNotice(noticeId);
        if (notice.getCustomFormJson() != null) checkFormScope(notice,false);
        if (DATA_QUALITY.equals(notice.getNoticeType())) requireRegulator();
        return buildRegulatorDetail(notice,false);
    }

    private WarnNoticeDetailVo buildRegulatorDetail(WarnNotice notice, boolean cc) {
        String noticeId = notice.getNoticeId();
        WarnNoticeDetailVo detail = new WarnNoticeDetailVo();
        if (!cc && notice.getCustomFormJson() != null) detail.setFormReviewAllowed(isPublisher(notice));
        detail.setNotice(notice);
        detail.setNoticeAttachments(warnNoticeDao.selectAttachments(noticeId, BIZ_NOTICE));
        detail.setReceipts(warnNoticeDao.selectReceipts(noticeId));
        detail.setFeedbacks(warnNoticeDao.selectFeedbacksByNotice(noticeId));
        detail.setAudits(warnNoticeDao.selectAudits(noticeId,"00001"));
        return detail;
    }

    @Override
    public WarnNoticeDetailVo regulatorccDetail(String noticeId) {
        WarnNotice n = requireNotice(noticeId);
        if ((DATA_QUALITY.equals(n.getNoticeType()) || n.getCustomFormJson() != null) && (currentPrincipal() == null || warnNoticeDao.assignedCc(noticeId,WarnNoticeContext.currentUserId()) == 0))
            throw NoticeForm.error("不是该通报的抄送对象");
        warnNoticeDao.markccRead(noticeId);
        WarnNoticeDetailVo detail = buildRegulatorDetail(n,true);
        if (n.getCustomFormJson() != null) detail.setReceipts(warnNoticeDao.selectReceiptsForExport(noticeId,null));
        return detail;
    }

    /**
     *核心机构转发操作，每个交易所都可以转发给不同的机构去反馈
     * 点击转发时，修改feedbackStatus为已转发，并记录下发的机构对象到TSGZ_WARN_RECEIPT
     *
     **/
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String forward(WarnNoticeSendDto request) {
        if(CollectionUtils.isEmpty(request.getTargetOrgs())) throw new BizException("200001", "下发对象不能为空");
        String noticeId = request.getNoticeId();
        if (StringUtils.isBlank(noticeId)) throw new BizException("200001", "通报ID不能为空");
        // 先锁主单再读取接收范围，避免多个核心机构并发转发时重复创建同一回执。
        WarnNotice notice = warnNoticeDao.lockNoticeForForward(noticeId);
        if (notice == null) throw new BizException("200001", "通报不存在");
        requireForwardableNotice(notice);
        List<WarnNoticeOrgDto> targets = newForwardTargets(noticeId, request.getTargetOrgs());
        createReceipts(noticeId, targets, FLAG_YES);

        warnNoticeDao.updateReceiptFeedbackStatus(noticeId, request.getOrgCode(), FEEDBACK_FORWARD);
        return "1";
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String orgAudit(WarnNoticeAuditDto request) {
        WarnNotice notice = requireNotice(request.getNoticeId());
        requireForwardableNotice(notice);
        warnNoticeDao.delAudit(request.getNoticeId(),request.getOrgCode());

        WarnNoticeAudit audit = new WarnNoticeAudit();
        audit.setAuditId(nextId(ID_AUDIT));
        audit.setNoticeId(request.getNoticeId());
        audit.setAuditResult(request.getAuditResult());
        audit.setAuditOpinion(StringUtils.trimToNull(request.getAuditOpinion()));
        audit.setAuditorUserId(WarnNoticeContext.currentUserId());
        audit.setAuditorRole("核心机构人员");
        audit.setAuditorAgencyCode(request.getOrgCode());
        audit.setAuditorAgencyName(WarnNoticeContext.currentAgencyName());
        warnNoticeDao.insertAudit(audit);

        warnNoticeDao.updateReceiptFeedbackStatus(request.getNoticeId(),request.getOrgCode(),request.getAuditResult());
        return "1";
    }

    @Override
    public DocUtil.DownloadFile exportRegulatorDetail(WarnNoticeIdDto dto) {
        WarnNotice notice = requireNotice(dto.getNoticeId());
        if (DATA_QUALITY.equals(notice.getNoticeType())) requireRegulator();
        boolean custom = notice.getCustomFormJson() != null;
        if (custom) checkFormScope(notice,false);
        List<WarnNoticeReceiptVo> receipts = warnNoticeDao.selectReceiptsForExport(dto.getNoticeId(),custom ? null : dto.getIsForWard());
        String fileName = "通报详情_" + normalizeFileName(StringUtils.defaultIfBlank(notice.getNoticeNo(), notice.getNoticeId())) + ".xlsx";
        return DocUtil.buildXlsxDownloadFile(fileName, List.of(
            buildNoticeDetailSheet(notice, receipts),
            custom ? buildFormSheet(notice,receipts) : buildReceiptExportSheet(receipts)
        ));
    }

    @Override
    public WarnNoticeFeedbackDetailVo regulatorFeedbackDetail(String receiptId) {
        if (StringUtils.isBlank(receiptId)) {
            throw new BizException("200001","通报ID不能为空");
        }
        WarnNoticeReceiptVo receipt = warnNoticeDao.selectReceipt(receiptId);
        if (receipt == null) {
            throw new BizException("200001","无有效记录，请联系管理员");
        }
        if (DATA_QUALITY.equals(receipt.getNoticeType())) requireRegulator();
        WarnNoticeFeedback feedback = warnNoticeDao.selectFeedbackByReceipt(receiptId);
        WarnNoticeFeedbackDetailVo detail = new WarnNoticeFeedbackDetailVo();
        detail.setReceipt(receipt);
        detail.setFeedback(toFeedbackVo(feedback));
        if (feedback != null) {
            detail.setFeedbackAttachments(warnNoticeDao.selectAttachments(receiptId, BIZ_FEEDBACK));
        }
        return detail;
    }

    public List<WarnNoticeAttachmentVo> selectAttachments(String id, String bizType){
        return warnNoticeDao.selectAttachments(id, bizType);
    }

    @Override
    public List<WarnNoticeReceiptVo> queryRegulatorReceipts(WarnNoticeReceiptQueryDto request) {
        if (request == null || StringUtils.isBlank(request.getNoticeId())) {
            throw new BizException("200001","通报ID不能为空");
        }
        request.setRegulator(isRegulator());
        request.setOrgName(StringUtils.trimToNull(request.getOrgName()));
        request.setReadStatus(StringUtils.trimToNull(request.getReadStatus()));
        request.setFeedbackStatus(StringUtils.trimToNull(request.getFeedbackStatus()));
        request.setOrgType(StringUtils.trimToNull(request.getOrgType()));
        if(StringUtils.isNotBlank(request.getIsForWard()) && request.getIsForWard().equals("hxjg")){
            request.setIsForWard("1");
        }else {
            request.setIsForWard("0");
        }
        List<WarnNoticeReceiptVo> rows = warnNoticeDao.selectReceiptsByCondition(request);
        if (!rows.isEmpty() && "OTHER".equals(rows.get(0).getNoticeType())) {
            WarnNotice n = requireNotice(request.getNoticeId());
            if (n.getCustomFormJson() != null) checkFormScope(n,false);
        }
        return rows;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(WarnNoticeAuditDto request) {
        if (request == null || StringUtils.isBlank(request.getNoticeId())) {
            throw new BizException("200001","通报ID不能为空");
        }
        if (!AUDIT_PASS.equals(request.getAuditResult()) && !AUDIT_REJECT.equals(request.getAuditResult())) {
            throw new BizException("200001","审核结果只能为PASS或REJECT");
        }
        WarnNotice notice = requireNotice(request.getNoticeId());
        if (DATA_QUALITY.equals(notice.getNoticeType())) requireRegulator();
        if (!STATUS_PENDING_AUDIT.equals(notice.getNoticeStatus())) {
            throw new BizException("200001","仅待审核通报可审核");
        }
        warnNoticeDao.delAudit(request.getNoticeId(),"00001");

        LocalDateTime now = warnNoticeDao.databaseTime();
        WarnNoticeAudit audit = new WarnNoticeAudit();
        audit.setAuditId(nextId(ID_AUDIT));
        audit.setNoticeId(request.getNoticeId());
        audit.setAuditResult(request.getAuditResult());
        audit.setAuditOpinion(StringUtils.trimToNull(request.getAuditOpinion()));
        audit.setAuditorUserId(WarnNoticeContext.currentUserId());
        audit.setAuditorRole("科技司");
        audit.setAuditorAgencyCode("00001");
        audit.setAuditorAgencyName("科技司");
        warnNoticeDao.insertAudit(audit);

        String status = AUDIT_PASS.equals(request.getAuditResult()) ? STATUS_PUBLISHED : STATUS_AUDIT_REJECTED;
        warnNoticeDao.updateNoticeAuditResult(request.getNoticeId(), status, AUDIT_PASS.equals(request.getAuditResult()) ? now : null, now);
        log.info("新预警通报审核完成，noticeId={}, result={}", request.getNoticeId(), request.getAuditResult());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void urge(WarnNoticeUrgeDto request) {
        if (request == null || (StringUtils.isBlank(request.getNoticeId()) && CollectionUtils.isEmpty(request.getReceiptIds()))) {
            throw new BizException("200001","通报ID或回执ID不能为空");
        }
        //新增：如果已经有催办记录则返回提示无法继续催办
        int flag = warnNoticeDao.searchUrgeInfoById(request.getNoticeId());
        if(flag > 0){
            throw new BizException("200001","已发布催办通知，请勿重复执行");
        }else {
            warnNoticeDao.updateUrgeTimeByNotice(request.getNoticeId());
        }
    }

    @Override
    public List<WarnNoticeReceiptVo> queryInstitutionPage(WarnNoticePageDto request) {
        WarnNoticePageDto query = request == null ? new WarnNoticePageDto() : request;
        query.setDataQualityAllowed(hasOperationsRole());
        query.setFormOwnerOrg(WarnNoticeContext.trustedOrgCode());
        query.setOrgCode(StringUtils.defaultIfBlank(query.getOrgCode(), WarnNoticeContext.currentOrgCode()));
        if (StringUtils.isBlank(query.getOrgCode())) {
            return new ArrayList<>();
        }
        query.setKeyword(likeKeyword(query.getKeyword()));
        //如果选择网络安全则需要把其他部委类型的数据也连带查询出来
        if("NETWORK_RISK".equals(query.getNoticeType())){
            query.setNoticeType(null);
            List<String> cc = new ArrayList<>();
            cc.add("NETWORK_RISK");
            cc.add("MINISTRY_NOTICE");
            query.setCc(cc);
        }
        return warnNoticeDao.selectInstitutionPage(query);
    }

    @Override
    public List<WarnNoticeTypeSummaryVo> queryInstitutionTypeSummary(WarnNoticePageDto request) {
        WarnNoticePageDto query = request == null ? new WarnNoticePageDto() : request;
        query.setDataQualityAllowed(hasOperationsRole());
        query.setFormOwnerOrg(WarnNoticeContext.trustedOrgCode());
        query.setOrgCode(StringUtils.defaultIfBlank(query.getOrgCode(), WarnNoticeContext.currentOrgCode()));
        List<WarnNoticeTypeSummaryVo> rows = new ArrayList<>();
        if (StringUtils.isBlank(query.getOrgCode())) {
            return rows;
        }
        if ("workBench".equals(query.getSearchType())){
            rows = warnNoticeDao.selectInstitutionTypeSummary(query);
        }else {
            rows = warnNoticeDao.selectTypeSummary(query);
        }
        int totalCount = rows.stream()
                .map(WarnNoticeTypeSummaryVo::getTypeCount)
                .filter(count -> count != null)
                .mapToInt(Integer::intValue)
                .sum();
        rows.forEach(row -> row.setTotalCount(totalCount));
        return rows;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WarnNoticeInstitutionDetailVo institutionDetail(WarnNoticeIdDto request) {
        if (request == null || StringUtils.isBlank(request.getReceiptId())) {
            throw new BizException("200001","回执ID不能为空");
            
        }
        String orgCode = StringUtils.defaultIfBlank(request.getOrgCode(), WarnNoticeContext.currentOrgCode());
        if (StringUtils.isBlank(orgCode)) {
            throw new BizException("200001","机构编码不能为空");
        }
        WarnNoticeReceiptVo receipt = warnNoticeDao.selectReceiptByOrg(request.getReceiptId());
        if (receipt == null) {
            throw new BizException("200001","当前机构无权查看该通报");
        }
        WarnNotice notice = requireNotice(receipt.getNoticeId());
        if (DATA_QUALITY.equals(notice.getNoticeType())) requireOperationsOwner(receipt);
        if (notice.getCustomFormJson() != null) requireOwner(receipt);
        warnNoticeDao.markRead(request.getReceiptId());
        WarnNoticeInstitutionDetailVo detail = new WarnNoticeInstitutionDetailVo();
        detail.setNotice(notice);
        if (notice.getCustomFormJson() != null) {
            detail.setDraftJson(warnNoticeDao.formDraft(receipt.getReceiptId()));
            detail.setFormEvents(warnNoticeDao.formEvents(receipt.getReceiptId()));
        }
        detail.setReceipt(warnNoticeDao.selectReceiptByOrg(request.getReceiptId()));
        WarnNoticeFeedback feedback = warnNoticeDao.selectFeedbackByReceipt(request.getReceiptId());
        detail.setFeedback(toFeedbackVo(feedback));
        detail.setNoticeAttachments(warnNoticeDao.selectAttachments(receipt.getNoticeId(), BIZ_NOTICE));
        List<WarnNoticeAuditVo> auditVos = warnNoticeDao.selectAudits(request.getNoticeId(), request.getOrgCode());
        if(!CollectionUtils.isEmpty(auditVos)){
            detail.setWarnNoticeAuditVo(auditVos.get(0));
        }
        if (feedback != null) {
            detail.setFeedbackAttachments(warnNoticeDao.selectAttachments(request.getReceiptId(), BIZ_FEEDBACK));
        }
        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String submitFeedback(WarnNoticeFeedbackSubmitDto request) {
        validateFeedbackRequest(request);
        WarnNoticeReceiptVo receipt = warnNoticeDao.selectReceiptByOrg(request.getReceiptId());
        if (receipt == null) {
            throw new BizException("200001","当前机构无权反馈该通报");
        }
        WarnNotice notice = requireNotice(receipt.getNoticeId());
        if (DATA_QUALITY.equals(notice.getNoticeType())) requireOperationsOwner(receipt);
        rejectLegacyActionOnForm(notice);
        if (FEEDBACK_SUBMITTED.equals(receipt.getFeedbackStatus())) {
            throw new BizException("200001","该通报已提交反馈，不能重复提交");
        }
        WarnNoticeFeedback feedback = new WarnNoticeFeedback();
        feedback.setFeedbackId(receipt.getReceiptId());
        feedback.setReceiptId(receipt.getReceiptId());
        feedback.setNoticeId(receipt.getNoticeId());
        feedback.setOrgCode(receipt.getOrgCode());
        feedback.setOrgName(receipt.getOrgName());
        feedback.setDisposeConclusion(StringUtils.trimToNull(request.getDisposeConclusion()));
        feedback.setFinishTime(request.getFinishTime());
        feedback.setContactName(StringUtils.trimToNull(request.getContactName()));
        feedback.setContactPhone(StringUtils.trimToNull(request.getContactPhone()));
        feedback.setFeedbackContent(StringUtils.trimToNull(request.getFeedbackContent()));
        feedback.setSubmitUserId(WarnNoticeContext.currentUserId());
        feedback.setSubmitUserName(WarnNoticeContext.currentUserName());
        int updated = warnNoticeDao.updateReceiptFeedback(feedback);
        if (updated == 0) {
            throw new BizException("200001","已提交或状态不可修正");
        }
        LocalDateTime now = warnNoticeDao.databaseTime();
        this.saveAttachments(receipt.getReceiptId(), BIZ_FEEDBACK, request.getAttachments(), now);
        if (warnNoticeDao.countUnsubmittedReceipts(receipt.getNoticeId()) == 0) {
            warnNoticeDao.updateNoticeCompleted(receipt.getNoticeId(), now);
        }
        return receipt.getReceiptId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int refreshOverdue() {
        return warnNoticeDao.updateOverdueReceipts();
    }

    @Override
    public List<WarnNoticeListVo> queryCCPage(WarnNoticePageDto request) {
        request.setCreatedUserId(AuthContextHolder.getPrincipal().getUserNo());
        return warnNoticeDao.queryCCPage(request);
    }

    /**
     *返回角色为科技司或证监局的信息
     **/
    @Override
    public List<String> searchCCInfo() {
        List<UserRoleInfoResultVo> zjjVo = queryRoleListByName("证监局");
        Set<String> resultList = new LinkedHashSet<>();
        resultList.add("科技司");
        List<UserRoleInfoResultVo> resultVos = zjjVo.stream().filter(t -> StringUtils.isNotBlank(t.getIdIssAgcy())).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(resultVos)) {
            List<String> csrcAgencyNames = resultVos.stream()
                    .map(data -> data.getIdIssAgcy() + (data.getIdIssAgcy().contains("证监局")?"":"证监局"))
                    .collect(Collectors.toList());
            resultList.addAll(csrcAgencyNames);
        }
        return resultList.stream().toList();
    }

    private WarnNotice buildNotice(WarnNoticeSendDto request, WarnNotice existing, LocalDateTime now) {
        boolean needAudit = FLAG_YES.equals(StringUtils.defaultIfBlank(request.getTechAuditRequired(), FLAG_NO));
        WarnNotice notice = new WarnNotice();
        notice.setNoticeId(existing == null ? nextId(ID_NOTICE) : existing.getNoticeId());
        notice.setNoticeNo(existing == null ? generateNoticeNo(now) : existing.getNoticeNo());
        notice.setTitle(StringUtils.trimToNull(request.getTitle()));
        notice.setNoticeType(StringUtils.trimToNull(request.getNoticeType()));
        notice.setUrgencyLevel(StringUtils.trimToNull(request.getUrgencyLevel()));
        notice.setFeedbackRequired(StringUtils.defaultIfBlank(request.getFeedbackRequired(), FEEDBACK_REQUIRED));
        notice.setLongTermFlag(StringUtils.defaultIfBlank(request.getLongTermFlag(), FLAG_NO));
        notice.setDeadlineTime(request.getDeadlineTime());
        notice.setTechAuditRequired(needAudit ? FLAG_YES : FLAG_NO);
        notice.setNoticeStatus(needAudit ? STATUS_PENDING_AUDIT : STATUS_PUBLISHED);
        notice.setImportantFlag(StringUtils.defaultIfBlank(request.getImportantFlag(), FLAG_NO));
        notice.setRemindNodes(StringUtils.trimToNull(request.getRemindNodes()));
        notice.setCustomRemindType(StringUtils.trimToNull(request.getCustomRemindType()));
        notice.setCustomRemindValue(request.getCustomRemindValue());
        notice.setCustomRemindUnit(StringUtils.trimToNull(request.getCustomRemindUnit()));
        notice.setCustomRemindContent(StringUtils.trimToNull(request.getCustomRemindContent()));
        notice.setContent(StringUtils.trimToNull(request.getContent()));
        notice.setTargetScopeDesc(StringUtils.trimToNull(request.getTargetScopeDesc()));
        notice.setTargetOrgCount(request.getTargetOrgs() == null ? 0 : request.getTargetOrgs().size());
        notice.setPublisherRoleType(getCurrentUserRegionQuery().equals("0")?"监管端":"证监局");
        notice.setPublisherAgencyCode(StringUtils.defaultIfBlank(request.getPublisherAgencyCode(), WarnNoticeContext.currentAgencyCode()));
        notice.setPublisherAgencyName(currentIdIssAgcy(AuthContextHolder.getPrincipal()));
        notice.setPublishTime(needAudit ? null : now);
        notice.setCreatedUserId(existing == null ? WarnNoticeContext.currentUserId() : existing.getCreatedUserId());
        notice.setCreatedUserName(existing == null ? WarnNoticeContext.currentUserName() : existing.getCreatedUserName());
        notice.setCreatedAt(existing == null ? now : existing.getCreatedAt());
        notice.setUpdatedAt(now);
        return notice;
    }

    private void rebuildNoticeRelations(String noticeId, WarnNoticeSendDto request, LocalDateTime now) {
        warnNoticeDao.deleteReceipts(noticeId);
        warnNoticeDao.deleteAttachments(noticeId, BIZ_NOTICE);
        warnNoticeDao.deleteCc(noticeId);
        List<WarnNoticeOrgDto> orgs = new ArrayList<>();
        for (WarnNoticeOrgDto org : request.getTargetOrgs()) {
            WarnNoticeOrgDto vo = new WarnNoticeOrgDto();
            vo.setOrgCode(StringUtils.trimToNull(org.getOrgCode()));
            vo.setOrgName(StringUtils.trimToNull(org.getOrgName()));
            vo.setOrgType(StringUtils.trimToNull(org.getOrgType()));
            vo.setCsrcRegionName(StringUtils.trimToNull(org.getCsrcRegionName()));
            orgs.add(vo);
        }
        createReceipts(noticeId, orgs,"0");
        saveAttachments(noticeId, BIZ_NOTICE, request.getAttachments(), now);
        //根据所选抄送范围确定人员信息并建立关联关系
        List<String> ccTargets = request.getCcTargets();
        if(!CollectionUtils.isEmpty(ccTargets)){
            List<UserRoleInfoResultVo> finalRoleList = new ArrayList<>();
            Set<String> selectedCsrcAgencySet = ccTargets.stream()
                    .filter(target -> target.endsWith("证监局"))
                    .map(target -> target.substring(0, target.length() - "证监局".length()))
                    .filter(agency -> !agency.isBlank())
                    .collect(Collectors.toSet());
            if (!selectedCsrcAgencySet.isEmpty()) {
                queryRoleListByName("证监局").stream()
                        .filter(role -> selectedCsrcAgencySet.contains(role.getIdIssAgcy()))
                        .forEach(finalRoleList::add);
            }
            if(ccTargets.stream().anyMatch(target -> target.endsWith("科技司"))){
                finalRoleList.addAll(queryRoleListByName("科技司"));
            }
            // 批量保存抄送关系
            batchSaveCcRelation(noticeId, finalRoleList, now);
        }
    }

    private void batchSaveCcRelation(String noticeId, List<UserRoleInfoResultVo> roleList, LocalDateTime now) {
        if (CollectionUtils.isEmpty(roleList)) {
            return;
        }
        List<WarnNoticeCc> ccList = roleList.stream()
                .map(role -> buildCcEntity(noticeId, role, now))
                .collect(Collectors.toList());
        warnNoticeDao.batchInsertCc(ccList);
    }

    /**
     * 构建单条抄送实体
     */
    private WarnNoticeCc buildCcEntity(String noticeId, UserRoleInfoResultVo role, LocalDateTime now) {
        WarnNoticeCc cc = new WarnNoticeCc();
        cc.setCcId(nextId(ID_CC));
        cc.setNoticeId(noticeId);
        cc.setCcTargetCode(role.getUserNo());
        cc.setCreatedAt(now);
        return cc;
    }

    /**
     * 根据角色名统一查询用户角色列表
     */
    private List<UserRoleInfoResultVo> queryRoleListByName(String roleName) {
        UserRoleQueryVo queryVo = new UserRoleQueryVo();
        queryVo.setRoleName(roleName);
        List<UserRoleInfoResultVo> result = userRoleInfoService.findListVo(queryVo);
        return CollectionUtils.isEmpty(result) ? Collections.emptyList() : result;
    }

    private List<WarnNoticeOrgDto> newForwardTargets(String noticeId, List<WarnNoticeOrgDto> orgs) {
        Map<String, WarnNoticeOrgDto> targets = new LinkedHashMap<>();
        for (WarnNoticeOrgDto org : orgs) {
            if (org == null || StringUtils.isBlank(org.getOrgCode())) {
                throw new BizException("200001", "转发机构编码不能为空");
            }
            targets.putIfAbsent(org.getOrgCode().trim().toUpperCase(Locale.ROOT), org);
        }
        OrgSearchRequest request = new OrgSearchRequest();
        request.setHxOrg("1");
        request.setPageNum(1);
        request.setPageSize(1000);
        for (WarningNoticeOrg core : noticeOrgDao.searchOrg(request)) {
            targets.remove(StringUtils.trimToEmpty(core.getOrgCode()).toUpperCase(Locale.ROOT));
        }
        if (targets.isEmpty()) throw new BizException("200001", "不能选择核心机构作为转发对象");

        // 监管直发和核心机构转发共用同一条回执，不覆盖已有的阅读、反馈及审核记录。
        for (String code : warnNoticeDao.selectReceiptOrgCodes(noticeId)) {
            targets.remove(StringUtils.trimToEmpty(code).toUpperCase(Locale.ROOT));
        }
        if (targets.isEmpty()) throw new BizException("200001", "所选机构均已接收该通报，无需重复转发");
        return new ArrayList<>(targets.values());
    }

    private void createReceipts(String noticeId, List<WarnNoticeOrgDto> orgs,String isForWard) {
        List<WarnNoticeReceipt> receipts = new ArrayList<>();
        for (WarnNoticeOrgDto org : orgs) {
            WarnNoticeReceipt receipt = new WarnNoticeReceipt();
            receipt.setReceiptId(nextId(ID_RECEIPT));
            receipt.setNoticeId(noticeId);
            receipt.setOrgCode(StringUtils.trimToNull(org.getOrgCode()));
            receipt.setOrgName(StringUtils.trimToNull(org.getOrgName()));
            receipt.setOrgType(StringUtils.trimToNull(org.getOrgType()));
            receipt.setCsrcRegionName(StringUtils.trimToNull(org.getCsrcRegionName()));
            receipt.setFeedbackStatus(FEEDBACK_PENDING);
            receipt.setIsForWard(isForWard);
            receipts.add(receipt);
        }
        warnNoticeDao.insertReceipt(receipts);
    }

    @Override
    public void saveAttachments(String bizId, String bizType,
                                List<WarnNoticeAttachmentDto> newAttachments,
                                LocalDateTime now) {

        List<WarnNoticeAttachmentVo> existingVos = warnNoticeDao.selectAttachments(bizId, bizType);

        Set<String> existingFileIds = existingVos.stream()
                .map(WarnNoticeAttachmentVo::getFileId)
                .collect(Collectors.toSet());

        Set<String> newFileIds = newAttachments.stream()
                .map(WarnNoticeAttachmentDto::getFileId)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toSet());

        Set<String> toDeleteFileIds = new HashSet<>(existingFileIds);
        toDeleteFileIds.removeAll(newFileIds);

        Set<String> toAddFileIds = new HashSet<>(newFileIds);
        toAddFileIds.removeAll(existingFileIds);

        if (!toDeleteFileIds.isEmpty()) {
            fileInfoService.batchDelete(new ArrayList<>(toDeleteFileIds));
            warnNoticeDao.deleteAttachments(bizId,bizType);
        }

        if (!toAddFileIds.isEmpty()) {
            List<WarnNoticeAttachmentDto> toAddDtos = newAttachments.stream()
                    .filter(dto -> dto != null && StringUtils.isNotBlank(dto.getFileId()))
                    .filter(dto -> toAddFileIds.contains(dto.getFileId()))
                    .collect(Collectors.toList());

            for (WarnNoticeAttachmentDto dto : toAddDtos) {
                WarnNoticeAttachment attachment = new WarnNoticeAttachment();
                attachment.setAttachmentId(nextId(ID_ATTACHMENT));
                attachment.setBizId(bizId);
                attachment.setBizType(bizType);
                attachment.setFileId(StringUtils.trimToNull(dto.getFileId()));
                attachment.setFileName(StringUtils.trimToNull(dto.getFileName()));
                attachment.setFileType(StringUtils.trimToNull(dto.getFileType()));
                attachment.setFileSize(dto.getFileSize());
                attachment.setFileUrl(StringUtils.trimToNull(dto.getFileUrl()));
                attachment.setCreatedUserId(WarnNoticeContext.currentUserId());
                attachment.setCreatedUserName(WarnNoticeContext.currentUserName());
                attachment.setCreatedAt(now);
                warnNoticeDao.insertAttachment(attachment);
            }
        }
    }

    private void validateSendRequest(WarnNoticeSendDto request) {
        if (request == null) {
            throw new BizException("200001","通报参数不能为空");
        }
        requireText(request.getTitle(), "通报标题不能为空");
        requireText(request.getNoticeType(), "通报类型不能为空");
        requireText(request.getUrgencyLevel(), "紧急程度不能为空");
        if (!FEEDBACK_REQUIRED.equals(request.getFeedbackRequired()) && !FEEDBACK_OPTIONAL.equals(request.getFeedbackRequired())) {
            throw new BizException("200001","反馈要求只能为REQUIRED或OPTIONAL");
        }
        if (!FLAG_YES.equals(StringUtils.defaultIfBlank(request.getLongTermFlag(), FLAG_NO)) && request.getDeadlineTime() == null) {
            throw new BizException("200001","非长期有效通报必须填写反馈截止时间");
        }
        if (CollectionUtils.isEmpty(request.getTargetOrgs())) {
            throw new BizException("200001","下发机构不能为空");
        }
        Set<String> orgCodes = new LinkedHashSet<>();
        for (WarnNoticeOrgDto org : request.getTargetOrgs()) {
            if (org == null || StringUtils.isBlank(org.getOrgCode())) {
                throw new BizException("200001","下发机构编码不能为空");
            }
            if (!orgCodes.add(org.getOrgCode())) {
                throw new BizException("200001","下发机构不能重复：" + org.getOrgCode());
            }
        }
    }

    private void validateFeedbackRequest(WarnNoticeFeedbackSubmitDto request) {
        if (request == null || StringUtils.isBlank(request.getReceiptId())) {
            throw new BizException("200001","回执ID不能为空");
        }
        requireText(request.getDisposeConclusion(), "处置结论不能为空");
        requireText(request.getFeedbackContent(), "反馈说明不能为空");
    }

    private boolean hasOperationsRole() {
        TrustedPrincipal principal = currentPrincipal();
        return principal != null && principal.getAuthRoles() != null && principal.getAuthRoles().stream()
            .filter(Objects::nonNull).map(AuthRole::getRoleNo)
            .anyMatch(no -> CORE_OPERATIONS.equals(no) || INSTITUTION_OPERATIONS.equals(no));
    }

    private void requireOperationsOwner(WarnNoticeReceiptVo receipt) {
        if (!hasOperationsRole()) throw NoticeForm.error("此通知仅限接收机构的运维人员处理");
        requireOwner(receipt);
    }

    private void requireForwardableNotice(WarnNotice notice) {
        rejectLegacyActionOnForm(notice);
        if (DATA_QUALITY.equals(notice.getNoticeType())) throw NoticeForm.error("数据质量问题通知由接收机构直接处理");
    }

    private boolean isRegulator() {
        return isRegulatorRole(currentRoleNames(currentPrincipal()));
    }

    private boolean isRegulatorRole(String roles) {
        return roles.contains("科技司") || roles.contains("证监局") || roles.contains("中证技术");
    }

    private void rejectLegacyActionOnForm(WarnNotice notice) {
        if (notice.getCustomFormJson() != null) throw NoticeForm.error("此任务须通过自定义表单处理");
    }

    private String requireOwner(WarnNoticeReceiptVo receipt) {
        String org = WarnNoticeContext.trustedOrgCode();
        if (StringUtils.isBlank(org) || !org.equals(receipt.getOrgCode())) throw NoticeForm.error("当前机构无权处理该回执");
        return org;
    }

    @Override
    public void requireFormDesigner() { requireRegulator(); }

    private String requireRegulator() {
        String roles = currentRoleNames(currentPrincipal());
        if (!isRegulatorRole(roles))
            throw NoticeForm.error("仅监管端角色可操作");
        return roles;
    }

    private boolean isPublisher(WarnNotice n) {
        String agency = currentIdIssAgcy(currentPrincipal());
        return StringUtils.isNotBlank(agency) && agency.equals(n.getPublisherAgencyName())
            || WarnNoticeContext.currentUserId().equals(n.getCreatedUserId());
    }

    private void checkFormScope(WarnNotice notice, boolean review) {
        String roles = requireRegulator();
        if (roles.contains("证监局")) {
            String agency = currentIdIssAgcy(currentPrincipal());
            if (StringUtils.isBlank(agency) || !agency.equals(notice.getPublisherAgencyName()) || !"证监局".equals(notice.getPublisherRoleType()))
                throw NoticeForm.error("当前通报不在所属辖区范围");
        }
        if (review && !isPublisher(notice)) throw NoticeForm.error("仅下发单位可审核此通报");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyFormAction(NoticeFormAction req, String action) {
        if (req == null || req.getRevision() == null || StringUtils.isBlank(req.getReceiptId())) throw NoticeForm.error("缺少回执或版本号");
        WarnNoticeReceiptVo r = warnNoticeDao.selectReceiptByOrg(req.getReceiptId());
        if (r == null) throw NoticeForm.error("该回执不存在或尚未下发");
        WarnNotice n = requireNotice(r.getNoticeId());
        if (n.getCustomFormJson() == null) throw NoticeForm.error("该任务不是自定义表单");
        boolean review = "REVIEW".equals(action);
        String org = review ? null : requireOwner(r);
        if (review) checkFormScope(n,true);
        if (!STATUS_PUBLISHED.equals(warnNoticeDao.lockFormNotice(n.getNoticeId()))) throw NoticeForm.error("该任务不可修改");
        String json = null, opinion = null;
        if (review) {
            opinion = StringUtils.trimToNull(req.getOpinion());
            if ("PASS".equals(req.getDecision())) action = "FORM_PASS";
            else if ("REJECT".equals(req.getDecision()) && opinion != null)
                action = !FLAG_YES.equals(n.getLongTermFlag()) && n.getDeadlineTime() != null && n.getDeadlineTime().isBefore(warnNoticeDao.databaseTime()) ? "FORM_LATE" : "FORM_RETURN";
            else throw NoticeForm.error("审核决定无效或未填写驳回意见");
            if (opinion != null && opinion.length() > 1000) throw NoticeForm.error("审核意见最多 1000 字");
        } else {
            JSON.parseObject(n.getCustomFormJson(),NoticeForm.class).validateRows(req.getRows(),"SUBMIT".equals(action));
            json = JSON.toJSONString(req.getRows());
            if (json.length() > 2000000) throw NoticeForm.error("明细数据过大，请减少行数或文字");
        }
        String actor = WarnNoticeContext.currentUserName();
        if (warnNoticeDao.writeForm(r.getReceiptId(),req.getRevision(),action,json,actor,WarnNoticeContext.currentUserId(),org) != 1)
            throw NoticeForm.error("回执状态或版本已变化，请刷新后重试");
        if (!"DRAFT".equals(action))
            warnNoticeDao.formEvent(UUID.randomUUID().toString(),r.getReceiptId(),action,actor,opinion,req.getRevision()+1);
        if ("FORM_PASS".equals(action)) warnNoticeDao.completeForm(n.getNoticeId());
    }

    private DocUtil.SheetData buildFormSheet(WarnNotice n,List<WarnNoticeReceiptVo> receipts) {
        NoticeForm form = JSON.parseObject(n.getCustomFormJson(),NoticeForm.class);
        List<String> headers = new ArrayList<>(List.of("机构名称","机构类型","阅读状态","反馈状态","反馈时间"));
        form.getFields().forEach(f -> headers.add(f.getLabel()));
        List<List<String>> rows = new ArrayList<>();
        for (WarnNoticeReceiptVo r : receipts) {
            List<JSONObject> values = r.getCustomRowsJson() == null ? Collections.emptyList() : JSON.parseArray(r.getCustomRowsJson(),JSONObject.class);
            if (values.isEmpty()) values = List.of(new JSONObject());
            for (JSONObject record : values) {
                List<String> row = new ArrayList<>(List.of(exportText(r.getOrgName()),exportText(StringUtils.defaultIfBlank(r.getOrgTypeName(),r.getOrgType())),
                    r.getReadTime() == null ? "未读" : "已读",feedbackStatusLabel(r.getFeedbackStatus()),exportDateTime(r.getSubmitTime())));
                for (NoticeForm.Field f : form.getFields()) {
                    Object value = record.get(f.getId());
                    row.add(value instanceof Collection ? StringUtils.join((Collection<?>)value,"、") : Objects.toString(value,""));
                }
                rows.add(row);
            }
        }
        return new DocUtil.SheetData("机构反馈记录",headers,rows);
    }

    private DocUtil.SheetData buildNoticeDetailSheet(WarnNotice notice, List<WarnNoticeReceiptVo> receipts) {
        int targetOrgCount = Math.max(notice.getTargetOrgCount() == null ? 0 : notice.getTargetOrgCount(), receipts.size());
        long readCount = receipts.stream().filter(receipt -> receipt.getReadTime() != null).count();
        long feedbackCount = receipts.stream().filter(receipt -> notice.getCustomFormJson() != null ? receipt.getSubmitTime() != null : FEEDBACK_SUBMITTED.equals(receipt.getFeedbackStatus())).count();
        long overdueCount = receipts.stream().filter(receipt -> "OVERDUE".equals(receipt.getFeedbackStatus()) || "FORM_LATE".equals(receipt.getFeedbackStatus())).count();

        List<List<String>> rows = new ArrayList<>();
        rows.add(List.of("紧急程度", urgencyLabel(notice.getUrgencyLevel())));
        rows.add(List.of("通报类型", noticeTypeLabel(notice.getNoticeType())));
        rows.add(List.of("通报状态", noticeStatusLabel(notice.getNoticeStatus())));
        rows.add(List.of("下发时间", formatDateTime(notice.getPublishTime())));
        rows.add(List.of("截止日期", formatDateTime(notice.getDeadlineTime())));
        rows.add(List.of("是否需要科技司审核", FLAG_YES.equals(notice.getTechAuditRequired()) ? "是" : "否"));
        rows.add(List.of("下发机构", formatCount(targetOrgCount) + " 家"));
        rows.add(List.of("状态进度", "已读 " + formatCount(readCount) + "/" + formatCount(targetOrgCount)
            + " · 已反馈 " + formatCount(feedbackCount) + "/" + formatCount(targetOrgCount)
            + " · 逾期 " + formatCount(overdueCount)));
        rows.add(List.of("通报正文", detailText(notice.getContent())));
        return new DocUtil.SheetData("通报详情", List.of("通报名称", detailText(notice.getTitle())), rows);
    }

    private DocUtil.SheetData buildReceiptExportSheet(List<WarnNoticeReceiptVo> receipts) {
        List<List<String>> rows = new ArrayList<>();
        for (WarnNoticeReceiptVo receipt : receipts) {
            rows.add(List.of(
                exportText(receipt.getOrgName()),
                exportText(StringUtils.defaultIfBlank(receipt.getOrgTypeName(), receipt.getOrgType())),
                receipt.getReadTime() == null ? "未读" : "已读",
                feedbackStatusLabel(receipt.getFeedbackStatus()),
                exportDateTime(receipt.getSubmitTime()),
                exportText(receipt.getFeedbackContent())
            ));
        }
        return new DocUtil.SheetData("机构反馈记录",
            List.of("机构名称", "机构类型", "阅读状态", "反馈状态", "反馈时间", "反馈全文"),
            rows);
    }

    private String noticeTypeLabel(String value) {
        switch (StringUtils.defaultString(value)) {
            case "NETWORK_RISK":
                return "网络安全风险";
            case "THREAT_INTEL":
                return "威胁情报";
            case "SOFTWARE_VULN":
                return "行业专用软件漏洞";
            case "MINISTRY_NOTICE":
                return "其他部委通报事项";
            case "TRADE_RISK":
                return "交易运行风险";
            case "APP_SECURITY":
                return "APP合规安全";
            case "ZERO_REPORT":
                return "重保零报告";
            case DATA_QUALITY:
                return "数据质量问题通知";
            case "OTHER":
                return "其他事项";
            default:
                return detailText(value);
        }
    }

    private String urgencyLabel(String value) {
        switch (StringUtils.defaultString(value)) {
            case "PROMPT":
                return "提示";
            case "NORMAL":
                return "一般";
            case "URGENT":
                return "紧急";
            case "CRITICAL":
                return "特急";
            default:
                return detailText(value);
        }
    }

    private String noticeStatusLabel(String value) {
        switch (StringUtils.defaultString(value)) {
            case STATUS_PENDING_AUDIT:
                return "待科技司审核";
            case STATUS_AUDIT_REJECTED:
                return "被驳回";
            case STATUS_PUBLISHED:
                return "已下发";
            case STATUS_COMPLETED:
                return "已完成";
            case AUDIT_PASS:
                return "审核通过";
            case AUDIT_REJECT:
                return "被驳回";
            case FEEDBACK_FORWARD:
                return "已转发";
            default:
                return detailText(value);
        }
    }

    private String feedbackStatusLabel(String value) {
        if ("FORM_REVIEW".equals(value)) return "待监管审核";
        if ("FORM_PASS".equals(value)) return "审核通过";
        if ("FORM_RETURN".equals(value)) return "驳回待补正";
        if ("FORM_LATE".equals(value)) return "补正逾期";
        switch (StringUtils.defaultString(value)) {
            case FEEDBACK_PENDING:
                return "待反馈";
            case "OVERDUE":
                return "已逾期";
            case FEEDBACK_SUBMITTED:
                return "已反馈";
            case AUDIT_PASS:
                return "审核通过";
            case AUDIT_REJECT:
                return "被驳回";
            case FEEDBACK_FORWARD:
                return "已转发";
            default:
                return exportText(value);
        }
    }

    private String formatDateTime(LocalDateTime value) {
        return value == null ? "-" : value.format(EXPORT_DATETIME_FORMAT);
    }

    private String exportDateTime(LocalDateTime value) {
        return value == null ? "" : value.format(EXPORT_DATETIME_FORMAT);
    }

    private String formatCount(long value) {
        return String.format("%,d", value);
    }

    private String detailText(String value) {
        return StringUtils.defaultIfBlank(value, "-");
    }

    private String exportText(String value) {
        return StringUtils.defaultString(value);
    }

    private String normalizeFileName(String value) {
        String normalized = StringUtils.defaultIfBlank(value, "通报详情").replaceAll("[\\\\/:*?\"<>|]+", "_");
        return normalized.length() > 80 ? normalized.substring(0, 80) : normalized;
    }

    private WarnNotice requireNotice(String noticeId) {
        if (StringUtils.isBlank(noticeId)) {
            throw new BizException("200001","通报ID不能为空");
        }
        WarnNotice notice = warnNoticeDao.selectNoticeById(noticeId);
        if (notice == null) {
            throw new BizException("200001","通报不存在");
        }
        return notice;
    }

    private WarnNoticeFeedbackVo toFeedbackVo(WarnNoticeFeedback feedback) {
        if (feedback == null) {
            return null;
        }
        WarnNoticeFeedbackVo vo = new WarnNoticeFeedbackVo();
        vo.setFeedbackId(feedback.getFeedbackId());
        vo.setReceiptId(feedback.getReceiptId());
        vo.setNoticeId(feedback.getNoticeId());
        vo.setOrgCode(feedback.getOrgCode());
        vo.setOrgName(feedback.getOrgName());
        vo.setDisposeConclusion(feedback.getDisposeConclusion());
        vo.setFinishTime(feedback.getFinishTime());
        vo.setContactName(feedback.getContactName());
        vo.setContactPhone(feedback.getContactPhone());
        vo.setFeedbackContent(feedback.getFeedbackContent());
        vo.setSubmitUserId(feedback.getSubmitUserId());
        vo.setSubmitUserName(feedback.getSubmitUserName());
        vo.setSubmitTime(feedback.getSubmitTime());
        return vo;
    }

    private List<String> deduplicate(List<String> values) {
        return new ArrayList<>(new LinkedHashSet<>(values));
    }

    private String likeKeyword(String keyword) {
        return StringUtils.isBlank(keyword) ? null : "%" + StringUtils.trim(keyword) + "%";
    }

    private String nextId(String idName) {
        return idGenerator.getId(idName);
    }

    private String generateNoticeNo(LocalDateTime now) {
        return "TB-" + now.format(NOTICE_NO_FORMAT);
    }

    private void requireText(String value, String message) {
        if (StringUtils.isBlank(value)) {
            throw new BizException("200001",message);
        }
    }
}
