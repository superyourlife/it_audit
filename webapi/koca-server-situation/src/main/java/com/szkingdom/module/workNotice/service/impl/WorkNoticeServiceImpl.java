package com.szkingdom.module.workNotice.service.impl;

import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.koca.idgenerator.IdGenerator;
import com.szkingdom.module.dataReport.dao.IndicatorDao;
import com.szkingdom.module.dataReport.constant.DataReportCategoryConstants;
import com.szkingdom.module.dataReport.service.IndicatorDataService;
import com.szkingdom.module.dataReport.vo.request.RegulatorAuditOrgRequest;
import com.szkingdom.module.warnNotice.service.impl.WarnNoticeServiceImpl;
import com.szkingdom.module.warnNotice.vo.WarnNoticeAttachmentVo;
import com.szkingdom.module.warningnotice.dao.WarningNoticeOrgDao;
import com.szkingdom.module.workNotice.vo.response.WorkNoticeFormOccupancyVo;
import com.szkingdom.module.warningnotice.model.WarningNoticeOrg;
import com.szkingdom.module.warningnotice.util.WarningNoticeContext;
import com.szkingdom.module.workNotice.dao.WorkNoticeDao;
import com.szkingdom.module.workNotice.model.WorkNoticeInfo;
import com.szkingdom.module.workNotice.model.WorkNoticeOrgInfo;
import com.szkingdom.module.workNotice.service.WorkNoticeService;
import com.szkingdom.module.workNotice.vo.request.*;
import com.szkingdom.module.workNotice.vo.response.WorkNoticeDetailVo;
import com.szkingdom.module.workNotice.vo.response.WorkNoticeListVo;
import com.szkingdom.module.workNotice.vo.response.WorkNoticeOrgVo;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

import static com.szkingdom.module.dataReport.constant.DataReportCategoryConstants.*;

@Service
@RequiredArgsConstructor
public class WorkNoticeServiceImpl implements WorkNoticeService {

    private static final String STATUS_PUBLISHED = "YXF";
    private static final String STATUS_CLOSED = "YJZ";
    private static final String DEFAULT_TARGET_SCOPE = "--";
    private static final String ID_NOTICE = "TSGZ_NOTICE_INFO";
    private static final String ID_NOTICE_ORG = "TSGZ_NOTICE_ORG_INFO";
    private static final String BIZ_JOB = "JOB";
    private static final String NOTICE_TYPE_REPORT = "BS_NOTICE";
    private static final String OTHER_FORM_CODE = "3010000";
    private static final Map<String, List<String>> REQUIRED_NOTICE_FORMS = Map.of(
            CATEGORY_IMPORTANT_SYSTEM, List.of(CATEGORY_COMPUTER_ROOM, CATEGORY_CLOUD_PLATFORM, CATEGORY_LEVEL_PROTECTION),
            CATEGORY_CRYPTO_ASSESSMENT, List.of(CATEGORY_LEVEL_PROTECTION));
    private static final int ORG_INFO_BATCH_SIZE = 500;

    private final WorkNoticeDao workNoticeDao;
    private final WarningNoticeOrgDao warningNoticeOrgDao;
    private final IdGenerator idGenerator;
    private final IndicatorDao indicatorDao;

    @Autowired
    private WarnNoticeServiceImpl warnNoticeService;

    @Autowired
    private IndicatorDataService indicatorDataService;

    @Override
    public List<WorkNoticeListVo> queryRegulatorPage(WorkNoticePageRequest request) {
        if (request == null) {
            request = new WorkNoticePageRequest();
        }
        normalizeKeyword(request);
        return workNoticeDao.selectRegulatorPage(request);
    }

    @Override
    public WorkNoticeDetailVo regulatorDetail(String noticeId) {
        WorkNoticeInfo notice = requireNotice(noticeId);
        return buildDetail(notice, workNoticeDao.selectOrgInfoByNoticeId(noticeId));
    }

