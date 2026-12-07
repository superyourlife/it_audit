package com.szkingdom.module.dataReport.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.NullNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.koca.idgenerator.IdGenerator;
import com.szkingdom.module.dataReport.dao.IndicatorDao;
import com.szkingdom.module.dataReport.dao.IndicatorReportRecordDao;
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
import com.szkingdom.module.dataReport.util.InternetResourceFormData;
import com.szkingdom.module.dataReport.util.LevelProtectionFormData;
import com.szkingdom.module.dataReport.validator.IndicatorValidatable;
import com.szkingdom.module.dataReport.vo.request.*;
import com.szkingdom.module.dataReport.vo.response.IndicatorInfoVo;
import com.szkingdom.module.dataReport.vo.response.ReportFormVo;
import com.szkingdom.module.dataReport.vo.response.ReportVersionVo;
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
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellReference;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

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


    private final IdGenerator idGenerator;

    @Autowired
    private IndicatorReportRecordDownloadHelper downloadHelper;

    @Autowired
    private WarnNoticeService warnNoticeService;

    @Autowired
    private LedgerAccessScopeService ledgerAccessScopeService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String save(SaveVo vo) throws JsonProcessingException {
        OrgBasicInfoDTO ownerOrg = indicatorDataService.getOwnerOrg(null);
        String userOrgCode = ownerOrg.getOrgCode();
        if (StringUtils.isBlank(userOrgCode)) {
            throw new BizException("200001", "当前用户未配置机构，无法填报数据，请联系管理员");
        }
        if (vo.getData().isEmpty()) {
            throw new BizException("200001", "表单数据不能为空");
        }

        if (StringUtils.isNotBlank(vo.getReportYear()) && StringUtils.isNotBlank(vo.getTitle())) {
            int duplicateTitleCount = indicatorReportRecordDao.countRealtimeTaskByTitle(
                    userOrgCode, vo.getReportYear(), vo.getTitle());
            if (duplicateTitleCount > 0) {
                throw new BizException("200001", "同一年度下任务标题不能重复");
            }
        }

        String categoryCode = vo.getCategoryCode();
        if (CATEGORY_INTERNET_RESOURCE.equals(categoryCode)) {
            vo.setData(InternetResourceFormData.normalize(vo.getData()));
        } else if (CATEGORY_LEVEL_PROTECTION.equals(categoryCode)) {
            vo.setData(LevelProtectionFormData.normalize(vo.getData()));
        } else if (CATEGORY_CRYPTO_ASSESSMENT.equals(categoryCode)) {
            vo.setData(CryptoAssessmentFormData.normalize(vo.getData()));
        } else if (CATEGORY_CYBER_DRILL.equals(categoryCode) && vo.getData() instanceof ObjectNode cyberDrill
                && !CyberDrillDTO.requiresDrillDetails(cyberDrill.path("participated").textValue())) {
            cyberDrill.putArray("drillDetails");
        }
        //转换为对应的对象，触发每个对象的校验逻辑
        validateByCategoryCode(vo, ownerOrg.getOrgType());

        String data;
        if (CATEGORY_ORG_BASIC.equals(categoryCode)) {
            //补全机构基本信息的系统抓取数据
            data = fillOrgBasicInfoFromOwner(vo.getData(), ownerOrg);
        } else {
            data = vo.getData().toString();
        }
        //版本号
        String reportVersion = String.valueOf(System.currentTimeMillis());
        if (!this.isAnnualCategory(categoryCode)) {
            //实时更新报送记录表
            this.saveRealtimeIndicator(vo.getCategoryCode(), userOrgCode, data, vo.getNoticeId(), reportVersion, vo.getReportYear(), vo.getTitle());
        } else {
            this.saveAnnualIndicator(vo.getCategoryCode(), userOrgCode, data, vo.getNoticeId(), reportVersion);
        }

        return "保存成功";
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
            return buildRealtimeReportFormList(indicatorList, ownerOrg);
        }

        String auditStatus = workNoticeDao.getAuditStatus(noticeId, ownerOrg.getOrgCode());
        Set<String> editableCodes = getNoticeSelectedFormCodes(noticeId);
        if ("SUBMITTED".equals(auditStatus) || "PASS".equals(auditStatus) || "SEALED".equals(auditStatus)) {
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
        List<IndicatorInfoVo> realtimeIndicatorList = new ArrayList<>(
                CollectionUtils.emptyIfNull(indicatorReportRecordDao.selectRealtimeValue(orgCode, year)));
        IndicatorInfoVo orgBasicIndicator = realtimeIndicatorList.stream()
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
                    realtimeIndicatorList.add(orgBasicIndicator);
                }
                orgBasicIndicator.setIndicatorValue(orgBasicData);
            }
        }
        List<IndicatorInfoVo> indicatorList = new ArrayList<>(realtimeIndicatorList);
        indicatorList.addAll(CollectionUtils.emptyIfNull(
                indicatorReportRecordDao.selectAnnualValue(orgCode, year)));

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
            String formData = indicatorReportRecordDao.selectFormData(tableName, filedName, version);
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
        if (CATEGORY_INTERNET_RESOURCE.equals(categoryCode)) {
            return InternetResourceFormData.normalize(jsonNode);
        }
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
     * @return 填报数据 zip 文件
     * @throws Exception JSON 解析或 Excel 生成失败时抛出异常
     */
    @Override
    public DocUtil.DownloadFile downloadFormData(DownloadFormDataQuery query) throws Exception {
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
            return downloadHelper.buildDownloadFile(formDataMap);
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
        for (String categoryCode : IndicatorReportExportConfigUtil.getCategoryExportConfigMap().keySet()) {
            if (!formCodes.contains(categoryCode)) {
                continue;
            }
            // 与单表单查询共用版本解析和机构基本信息补全规则。
            JsonNode formData = selectCategoryData(categoryCode, context);
            if (formData != null && !formData.isNull()) {
                formDataMap.put(categoryCode, formData.toString());
            }
        }
        return downloadHelper.buildDownloadFile(formDataMap);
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
        boolean isSystem = "SYSTEM".equals(queryType);
        ReportConfig config = buildReportConfig(queryType, isSystem);
        String userOrgCode = indicatorDataService.getOrgCodeByUserNo(null);
        String version = resolveReportDataVersion(query, userOrgCode, config);
        // 无版本和无表单数据使用相同的兜底规则，避免重复判断。
        String formData = StringUtils.isBlank(version) ? null : indicatorReportRecordDao.selectFormData(
                config.tableName(), INDICATOR_CODE_COLUMN_MAP.get(config.categoryCode()), version);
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
            return getSystemNamesLevel3(formData);
        }

        return isSystem
                ? getImportantSystemNames(formData)
                : getComputerRoomNames(formData, config.message(), queryType);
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
    @Transactional
    public String orgSubmit(OrgSubmitVo vo) {
        OrgBasicInfoDTO ownerOrg = indicatorDataService.getOwnerOrg(null);
        String orgCode = ownerOrg.getOrgCode();
        String orgType = ownerOrg.getOrgType();
        //不存在通知id和版本号都为空的数据
        String noticeId = vo.getNoticeId();
        int noticeCount = workNoticeDao.countNoticeById(noticeId);
        // 仅实时更新或混合任务中包含实时表单时，才需要校验待审核记录。
        boolean containsRealtimeForm = noticeCount == 0
                || getNoticeSelectedFormCodes(noticeId).stream().anyMatch(REALTIME_FORM_CODES::contains);
        if (containsRealtimeForm
                && indicatorReportRecordDao.getRealtimeSubmittedCount(orgCode) >= 1) {
            throw new BizException("200001", "变更表单与通知下发的实时表单合计只能有一条待审核记录，请先完成审核后再提交");
        }

        //下发的任务表单
        if (noticeCount > 0) {
            //通知机构表更新审批状态
            workNoticeDao.updateAuditStatusByNoticeId(noticeId, orgCode);
            WorkNoticeInfo workNoticeInfo = workNoticeDao.selectNoticeById(noticeId);
            List<String> formCodeList = splitFormCodes(Objects.isNull(workNoticeInfo) ? null : workNoticeInfo.getSelectedForm());
            //重大变更计划-限核心机构填
            //如果是经营机：证券公司、期货公司、基金公司，构移除重大变更计划的表单代码
            if ("证券公司".equals(orgType)
                    || "期货公司".equals(orgType)
                    || "基金公司".equals(orgType)) {
                formCodeList.remove(CATEGORY_CHANGE_PLAN);
            }
            if (!"Y".equals(ownerOrg.getIsCiUnit())) {
                //非关基单位不用校验-关基保护评估情况
                formCodeList.remove(CATEGORY_CRITICAL_ASSESSMENT);
            }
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
                    String newVersion = String.valueOf(System.currentTimeMillis());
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
     * 从等保表单中提取非空、去重的三级系统名称，保留首次出现顺序。
     *
     * @param formData 等保表单 JSON 字符串
     * @return 三级系统名称，无匹配数据时返回空列表
     * @throws BizException 表单 JSON 解析失败时抛出异常
     */
    private List<String> getSystemNamesLevel3(String formData) {
        if (StringUtils.isBlank(formData)) {
            return new ArrayList<>();
        }

        LevelProtectionDTO protection = parseFormDataObject(
                formData,
                LevelProtectionDTO.class,
                "网络安全等级保护数据解析失败"
        );
        if (protection == null) {
            return new ArrayList<>();
        }

        // 暂存数据可能包含空明细，筛选后按原有名称值去重。
        return CollectionUtils.emptyIfNull(protection.getLevelProtectionSystems()).stream()
                .filter(Objects::nonNull)
                .filter(system -> LEVEL3_LIST.contains(system.getClassificationLevel()))
                .map(LevelProtectionSystemInfo::getFiledSystemName)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * 表单数据转换为 List<ImportantSystemInfo> 并获取系统名称
     *
     * @param formData 表单数据
     * @return 系统名称
     */
    private List<String> getImportantSystemNames(String formData) {
        // 数据库中取出的 formData 是 JSON 字符串，需要按 JSON 文本反序列化。
        List<ImportantSystemInfo> list = parseFormDataList(
                formData,
                new TypeReference<List<ImportantSystemInfo>>() {
                },
                "重要信息系统数据解析失败"
        );
        return list.stream()
                .map(ImportantSystemInfo::getName)
                .filter(StringUtils::isNotBlank)
                .toList();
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
        String orgTypeParent = ownerOrg.getOrgTypeParent();
        String readFlag = count == 0 ? "N" : "Y";
        List<ReportFormVo> formVos = new ArrayList<>();
        for (IndicatorInfoVo vo : indicatorList) {
            ReportFormVo reportFormVo = new ReportFormVo();
            reportFormVo.setCategoryCode(vo.getIndicatorCode());
            reportFormVo.setCategoryName(vo.getIndicatorName());
            reportFormVo.setOnlyRead(readFlag);
            if (UPDATE_FREQUENCY_REALTIME.equals(vo.getUpdateFrequency())) {
                reportFormVo.setIsShow("Y");
            }
            //重大变更计划（按年）、重大变更记录（实时）-限核心机构填
            if ("核心机构".equals(orgTypeParent)){
                if (CATEGORY_CHANGE_PLAN.equals(vo.getIndicatorCode()) || CATEGORY_CHANGE_RECORD.equals(vo.getIndicatorCode())){
                    reportFormVo.setOnlyRead(ONLY_READ_NO);
                }
            }
            //表单-关基保护评估情况-只限关基单位填
            if (CATEGORY_CRITICAL_ASSESSMENT.equals(vo.getIndicatorCode())) {
                if ("Y".equals(ownerOrg.getIsCiUnit())) {
                    reportFormVo.setOnlyRead(ONLY_READ_NO);
                }
            }
            formVos.add(reportFormVo);
        }
        return formVos;
    }

    /**
     * {@inheritDoc}
     * 任一参数为空、任务类型为 REALTIME 或查不到下发表单时，返回模板 2。
     * 未包含变更类表单时追加模板 1；包含重大变更计划时追加模板 3；包含重大变更记录时追加模板 2。
     * 最终只有一个模板时直接下载，存在多个模板时打包下载。
     */
    @Override
    public DocUtil.DownloadFile downloadReportTemplate(DownloadReportTemplateQuery query) {
        String noticeId = query.getNoticeId();
        String versionType = query.getVersionType();
        OrgBasicInfoDTO ownerOrg = indicatorDataService.getOwnerOrg(null);
        String reportYear = StringUtils.isBlank(noticeId)
                ? null : workNoticeDao.selectReportYearByNoticeId(noticeId);
        if (StringUtils.isBlank(noticeId) || StringUtils.isBlank(versionType) || "REALTIME".equals(versionType)) {
            return readReportTemplate(REALTIME_REPORT_TEMPLATE, ownerOrg, null);
        }

        Set<String> formCodes = getNoticeSelectedFormCodes(noticeId);
        if (formCodes.isEmpty()) {
            return readReportTemplate(REALTIME_REPORT_TEMPLATE, ownerOrg, null);
        }

        List<String> templateFileNames = new ArrayList<>(3);
        if (!formCodes.contains(CATEGORY_CHANGE_PLAN) && !formCodes.contains(CATEGORY_CHANGE_RECORD)) {
            templateFileNames.add(ANNUAL_REPORT_TEMPLATE);
        }
        if (formCodes.contains(CATEGORY_CHANGE_PLAN)) {
            templateFileNames.add(CHANGE_PLAN_TEMPLATE);
        }
        if (formCodes.contains(CATEGORY_CHANGE_RECORD)) {
            templateFileNames.add(REALTIME_REPORT_TEMPLATE);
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
            workbook.write(outputStream);
            return new DocUtil.DownloadFile(fileName, outputStream.toByteArray());
        } catch (IOException e) {
            log.error("读取或写入填报模板失败，文件名：{}", fileName, e);
            throw new BizException("200001", "读取填报模板失败");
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

            //实时表单-关基保护评估情况-只限关基单位填
            if (CATEGORY_CRITICAL_ASSESSMENT.equals(indicator.getIndicatorCode())) {
                if ("Y".equals(ownerOrg.getIsCiUnit())) {
                    vo.setOnlyRead(ONLY_READ_NO);
                }
            } else {
                if (isEditable(indicator, editableCodes)) {
                    vo.setOnlyRead(ONLY_READ_NO);
                }
            }
            //重大变更计划（按年）、重大变更记录（实时）-限核心机构填
            //如果是经营机：证券公司、期货公司、基金公司只读
            if (CATEGORY_CHANGE_PLAN.equals(indicator.getIndicatorCode()) ||CATEGORY_CHANGE_RECORD.equals(indicator.getIndicatorCode())  ) {
                String orgTypeParent = ownerOrg.getOrgTypeParent();
                if ("核心机构".equals(orgTypeParent)) {
                    if ("Y".equals(vo.getOnlyRead())) {
                        vo.setOnlyRead(ONLY_READ_NO);
                    }
                }
            }
            if (editableCodes.contains(indicator.getIndicatorCode())) {
                vo.setIsShow("Y");
            }

            reportFormVoList.add(vo);
        }
        return reportFormVoList;
    }

    private boolean isEditable(IndicatorInfoVo indicator, Set<String> editableCodes) {

        return editableCodes.contains(indicator.getIndicatorCode());
    }

    /**
     * 保存到年度指标报送记录表，报送年度为通知id的报送年度
     *
     * @param categoryCode  一级分类代码
     * @param orgCode       机构代码
     * @param data          表单数据
     * @param noticeId      关联的通知id
     * @param reportVersion 报送版本号
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveAnnualIndicator(String categoryCode, String orgCode, String data, String noticeId, String reportVersion) throws JsonProcessingException {
        List<WarnNoticeAttachmentDto> fileInfos = null;
        if (CATEGORY_CUSTOM_FORM.equals(categoryCode)) {
            fileInfos = objectMapper.readValue(
                    data,
                    new TypeReference<List<WarnNoticeAttachmentDto>>() {
                    }
            );
            if (CollectionUtils.isEmpty(fileInfos)) {
                throw new BizException("200001", "请选择要上传的文件");
            }
        }
        //查询对应的报送年度
        String reportYear = workNoticeDao.selectReportYearByNoticeId(noticeId);
        AnnualIndicatorReportRecord annualIndicator = indicatorReportRecordDao.getAnnualIndicatorMaxByNoticeId(orgCode, noticeId);
        //数据为空说明是第一次编辑，需要查询实时更新表单的版本号,同一个通知下，用同一个实时更新表单的版本号
        if (Objects.isNull(annualIndicator)) {
            //查询已通过已封版的全量快照
            List<IndicatorInfoVo> valueList = indicatorReportRecordDao.selectAnnualValue(orgCode, null);
            annualIndicator = IndicatorReportRecordConvertUtils.convertToAnnualIndicator(valueList);
            //查询实时表单的版本号的快照，已通过/已封版状态的版本号
            String realTimeVersion = indicatorReportRecordDao.selectMaxVersion(orgCode, null, "realTime");
            annualIndicator.setRealTimeVersion(realTimeVersion);
        }
        //防止数据为空，先将报送年份、通知id、机构代码、报送版本、审批状态赋值；创建时间、更新时间有默认值
        annualIndicator.setReportYear(reportYear);
        annualIndicator.setNoticeId(noticeId);
        annualIndicator.setOrgCode(orgCode);
        annualIndicator.setReportVersion(reportVersion);
        annualIndicator.setAuditStatus("NON_SUBMITTED");


        switch (categoryCode) {
            case CATEGORY_STAFF_INPUT:
                annualIndicator.setStaffInput(data);
                break;
            case CATEGORY_IT_GOV_COMMITTEE:
                annualIndicator.setItGovCommittee(data);
                break;
            case CATEGORY_CAPITAL_INVESTMENT:
                annualIndicator.setFundInvest(data);
                break;
            case CATEGORY_COMPUTER_ROOM:
                annualIndicator.setMachineRoom(data);
                break;
            case CATEGORY_CLOUD_PLATFORM:
                annualIndicator.setCloudPlatform(data);
                break;
            case CATEGORY_NETWORK_DEVICE:
                annualIndicator.setNetworkDevice(data);
                break;
            case CATEGORY_NETWORK_SECURITY:
                annualIndicator.setNetworkSecurity(data);
                break;
            case CATEGORY_LEVEL_PROTECTION:
                annualIndicator.setLevelProtect(data);
                break;
            case CATEGORY_CRYPTO_ASSESSMENT:
                annualIndicator.setCryptoAssess(data);
                break;
            case CATEGORY_CRITICAL_ASSESSMENT:
                annualIndicator.setCiiProtect(data);
                break;
            case CATEGORY_CYBER_DRILL:
                annualIndicator.setAttackDefense(data);
                break;
            case CATEGORY_RISK_AUDIT:
                annualIndicator.setRiskAudit(data);
                break;
            case CATEGORY_IMPORTANT_SYSTEM:
                annualIndicator.setImportantSystem(data);
                break;
            case CATEGORY_AI_MODEL:
                annualIndicator.setAiModel(data);
                break;
            case CATEGORY_IMPORTANT_DATA:
                annualIndicator.setImportantData(data);
                break;
            case CATEGORY_CHANGE_PLAN:
                annualIndicator.setSystemChangePlan(data);
                break;
            case CATEGORY_CUSTOM_FORM:
                annualIndicator.setOther(data);
                break;
            default:
                break;
        }
        indicatorReportRecordDao.saveAnnualIndicator(annualIndicator);
        if (CATEGORY_CUSTOM_FORM.equals(categoryCode)) {
            //保存到附件表
            warnNoticeService.saveAttachments(noticeId, "REPORT", fileInfos, LocalDateTime.now());
        }

        //同一个通知下，会存在实时的表单，需要给实时的表单打快照
        //1、拿到这个个通知下所有的表单代码
        Set<String> formCodes = getNoticeSelectedFormCodes(noticeId);
        //如果存在不同填报频率的表单
        boolean haveDiff = formCodes.stream().anyMatch(REALTIME_FORM_CODES::contains);
        if (haveDiff) {
            //保存到实时报送记录表

            /*
             * 该通知下的是否已存在报送版本号，
             * 存在-快照需要在该通知下的范围取最新的的版本
             * 不存在-全量范围下取最新的的版本
             */
            RealtimeIndicatorReportRecord realtimeIndicator;
            String version = indicatorReportRecordDao.selectReportVersionByNoticeId(recordTableName(false), orgCode, noticeId);
            if (StringUtils.isNotBlank(version)) {
                //保存快照
                realtimeIndicator = indicatorReportRecordDao.
                        getRealtimeIndicatorByVersion(orgCode, version);
            } else {
                //按照表单寻找快照
                //全量快照
                List<IndicatorInfoVo> valueList = indicatorReportRecordDao.selectRealtimeValue(orgCode, null);
                realtimeIndicator = IndicatorReportRecordConvertUtils.convertToRealtimeIndicator(valueList);
            }

            realtimeIndicator.setOrgCode(orgCode);
            realtimeIndicator.setAnnualVersion(null);
            realtimeIndicator.setNoticeId(noticeId);
            realtimeIndicator.setTitle(null);
            realtimeIndicator.setReportVersion(reportVersion);
            realtimeIndicator.setReportYear(reportYear);
            realtimeIndicator.setAuditStatus("NON_SUBMITTED");
            indicatorReportRecordDao.saveRealtimeIndicator(realtimeIndicator);

        }

    }

    /**
     * 保存到实时指标报送记录表，
     * 报送年度通知id关联的年度，查不到再使用当前年度
     *
     * @param categoryCode  一级分类代码
     * @param orgCode       机构代码
     * @param data          表单数据
     * @param noticeId      通知id
     * @param reportVersion 报送版本号
     * @param reportYear    新建任务的报送年度
     * @param title         新建的任务标题
     */
    private void saveRealtimeIndicator(String categoryCode, String orgCode, String data, String noticeId,
                                       String reportVersion, String reportYear, String title) throws JsonProcessingException {
        boolean haveNoticeId = StringUtils.isNotBlank(noticeId);
        //是否为主动报送，默认为否
        boolean isRealTimeNotice = false;
        //是否为新建任务
        boolean isAddTask = false;
        if (haveNoticeId) {
            /*
            如果是主动报送的任务需要去实时报送记录表，查询该通知对应的标题、年度
             */
            String yearNotice = workNoticeDao.selectReportYearByNoticeId(noticeId);
            if (StringUtils.isBlank(yearNotice)) {
                isRealTimeNotice = true;
                RealtimeIndicatorReportRecord record = indicatorReportRecordDao.selectRealtimeTitleByNoticeId(noticeId);
                title = record.getTitle();
                reportYear = record.getReportYear();
            } else {
                //下发的任务，通知表的年度
                reportYear = yearNotice;
            }


        } else {
            /*编辑的是实时更新的表单
             * 1、新建任务，生成新的noticeId
             * 2、保存到已有任务下，已存在待审核通过的任务，找到这个任务对应的noticeId、title
             */
            isRealTimeNotice = true;
            if (StringUtils.isNotBlank(reportYear) && StringUtils.isNotBlank(title)) {
                isAddTask = true;
                //新建任务
                noticeId = nextId(ID_NOTICE);
            } else {
                //保存到已有任务下
                RealtimeIndicatorReportRecord record = indicatorReportRecordDao.selectLatestRealtimeNoticeAndTitle(orgCode, null);
                noticeId = record.getNoticeId();
                title = record.getTitle();
                reportYear = record.getReportYear();

            }
        }
        RealtimeIndicatorReportRecord realtimeIndicator;
        if (isRealTimeNotice) {
            //主动报送任务
            if (isAddTask) {
                //新建任务的实时表单不需要打快照，只需页面填报的表单数据
                realtimeIndicator = new RealtimeIndicatorReportRecord();
            } else {
                //更新主动报送的任务，实时报送记录表存在该通知id
                realtimeIndicator = indicatorReportRecordDao.selectRealtimeByNoticeId(noticeId);
            }
        } else {
            //混合表单的任务快照
            //如果查不到本年记录
            realtimeIndicator = indicatorReportRecordDao.getRealtimeIndicatorByMaxVersion(orgCode, reportYear);
            if (Objects.isNull(realtimeIndicator)) {
                //全量快照
                List<IndicatorInfoVo> valueList = indicatorReportRecordDao.selectRealtimeValue(orgCode, null);
                realtimeIndicator = IndicatorReportRecordConvertUtils.convertToRealtimeIndicator(valueList);
            }
        }

        //防止数据为空，先将报送年份、机构代码、报送版本、审批状态赋值；创建时间、更新时间有默认值
        realtimeIndicator.setId(null);
        realtimeIndicator.setNoticeId(StringUtils.isNotBlank(noticeId) ? noticeId : null);
        realtimeIndicator.setTitle(StringUtils.isNotBlank(title) ? title : null);
        realtimeIndicator.setReportYear(reportYear);
        realtimeIndicator.setOrgCode(orgCode);
        realtimeIndicator.setReportVersion(reportVersion);
        realtimeIndicator.setAuditStatus("NON_SUBMITTED");

        //查询年度更新表单的版本号的快照，已通过/已封版状态的版本号,7个年度表单的版本号，合并为一份完整的年度表单数据
        String json = null;
        List<AnnualReportVersion> annualReportVersionList = indicatorReportRecordDao.selectMergeVersion(orgCode, null);
        if (CollectionUtils.isNotEmpty(annualReportVersionList)) {
            json = objectMapper.writeValueAsString(annualReportVersionList);
        }

        realtimeIndicator.setAnnualVersion(json);

        switch (categoryCode) {
            case CATEGORY_ORG_BASIC:
                realtimeIndicator.setOrgInfo(data);
                break;
            case CATEGORY_IT_LEADER:
                realtimeIndicator.setItExecutive(data);
                break;
            case CATEGORY_IT_DEPARTMENT:
                realtimeIndicator.setItDeptInfo(data);
                break;
            case CATEGORY_INTERNET_RESOURCE:
                realtimeIndicator.setInternetRes(data);
                break;
            case CATEGORY_WEBSITE:
                realtimeIndicator.setWebsite(data);
                break;
            case CATEGORY_CHANGE_RECORD:
                realtimeIndicator.setSystemChange(data);
                break;
            default:
                break;
        }
        indicatorReportRecordDao.saveRealtimeIndicator(realtimeIndicator);

        if (!isRealTimeNotice) {
            Set<String> formCodes = getNoticeSelectedFormCodes(noticeId);
            //如果存在不同填报频率的表单
            boolean haveDiff = formCodes.stream().anyMatch(REALTIME_FORM_CODES::contains);
            if (haveDiff) {
                //保存到年度报送记录表

                /*
                 * 该通知下的是否已存在报送版本号，
                 * 存在-快照需要在该通知下的范围取最新的的版本
                 * 不存在-全量范围下取最新的的版本
                 */
                AnnualIndicatorReportRecord annualRecord;
                String version = indicatorReportRecordDao.selectReportVersionByNoticeId(recordTableName(true), orgCode, noticeId);
                if (StringUtils.isNotBlank(version)) {
                    //保存快照
                    annualRecord = indicatorReportRecordDao.
                            getAnnualIndicatorByVersion(orgCode, version);

                } else {
                    //查询已通过已封版的全量快照
                    List<IndicatorInfoVo> valueList = indicatorReportRecordDao.selectAnnualValue(orgCode, null);
                    annualRecord = IndicatorReportRecordConvertUtils.convertToAnnualIndicator(valueList);
                }


                annualRecord.setOrgCode(orgCode);
                annualRecord.setRealTimeVersion(null);
                annualRecord.setNoticeId(noticeId);
                annualRecord.setReportVersion(reportVersion);
                annualRecord.setReportYear(reportYear);
                annualRecord.setAuditStatus("NON_SUBMITTED");
                indicatorReportRecordDao.saveAnnualIndicator(annualRecord);
            }

        }
    }

    /**
     * 用当前登录机构信息补齐机构基本信息中由机构主数据提供的字段。
     *
     * @param data     填报的机构基本信息表单数据
     * @param ownerOrg 当前登录用户所属机构信息
     */
    private String fillOrgBasicInfoFromOwner(JsonNode data, OrgBasicInfoDTO ownerOrg) {
        //填报的表单数据只需要，是否有科技子公司、合并填报机构名称
        OrgBasicInfoDTO value = objectMapper.convertValue(data, OrgBasicInfoDTO.class);
        if (Objects.nonNull(value)) {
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

    private List<String> splitFormCodes(String selectedForm) {
        if (StringUtils.isBlank(selectedForm)) {
            return Collections.emptyList();
        }

        String[] selectedForms = StringUtils.split(selectedForm, ';');
        if (selectedForms == null || selectedForms.length == 0) {
            return Collections.emptyList();
        }

        List<String> formCodeList = new ArrayList<>(selectedForms.length);
        for (String selectedFormItem : selectedForms) {
            String code = StringUtils.trimToNull(selectedFormItem);
            if (code != null) {
                formCodeList.add(code);
            }
        }
        return formCodeList;
    }

    private void validateRealtimeIndicatorSubmitData(
            RealtimeIndicatorReportRecord realtimeIndicator,
            String orgType
    ) {
        if (realtimeIndicator == null) {
            return;
        }

        validateCategoryIfNotBlank(CATEGORY_ORG_BASIC, realtimeIndicator.getOrgInfo(), orgType);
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

    private void validateCategoryRecord(
            String categoryCode,
            String fieldValue,
            String orgType
    ) {
        try {
            switch (categoryCode) {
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
                case CATEGORY_IMPORTANT_SYSTEM:
                    List<ImportantSystemInfo> importantSystems = parseList(fieldValue, new TypeReference<List<ImportantSystemInfo>>() {
                    });
                    validateList(importantSystems, VALIDATE_TYPE_SUBMIT, orgType);
                    validateImportantSystemNameUnique(importantSystems);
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
                    JsonNode resources = InternetResourceFormData.normalize(parseJsonNode(fieldValue));
                    validateObject(objectMapper.convertValue(resources, InternetResourceInfoDTO.class),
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
