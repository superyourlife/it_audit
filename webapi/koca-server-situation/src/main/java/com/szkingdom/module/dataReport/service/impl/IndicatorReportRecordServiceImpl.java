package com.szkingdom.module.dataReport.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.NullNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.koca.idgenerator.IdGenerator;
import com.szkingdom.module.dataReport.dao.IndicatorDataDao;
import com.szkingdom.module.dataReport.dao.IndicatorDao;
import com.szkingdom.module.dataReport.dao.IndicatorReportRecordDao;
import com.szkingdom.module.dataReport.dao.ReportImportDao;
import com.szkingdom.module.dataReport.dto.AnnualReportVersion;
import com.szkingdom.module.dataReport.dto.form.*;
import com.szkingdom.module.dataReport.model.AnnualIndicatorReportRecord;
import com.szkingdom.module.dataReport.model.RealtimeIndicatorReportRecord;
import com.szkingdom.module.dataReport.service.IndicatorDataService;
import com.szkingdom.module.dataReport.service.IndicatorReportRecordService;
import com.szkingdom.module.dataReport.util.DocUtil;
import com.szkingdom.module.dataReport.util.IndicatorReportExportConfigUtil;
import com.szkingdom.module.dataReport.util.IndicatorReportRecordConvertUtils;
import com.szkingdom.module.dataReport.util.CryptoAssessmentFormData;
import com.szkingdom.module.dataReport.util.LevelProtectionFormData;
import com.szkingdom.module.dataReport.validator.IndicatorValidatable;
import com.szkingdom.module.dataReport.vo.request.*;
import com.szkingdom.module.dataReport.vo.response.IndicatorInfoVo;
import com.szkingdom.module.dataReport.vo.response.ReportFormVo;
import com.szkingdom.module.dataReport.vo.response.ReportVersionVo;
import com.szkingdom.module.dataReport.vo.response.ReportImportPreview.Draft;
import com.szkingdom.module.ledger.service.LedgerAccessScopeService;
import com.szkingdom.module.warnNotice.dto.WarnNoticeAttachmentDto;
import com.szkingdom.module.warnNotice.service.WarnNoticeService;
import com.szkingdom.module.workNotice.dao.WorkNoticeDao;
import com.szkingdom.module.workNotice.model.WorkNoticeInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellReference;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.szkingdom.module.dataReport.constant.DataReportCategoryConstants.*;