    @Override
    public List<WorkNoticeOrgVo> queryRegulatorOrgPage(WorkNoticeOrgPageRequest request) {
        if (request == null || StringUtils.isBlank(request.getNoticeId())) {
            throw new BizException("200001", "通知ID不能为空");
        }
        requireNotice(request.getNoticeId());
        if (StringUtils.isNotBlank(request.getOrgName())) {
            request.setOrgName("%" + StringUtils.trim(request.getOrgName()) + "%");
        }
        if (StringUtils.isNotBlank(request.getOrgType())) {
            request.setOrgType(StringUtils.trim(request.getOrgType()));
        }
        return workNoticeDao.selectRegulatorOrgPage(request);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String saveNotice(WorkNoticeSaveRequest request) {
        validateSaveRequest(request);
        List<String> selectedForms = normalizeSelectedForms(request.getSelectedForm());
        if (NOTICE_TYPE_REPORT.equals(StringUtils.trim(request.getNoticeType()))) {
            validateNoticeForms(selectedForms);
        }
        LocalDateTime now = LocalDateTime.now();
        boolean isNew = StringUtils.isBlank(request.getNoticeId());
        String noticeId = isNew ? nextId(ID_NOTICE) : request.getNoticeId().trim();
        if (!isNew) {
            requireNotice(noticeId);
        }

        // 解析一次实际接收机构，判重和落库使用同一范围。目录锁将并发下发串行化。
        List<WarningNoticeOrg> recipients = request.getTargetOrgs().isEmpty()
                ? warningNoticeOrgDao.searchOrgNonPage() : request.getTargetOrgs();
        List<String> orgCodes = recipients.stream().map(WarningNoticeOrg::getOrgCode).distinct().toList();
        if (NOTICE_TYPE_REPORT.equals(StringUtils.trim(request.getNoticeType())) && !orgCodes.isEmpty()) {
            List<WorkNoticeFormOccupancyVo> occupied = workNoticeDao.selectNoticeInfoByForm(
                    request.getReportYear(), isNew ? null : noticeId, orgCodes);
            Set<String> currentFormSet = new HashSet<>(selectedForms);
            Set<String> conflicts = new LinkedHashSet<>();
            for (WorkNoticeFormOccupancyVo item : occupied) {
                for (String form : StringUtils.defaultString(item.getSelectedForm()).split(";")) {
                    if (currentFormSet.contains(form.trim())) {
                        conflicts.add("机构" + item.getOrgCode() + "，表单" + form.trim() + "，任务" + item.getNoticeId());
                    }
                }
            }
            if (!conflicts.isEmpty()) {
                throw new BizException("200001", "同年度存在审核未结束的填报任务：" + String.join("；", conflicts));
            }
        }

        WorkNoticeInfo notice = new WorkNoticeInfo();
        notice.setNoticeId(noticeId);
        notice.setReportYear(StringUtils.trimToNull(request.getReportYear()));
        notice.setStartMonth(request.getStartMonth());
        notice.setEndMonth(request.getEndMonth());
        notice.setNoticeType(StringUtils.trimToNull(request.getNoticeType()));
        notice.setTitle(StringUtils.trimToNull(request.getTitle()));
        notice.setContent(StringUtils.trimToNull(request.getContent()));
        notice.setNoticeStatus(StringUtils.defaultIfBlank(request.getNoticeStatus(), STATUS_PUBLISHED));
        notice.setStartTime(request.getStartTime());
        notice.setDeadlineTime(request.getDeadlineTime());
        notice.setSelectedForm(String.join(";", selectedForms));
        if (request.getTargetOrgs().isEmpty()) {
            notice.setTargetScopeName("全市场机构");
        } else {
            notice.setTargetScopeName("自选机构");
        }
        notice.setCreatedUserId(StringUtils.trimToNull(request.getCreatedUserId()));
        notice.setCreatedAt(now);
        notice.setUpdatedAt(now);

        if (isNew) {
            notice.setCreatedUserId(StringUtils.defaultIfBlank(notice.getCreatedUserId(), WarningNoticeContext.currentUserNo()));
            workNoticeDao.insertNotice(notice);
        } else {
            workNoticeDao.updateNotice(notice);
        }

        //调用保存文件逻辑
        warnNoticeService.saveAttachments(noticeId, BIZ_JOB, request.getAttachments(), now);

        rebuildOrgInfo(notice, recipients);
        return noticeId;
    }

    private List<String> normalizeSelectedForms(String selectedForm) {
        List<String> forms = Arrays.stream(selectedForm.split("[,;]"))
                .map(String::trim)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        if (forms.isEmpty()) {
            throw new BizException("200001", "填报表单项不能为空");
        }
        return forms;
    }

    private void validateNoticeForms(List<String> selectedForms) {
        // saveNotice事务内先锁定期、变更有效单元目录，再查机构同年度占用并写通知。
        // 不把整表内部章节自动提升为一级；共同锁随事务提交/回滚释放。
        // 301不要求有二级目录或新版频率；目录锁也覆盖301单独下发的并发场景。
        List<String> noticeCodes = indicatorDao.selectNoticeFormCodesForUpdate();
        if (CollectionUtils.isEmpty(noticeCodes)) {
            throw new BizException("200001", "填报指标目录未初始化，请先配置新版指标目录");
        }
        Set<String> allowedCodes = new HashSet<>(noticeCodes);
        allowedCodes.add(OTHER_FORM_CODE);
        List<String> invalidForms = selectedForms.stream()
                .filter(code -> !allowedCodes.contains(code))
                .collect(Collectors.toList());
        if (!invalidForms.isEmpty()) {
            throw new BizException("200001", "填报通知仅支持定期或变更的有效表单（六个一级整表、普通二级、无二级的一级及3010000其他），不接受整表内部章节或值字段，非法项："
                    + String.join(";", invalidForms));
        }
        for (String form : selectedForms) {
            String missing = REQUIRED_NOTICE_FORMS.getOrDefault(form, Collections.emptyList()).stream()
                    .filter(code -> !selectedForms.contains(code))
                    .map(DataReportCategoryConstants::categoryName)
                    .collect(Collectors.joining("、"));
            if (!missing.isEmpty()) {
                throw new BizException("200001", "选择" + categoryName(form) + "时，请同时勾选" + missing);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void urge(WorkNoticeUrgeRequest request) {
        requireNotice(request.getNoticeId());
        workNoticeDao.updateLastUrgeTime(request.getNoticeId(), normalizeOrgCodes(request.getOrgCodes()), LocalDateTime.now());
    }

    /**
     * 封板操作时更新通知表的状态为YFB
     * 新增多版本情况下，需获取最新版本号，并根据通知ID和版本号修改年度明细表中的状态为已封板
     **/
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void seal(WorkNoticeUrgeRequest request) {
        if (StringUtils.isBlank(request.getNoticeId())) {
            throw new BizException("200001", "参数异常");
        }
        int i = workNoticeDao.updateSealStatus(request.getNoticeId());
        if (i == 0) {
            throw new BizException("200001", "所选任务已封板，请勿重复操作!");
        }
        workNoticeDao.updateOrgSealStatus(request.getNoticeId());
        RegulatorAuditOrgRequest request1 = new RegulatorAuditOrgRequest();
        request1.setNoticeId(request.getNoticeId());
        indicatorDataService.regulatorBatchSeal(request1);
    }

    @Override
    public int updateAuditStatus(LocalDateTime now) {
        LocalDateTime executeTime = now == null ? LocalDateTime.now() : now;
        //查询已延期的报送通知的id
        List<String> noticeIds = workNoticeDao.selectExpiredNoticeId(executeTime);
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(noticeIds)) {
            return workNoticeDao.updateAuditStatus(noticeIds);
        }
        return 0;

    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public int closeExpiredNotices(LocalDateTime now) {
        LocalDateTime executeTime = now == null ? LocalDateTime.now() : now;
        return workNoticeDao.closeExpiredNotices(executeTime);
    }

    @Override
    public List<WorkNoticeListVo> queryInstitutionPage(WorkNoticeInstitutionPageRequest request) {
        if (request == null) {
            request = new WorkNoticeInstitutionPageRequest();
        }
        if (StringUtils.isBlank(request.getOrgCode())) {
            request.setOrgCode(WarningNoticeContext.currentOrgCode());
        }
        if (StringUtils.isBlank(request.getOrgCode())) {
            throw new BizException("200001", "机构代码不能为空");
        }
        normalizeKeyword(request);
        List<WorkNoticeListVo> workNoticeListVos = workNoticeDao.selectInstitutionPage(request);
        return workNoticeListVos;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WorkNoticeDetailVo institutionDetail(WorkNoticeDetailRequest request) {
        if (request == null || StringUtils.isBlank(request.getNoticeId())) {
            throw new BizException("200001", "通知ID不能为空");
        }
        String orgCode = StringUtils.defaultIfBlank(request.getOrgCode(), WarningNoticeContext.currentOrgCode());
        if (StringUtils.isBlank(orgCode)) {
            throw new BizException("200001", "机构代码不能为空");
        }
        //新增针对最新表单传入的虚拟id进行过滤
        if(request.getNoticeId().equals("LAST")){
            return null;
        }
        WorkNoticeInfo notice = requireNotice(request.getNoticeId());
        WorkNoticeOrgVo currentOrgInfo = workNoticeDao.selectOrgInfo(request.getNoticeId(), orgCode);
        if (currentOrgInfo == null) {
            throw new BizException("200001", "当前机构无权查看该通知");
        }
        LocalDateTime now = LocalDateTime.now();
        workNoticeDao.markRead(request.getNoticeId(), orgCode, now, now);
        currentOrgInfo = workNoticeDao.selectOrgInfo(request.getNoticeId(), orgCode);

        return buildDetail(notice, Collections.singletonList(currentOrgInfo));
    }

    private void rebuildOrgInfo(WorkNoticeInfo notice, List<WarningNoticeOrg> targetOrgs) {
        workNoticeDao.deleteOrgInfoByNoticeId(notice.getNoticeId());
        boolean reportNotice = NOTICE_TYPE_REPORT.equals(notice.getNoticeType());
        // 全市场仍只检索有统一社会信用代码的机构；显式选择保持原顺序和范围。
        List<WarningNoticeOrg> orgList = targetOrgs;
        Set<String> recipientCodes = Collections.emptySet();

        String auditStatus = reportNotice ? "NON_SUBMITTED" : null;//封板通知默认没有审批状态
        List<WorkNoticeOrgInfo> orgInfos = new ArrayList<>();
        for (WarningNoticeOrg org : orgList) {
            if (!reportNotice && !recipientCodes.contains(org.getOrgCode())) {
                continue;
            }
            WorkNoticeOrgInfo orgInfo = new WorkNoticeOrgInfo();
            orgInfo.setId(nextId(ID_NOTICE_ORG));
            orgInfo.setNoticeId(notice.getNoticeId());
            orgInfo.setOrgCode(org.getOrgCode());
            orgInfo.setAuditStatus(auditStatus);//初始化的时候默认为未提交
            orgInfo.setReportYear(notice.getReportYear());
            orgInfos.add(orgInfo);
        }
        if (CollectionUtils.isEmpty(orgInfos)) {
            return;
        }
        for (int fromIndex = 0; fromIndex < orgInfos.size(); fromIndex += ORG_INFO_BATCH_SIZE) {
            int toIndex = Math.min(fromIndex + ORG_INFO_BATCH_SIZE, orgInfos.size());
            workNoticeDao.insertOrgInfoBatch(orgInfos.subList(fromIndex, toIndex));
        }
    }

    private List<String> normalizeOrgCodes(List<String> orgCodes) {
        if (CollectionUtils.isEmpty(orgCodes)) {
            return new ArrayList<>();
        }
        Set<String> result = new LinkedHashSet<>();
        for (String orgCode : orgCodes) {
            String normalized = StringUtils.trimToNull(orgCode);
            if (normalized != null) {
                assertMaxLength(normalized, 8, "机构代码");
                result.add(normalized);
            }
        }
        return new ArrayList<>(result);
    }

    private WorkNoticeInfo requireNotice(String noticeId) {
        if (StringUtils.isBlank(noticeId)) {
            throw new BizException("200001", "通知ID不能为空");
        }
        WorkNoticeInfo notice = workNoticeDao.selectNoticeById(noticeId);
        if (notice == null) {
            throw new BizException("200001", "通知不存在");
        }
        return notice;
    }

    private void validateSaveRequest(WorkNoticeSaveRequest request) {
        if (request == null) {
            throw new BizException("200001", "通知参数不能为空");
        }
        normalizeReportPeriod(request);
        if (StringUtils.isBlank(request.getReportYear())) {
            throw new BizException("200001", "报送年度不能为空");
        }
        if (StringUtils.isBlank(request.getNoticeType())) {
            throw new BizException("200001", "通知类型不能为空");
        }
        if (StringUtils.isBlank(request.getTitle())) {
            throw new BizException("200001", "通知标题不能为空");
        }
        if (StringUtils.isBlank(request.getSelectedForm())) {
            throw new BizException("200001", "填报表单项不能为空");
        }
        if (request.getTargetOrgs() == null) {
            throw new BizException("200001", "下发机构列表不能为空，全市场下发请传空数组");
        }
        for (WarningNoticeOrg org : request.getTargetOrgs()) {
            if (org == null || StringUtils.isBlank(org.getOrgCode())) {
                throw new BizException("200001", "下发机构代码不能为空");
            }
        }
    }

    private void normalizeReportPeriod(WorkNoticeSaveRequest request) {
        String start = StringUtils.trimToNull(request.getStartMonth());
        String end = StringUtils.trimToNull(request.getEndMonth());
        if (start != null || end != null) {
            if (start == null || end == null || !start.matches("[0-9]{4}-[0-9]{2}")
                    || !end.matches("[0-9]{4}-[0-9]{2}")) {
                throw new BizException("200001", "开始月份和结束月份必须同时填写，格式为YYYY-MM");
            }
            try {
                YearMonth first = YearMonth.parse(start);
                YearMonth last = YearMonth.parse(end);
                if (first.getYear() < 1 || first.getYear() != last.getYear() || first.isAfter(last)) {
                    throw new BizException("200001", "报告期起止月份必须同年，且开始月份不能晚于结束月份");
                }
                request.setReportYear(start.substring(0, 4));
            } catch (DateTimeParseException ex) {
                throw new BizException("200001", "报告期月份无效，格式为YYYY-MM");
            }
        } else {
            String year = StringUtils.trimToNull(request.getReportYear());
            if (year == null || !year.matches("[0-9]{4}") || "0000".equals(year)) {
                throw new BizException("200001", "请选择有效的四位报送年度");
            }
            request.setReportYear(year);
        }
        request.setStartMonth(start);
        request.setEndMonth(end);
    }

    private void normalizeKeyword(WorkNoticePageRequest request) {
        if (request != null && StringUtils.isNotBlank(request.getKeyword())) {
            request.setKeyword("%" + StringUtils.trim(request.getKeyword()) + "%");
        }
    }

    private void normalizeKeyword(WorkNoticeInstitutionPageRequest request) {
        if (request != null && StringUtils.isNotBlank(request.getKeyword())) {
            request.setKeyword("%" + StringUtils.trim(request.getKeyword()) + "%");
        }
    }

    private String nextId(String idName) {
        return idGenerator.getId(idName);
    }

    private WorkNoticeDetailVo buildDetail(WorkNoticeInfo notice, List<WorkNoticeOrgVo> orgs) {
        List<WarnNoticeAttachmentVo> attachmentVos = warnNoticeService.selectAttachments(notice.getNoticeId(), BIZ_JOB);
        WorkNoticeDetailVo detail = new WorkNoticeDetailVo();
        detail.setNoticeId(notice.getNoticeId());
        detail.setTitle(notice.getTitle());
        detail.setStartTime(notice.getStartTime());
        detail.setDeadlineTime(notice.getDeadlineTime());
        detail.setReportYear(notice.getReportYear());
        detail.setStartMonth(notice.getStartMonth());
        detail.setEndMonth(notice.getEndMonth());
        detail.setSelectedForm(notice.getSelectedForm());
        detail.setNoticeType(notice.getNoticeType());
        detail.setContent(notice.getContent());
        detail.setNotice(notice);
        detail.setOrgs(orgs);
        detail.setNoticeAttachments(attachmentVos);
        return detail;
    }

    private void assertMaxLength(String value, int maxLength, String fieldName) {
        if (value != null && value.length() > maxLength) {
            throw new BizException("200001", fieldName + "不能超过" + maxLength + "个字符");
        }
    }
}