/**
 * @author wenyiwu
 * @description: 指标报送记录实现类
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class IndicatorReportRecordServiceImpl implements IndicatorReportRecordService {


    private static final String UPDATE_FREQUENCY_REALTIME = "变更";
    private static final String UPDATE_FREQUENCY_ANNUAL = "定期";
    private static final Set<String> EDITABLE_REPORT_STATUSES = Set.of("NON_SUBMITTED", "REJECT", "OVERDUE");
    private static final String ONLY_READ_NO = "N";
    private static final String QUERY_TYPE_SAVE = "save";
    private static final String VALIDATE_TYPE_SAVE = "save";
    private static final String VALIDATE_TYPE_SUBMIT = "submit";
    private static final String ID_NOTICE = "TSGZ_NOTICE_INFO";
    private static final String REPORT_TEMPLATE_PATH = "template/dataReport/";
    private static final String ANNUAL_REPORT_TEMPLATE = "科技资产底数填报模板_表1-9.xlsx";
    private static final String REALTIME_REPORT_TEMPLATE = "科技资产底数填报模板_表2.3_表2.4_表4.3_表7_表10.2.xlsx";
    private static final String CHANGE_PLAN_TEMPLATE = "科技资产底数填报模板_表10.1_年度重大变更计划.xlsx";
    private static final String FULL_REPORT_TEMPLATE_ZIP = "科技资产底数填报模板_全量.zip";

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private IndicatorReportRecordDao indicatorReportRecordDao;

    @Autowired
    private IndicatorDataService indicatorDataService;

    @Autowired
    private WorkNoticeDao workNoticeDao;

    @Autowired
    private IndicatorDao indicatorDao;

    @Autowired
    private IndicatorDataDao indicatorDataDao;

    private final IdGenerator idGenerator;

    @Autowired
    private ReportImportDao reportImportDao;

    @Autowired
    private WarnNoticeService warnNoticeService;

    @Autowired
    private LedgerAccessScopeService ledgerAccessScopeService;

    @Override
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public String save(SaveVo vo) throws JsonProcessingException {
        OrgBasicInfoDTO ownerOrg = indicatorDataService.getOwnerOrg(null);
        String userOrgCode = ownerOrg.getOrgCode();
        if (StringUtils.isBlank(userOrgCode)) {
            throw new BizException("200001", "当前用户未配置机构，无法填报数据，请联系管理员");
        }
        if (vo.getData() == null || vo.getData().isNull() || !vo.getData().isContainerNode()) {
            throw new BizException("200001", "表单数据不能为空");
        }

        lockReportOrganization(userOrgCode);
        ReportTask task = resolveReportTask(ownerOrg, vo.getNoticeId(), null, vo.getTitle(), vo.getReportYear(), true);
        lockReportTask(task);
        if (task.noticeId() != null) {
            task = resolveReportTask(ownerOrg, task.noticeId(), task.versionType(), null, null, false);
        }
        requireWritable(task);

        String categoryCode = vo.getCategoryCode();
        vo.setData(normalizeForm(categoryCode, vo.getData()));
        //转换为对应的对象，触发每个对象的校验逻辑
        validateByCategoryCode(vo, ownerOrg.getOrgType());

        String data;
        if (CATEGORY_ORG_BASIC.equals(categoryCode)) {
            //补全机构基本信息的系统抓取数据
            data = fillOrgBasicInfoFromOwner(vo.getData(), ownerOrg);
        } else {
            data = vo.getData().toString();
        }
        if (!task.forms().contains(categoryCode)) {
            throw new BizException("200001", "当前任务无权编辑该表单");
        }
        List<WarnNoticeAttachmentDto> attachments = CATEGORY_CUSTOM_FORM.equals(categoryCode)
                ? objectMapper.readValue(data, new TypeReference<List<WarnNoticeAttachmentDto>>() {
        }) : null;
        ReportBase base = loadReportBase(task);
        writeDraft(task, base, Map.of(categoryCode, objectMapper.readTree(data)));
        if (attachments != null) {
            warnNoticeService.saveAttachments(task.noticeId(), "REPORT", attachments, LocalDateTime.now());
        }

        return "保存成功";
    }

    /** 单表保存和批量报送共用的条件字段清理。 */
    static JsonNode normalizeForm(String code, JsonNode data) {
        if (CATEGORY_LEVEL_PROTECTION.equals(code)) return LevelProtectionFormData.normalize(data);
        if (CATEGORY_CRYPTO_ASSESSMENT.equals(code)) return CryptoAssessmentFormData.normalize(data);
        if (CATEGORY_CYBER_DRILL.equals(code) && data instanceof ObjectNode drill
                && !CyberDrillDTO.requiresDrillDetails(drill.path("participated").textValue())) {
            drill.putArray("drillDetails");
        }
        return data;
    }

    private String nextId(String idName) {
        return idGenerator.getId(idName);
    }

    @Override
    public List<ReportVersionVo> getReportVersionList(String queryType) {
        List<ReportVersionVo> result = new ArrayList<>();
        if (!StringUtils.isBlank(queryType) && "fb".equals(queryType)) {
            return workNoticeDao.getReportList();
        }
        ReportVersionVo voLast = new ReportVersionVo();
        voLast.setNoticeId("LAST");
        voLast.setNoticeTitle("最新数据");
        result.add(voLast);
        ReportVersionVo vo = new ReportVersionVo();
        vo.setNoticeId(null);
        vo.setNoticeTitle("变更");
        result.add(vo);
        //查询通知id和通知标题,可编辑的版本除了已封版的版本外
        List<ReportVersionVo> reportVersionList = null;
        if ("edit".equals(queryType)) {
            //查询可报送的版本列表需要指定机构
            String orgCode = indicatorDataService.getOrgCodeByUserNo(null);
            reportVersionList = workNoticeDao.getReportVersionListByOrg(orgCode);
        } else if ("all".equals(queryType)) {
            reportVersionList = workNoticeDao.getReportVersionList(queryType);
        }
        if (CollectionUtils.isNotEmpty(reportVersionList)) {
            result.addAll(reportVersionList);
        }
        return result;
    }

    @Override
    public List<ReportFormVo> getReportFormList(ReportFormQuery query) {
        int realtimeFormCount = REALTIME_FORM_CODES.size();
        List<String> formCodes = new ArrayList<>(realtimeFormCount + ANNUAL_FORM_CODES.size());
        formCodes.addAll(REALTIME_FORM_CODES);
        formCodes.addAll(ANNUAL_FORM_CODES);
        if (formCodes.isEmpty()) {
            return Collections.emptyList();
        }

        Map<String, ReportFormVo> formInfoMap = CollectionUtils.emptyIfNull(
                        indicatorDao.selectFormInfoByCodes(formCodes))
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(ReportFormVo::getCategoryCode, form -> form, (first, duplicate) -> first));
        List<IndicatorInfoVo> indicatorList = new ArrayList<>(formCodes.size());
        for (int index = 0; index < formCodes.size(); index++) {
            String formCode = formCodes.get(index);
            ReportFormVo formInfo = formInfoMap.get(formCode);
            IndicatorInfoVo vo = new IndicatorInfoVo();
            vo.setIndicatorCode(formCode);
            vo.setUpdateFrequency(index < realtimeFormCount
                    ? UPDATE_FREQUENCY_REALTIME
                    : UPDATE_FREQUENCY_ANNUAL);
            vo.setIndicatorName(formInfo == null ? null : formInfo.getCategoryName());
            indicatorList.add(vo);
        }
        String noticeId = query == null ? null : query.getNoticeId();
        if ("LAST".equals(noticeId)) {
            //全量只读表单
            return indicatorList.stream().map(indicator -> {
                ReportFormVo reportFormVo = new ReportFormVo();
                reportFormVo.setCategoryCode(indicator.getIndicatorCode());
                reportFormVo.setCategoryName(indicator.getIndicatorName());
                reportFormVo.setIsShow("Y");

                return reportFormVo;
            }).toList();
        }

        OrgBasicInfoDTO ownerOrg = indicatorDataService.getOwnerOrg(null);

        if (StringUtils.isBlank(noticeId)) {
            //编辑页面是的实时表单
            return buildRealtimeReportFormList(indicatorList, ownerOrg);
        }
        //实时表单，新增实时报送的任务，通知id不为空
        //判断当前通知是否为下发的通知
        int noticeCount = workNoticeDao.countNoticeById(noticeId);
        if (noticeCount == 0) {
            List<ReportFormVo> forms = buildRealtimeReportFormList(indicatorList, ownerOrg);
            var realtime = indicatorReportRecordDao.selectOwnedRealtimeTask(ownerOrg.getOrgCode(), noticeId);
            if (realtime == null || !EDITABLE_REPORT_STATUSES.contains(StringUtils.defaultString(realtime.getAuditStatus()))) {
                forms.forEach(form -> form.setOnlyRead("Y"));
            }
            return forms;
        }

        String auditStatus = workNoticeDao.getAuditStatus(noticeId, ownerOrg.getOrgCode());
        Set<String> editableCodes = getNoticeSelectedFormCodes(noticeId);
        boolean waitingForRealtime = applicableForms(ownerOrg, editableCodes).stream().anyMatch(REALTIME_FORM_CODES::contains)
                && indicatorReportRecordDao.getRealtimeSubmittedCount(ownerOrg.getOrgCode()) > 0;
        if (!EDITABLE_REPORT_STATUSES.contains(StringUtils.defaultString(auditStatus))
                || waitingForRealtime) {
            // 待审核、已通过、已封版时全部只读，无需查询通知选中的表单。
            return indicatorList.stream().map(indicator -> {
                ReportFormVo reportFormVo = new ReportFormVo();
                reportFormVo.setCategoryCode(indicator.getIndicatorCode());
                reportFormVo.setCategoryName(indicator.getIndicatorName());
                if (editableCodes.contains(indicator.getIndicatorCode())) {
                    reportFormVo.setIsShow("Y");
                }
                return reportFormVo;
            }).toList();
        }


        return buildReportFormList(indicatorList, editableCodes, ownerOrg);
    }

    @Override
    public List<IndicatorInfoVo> getLatestIndicatorData(OwnerOrgRequest request) {
        String orgCode = request == null ? null : StringUtils.trimToNull(request.getOrgCode());
        String year = request == null ? null : request.getYear();
        if (StringUtils.isBlank(orgCode)) {
            orgCode = indicatorDataService.getOrgCodeByUserNo(null);
        }
        if (StringUtils.isBlank(orgCode)) {
            throw new BizException("200001", "机构代码不能为空");
        }

        // 实时表单查询实时记录表，年度表单查询年度记录表。
        List<IndicatorInfoVo> indicatorList = new ArrayList<>(
                CollectionUtils.emptyIfNull(indicatorReportRecordDao.selectRealtimeValue(orgCode, year)));
        List<IndicatorInfoVo> annualIndicatorList = new ArrayList<>(
                CollectionUtils.emptyIfNull(indicatorReportRecordDao.selectAnnualValue(orgCode, year)));
        IndicatorInfoVo orgBasicIndicator = annualIndicatorList.stream()
                .filter(Objects::nonNull)
                .filter(item -> CATEGORY_ORG_BASIC.equals(item.getIndicatorCode()))
                .findFirst()
                .orElse(null);
        if (orgBasicIndicator == null || StringUtils.isBlank(orgBasicIndicator.getIndicatorValue())) {
            OrgBasicInfoDTO ownerOrg = indicatorDataService.getOwnerOrg(orgCode);
            if (ownerOrg != null) {
                String orgBasicData = fillOrgBasicInfoFromOwner(NullNode.getInstance(), ownerOrg);
                if (orgBasicIndicator == null) {
                    orgBasicIndicator = new IndicatorInfoVo();
                    orgBasicIndicator.setIndicatorCode(CATEGORY_ORG_BASIC);
                    annualIndicatorList.add(0, orgBasicIndicator);
                }
                orgBasicIndicator.setIndicatorValue(orgBasicData);
            }
        }
        indicatorList.addAll(annualIndicatorList);

        List<String> formCodes = new ArrayList<>(REALTIME_FORM_CODES.size() + ANNUAL_FORM_CODES.size());
        formCodes.addAll(REALTIME_FORM_CODES);
        formCodes.addAll(ANNUAL_FORM_CODES);
        if (formCodes.isEmpty() || indicatorList.isEmpty()) {
            return indicatorList;
        }

        Map<String, ReportFormVo> formInfoMap = CollectionUtils.emptyIfNull(
                        indicatorDao.selectFormInfoByCodes(formCodes))
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(ReportFormVo::getCategoryCode, form -> form, (first, duplicate) -> first));
        for (IndicatorInfoVo indicator : indicatorList) {
            if (indicator == null) {
                continue;
            }
            ReportFormVo formInfo = formInfoMap.get(indicator.getIndicatorCode());
            indicator.setIndicatorName(formInfo == null ? null : formInfo.getCategoryName());
        }
        return indicatorList.stream().filter(Objects::nonNull).toList();
    }

    @Override
    public boolean needCreateRealtimeTask(String orgCode) {
        RealtimeIndicatorReportRecord record = indicatorReportRecordDao.selectLatestRealtimeAuditStatus(orgCode);
        return Objects.isNull(record) || StringUtils.isBlank(record.getAuditStatus()) || "PASS".equals(record.getAuditStatus());
    }

    /**
     * 按单个一级分类查询表单 JSON 数据。
     * <p>
     * 查询上下文和版本解析逻辑同时供下载入口复用，保证回显、详情和下载取数规则一致。
     *
     * @param query 单分类表单数据查询参数
     * @return 表单 JSON 数据，未查询到时返回空节点或空值
     * @throws Exception JSON 解析失败时抛出异常
     */
    @Override
    public JsonNode selectByCategoryCode(FormDataQuery query) throws Exception {
        String categoryCode = query.getCategoryCode();
        // 统一解析机构、通知、版本和查询类型，避免单字段查询与下载查询各自维护一套规则。
        FormDataRecordQueryContext context = buildFormDataRecordQueryContext(
                query.getOrgCode(),
                query.getNoticeId(),
                query.getVersion(),
                query.getQueryType()
        );
        // 回写机构代码，保持原方法对 query 的副作用兼容。
        query.setOrgCode(context.orgCode());
        return selectCategoryData(categoryCode, context, query.getYear());
    }

    /**
     * 按统一查询上下文读取单个表单，供详情查询和下载共用。
     *
     * @param categoryCode 一级分类代码
     * @param context      查询上下文
     * @return 表单 JSON 数据
     * @throws JsonProcessingException JSON 解析失败时抛出异常
     */
    private JsonNode selectCategoryData(String categoryCode, FormDataRecordQueryContext context)
            throws JsonProcessingException {
        return selectCategoryData(categoryCode, context, null);
    }

    private JsonNode selectCategoryData(String categoryCode, FormDataRecordQueryContext context, String year)
            throws JsonProcessingException {
        // 根据表单更新频率选择年度记录表或实时记录表。
        boolean isAnnual = isAnnualCategory(categoryCode);
        String tableName = recordTableName(isAnnual);
        String filedName = INDICATOR_CODE_COLUMN_MAP.get(categoryCode);
        if (isLatestApprovedSelect(context)) {
            if (StringUtils.isNotBlank(year)) {
                // 台账按年度查看时，沿用所属辖区限制，先校验再读取机构表单。
                var scope = ledgerAccessScopeService.currentScope();
                if (scope.isRegulatorBureau() && !indicatorReportRecordDao.existsLedgerRegion(
                        context.orgCode(), year.trim(), scope.getRegionName())) {
                    throw new BizException("200001", "无权查看该机构所选年度的数据");
                }
            }
            // 查看详情且未传版本时，沿用原逻辑查询已通过/已封版的最新单字段数据。
            String data = StringUtils.isBlank(year)
                    ? indicatorReportRecordDao.selectValue(context.orgCode(), filedName, tableName)
                    : indicatorReportRecordDao.selectValueByYear(context.orgCode(), filedName, tableName, year.trim());
            return buildCategoryDataNode(categoryCode, data, context.ownerOrg());
        }

        // 根据保存回显或详情查看场景，解析当前分类应该使用的记录版本。
        String version = resolveCategoryRecordVersion(context, categoryCode, tableName);
        if (StringUtils.isNotBlank(version)) {
            // 单分类查询只读取当前分类对应的表单字段。
            String formData = indicatorReportRecordDao.selectFormData(tableName, filedName, version, context.orgCode());
            return buildCategoryDataNode(categoryCode, formData, context.ownerOrg());
        }

        if (CATEGORY_ORG_BASIC.equals(categoryCode)) {
            return buildCategoryDataNode(categoryCode, null, context.ownerOrg());
        }

        return null;
    }

    private JsonNode buildCategoryDataNode(String categoryCode, String data, OrgBasicInfoDTO ownerOrg) throws JsonProcessingException {
        JsonNode jsonNode = StringUtils.isBlank(data)
                ? NullNode.getInstance()
                : objectMapper.readTree(data);
        if (!CATEGORY_ORG_BASIC.equals(categoryCode)) {
            return jsonNode;
        }
        //补全机构基本信息-系统自动抓取的数据
        String orgInfo = fillOrgBasicInfoFromOwner(jsonNode, ownerOrg);
        return StringUtils.isBlank(orgInfo)
                ? NullNode.getInstance()
                : objectMapper.readTree(orgInfo);
    }

    /**
     * 下载当前查询条件下的填报数据。
     * <p>
     * 实时入口只下载实时表单，通知入口只下载选中的表单，LAST 下载全部可导出表单的最新数据。
     *
     * @param query 下载查询参数
     * @return 按全量模板生成的填报数据工作簿
     * @throws Exception JSON 解析或 Excel 生成失败时抛出异常
     */
    @Override
    public DocUtil.DownloadFile downloadFormData(DownloadFormDataQuery query) throws Exception {
        return downloadFormData(query, null);
    }

    /** HTTP 入口已核对最新版本，额外限定可导出范围，并核对每张实际读取的快照。 */
    DocUtil.DownloadFile downloadFormData(DownloadFormDataQuery query, Collection<String> allowed) throws Exception {
        validateDownloadFormDataQuery(query);
        Map<String, String> formDataMap = new LinkedHashMap<>();
        String noticeId = query.getNoticeId();
        if ("LAST".equals(noticeId)) {
            OwnerOrgRequest request = new OwnerOrgRequest();
            request.setOrgCode(query.getOrgCode());
            request.setYear(query.getYear());
            for (IndicatorInfoVo indicator : getLatestIndicatorData(request)) {
                if (IndicatorReportExportConfigUtil.getCategoryExportConfig(indicator.getIndicatorCode()) != null) {
                    formDataMap.put(indicator.getIndicatorCode(), indicator.getIndicatorValue());
                }
            }
            OrgBasicInfoDTO ownerOrg = indicatorDataService.getOwnerOrg(StringUtils.trimToNull(query.getOrgCode()));
            return buildReportWorkbook(formDataMap, ownerOrg, StringUtils.trimToNull(query.getOrgCode()), query.getYear());
        }

        boolean useRealtimeFormCodes = StringUtils.isBlank(noticeId)
                || workNoticeDao.countNoticeById(noticeId) == 0;

        Set<String> formCodes = useRealtimeFormCodes
                ? new LinkedHashSet<>(REALTIME_FORM_CODES)
                : getNoticeSelectedFormCodes(noticeId);
        FormDataRecordQueryContext context = buildFormDataRecordQueryContext(
                query.getOrgCode(),
                noticeId,
                query.getVersion(),
                query.getQueryType()
        );
        AnnualIndicatorReportRecord annual = null;
        RealtimeIndicatorReportRecord realtime = null;
        if (allowed != null) {
            formCodes.retainAll(allowed);
            if (formCodes.isEmpty()) throw new BizException("200001", "当前任务没有可下载的表单");
            if (formCodes.stream().anyMatch(ANNUAL_FORM_CODES::contains)) {
                annual = indicatorReportRecordDao.getAnnualIndicatorByVersion(context.orgCode(), context.version());
                if (annual == null || !noticeId.equals(annual.getNoticeId())) {
                    throw new BizException("200001", "当前任务年度快照不完整");
                }
            }
            if (formCodes.stream().anyMatch(REALTIME_FORM_CODES::contains)) {
                realtime = indicatorReportRecordDao.getRealtimeIndicatorByVersion(context.orgCode(), context.version());
                if (realtime == null || !noticeId.equals(realtime.getNoticeId())) {
                    throw new BizException("200001", "当前任务实时快照不完整");
                }
            }
        }
        for (String categoryCode : IndicatorReportExportConfigUtil.getCategoryExportConfigMap().keySet()) {
            if (!formCodes.contains(categoryCode)) {
                continue;
            }
            // 与单表单查询共用版本解析和机构基本信息补全规则。
            JsonNode formData = allowed == null ? selectCategoryData(categoryCode, context)
                    : buildCategoryDataNode(categoryCode, IndicatorReportExportConfigUtil
                            .getCategoryExportConfig(categoryCode).readFormData(annual, realtime), context.ownerOrg());
            if (formData != null && !formData.isNull()) {
                formDataMap.put(categoryCode, formData.toString());
            }
        }
        return buildReportWorkbook(formDataMap, context.ownerOrg(), context.orgCode(),
                resolveDownloadReportYear(query, context, useRealtimeFormCodes));
    }

    /** 从通知或主动报送任务取得报告期，未指定任务时使用查询年度或所选实时版本的年度。 */
    private String resolveDownloadReportYear(DownloadFormDataQuery query, FormDataRecordQueryContext context,
                                             boolean realtime) {
        if (!realtime) {
            return StringUtils.defaultIfBlank(workNoticeDao.selectReportYearByNoticeId(context.noticeId()),
                    query.getYear());
        }
        RealtimeIndicatorReportRecord record = null;
        if (StringUtils.isNotBlank(context.noticeId())) {
            record = indicatorReportRecordDao.selectOwnedRealtimeTask(context.orgCode(), context.noticeId());
        } else if (StringUtils.isNotBlank(context.version())) {
            record = indicatorReportRecordDao.getRealtimeIndicatorByVersion(context.orgCode(), context.version());
        }
        return record == null ? query.getYear() : StringUtils.defaultIfBlank(record.getReportYear(), query.getYear());
    }

    /** 批量加载目标机构适用的字典，并将已筛选的表单写入下载工作簿。 */
    private DocUtil.DownloadFile buildReportWorkbook(Map<String, String> formData, OrgBasicInfoDTO ownerOrg,
                                                     String orgCode, String year) throws IOException {
        Set<String> codes = ReportImportSheets.dictionaryCodes(formData.keySet());
        String ownerCode = ownerOrg == null ? orgCode : StringUtils.defaultIfBlank(ownerOrg.getOrgCode(), orgCode);
        var dictionary = new ReportImportSheets.Dictionary(codes.isEmpty() ? List.of()
                : CollectionUtils.emptyIfNull(indicatorDataDao.selectImportDictionaries(ownerCode, codes)));
        return ReportRecordWorkbook.build(formData, ownerOrg == null ? null : ownerOrg.getOrgFullName(),
                year, objectMapper, dictionary);
    }

    /**
     * 校验下载查询参数。
     *
     * @param query 下载查询参数
     */
    private void validateDownloadFormDataQuery(DownloadFormDataQuery query) {
        if (query == null) {
            throw new BizException("200001", "下载参数不能为空");
        }
        // queryType 决定版本解析规则，因此下载时必传。
        if (StringUtils.isBlank(query.getQueryType())) {
            throw new BizException("200001", "查询类型不能为空");
        }
    }

    /**
     * 构建表单记录查询上下文。
     *
     * @param orgCode   请求机构代码，机构端可为空
     * @param noticeId  通知 id，空值表示实时更新入口
     * @param version   记录版本号
     * @param queryType 查询类型
     * @return 统一后的查询上下文
     */
    private FormDataRecordQueryContext buildFormDataRecordQueryContext(
            String orgCode,
            String noticeId,
            String version,
            String queryType
    ) {
        // orgCode 为空时，沿用现有逻辑通过当前登录用户解析所属机构。
        OrgBasicInfoDTO ownerOrg = indicatorDataService.getOwnerOrg(orgCode);
        String resolvedOrgCode = StringUtils.defaultIfBlank(
                orgCode,
                ownerOrg == null ? null : ownerOrg.getOrgCode()
        );
        // realTimeQuery 表示入口版本属于实时更新，后续用于跨表查关联版本。
        return new FormDataRecordQueryContext(
                resolvedOrgCode,
                noticeId,
                version,
                queryType,
                QUERY_TYPE_SAVE.equals(queryType),
                StringUtils.isBlank(noticeId),
                ownerOrg
        );
    }

    /**
     * 判断是否为“详情查看且未传版本”的最新已审核数据查询。
     *
     * @param context 查询上下文
     * @return true 表示需要查询已通过/已封版的最新记录
     */
    private boolean isLatestApprovedSelect(FormDataRecordQueryContext context) {
        return !context.save() && StringUtils.isBlank(context.version());
    }

    /**
     * 判断一级分类是否属于年度更新表单。
     *
     * @param categoryCode 一级分类代码
     * @return true 表示年度更新表单
     */
    private boolean isAnnualCategory(String categoryCode) {
        // 分类更新频率统一依据常量中的表单分组判断。
        return categoryCode != null && ANNUAL_FORM_CODES.contains(categoryCode);
    }

    /**
     * 根据记录类型获取报送记录表名。
     *
     * @param annual true 表示年度记录表，false 表示实时记录表
     * @return 数据库表名
     */
    private String recordTableName(boolean annual) {
        return annual
                ? "TSGZ_ANNUAL_INDICATOR_REPORT_RECORD"
                : "TSGZ_REALTIME_INDICATOR_REPORT_RECORD";
    }

    /**
     * 解析单分类查询应该读取的记录版本。
     *
     * @param context      查询上下文
     * @param categoryCode 一级分类代码
     * @param tableName    当前分类所在记录表名
     * @return 可读取的记录版本
     */
    private String resolveCategoryRecordVersion(
            FormDataRecordQueryContext context,
            String categoryCode,
            String tableName
    ) {
        if (StringUtils.isNotBlank(context.version())) {
            return context.version();
        }
        String filedName = INDICATOR_CODE_COLUMN_MAP.get(categoryCode);
        if (StringUtils.isNotBlank(context.noticeId())) {
            if ("LAST".equals(context.noticeId())) {
                return indicatorReportRecordDao.selectMaxVersionByFormCode(tableName, filedName, context.orgCode());
            }
            //下发通知表单保存回显时，先查询通知下最新的版本
            String version = indicatorReportRecordDao.selectMaxVersionByNoticeId(tableName, context.orgCode(), context.noticeId());
            if (StringUtils.isNotBlank(version)) {
                return version;
            }
        } else {
            /*
               通知id为空的实时表单，查询最新的审批状态：
               待提交、待审核、已驳回、已延期，返回这个版本号
               已通过、封版，没有数据底座，重新开始填写
             */
            if (REALTIME_FORM_CODES.contains(categoryCode)) {
                RealtimeIndicatorReportRecord record = indicatorReportRecordDao.selectLatestRealtimeAuditStatus(context.orgCode());
                if (Objects.isNull(record) || StringUtils.isBlank(record.getAuditStatus())
                        || "PASS".equals(record.getAuditStatus()) || "SEALED".equals(record.getAuditStatus())) {
                    return null;
                } else {
                    return record.getReportVersion();

                }
            }
        }
        //未打过快照-查询最新的已通过、封版的版本
        return indicatorReportRecordDao.selectMaxVersionByFormCode(tableName, filedName, context.orgCode());
    }


    /**
     * 表单记录查询上下文。
     *
     * @param orgCode       已解析机构代码
     * @param noticeId      通知 id，空值表示实时入口
     * @param version       请求版本号
     * @param queryType     查询类型
     * @param save          是否为保存回显
     * @param realTimeQuery 请求入口是否为实时入口
     * @param ownerOrg      机构主数据
     */
    private record FormDataRecordQueryContext(
            String orgCode,
            String noticeId,
            String version,
            String queryType,
            boolean save,
            boolean realTimeQuery,
            OrgBasicInfoDTO ownerOrg
    ) {
    }

    @Override
    public List<String> getReportData(RecordDataQuery query) {
        // 只读表单无需继续查询关联数据。
        if (isReportFormReadOnly(query)) {
            return Collections.emptyList();
        }
        if (CATEGORY_CHANGE_PLAN.equals(query.getCategoryCode()) && StringUtils.isBlank(query.getNoticeId())) {
            return Collections.emptyList();
        }

        String queryType = query.getQueryType();
        String userOrgCode = indicatorDataService.getOrgCodeByUserNo(null);
        if ("CERNO".equals(queryType)) {
            return getCertificateNumbers(userOrgCode);
        }
        boolean isSystem = "SYSTEM".equals(queryType);
        ReportConfig config = buildReportConfig(queryType, isSystem);
        String version = resolveReportDataVersion(query, userOrgCode, config);
        // 无版本和无表单数据使用相同的兜底规则，避免重复判断。
        String formData = StringUtils.isBlank(version) ? null : indicatorReportRecordDao.selectFormData(
                config.tableName(), INDICATOR_CODE_COLUMN_MAP.get(config.categoryCode()), version, userOrgCode);
        if (StringUtils.isBlank(formData)) {
            if ("LEVEL3".equals(queryType)) {
                return Collections.emptyList();
            }
            if ("CLOUD".equals(queryType)) {
                return List.of("无");
            }
            throw new BizException("200001", config.message());
        }

        if ("CLOUD".equals(queryType)) {
            return getCloudPlatformNames(formData);
        }
        if ("LEVEL3".equals(queryType)) {
            return getLevelProtectionSystemInfo(formData, queryType);
        }

        return isSystem
                ? getImportantSystemNames(formData)
                : getComputerRoomNames(formData, config.message(), queryType);
    }

    private List<String> getCertificateNumbers(String orgCode) {
        String formData = indicatorReportRecordDao.selectLatestLevelProtectionData(orgCode, CATEGORY_LEVEL_PROTECTION);
        return getLevelProtectionSystemInfo(formData, "CERNO");
    }

    /**
     * 判断当前表单是否只读，复用表单列表的权限规则。
     */
    private boolean isReportFormReadOnly(RecordDataQuery query) {
        ReportFormQuery reportFormQuery = new ReportFormQuery();
        reportFormQuery.setNoticeId(query.getNoticeId());
        return CollectionUtils.emptyIfNull(getReportFormList(reportFormQuery)).stream()
                .filter(Objects::nonNull)
                .filter(form -> Objects.equals(query.getCategoryCode(), form.getCategoryCode()))
                .findFirst()
                .map(form -> "Y".equals(form.getOnlyRead()))
                .orElse(false);
    }

    /**
     * 按当前表单的关联规则解析版本：重大变更计划取同一通知，等保取含重要系统数据的通知，其他取最新版本。
     */
    private String resolveReportDataVersion(RecordDataQuery query, String orgCode, ReportConfig config) {
        /*
         *重要信息系统（年度） 查 机房名称（实时） 最新版本
         * 网络安全等级保护（实时） 查 重要信息系统（年度）系统名称 最新版本（包含此表单的有数据最新的版本）(取消)
         * 重大变更计划（年度） 查  重要信息系统（年度）系统名称 同一通知下最新的版本 （取消）
         *
         * 新增 商用密码应用安全评估（实时） 查 网络安全等级保护（实时）等保三级系统名称
         */
        if (CATEGORY_CHANGE_PLAN.equals(query.getCategoryCode())) {
            return indicatorReportRecordDao.selectMaxVersionByNoticeId(recordTableName(true), orgCode, query.getNoticeId());
        }
        if (CATEGORY_LEVEL_PROTECTION.equals(query.getCategoryCode())) {
            List<String> noticeIds = workNoticeDao.getNoticeIdByForm(orgCode, CATEGORY_IMPORTANT_SYSTEM);
            if (CollectionUtils.isEmpty(noticeIds)) {
                throw new BizException("200001", "未下发重要信息系统 表单的通知任务，重要信息系统待完善");
            }
            return indicatorReportRecordDao.selectMaxVersionByNoticeIds(orgCode, noticeIds);
        }
        return indicatorReportRecordDao.selecAllMaxVersion(orgCode, config.tableName());
    }

    /**
     * 提取非空、去重的云平台名称，保留填报顺序并补充“无”选项。
     */
    private List<String> getCloudPlatformNames(String formData) {
        List<CloudPlatformInfo> platforms = parseFormDataList(
                formData,
                new TypeReference<List<CloudPlatformInfo>>() {
                },
                "网络资源和基础设施信息-云平台数据解析失败"
        );
        Set<String> cloudNames = new LinkedHashSet<>();
        for (CloudPlatformInfo platform : CollectionUtils.emptyIfNull(platforms)) {
            if (platform != null && StringUtils.isNotBlank(platform.getCloudName())) {
                cloudNames.add(platform.getCloudName());
            }
        }
        cloudNames.add("无");
        return new ArrayList<>(cloudNames);
    }


    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public String orgSubmit(OrgSubmitVo vo) {
        OrgBasicInfoDTO ownerOrg = indicatorDataService.getOwnerOrg(null);
        String orgCode = ownerOrg.getOrgCode();
        String orgType = ownerOrg.getOrgType();
        lockReportOrganization(orgCode);
        //不存在通知id和版本号都为空的数据
        String noticeId = vo.getNoticeId();
        int noticeCount = workNoticeDao.countNoticeById(noticeId);
        String taskId = noticeId;
        if (StringUtils.isBlank(taskId)) {
            var realtimeTask = indicatorReportRecordDao.selectLatestRealtimeNoticeAndTitle(orgCode, null);
            taskId = realtimeTask == null ? null : realtimeTask.getNoticeId();
        }
        lockReportTask(orgCode, taskId, noticeCount > 0);
        if (StringUtils.isNotBlank(vo.getVersion())) {
            String annualVersion = noticeCount > 0
                    ? indicatorReportRecordDao.selectReportVersionByNoticeId(recordTableName(true), orgCode, taskId) : null;
            String realtimeVersion = taskId == null ? null
                    : indicatorReportRecordDao.selectReportVersionByNoticeId(recordTableName(false), orgCode, taskId);
            String current = Stream.of(annualVersion, realtimeVersion).filter(Objects::nonNull)
                    .max(Comparator.naturalOrder()).orElse(null);
            if (!vo.getVersion().equals(current)) {
                throw new BizException("200001", "草稿版本已变化，请重新加载后提交");
            }
        }
        // 仅实时更新或混合任务中包含实时表单时，才需要校验待审核记录。
        boolean containsRealtimeForm = noticeCount == 0
                || applicableForms(ownerOrg, getNoticeSelectedFormCodes(noticeId)).stream().anyMatch(REALTIME_FORM_CODES::contains);
        if (containsRealtimeForm
                && indicatorReportRecordDao.getRealtimeSubmittedCount(orgCode) >= 1) {
            throw new BizException("200001", "变更表单与通知下发的实时表单合计只能有一条待审核记录，请先完成审核后再提交");
        }

        //下发的任务表单
        if (noticeCount > 0) {
            //通知机构表更新审批状态
            workNoticeDao.updateAuditStatusByNoticeId(noticeId, orgCode);
            WorkNoticeInfo workNoticeInfo = workNoticeDao.selectNoticeById(noticeId);
            List<String> formCodeList = new ArrayList<>(applicableForms(
                    ownerOrg, getNoticeSelectedFormCodes(noticeId)));
            if (StringUtils.isBlank(vo.getVersion())) {
                //表单的版本号为空，查询 已通过/已封版状态的版本，年度倒序、版本号倒序 当作提交数据 因为是已通过的数据就不用再审批了
                String versionAnnual = indicatorReportRecordDao.selectMaxVersionByStatus(orgCode, recordTableName(true));
                String versionRealTime = indicatorReportRecordDao.selectMaxVersionByStatus(orgCode, recordTableName(false));
                if (StringUtils.isBlank(versionAnnual) && StringUtils.isBlank(versionRealTime)) {
                    //找不到数据，提示将表单项补充完整
                    List<String> formNames = indicatorDao.selectFormInfoByCodes(formCodeList)
                            .stream().map(ReportFormVo::getCategoryName).toList();
                    throw new BizException("200001", "请将表单项：" + formNames + "补充完整");
                } else {
                    String newVersion = nextReportVersion(orgCode);
                    if (StringUtils.isNotBlank(versionAnnual)) {
                        //保存快照数据到年度表单记录表
                        indicatorReportRecordDao.saveSnapshotAnnualIndicator
                                (orgCode, newVersion, noticeId, workNoticeInfo.getReportYear(), versionAnnual);
                    }
                    if (StringUtils.isNotBlank(versionRealTime)) {
                        //保存快照数据到实时表单记录表
                        indicatorReportRecordDao.saveSnapshotRealIndicator
                                (orgCode, newVersion, noticeId, workNoticeInfo.getReportYear(), versionRealTime);
                    }
                    return "提交审核成功";
                }
            } else {
                AnnualIndicatorReportRecord annualIndicator = indicatorReportRecordDao.
                        getAnnualIndicatorByVersion(orgCode, vo.getVersion());

                RealtimeIndicatorReportRecord realtimeIndicator = indicatorReportRecordDao.getRealtimeIndicatorByVersion
                        (orgCode, vo.getVersion());
                validateAnnualIndicatorSubmitData(annualIndicator, realtimeIndicator, formCodeList, orgType);

                //年度表单记录表修改为待审核 SUBMITTED
                indicatorReportRecordDao.updateAuditStatus(recordTableName(true), orgCode, vo.getVersion(), "SUBMITTED");

                //实时表单记录表修改为待审核 SUBMITTED
                indicatorReportRecordDao.updateAuditStatus(recordTableName(false), orgCode, vo.getVersion(), "SUBMITTED");

            }

        } else {
            //实时更新的表单，有数据的表单才触发校验
            RealtimeIndicatorReportRecord realtimeIndicator = indicatorReportRecordDao.
                    getRealtimeIndicatorByVersion(orgCode, vo.getVersion());
            validateRealtimeIndicatorSubmitData(realtimeIndicator, orgType);
            //实时表单记录表修改为待审核 SUBMITTED
            indicatorReportRecordDao.updateAuditStatus(recordTableName(false), orgCode, vo.getVersion(), "SUBMITTED");
        }

        return "提交审核成功";
    }

    private ReportConfig buildReportConfig(String queryType, boolean isSystem) {
        if ("LEVEL3".equals(queryType)) {
            return new ReportConfig(
                    recordTableName(true),
                    CATEGORY_LEVEL_PROTECTION,
                    "网络安全等级保护信息表单-等保三级及以上的系统信息未完善"
            );
        }
        if ("CLOUD".equals(queryType)) {
            return new ReportConfig(
                    recordTableName(true),
                    CATEGORY_CLOUD_PLATFORM,
                    "网络资源和基础设施信息-云平台信息未完善"
            );
        }
        if (isSystem) {
            return new ReportConfig(
                    recordTableName(true),
                    CATEGORY_IMPORTANT_SYSTEM,
                    "重要信息系统未完善"
            );
        }

        return new ReportConfig(
                recordTableName(true),
                CATEGORY_COMPUTER_ROOM,

                "承载重要信息系统的机房信息未完善"
        );
    }

    /**
     * 从等保表单中提取信息。
     *
     * @param formData  等保表单 JSON 字符串
     * @param queryType CERNO-等级保护备案证书编号，LEVEL3-等保三级系统名称
     * @return 证书编号或三级及以上系统名称，无匹配数据时返回空列表
     * @throws BizException 表单 JSON 解析失败时抛出异常
     */
    private List<String> getLevelProtectionSystemInfo(String formData, String queryType) {
        if (StringUtils.isBlank(formData)) {
            return List.of();
        }

        LevelProtectionDTO protection = parseFormDataObject(
                formData,
                LevelProtectionDTO.class,
                "网络安全等级保护数据解析失败"
        );
        if (protection == null) {
            return List.of();
        }
        if ("LEVEL3".equals(queryType)) {

            // 暂存数据可能包含空明细，筛选后按原有名称值去重。
            return CollectionUtils.emptyIfNull(protection.getLevelProtectionSystems()).stream()
                    .filter(Objects::nonNull)
                    .filter(system -> LEVEL3_LIST.contains(system.getClassificationLevel()))
                    .map(LevelProtectionSystemInfo::getFiledSystemName)
                    .filter(StringUtils::isNotBlank)
                    .distinct()
                    .collect(Collectors.toList());
        }
        return CollectionUtils.emptyIfNull(protection.getLevelProtectionSystems()).stream()
                .filter(Objects::nonNull)
                .map(system -> StringUtils.trimToEmpty(system.getFilingCertificateNo()))
                .filter(number -> !number.isEmpty() && !"无".equals(number))
                .distinct()
                .toList();
    }

    /**
     * 表单数据转换为 List<ImportantSystemInfo> 并获取系统名称
     *
     * @param formData 表单数据
     * @return 系统名称
     */
    private List<String> getImportantSystemNames(String formData) {
        return parseImportantSystems(formData).stream()
                .map(ImportantSystemInfo::getName)
                .filter(StringUtils::isNotBlank)
                .toList();
    }

    private List<ImportantSystemInfo> parseImportantSystems(String formData) {
        List<ImportantSystemInfo> systems = parseFormDataList(
                formData, new TypeReference<List<ImportantSystemInfo>>() {
                }, "重要信息系统数据解析失败");
        return systems == null ? List.of() : systems;
    }

    /**
     * 表单数据转换为 List<ComputerRoomDTO> 并获取机房名称
     *
     * @param formData 表单数据
     * @param message  提示信息
     * @return 机房名称
     */
    private List<String> getComputerRoomNames(String formData, String message, String queryType) {
        // 数据库中取出的 formData 是 JSON 字符串，需要按 JSON 文本反序列化。
        List<ComputerRoomDTO> rooms = parseFormDataList(
                formData,
                new TypeReference<List<ComputerRoomDTO>>() {
                },
                "机房数据解析失败"
        );

        List<String> roomNames = rooms.stream()
                .map(ComputerRoomDTO::getRoomName)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(roomNames)) {
            throw new BizException("200001", message);
        }
        if ("TCZB".equals(queryType) || "DYZB".equals(queryType)) {
            //同城在被和异地灾备机房可以选择无
            roomNames.add("无");
        }


        return roomNames;
    }


    private record ReportConfig(
            String tableName,
            String categoryCode,
            String message
    ) {
    }


    private List<ReportFormVo> buildRealtimeReportFormList(List<IndicatorInfoVo> indicatorList, OrgBasicInfoDTO ownerOrg) {

        int count = indicatorReportRecordDao.getRealtimeSubmittedCount(ownerOrg.getOrgCode());
        List<ReportFormVo> forms = buildReportFormList(indicatorList, Set.copyOf(REALTIME_FORM_CODES), ownerOrg);
        if (count > 0) forms.forEach(form -> form.setOnlyRead("Y"));
        return forms;
    }

    /**
     * {@inheritDoc}
     * 根据实际选中的业务表单组合年度、重大变更计划与主动报送模板。
     */
    @Override
    public DocUtil.DownloadFile downloadReportTemplate(DownloadReportTemplateQuery query) {
        String noticeId = query.getNoticeId();
        String versionType = query.getVersionType();
        OrgBasicInfoDTO ownerOrg = indicatorDataService.getOwnerOrg(null);
        String reportYear = StringUtils.isBlank(noticeId)
                ? null : workNoticeDao.selectReportYearByNoticeId(noticeId);
        if (StringUtils.isBlank(noticeId) || "REALTIME".equals(versionType)) {
            return readReportTemplate(REALTIME_REPORT_TEMPLATE, ownerOrg, null);
        }

        Set<String> formCodes = getNoticeSelectedFormCodes(noticeId);
        List<String> templateFileNames = new ArrayList<>(3);
        if (formCodes.stream().anyMatch(code -> !Set.of(CATEGORY_CHANGE_PLAN, CATEGORY_CHANGE_RECORD,
                CATEGORY_CUSTOM_FORM).contains(code) && INDICATOR_CODE_COLUMN_MAP.containsKey(code))) {
            templateFileNames.add(ANNUAL_REPORT_TEMPLATE);
        }
        if (formCodes.contains(CATEGORY_CHANGE_PLAN)) {
            templateFileNames.add(CHANGE_PLAN_TEMPLATE);
        }
        if (formCodes.contains(CATEGORY_CHANGE_RECORD)) {
            templateFileNames.add(REALTIME_REPORT_TEMPLATE);
        }

        if (templateFileNames.isEmpty()) {
            throw new BizException("200001", "当前任务无 Excel 填报模板");
        }
        List<DocUtil.DownloadFile> templateFiles = templateFileNames.stream()
                .map(fileName -> readReportTemplate(fileName, ownerOrg, reportYear))
                .collect(Collectors.toList());
        if (templateFiles.size() == 1) {
            return templateFiles.get(0);
        }
        return DocUtil.buildZipDownloadFile(FULL_REPORT_TEMPLATE_ZIP, templateFiles);
    }

    /**
     * 从类路径读取模板文件，按模板类型填充机构和报告期信息后返回下载内容。
     *
     * @param fileName   模板文件名
     * @param ownerOrg   当前用户所属机构
     * @param reportYear 通知对应的报送年度
     * @return 包含模板文件名及字节内容的下载对象
     * @throws BizException 模板文件读写失败时抛出
     */
    private DocUtil.DownloadFile readReportTemplate(String fileName, OrgBasicInfoDTO ownerOrg, String reportYear) {
        ClassPathResource resource = new ClassPathResource(REPORT_TEMPLATE_PATH + fileName);
        try (InputStream inputStream = resource.getInputStream();
             Workbook workbook = new XSSFWorkbook(inputStream);
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            fillReportTemplate(workbook, fileName, ownerOrg, reportYear);
            prepareCryptoAssessmentTemplate(workbook);
            ReportImportSheets.removeStorageLocationDefault(workbook);
            workbook.write(outputStream);
            return new DocUtil.DownloadFile(fileName, outputStream.toByteArray());
        } catch (IOException e) {
            log.error("读取或写入填报模板失败，文件名：{}", fileName, e);
            throw new BizException("200001", "读取填报模板失败");
        }
    }

    /** 清理模板表 5.2 的按行关联公式，并提示填报人按表 5.1 中的系统名称填写。 */
    private void prepareCryptoAssessmentTemplate(Workbook workbook) {
        Sheet sheet = workbook.getSheet(ReportImportSheets.CRYPTO.name());
        if (sheet == null) return;
        for (Row row : sheet) {
            Cell cell = row.getCell(0);
            if (row.getRowNum() + 1 >= ReportImportSheets.CRYPTO.firstRow() && cell != null
                    && cell.getCellTypeEnum() == CellType.FORMULA) {
                cell.setCellType(CellType.BLANK);
            }
        }
        Sheet instructions = workbook.getSheet("填报说明");
        if (instructions != null) {
            instructions.createRow(instructions.getLastRowNum() + 1).createCell(0).setCellValue(
                    "表5.2 A列请逐项填写表5.1中全部三级及以上系统的实际备案名称，两表可分别排序。");
        }
    }

    /**
     * 按模板约定写入机构名称、机构基本信息和报送年度。
     *
     * @param workbook   模板工作簿
     * @param fileName   模板文件名
     * @param ownerOrg   当前用户所属机构
     * @param reportYear 通知对应的报送年度
     */
    private void fillReportTemplate(Workbook workbook, String fileName, OrgBasicInfoDTO ownerOrg, String reportYear) {
        setCellValue(workbook, 0, "B1", ownerOrg.getOrgFullName());
        if (ANNUAL_REPORT_TEMPLATE.equals(fileName)) {
            setCellValue(workbook, 0, "D1", reportYear);
            setCellValue(workbook, 1, "A3", ownerOrg.getOrgFullName());
            setCellValue(workbook, 1, "B3", ownerOrg.getOrgShortName());
            setCellValue(workbook, 1, "C3", ownerOrg.getUnifiedSocialCreditCode());
            setCellValue(workbook, 1, "D3", ownerOrg.getOrgType());
            setCellValue(workbook, 1, "E3", ownerOrg.getEstablishmentDate());
            setCellValue(workbook, 1, "F3", ownerOrg.getRegisteredCapital());
            setCellValue(workbook, 1, "G3", ownerOrg.getRegionName());
        } else if (CHANGE_PLAN_TEMPLATE.equals(fileName)) {
            setCellValue(workbook, 0, "D1", reportYear);
        }
    }

    /**
     * 写入指定 sheet 的单元格，单元格不存在时创建。
     *
     * @param workbook    模板工作簿
     * @param sheetIndex  sheet 下标，从 0 开始
     * @param cellAddress 单元格地址，例如 B1
     * @param value       写入值，空值按空字符串处理
     */
    private void setCellValue(Workbook workbook, int sheetIndex, String cellAddress, String value) {
        Sheet sheet = workbook.getSheetAt(sheetIndex);
        CellReference cellReference = new CellReference(cellAddress);
        Row row = sheet.getRow(cellReference.getRow());
        if (row == null) {
            row = sheet.createRow(cellReference.getRow());
        }
        Cell cell = row.getCell(cellReference.getCol());
        if (cell == null) {
            cell = row.createCell(cellReference.getCol());
        }
        cell.setCellValue(StringUtils.defaultString(value));
    }

    private Set<String> getNoticeSelectedFormCodes(String noticeId) {
        WorkNoticeInfo workNoticeInfo = workNoticeDao.selectNoticeById(noticeId);
        if (Objects.isNull(workNoticeInfo) || StringUtils.isBlank(workNoticeInfo.getSelectedForm())) {
            return Collections.emptySet();
        }

        String[] selectedForms = StringUtils.split(workNoticeInfo.getSelectedForm(), ';');
        if (selectedForms == null || selectedForms.length == 0) {
            return Collections.emptySet();
        }

        Set<String> selectedFormCodes = new HashSet<>(selectedForms.length);
        for (String selectedForm : selectedForms) {
            String code = StringUtils.trimToNull(selectedForm);
            if (code != null) {
                selectedFormCodes.add(code);
            }
        }
        return selectedFormCodes;
    }

    private List<ReportFormVo> buildReportFormList(List<IndicatorInfoVo> indicatorList,
                                                   Set<String> editableCodes, OrgBasicInfoDTO ownerOrg) {
        List<ReportFormVo> reportFormVoList = new ArrayList<>(indicatorList.size());
        for (IndicatorInfoVo indicator : indicatorList) {
            ReportFormVo vo = new ReportFormVo();
            vo.setCategoryCode(indicator.getIndicatorCode());
            vo.setCategoryName(indicator.getIndicatorName());

            if (editableCodes.contains(indicator.getIndicatorCode())) {
                vo.setIsShow("Y");
                if (isApplicable(ownerOrg, indicator.getIndicatorCode())) vo.setOnlyRead(ONLY_READ_NO);
            }

            reportFormVoList.add(vo);
        }
        return reportFormVoList;
    }

    /** 在线保存和导入确认共用的任务信息，包含编辑范围及是否需要写入实时快照。 */
    record ReportTask(String orgCode, String noticeId, String versionType, String title, String year,
                      String status, Set<String> forms, boolean realtimeSnapshot) {
        /** 判断任务是否为年度下发任务，混合任务仍按年度任务处理。 */
        boolean annual() {
            return "NOTICE".equals(versionType);
        }
    }

    /** 合并前的各表单内容及版本来源，供草稿写入和确认前复核。 */
    record ReportBase(String annualVersion, String realtimeVersion, Map<String, JsonNode> forms,
                      Map<String, String> sourceVersions) {
        /** 取任务最新快照版本。混合任务的两张快照可能存在历史版本差异。 */
        String currentVersion() {
            if (annualVersion == null) return realtimeVersion;
            if (realtimeVersion == null) return annualVersion;
            return annualVersion.compareTo(realtimeVersion) >= 0 ? annualVersion : realtimeVersion;
        }
    }

    /** 按登录机构解析年度任务、已有主动报送任务或待创建任务。首次主动报送同时校验标题与报送年度。 */
    ReportTask resolveReportTask(OrgBasicInfoDTO org, String requestedId, String versionType,
                                 String title, String year, boolean checkNewTask) {
        String orgCode = org.getOrgCode();
        if (StringUtils.isBlank(orgCode)) {
            throw new BizException("200001", "当前用户未配置机构，无法填报数据，请联系管理员");
        }
        String noticeId = StringUtils.trimToNull(requestedId);
        if ("LAST".equals(noticeId) || (noticeId == null && "NOTICE".equals(versionType))) {
            throw new BizException("200001", "请选择可编辑的报送任务");
        }

        WorkNoticeInfo notice = noticeId == null ? null : workNoticeDao.selectNoticeById(noticeId);
        if (notice != null) {
            String status = workNoticeDao.getAuditStatus(noticeId, orgCode);
            if (status == null || (versionType != null && !"NOTICE".equals(versionType))) {
                throw new BizException("200001", "当前机构无权编辑该任务");
            }
            Set<String> selected = getNoticeSelectedFormCodes(noticeId);
            Set<String> forms = applicableForms(org, selected);
            return new ReportTask(orgCode, noticeId, "NOTICE", null, notice.getReportYear(), status,
                    forms, forms.stream().anyMatch(REALTIME_FORM_CODES::contains));
        }
        if (versionType != null && !"REALTIME".equals(versionType)) {
            throw new BizException("200001", "报送任务类型不正确");
        }

        Set<String> forms = applicableForms(org, REALTIME_FORM_CODES);
        if (noticeId == null && needCreateRealtimeTask(orgCode)) {
            title = StringUtils.trimToNull(title);
            if (title == null || title.length() > 64 || year == null || !year.matches("[0-9]{4}")) {
                throw new BizException("200001", "请填写任务标题（最多64字）和四位报送年度");
            }
            if (indicatorReportRecordDao.countRealtimeTaskByTitle(orgCode, year, title) > 0) {
                throw new BizException("200001", "同一年度下任务标题不能重复");
            }
            return new ReportTask(orgCode, null, "REALTIME", title, year, "NON_SUBMITTED", forms, true);
        }
        if (noticeId == null) {
            if (checkNewTask && (StringUtils.isNotBlank(title) || StringUtils.isNotBlank(year))) {
                throw new BizException("200001", "主动报送任务已变化，请重新加载后操作");
            }
            RealtimeIndicatorReportRecord latest = indicatorReportRecordDao.selectLatestRealtimeNoticeAndTitle(orgCode, null);
            noticeId = latest == null ? null : latest.getNoticeId();
        }

        RealtimeIndicatorReportRecord record = noticeId == null ? null : indicatorReportRecordDao.selectOwnedRealtimeTask(orgCode, noticeId);
        if (record == null) {
            throw new BizException("200001", "当前机构无权编辑该任务");
        }
        return new ReportTask(orgCode, noticeId, "REALTIME", record.getTitle(), record.getReportYear(),
                record.getAuditStatus(), forms, true);
    }

    /** 从候选表单中筛选适用于当前机构的编码，并固定其顺序供批次复核。 */
    private Set<String> applicableForms(OrgBasicInfoDTO org, Collection<String> codes) {
        return codes.stream().filter(code -> isApplicable(org, code))
                .collect(Collectors.toCollection(TreeSet::new));
    }

    /** 根据关基身份和机构类型判断业务表单是否适用。 */
    boolean isApplicable(OrgBasicInfoDTO org, String code) {
        return switch (code) {
            case CATEGORY_CHANGE_PLAN, CATEGORY_CHANGE_RECORD -> "核心机构".equals(org.getOrgTypeParent());
            case CATEGORY_CRITICAL_ASSESSMENT -> "Y".equals(org.getIsCiUnit());
            default -> INDICATOR_CODE_COLUMN_MAP.containsKey(code);
        };
    }

    /** 检查任务是否允许编辑。涉及实时快照时同时检查机构是否已有待审核记录。 */
    void requireWritable(ReportTask task) {
        if (!EDITABLE_REPORT_STATUSES.contains(StringUtils.defaultString(task.status()))) {
            throw new BizException("200001", "当前任务状态不允许编辑");
        }
        if (task.realtimeSnapshot() && indicatorReportRecordDao.getRealtimeSubmittedCount(task.orgCode()) > 0) {
            throw new BizException("200001", "本机构已有实时表单待审核，请先完成审核");
        }
    }

    /** 先获取机构行锁，串行处理实时任务状态变更和新建操作。 */
    void lockReportOrganization(String orgCode) {
        if (StringUtils.isBlank(orgCode) || reportImportDao.lockOrganization(orgCode) == null) {
            throw new BizException("200001", "当前用户未配置机构，无法填报数据，请联系管理员");
        }
    }

    /** 在已持有机构锁的事务内，锁定当前任务对应的记录。 */
    void lockReportTask(ReportTask task) {
        lockReportTask(task.orgCode(), task.noticeId(), task.annual());
    }

    /** 按任务类型锁定年度任务或已有主动报送任务。新建任务沿用机构锁。 */
    void lockReportTask(String orgCode, String noticeId, boolean annual) {
        if (StringUtils.isBlank(noticeId)) return;
        String locked = annual ? reportImportDao.lockNoticeTask(orgCode, noticeId)
                : reportImportDao.lockRealtimeTask(orgCode, noticeId);
        if (locked == null) {
            throw new BizException("200001", "当前机构无权编辑该任务");
        }
    }

    /** 读取当前任务的年度和实时快照。年度任务首次保存时，按表单从已审核历史中取底稿并保留来源版本。 */
    ReportBase loadReportBase(ReportTask task) throws JsonProcessingException {
        Map<String, JsonNode> forms = new LinkedHashMap<>();
        Map<String, String> sources = new TreeMap<>();
        String annualVersion = task.annual() ? indicatorReportRecordDao.selectReportVersionByNoticeId(
                recordTableName(true), task.orgCode(), task.noticeId()) : null;
        String realtimeVersion = task.noticeId() == null ? null : indicatorReportRecordDao.selectReportVersionByNoticeId(
                recordTableName(false), task.orgCode(), task.noticeId());
        if (task.annual()) {
            if (annualVersion == null) {
                readHistory(indicatorReportRecordDao.selectAnnualValue(task.orgCode(), null), forms, sources);
            } else {
                var annual = indicatorReportRecordDao.getAnnualIndicatorByVersion(task.orgCode(), annualVersion);
                readSnapshot(IndicatorReportRecordConvertUtils.extractAnnualFormData(annual, null), forms, sources);
            }
        }
        if (realtimeVersion != null) {
            var realtime = indicatorReportRecordDao.getRealtimeIndicatorByVersion(task.orgCode(), realtimeVersion);
            readSnapshot(IndicatorReportRecordConvertUtils.extractRealtimeFormData(realtime), forms, sources);
        } else if (task.annual()) {
            readHistory(indicatorReportRecordDao.selectRealtimeValue(task.orgCode(), null), forms, sources);
        }
        return new ReportBase(annualVersion, realtimeVersion, forms, sources);
    }

    /** 装载逐表选出的历史值和来源版本，显式保存的空清单也作为底稿。 */
    private void readHistory(List<IndicatorInfoVo> history, Map<String, JsonNode> forms, Map<String, String> sources)
            throws JsonProcessingException {
        for (IndicatorInfoVo value : CollectionUtils.emptyIfNull(history)) {
            forms.put(value.getIndicatorCode(), objectMapper.readTree(value.getIndicatorValue()));
            if (value.getReportVersion() != null) sources.put(value.getIndicatorCode(), value.getReportVersion());
        }
    }

    /** 将当前任务快照展开为按表单编码组织的数据，并记录对应版本。 */
    private void readSnapshot(List<IndicatorReportRecordConvertUtils.RecordFormData> snapshot,
                              Map<String, JsonNode> forms, Map<String, String> sources) throws JsonProcessingException {
        for (var value : snapshot) {
            forms.put(value.categoryCode(), objectMapper.readTree(value.value()));
            sources.put(value.categoryCode(), value.reportVersion());
        }
    }

    /** 以变更表单覆盖底稿并保存新草稿。混合年度任务的两张快照共用一个新版本。 */
    Draft writeDraft(ReportTask task, ReportBase base, Map<String, JsonNode> changes) throws JsonProcessingException {
        Map<String, JsonNode> data = new LinkedHashMap<>(base.forms());
        data.putAll(changes);
        List<IndicatorInfoVo> values = data.entrySet().stream().map(entry -> IndicatorInfoVo.builder()
                .indicatorCode(entry.getKey()).indicatorValue(entry.getValue().toString()).build()).toList();
        String noticeId = task.noticeId() == null ? nextId(ID_NOTICE) : task.noticeId();
        String version = nextReportVersion(task.orgCode());
        if (task.annual()) {
            var annual = IndicatorReportRecordConvertUtils.convertToAnnualIndicator(values);
            annual.setNoticeId(noticeId);
            annual.setOrgCode(task.orgCode());
            annual.setReportVersion(version);
            annual.setReportYear(task.year());
            annual.setAuditStatus("NON_SUBMITTED");
            annual.setRealTimeVersion(task.realtimeSnapshot() ? version
                    : indicatorReportRecordDao.selectMaxVersion(task.orgCode(), null, "realTime"));
            indicatorReportRecordDao.saveAnnualIndicator(annual);
        }
        if (task.realtimeSnapshot()) {
            var realtime = IndicatorReportRecordConvertUtils.convertToRealtimeIndicator(values);
            realtime.setNoticeId(noticeId);
            realtime.setTitle(task.title());
            realtime.setOrgCode(task.orgCode());
            realtime.setReportVersion(version);
            realtime.setReportYear(task.year());
            realtime.setAuditStatus("NON_SUBMITTED");
            if (!task.annual()) {
                List<AnnualReportVersion> annual = indicatorReportRecordDao.selectMergeVersion(task.orgCode(), null);
                if (CollectionUtils.isNotEmpty(annual))
                    realtime.setAnnualVersion(objectMapper.writeValueAsString(annual));
            }
            indicatorReportRecordDao.saveRealtimeIndicator(realtime);
        }
        return new Draft(noticeId, version);
    }

    /** 在机构锁保护下生成高于已有快照的时间戳版本，避免同一毫秒内产生重复版本。 */
    private String nextReportVersion(String orgCode) {
        long version = System.currentTimeMillis();
        for (boolean annual : List.of(true, false)) {
            String current = indicatorReportRecordDao.selectReportVersionByNoticeId(recordTableName(annual), orgCode, null);
            if (current != null && current.matches("[0-9]{1,16}")) {
                version = Math.max(version, Long.parseLong(current) + 1);
            }
        }
        return Long.toString(version);
    }

    /**
     * 用当前登录机构信息补齐机构基本信息中由机构主数据提供的字段。
     *
     * @param data     填报的机构基本信息表单数据
     * @param ownerOrg 当前登录用户所属机构信息
     */
    String fillOrgBasicInfoFromOwner(JsonNode data, OrgBasicInfoDTO ownerOrg) {
        //填报的表单数据只需要，是否有科技子公司、合并填报机构名称
        OrgBasicInfoDTO value = objectMapper.convertValue(data, OrgBasicInfoDTO.class);
        if (Objects.nonNull(value)) {
            ownerOrg = objectMapper.convertValue(ownerOrg, OrgBasicInfoDTO.class);
            ownerOrg.setHaveSub(value.getHaveSub());
            ownerOrg.setCompanyName(value.getCompanyName());
        }
        return objectMapper.valueToTree(ownerOrg).toString();
    }

    /**
     * 根据一级分类代码，校验表单的数据格式
     *
     * @param vo      前端传入参数
     * @param orgType 机构类型
     */
    private void validateByCategoryCode(SaveVo vo, String orgType) {
        switch (vo.getCategoryCode()) {
            case CATEGORY_ORG_BASIC:
                validateSingle(vo, OrgBasicInfoDTO.class, orgType);
                break;
            case CATEGORY_STAFF_INPUT:
                validateSingle(vo, StaffInput.class, null);
                break;
            case CATEGORY_IT_GOV_COMMITTEE:
                validateSingle(vo, ItGovCommittee.class, null);
                break;
            case CATEGORY_IT_LEADER:
                validateSingle(vo, ItLeaderInfo.class, null);
                break;
            case CATEGORY_IT_DEPARTMENT:
                validateList(vo, new TypeReference<List<DepartmentDutyInfo>>() {
                }, null);
                break;
            case CATEGORY_CAPITAL_INVESTMENT:
                validateSingle(vo, CapitalInvestmentDTO.class, orgType);
                break;
            case CATEGORY_IMPORTANT_SYSTEM:
                validateImportantSystem(vo, orgType);
                break;
            case CATEGORY_COMPUTER_ROOM:
                validateList(vo, new TypeReference<List<ComputerRoomDTO>>() {
                }, orgType);
                break;
            case CATEGORY_CLOUD_PLATFORM:
                validateList(vo, new TypeReference<List<CloudPlatformInfo>>() {
                }, null);
                break;
            case CATEGORY_INTERNET_RESOURCE:
                validateSingle(vo, InternetResourceInfoDTO.class, orgType);
                break;
            case CATEGORY_NETWORK_DEVICE:
                validateList(vo, new TypeReference<List<NetDeviceInfo>>() {
                }, null);
                break;
            case CATEGORY_NETWORK_SECURITY:
                validateSingle(vo, NetworkSecurityProtectionInfo.class, null);
                break;
            case CATEGORY_WEBSITE:
                validateList(vo, new TypeReference<List<WebsiteDTO>>() {
                }, orgType);
                break;
            case CATEGORY_AI_MODEL:
                validateList(vo, new TypeReference<List<AiModelInfo>>() {
                }, orgType);
                break;
            case CATEGORY_IMPORTANT_DATA:
                validateList(vo, new TypeReference<List<ImportantDataInfo>>() {
                }, orgType);
                break;
            case CATEGORY_LEVEL_PROTECTION:
                validateSingle(vo, LevelProtectionDTO.class, null);
                break;
            case CATEGORY_CRYPTO_ASSESSMENT:
                validateList(vo, new TypeReference<List<CryptoAssessmentDTO>>() {
                }, null);
                break;
            case CATEGORY_CRITICAL_ASSESSMENT:
                validateList(vo, new TypeReference<List<CriticalAssessmentDTO>>() {
                }, null);
                break;
            case CATEGORY_CYBER_DRILL:
                validateSingle(vo, CyberDrillDTO.class, null);
                break;
            case CATEGORY_RISK_AUDIT:
                validateList(vo, new TypeReference<List<RiskAuditDTO>>() {
                }, null);
                break;
            case CATEGORY_CHANGE_PLAN:
                validateList(vo, new TypeReference<List<ChangePlanDTO>>() {
                }, null);
                break;
            case CATEGORY_CHANGE_RECORD:
                validateList(vo, new TypeReference<List<ChangeRecordDTO>>() {
                }, null);
                break;
            case CATEGORY_CUSTOM_FORM:
                validateOther(vo);
                break;
            default:
                break;
        }
    }


    private void validateOther(SaveVo vo) {
        validateOther(vo.getData());
    }

    private void validateOther(JsonNode data) {
        if (data == null || data.isNull()) {
            throw new BizException("200001", "请选择要上传的文件");
        }
        //自定义表单，文件上传，文件对象
        List<WarnNoticeAttachmentDto> fileInfos = objectMapper.convertValue(
                data,
                new TypeReference<List<WarnNoticeAttachmentDto>>() {
                }
        );
        if (CollectionUtils.isEmpty(fileInfos)) {
            throw new BizException("200001", "请选择要上传的文件");
        }
    }

    private <T> void validateSingle(SaveVo vo, Class<T> valueType, String orgType) {
        T target = objectMapper.convertValue(vo.getData(), valueType);
        validateObject(target, VALIDATE_TYPE_SAVE, orgType);
    }

    private <T> void validateList(SaveVo vo, TypeReference<List<T>> typeReference, String orgType) {
        List<T> list = objectMapper.convertValue(vo.getData(), typeReference);
        validateList(list, VALIDATE_TYPE_SAVE, orgType);
    }

    private void validateImportantSystem(SaveVo vo, String orgType) {
        List<ImportantSystemInfo> list = objectMapper.convertValue(vo.getData(),
                new TypeReference<List<ImportantSystemInfo>>() {
                });
        validateList(list, VALIDATE_TYPE_SAVE, orgType);
        validateImportantSystemNameUnique(list);
    }


    private void validateObject(Object target, String type, String orgType) {
        if (target instanceof IndicatorValidatable validatable) {
            validatable.validate(type, orgType);
        }
    }

    private <T> void validateList(List<T> list, String type, String orgType) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }

        for (int i = 0; i < list.size(); i++) {
            T item = list.get(i);
            if (!(item instanceof IndicatorValidatable validatable)) {
                continue;
            }

            try {
                validatable.validate(type, orgType);
            } catch (BizException e) {
                throw new BizException("200001", "第" + (i + 1) + "条：" + e.getMessage());
            }
        }
    }

    private void validateImportantSystemNameUnique(List<ImportantSystemInfo> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }

        Set<String> names = new LinkedHashSet<>();
        for (ImportantSystemInfo item : list) {
            if (item == null || StringUtils.isBlank(item.getName())) {
                continue;
            }

            String name = item.getName().trim();
            if (!names.add(name)) {
                throw new BizException("200001", "系统名称不能重复" + name);
            }
        }
    }


    private void validateAnnualIndicatorSubmitData(
            AnnualIndicatorReportRecord annualIndicator,
            RealtimeIndicatorReportRecord realtimeIndicator,
            List<String> formCodeList,
            String orgType
    ) {
        if ((annualIndicator == null && realtimeIndicator == null) || CollectionUtils.isEmpty(formCodeList)) {
            return;
        }

        for (String formCode : formCodeList) {
            String categoryCode = StringUtils.trimToNull(formCode);
            if (StringUtils.isBlank(categoryCode)) {
                continue;
            }
            String fieldValue;
            if (REALTIME_FORM_CODES.contains(categoryCode)) {
                fieldValue = readRecordFieldValue(realtimeIndicator, categoryCode);
            } else if (ANNUAL_FORM_CODES.contains(categoryCode)) {
                fieldValue = readRecordFieldValue(annualIndicator, categoryCode);
            } else {
                continue;
            }
            if (StringUtils.isBlank(fieldValue)) {
                continue;
            }
            validateCategoryRecord(categoryCode, fieldValue, orgType);
        }
    }

    private void validateRealtimeIndicatorSubmitData(
            RealtimeIndicatorReportRecord realtimeIndicator,
            String orgType
    ) {
        if (realtimeIndicator == null) {
            return;
        }

        validateCategoryIfNotBlank(CATEGORY_IT_LEADER, realtimeIndicator.getItExecutive(), orgType);
        validateCategoryIfNotBlank(CATEGORY_IT_DEPARTMENT, realtimeIndicator.getItDeptInfo(), orgType);
        validateCategoryIfNotBlank(CATEGORY_INTERNET_RESOURCE, realtimeIndicator.getInternetRes(), orgType);
        validateCategoryIfNotBlank(CATEGORY_WEBSITE, realtimeIndicator.getWebsite(), orgType);
        validateCategoryIfNotBlank(CATEGORY_CHANGE_RECORD, realtimeIndicator.getSystemChange(), orgType);
    }

    private void validateCategoryIfNotBlank(
            String categoryCode,
            String fieldValue,
            String orgType
    ) {
        if (StringUtils.isBlank(fieldValue)) {
            return;
        }
        validateCategoryRecord(categoryCode, fieldValue, orgType);
    }

    /** 按表单类型执行提交校验，空表单跳过。机构基本信息仅按填报字段判定是否为空。 */
    void validateCategoryRecord(
            String categoryCode,
            String fieldValue,
            String orgType
    ) {
        try {
            JsonNode content = parseJsonNode(fieldValue);
            if (CATEGORY_ORG_BASIC.equals(categoryCode)) {
                if (content == null || (!hasBusinessValue(content.get("haveSub"))
                        && !hasBusinessValue(content.get("companyName")))) return;
            } else if (!hasBusinessValue(content)) {
                return;
            }
            switch (categoryCode) {
                case CATEGORY_IMPORTANT_SYSTEM:
                    List<ImportantSystemInfo> systems = parseImportantSystems(fieldValue);
                    validateList(systems, VALIDATE_TYPE_SUBMIT, orgType);
                    validateImportantSystemNameUnique(systems);
                    break;
                case CATEGORY_ORG_BASIC:
                    validateObject(parseOrgBasicInfo(fieldValue), VALIDATE_TYPE_SUBMIT, orgType);
                    break;
                case CATEGORY_STAFF_INPUT:
                    validateObject(parseObject(fieldValue, StaffInput.class), VALIDATE_TYPE_SUBMIT, null);
                    break;
                case CATEGORY_IT_GOV_COMMITTEE:
                    validateObject(parseObject(fieldValue, ItGovCommittee.class), VALIDATE_TYPE_SUBMIT, null);
                    break;
                case CATEGORY_IT_LEADER:
                    validateObject(parseObject(fieldValue, ItLeaderInfo.class), VALIDATE_TYPE_SUBMIT, null);
                    break;
                case CATEGORY_IT_DEPARTMENT:
                    validateList(parseList(fieldValue, new TypeReference<List<DepartmentDutyInfo>>() {
                    }), VALIDATE_TYPE_SUBMIT, null);
                    break;
                case CATEGORY_CAPITAL_INVESTMENT:
                    validateObject(parseObject(fieldValue, CapitalInvestmentDTO.class), VALIDATE_TYPE_SUBMIT, orgType);
                    break;
                case CATEGORY_COMPUTER_ROOM:
                    validateList(parseList(fieldValue, new TypeReference<List<ComputerRoomDTO>>() {
                    }), VALIDATE_TYPE_SUBMIT, orgType);
                    break;
                case CATEGORY_CLOUD_PLATFORM:
                    validateList(parseList(fieldValue, new TypeReference<List<CloudPlatformInfo>>() {
                    }), VALIDATE_TYPE_SUBMIT, null);
                    break;
                case CATEGORY_INTERNET_RESOURCE:
                    validateObject(parseObject(fieldValue, InternetResourceInfoDTO.class),
                            VALIDATE_TYPE_SUBMIT, orgType);
                    break;
                case CATEGORY_NETWORK_DEVICE:
                    validateList(parseList(fieldValue, new TypeReference<List<NetDeviceInfo>>() {
                    }), VALIDATE_TYPE_SUBMIT, null);
                    break;
                case CATEGORY_NETWORK_SECURITY:
                    validateObject(parseObject(fieldValue, NetworkSecurityProtectionInfo.class), VALIDATE_TYPE_SUBMIT, null);
                    break;
                case CATEGORY_WEBSITE:
                    validateList(parseList(fieldValue, new TypeReference<List<WebsiteDTO>>() {
                    }), VALIDATE_TYPE_SUBMIT, orgType);
                    break;
                case CATEGORY_AI_MODEL:
                    validateList(parseList(fieldValue, new TypeReference<List<AiModelInfo>>() {
                    }), VALIDATE_TYPE_SUBMIT, orgType);
                    break;
                case CATEGORY_IMPORTANT_DATA:
                    validateList(parseList(fieldValue, new TypeReference<List<ImportantDataInfo>>() {
                    }), VALIDATE_TYPE_SUBMIT, orgType);
                    break;
                case CATEGORY_LEVEL_PROTECTION:
                    JsonNode protection = LevelProtectionFormData.normalize(parseJsonNode(fieldValue));
                    validateObject(objectMapper.convertValue(protection, LevelProtectionDTO.class),
                            VALIDATE_TYPE_SUBMIT, null);
                    break;
                case CATEGORY_CRYPTO_ASSESSMENT:
                    validateList(parseList(fieldValue, new TypeReference<List<CryptoAssessmentDTO>>() {
                    }), VALIDATE_TYPE_SUBMIT, null);
                    break;
                case CATEGORY_CRITICAL_ASSESSMENT:
                    validateList(parseList(fieldValue, new TypeReference<List<CriticalAssessmentDTO>>() {
                    }), VALIDATE_TYPE_SUBMIT, null);
                    break;
                case CATEGORY_CYBER_DRILL:
                    validateObject(parseObject(fieldValue, CyberDrillDTO.class), VALIDATE_TYPE_SUBMIT, null);
                    break;
                case CATEGORY_RISK_AUDIT:
                    validateList(parseList(fieldValue, new TypeReference<List<RiskAuditDTO>>() {
                    }), VALIDATE_TYPE_SUBMIT, null);
                    break;
                case CATEGORY_CHANGE_PLAN:
                    validateList(parseList(fieldValue, new TypeReference<List<ChangePlanDTO>>() {
                    }), VALIDATE_TYPE_SUBMIT, null);
                    break;
                case CATEGORY_CHANGE_RECORD:
                    validateList(parseList(fieldValue, new TypeReference<List<ChangeRecordDTO>>() {
                    }), VALIDATE_TYPE_SUBMIT, null);
                    break;
                case CATEGORY_CUSTOM_FORM:
                    if (StringUtils.isNotBlank(fieldValue)) {
                        // 自定义表单提交校验仅要求有文件即可，审核阶段沿用 save 逻辑
                        validateOther(parseJsonNode(fieldValue));
                    }
                    break;
                default:
                    break;
            }
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            throw new BizException("200001", "表单" + categoryCode + "校验失败");
        }
    }

    /** 递归判断 JSON 是否含填报内容，空容器和空白文本不算业务数据。 */
    private boolean hasBusinessValue(JsonNode value) {
        if (value == null || value.isNull()) return false;
        if (value.isTextual()) return !value.textValue().isBlank();
        if (!value.isContainerNode()) return true;
        for (JsonNode child : value) {
            if (hasBusinessValue(child)) return true;
        }
        return false;
    }

    private String readRecordFieldValue(Object record, String categoryCode) {
        String columnName = INDICATOR_CODE_COLUMN_MAP.get(categoryCode);
        if (record == null || StringUtils.isBlank(columnName)) {
            return null;
        }

        String fieldName = toJavaFieldName(columnName);
        if (StringUtils.isBlank(fieldName)) {
            return null;
        }
        try {
            Field field = record.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            Object value = field.get(record);
            return value == null ? null : String.valueOf(value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            return null;
        }
    }

    private String toJavaFieldName(String columnName) {
        if (StringUtils.isBlank(columnName)) {
            return null;
        }

        StringBuilder builder = new StringBuilder(columnName.length());
        boolean upperNext = false;
        for (char ch : columnName.toCharArray()) {
            if (ch == '_') {
                upperNext = true;
                continue;
            }
            if (builder.isEmpty()) {
                builder.append(Character.toLowerCase(ch));
                upperNext = false;
                continue;
            }
            builder.append(upperNext ? Character.toUpperCase(ch) : Character.toLowerCase(ch));
            upperNext = false;
        }
        return builder.toString();
    }


    /**
     * 将数据库中的 JSON 字符串解析为指定列表。
     *
     * @param formData      表单 JSON 字符串
     * @param typeReference 带泛型的列表类型
     * @param errorMessage  解析失败提示
     * @return 目标对象列表
     */
    private <T> List<T> parseFormDataList(
            String formData,
            TypeReference<List<T>> typeReference,
            String errorMessage
    ) {
        try {
            // formData 已经是 JSON 文本，不能使用 convertValue 当作对象转换。
            return objectMapper.readValue(formData, typeReference);
        } catch (JsonProcessingException e) {
            throw new BizException("200001", errorMessage);
        }
    }

    /**
     * 将数据库中的 JSON 字符串解析为指定单对象。
     *
     * @param formData     表单 JSON 字符串
     * @param type         目标对象类型
     * @param errorMessage 解析失败提示
     * @param <T>          目标对象泛型
     * @return 目标对象，JSON 为 null 时返回 null
     */
    private <T> T parseFormDataObject(String formData, Class<T> type, String errorMessage) {
        try {
            return objectMapper.readValue(formData, type);
        } catch (JsonProcessingException e) {
            throw new BizException("200001", errorMessage);
        }
    }

    private <T> T parseObject(String value, Class<T> type) throws JsonProcessingException {
        return objectMapper.readValue(value, type);
    }

    private OrgBasicInfoDTO parseOrgBasicInfo(String value) throws JsonProcessingException {
        return objectMapper.readValue(value, OrgBasicInfoDTO.class);
    }

    private JsonNode parseJsonNode(String value) throws JsonProcessingException {
        return objectMapper.readTree(value);
    }

    private <T> List<T> parseList(String value, TypeReference<List<T>> typeReference) throws JsonProcessingException {
        return objectMapper.readValue(value, typeReference);
    }
}
