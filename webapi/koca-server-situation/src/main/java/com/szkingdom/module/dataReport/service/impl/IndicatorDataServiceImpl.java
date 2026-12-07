package com.szkingdom.module.dataReport.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.szkingdom.config.IndicatorDataThreadPoolConfig;
import com.szkingdom.koca.admin.user.service.UserInfoService;
import com.szkingdom.koca.auth.bean.AuthRole;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.dataReport.annotation.IndicatorCode;
import com.szkingdom.module.dataReport.dao.IndicatorDao;
import com.szkingdom.module.dataReport.dao.IndicatorDataDao;
import com.szkingdom.module.dataReport.dao.IndicatorReportRecordDao;
import com.szkingdom.module.dataReport.dto.IndicatorDataDeleteCondition;
import com.szkingdom.module.dataReport.dto.form.*;
import com.szkingdom.module.dataReport.dto.orgAsset.DictionaryLevel;
import com.szkingdom.module.dataReport.dto.riskManage.SupplyChainDTO;
import com.szkingdom.module.dataReport.model.AnnualIndicatorReportRecord;
import com.szkingdom.module.dataReport.model.IndicatorData;
import com.szkingdom.module.dataReport.model.RealtimeIndicatorReportRecord;
import com.szkingdom.module.dataReport.service.IndicatorDataService;
import com.szkingdom.module.dataReport.util.DocUtil;
import com.szkingdom.module.dataReport.util.IndicatorReportRecordConvertUtils;
import com.szkingdom.module.dataReport.util.CryptoAssessmentFormData;
import com.szkingdom.module.dataReport.util.InternetResourceFormData;
import com.szkingdom.module.dataReport.util.LevelProtectionFormData;
import com.szkingdom.module.dataReport.util.RegexValidateUtils;
import com.szkingdom.module.dataReport.validator.IndicatorValidatable;
import com.szkingdom.module.dataReport.vo.request.*;
import com.szkingdom.module.dataReport.vo.response.*;
import com.szkingdom.module.warnNotice.util.WarnNoticeContext;
import com.szkingdom.module.workNotice.dao.WorkNoticeDao;
import com.szkingdom.module.workNotice.model.WorkNoticeInfo;
import com.szkingdom.module.workNotice.model.WorkNoticeOrgInfo;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.szkingdom.module.dataReport.constant.DataReportCategoryConstants.*;

@Service
@Slf4j
public class IndicatorDataServiceImpl implements IndicatorDataService {

    /**
     * 指标数据单次批量入库数量，避免一次生成过大的 SQL。
     */
    private static final int SAVE_BATCH_SIZE = 500;

    /**
     * 指标同步查询的单批版本号、通知 ID 数量，限制 IN 条件长度和报送 JSON 的单次加载量。
     */
    private static final int SYNC_QUERY_BATCH_SIZE = 1000;

    /**
     * 监管端批量审核单次更新数量，避免一次生成过长 SQL。
     */
    private static final int REGULATOR_AUDIT_BATCH_SIZE = 1000;


    private static final Set<String> COMPUTER_ROOM_LIST_CODES_WITHOUT_INDEX = Set.of("1120102");
    private static final Set<String> LEVEL_PROTECTION_LIST_CODES_WITHOUT_INDEX = Set.of("2010102");
    private static final String INTERNET_MAIN_DOMAIN_CODE = "1120302";

    @Autowired
    private IndicatorDataDao indicatorDataDao;
    @Autowired
    private IndicatorReportRecordDao indicatorReportRecordDao;
    @Autowired
    private IndicatorDao indicatorDao;

    @Autowired
    private WorkNoticeDao workNoticeDao;

    @Autowired
    private UserInfoService userInfoService;

    ObjectMapper objectMapper = new ObjectMapper();

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource(name = IndicatorDataThreadPoolConfig.INDICATOR_DATA_SYNC_EXECUTOR)
    private ThreadPoolTaskExecutor indicatorDataSyncExecutor;

    @Override
    public List<OrgBasicInfoVo> getAllOrg() {
        return indicatorDataDao.selectAllOrg();

    }

    @Override
    public OrgBasicInfoDTO getOwnerOrg(String orgCode) {
        if (StringUtils.isBlank(orgCode)) {
            //查询当前登录用户的id
            TrustedPrincipal currentUser = AuthContextHolder.getPrincipal();
            if (currentUser == null) {
                throw new BizException("200001", "获取用户信息失败");
            }
            String userNo = currentUser.getUserNo();
            if (StringUtils.isEmpty(userNo)) {
                throw new BizException("200001", "获取用户信息失败");
            }
            //查询用户的机构信息
            OrgBasicInfoDTO orgBasicInfoDTO = indicatorDataDao.selectOrgInfoByUserNo(userNo);
            if (Objects.isNull(orgBasicInfoDTO) || StringUtils.isBlank(orgBasicInfoDTO.getOrgCode())) {
                throw new BizException("200001", "当前用户未配置机构，请联系管理员");
            }

            return orgBasicInfoDTO;
        } else {
            return indicatorDataDao.selectOrgBasicInfoByOrgCode(orgCode);
        }

    }

    /**
     * @param userNo 用户编号
     * @description: 查询指定用户的机构代码，如果参数为空查询登录用户的机构代码
     * @author: wenyiwu
     * @date: 2026/7/13 14:37
     */
    @Override
    public String getOrgCodeByUserNo(String userNo) {
        if (StringUtils.isBlank(userNo)) {
            //查询当前登录用户的id
            TrustedPrincipal currentUser = AuthContextHolder.getPrincipal();
            if (currentUser == null) {
                throw new BizException("200001", "获取用户信息失败");
            }
            userNo = currentUser.getUserNo();
            if (StringUtils.isEmpty(userNo)) {
                throw new BizException("200001", "获取用户信息失败");
            }
        }
        //查询用户的机构代码
        String orgCode = indicatorDataDao.selectOrgCodeByUserNo(userNo);
        if (StringUtils.isBlank(orgCode)) {
            throw new BizException("200001", "当前用户未配置机构，请联系管理员");
        }
        return orgCode;
    }


    @Override
    public Map<String, List<DictItemInfo>> getDictByCategoryCode(DictVo query) {
        if (NO_DICT_CATEGORY_CODES.contains(query.getCategoryCode())) {
            return Collections.emptyMap();
        }
        if (StringUtils.isBlank(query.getOrgCode())) {
            //获取当前登录用户的机构代码-查询机构类型用
            String userOrgCode = getOrgCodeByUserNo(null);
            query.setOrgCode(userOrgCode);
        }
        //查询当前用户的机构类型是否属于核心机构
        String type = indicatorDataDao.selectOrgTypeParent(query.getOrgCode());
        String parentItem = "JYJG".equals(type) ? "JYJG_SYS" : "HXJG_SYS";
        List<DictItemInfo> dictItemInfos = indicatorDataDao.selectDictByCategoryCode(query.getOrgCode(), query.getCategoryCode(), parentItem);
        if (CollectionUtils.isEmpty(dictItemInfos)) {
            return Collections.emptyMap();
        }

        return dictItemInfos.stream().collect(Collectors.groupingBy(DictItemInfo::getDictName));
    }

    /**
     * @param dto          DTO对象
     * @param orgCode      机构代码
     * @param reportYear   报送年度
     * @param reportPeriod 报送期间
     * @param parentId     父级数据ID
     * @return 指标数据列表
     * @description: 将带有@IndicatorCode注解的DTO对象转换为指标数据列表
     */
    @Override
    public List<IndicatorData> toIndicatorDataList(Object dto, String orgCode, String reportYear, String reportPeriod, String parentId) {
        return toIndicatorDataList(dto, orgCode, reportYear, reportPeriod, parentId, Collections.emptySet());
    }

    private List<IndicatorData> toIndicatorDataList(
            Object dto,
            String orgCode,
            String reportYear,
            String reportPeriod,
            String parentId,
            Set<String> collectionCodesWithoutIndex
    ) {
        if (dto == null) {
            return Collections.emptyList();
        }

        List<IndicatorData> indicatorDataList = new ArrayList<>();
        for (Field field : dto.getClass().getDeclaredFields()) {
            IndicatorCode indicatorCode = field.getAnnotation(IndicatorCode.class);
            if (indicatorCode == null) {
                continue;
            }

            String code = indicatorCode.value();
            if (dto instanceof CyberDrillDetailDTO detail && CyberDrillDetailDTO.RECTIFICATION_CODE.equals(code)) {
                String remark = detail.rectificationIndicatorRemark();
                if (StringUtils.isNotBlank(remark)) {
                    indicatorDataList.add(buildIndicatorData(orgCode, reportYear, reportPeriod, parentId,
                            code, detail.rectificationMode(), remark));
                }
                continue;
            }

            Object value = getFieldValue(dto, field);
            if (isEmptyIndicatorValue(value)) {
                continue;
            }

            String suffix = resolveSuffix(code);
            String remark = StringUtils.isBlank(suffix) ? null : getCustomValue(dto, field, suffix);
            addIndicatorData(
                    indicatorDataList,
                    orgCode,
                    reportYear,
                    reportPeriod,
                    parentId,
                    code,
                    value,
                    remark,
                    !collectionCodesWithoutIndex.contains(code)
            );
        }

        return indicatorDataList;
    }

    private String resolveSuffix(String code) {
        if (CUSTOM_VALUE_CODE.contains(code)) {
            return SUFFIX_VALUE;
        }
        if (CUSTOM_REMARK_CODE.contains(code)) {
            return SUFFIX_REMARK;
        }
        return null;
    }

    @Override
    public List<IndicatorData> convertFormDataToIndicatorData(
            String categoryCode,
            JsonNode data,
            String orgCode,
            String reportYear,
            String reportPeriod
    ) {
        return convertFormDataToIndicatorData(categoryCode, data, orgCode, reportYear, reportPeriod, false, null);
    }

    @Override
    public List<IndicatorData> toIndicatorDataList(RealtimeIndicatorReportRecord record) {
        return convertRecordFormDataList(IndicatorReportRecordConvertUtils.extractRealtimeFormData(record));
    }

    @Override
    public List<IndicatorData> toIndicatorDataList(
            AnnualIndicatorReportRecord record,
            List<String> formCodeList
    ) {
        return convertRecordFormDataList(IndicatorReportRecordConvertUtils.extractAnnualFormData(record, formCodeList));
    }

    private List<IndicatorData> convertRecordFormDataList(
            List<IndicatorReportRecordConvertUtils.RecordFormData> formDataList
    ) {
        if (CollectionUtils.isEmpty(formDataList)) {
            return Collections.emptyList();
        }

        List<IndicatorData> indicatorDataList = new ArrayList<>();
        for (IndicatorReportRecordConvertUtils.RecordFormData formData : formDataList) {
            indicatorDataList.addAll(convertRecordFormData(formData));
        }
        return indicatorDataList;
    }

    private List<IndicatorData> convertRecordFormData(
            IndicatorReportRecordConvertUtils.RecordFormData formData
    ) {
        if (formData == null || StringUtils.isBlank(formData.value())) {
            return Collections.emptyList();
        }

        try {
            JsonNode data = objectMapper.readTree(formData.value());
            List<IndicatorData> indicatorDataList = convertFormDataToIndicatorData(
                    formData.categoryCode(),
                    data,
                    formData.orgCode(),
                    formData.reportYear(),
                    REPORT_PERIOD_YEAR
            );
            fillReportVersion(indicatorDataList, formData.reportVersion());
            return indicatorDataList;
        } catch (Exception e) {
            log.error("表单数据转换指标数据失败, categoryCode={}, orgCode={}, reportYear={}",
                    formData.categoryCode(), formData.orgCode(), formData.reportYear(), e);
            return Collections.emptyList();
        }
    }

    private void fillReportVersion(List<IndicatorData> indicatorDataList, String reportVersion) {
        if (CollectionUtils.isEmpty(indicatorDataList)) {
            return;
        }

        for (IndicatorData indicatorData : indicatorDataList) {
            if (indicatorData != null) {
                indicatorData.setReportVersion(reportVersion);
            }
        }
    }


    private void addIndicatorData(
            List<IndicatorData> indicatorDataList,
            String orgCode,
            String reportYear,
            String reportPeriod,
            String parentId,
            String indicatorCode,
            Object value,
            String remark,
            boolean appendCollectionIndex
    ) {
        if (value instanceof Collection<?> collection) {
            int index = 1;
            for (Object item : collection) {
                if (isEmptyCollectionIndicatorItem(item)) {
                    continue;
                }

                String actualIndicatorCode = appendCollectionIndex
                        ? indicatorCode + String.format("%02d", index)
                        : indicatorCode;
                indicatorDataList.add(buildIndicatorData(orgCode, reportYear, reportPeriod, parentId,
                        actualIndicatorCode, formatIndicatorValue(item),
                        resolveIndicatorRemark(item, remark)));
                index++;
            }
            return;
        }

        indicatorDataList.add(buildIndicatorData(orgCode, reportYear, reportPeriod, parentId, indicatorCode,
                formatIndicatorValue(value), resolveIndicatorRemark(value, remark)));
    }

    /**
     * @param orgCode        机构代码
     * @param reportYear     报送年度
     * @param reportPeriod   报送期间
     * @param parentId       父级数据ID
     * @param indicatorCode  指标代码
     * @param indicatorValue 指标值
     * @param remark         自定义指标值
     * @return 指标数据
     * @description: 构建单条指标数据
     */
    private IndicatorData buildIndicatorData(String orgCode, String reportYear, String reportPeriod, String parentId, String indicatorCode, String indicatorValue, String remark) {
        return IndicatorData.builder().orgCode(orgCode).reportYear(reportYear).reportPeriod(reportPeriod).parentId(parentId).indicatorCode(indicatorCode).indicatorValue(indicatorValue).remark(remark).build();
    }

    /**
     * 构建嵌套一对多关系行。
     * <p>
     * 关系行只记录父级记录和子项关系编号，不承载具体指标值。
     *
     * @param orgCode      机构代码
     * @param reportYear   报送年度
     * @param reportPeriod 报送期间
     * @param parentId     顶层记录 ID
     * @param relationCode 子项关系编号
     * @return 关系行
     */
    private IndicatorData buildRelationIndicatorData(String orgCode, String reportYear, String reportPeriod,
                                                     String parentId, String relationCode) {
        return buildIndicatorData(orgCode, reportYear, reportPeriod, parentId, relationCode, null, null);
    }

    /**
     * @param dto    DTO对象
     * @param field  指标字段
     * @param suffix 后缀
     * @return 自定义指标值
     * @description: 按照“原字段名 + Value”的约定读取自定义指标值
     */
    private String getCustomValue(Object dto, Field field, String suffix) {
        String customValueFieldName = field.getName() + suffix;
        try {
            Field customValueField = dto.getClass().getDeclaredField(customValueFieldName);
            Object customValue = getFieldValue(dto, customValueField);
            return customValue == null ? null : formatIndicatorValue(customValue);
        } catch (NoSuchFieldException e) {
            throw new BizException("200001", "Custom indicator value field not found: " + dto.getClass().getSimpleName() + "." + customValueFieldName);
        }
    }

    /**
     * @param dto   DTO对象
     * @param field 字段对象
     * @return 字段值
     * @description: 读取DTO对象中指定字段的值
     */
    private Object getFieldValue(Object dto, Field field) {
        try {
            field.setAccessible(true);
            return field.get(dto);
        } catch (IllegalAccessException e) {
            throw new BizException("200001", "Read indicator field failed: " + dto.getClass().getSimpleName() + "." + field.getName());
        }
    }

    /**
     * @param value 指标字段值
     * @return 入库指标值
     * @description: 将指标字段值格式化为入库字符串
     */
    private String formatIndicatorValue(Object value) {
        if (value instanceof DictionaryLevel dictionaryLevel) {
            return dictionaryLevel.getParentItemName();
        }
//        if (value instanceof BigDecimal decimal) {
//            return decimal.toPlainString();
//        }
        return String.valueOf(value);
    }

    private String resolveIndicatorRemark(Object value, String defaultRemark) {
        if (value instanceof DictionaryLevel dictionaryLevel) {
            return dictionaryLevel.getItemName();
        }
        return defaultRemark;
    }

    private boolean isEmptyIndicatorValue(Object value) {
        if (value == null) {
            return true;
        }
        if (value instanceof DictionaryLevel dictionaryLevel) {
            return StringUtils.isBlank(dictionaryLevel.getItemName());
        }
        if (value instanceof Collection<?> collection) {
            return collection.stream().allMatch(this::isEmptyCollectionIndicatorItem);
        }
        return StringUtils.isBlank(value.toString());
    }

    private boolean isEmptyCollectionIndicatorItem(Object value) {
        if (value == null) {
            return true;
        }
        if (value instanceof DictionaryLevel dictionaryLevel) {
            return StringUtils.isBlank(dictionaryLevel.getItemName());
        }
        return false;
    }


    /**
     * 将指标数据拆分为多个批次入库。
     *
     * @param dataList 待保存的指标数据
     */
    private void saveBatchInChunks(List<IndicatorData> dataList) {
        if (CollectionUtils.isEmpty(dataList)) {
            return;
        }

        for (int start = 0; start < dataList.size(); start += SAVE_BATCH_SIZE) {
            int end = Math.min(start + SAVE_BATCH_SIZE, dataList.size());
            indicatorDataDao.saveBatch(dataList.subList(start, end));
        }
    }

    @Override
    public String getCritical() {
        TrustedPrincipal currentUser = AuthContextHolder.getPrincipal();
        if (currentUser == null) {
            throw new BizException("200001", "获取用户信息失败");
        }
        String userNo = currentUser.getUserNo();
        if (StringUtils.isEmpty(userNo)) {
            throw new BizException("200001", "获取用户信息失败");
        }
        String critical = indicatorDataDao.getCritical(userNo);
        return "Y".equals(critical) ? "是" : "否";

    }


    @Override
    public List<ReportYearVo> getReportYear() {
        String userOrgCode = getOrgCodeByUserNo(null);
        //查询通知主表中机构报送的年份，已封版和已提交的年度，不可报送
        return workNoticeDao.getReportYearByOrgCode(userOrgCode);

    }

    @Override
    public List<ReportListVo> selectReportList(ReportListQuery query) {
        if (query == null) {
            query = new ReportListQuery();
        }
        List<ReportListVo> rows = indicatorDataDao.selectReportList(query);
        fillHistorySubVersions(rows, query);
        return rows;
    }

    private void fillHistorySubVersions(List<ReportListVo> rows, ReportListQuery query) {
        if (CollectionUtils.isEmpty(rows)) {
            return;
        }
        List<String> versionKeys = rows.stream()
                .map(ReportListVo::getVersionKey)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(versionKeys)) {
            return;
        }
        List<String> noticeIds = versionKeys.stream()
                .filter(versionKey -> StringUtils.startsWith(versionKey, "NOTICE:"))
                .map(versionKey -> StringUtils.substringAfter(versionKey, "NOTICE:"))
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        List<String> realtimeNoticeIds = versionKeys.stream()
                .filter(versionKey -> StringUtils.startsWith(versionKey, "REALTIME:"))
                .map(versionKey -> StringUtils.substringAfter(versionKey, "REALTIME:"))
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(noticeIds) && CollectionUtils.isEmpty(realtimeNoticeIds)) {
            return;
        }

        List<ReportListVo> children = indicatorDataDao.selectReportSubList(
                noticeIds,
                realtimeNoticeIds,
                query.getOrgCode(),
                query.getReportYear()
        );
        if (children == null) {
            children = Collections.emptyList();
        }

        Map<String, String> noticeForms = noticeIds.isEmpty()
                ? Collections.emptyMap() : queryHistoryForms("定期");
        Map<String, String> realtimeForms = realtimeNoticeIds.isEmpty() && noticeIds.isEmpty()
                ? Collections.emptyMap() : queryHistoryForms("变更");
        if (!noticeIds.isEmpty()) {
            noticeForms.putAll(realtimeForms);
        }
        // 历史展示沿用整条变更快照的表单目录范围，不将其解释为本次实际修改的字段差异。
        HistoryFormLabels realtimeLabels = buildHistoryFormLabels(String.join(";", realtimeForms.keySet()), realtimeForms, true);
        // 仅在本次查询内复用相同通知范围的解析结果，不缓存目录到下一次请求。
        Map<String, HistoryFormLabels> annualLabels = new HashMap<>();
        rows.forEach(row -> fillHistoryForms(row, noticeForms, annualLabels, realtimeLabels));
        children.forEach(child -> fillHistoryForms(child, noticeForms, annualLabels, realtimeLabels));

        Map<String, List<ReportListVo>> childrenMap = children.stream()
                .collect(Collectors.groupingBy(ReportListVo::getVersionKey, LinkedHashMap::new, Collectors.toList()));
        childrenMap.values().forEach(this::fillSubVersionName);
        rows.forEach(row -> row.setChildren(childrenMap.getOrDefault(row.getVersionKey(), Collections.emptyList())));
    }

    private Map<String, String> queryHistoryForms(String updateFrequency) {
        // 普通表单按二级，101/103/106/108/109/110按一级整表；频率不变，301仍走附件展示。
        List<IndicatorQueryVo> vos = indicatorDao.selectHistoryForms(updateFrequency);
        Map<String, String> forms = new LinkedHashMap<>();
        if (CollectionUtils.isEmpty(vos)) {
            return forms;
        }
        for (IndicatorQueryVo vo : vos) {
            if (vo != null && StringUtils.isNotBlank(vo.getIndicatorCode())) {
                String code = vo.getIndicatorCode().trim();
                forms.putIfAbsent(code, StringUtils.defaultIfBlank(vo.getIndicatorName(), code).trim());
            }
        }
        return forms;
    }

    private void fillHistoryForms(ReportListVo row, Map<String, String> annualForms,
                                  Map<String, HistoryFormLabels> annualLabels, HistoryFormLabels realtimeLabels) {
        HistoryFormLabels labels = "REALTIME".equals(row.getVersionType()) ? realtimeLabels
                : annualLabels.computeIfAbsent(StringUtils.defaultString(row.getSelectedForm()),
                selectedForm -> buildHistoryFormLabels(selectedForm, annualForms, false));
        row.setSelectedForm(labels.codes());
        row.setSelectedFormNames(labels.names());
    }

    private HistoryFormLabels buildHistoryFormLabels(String selectedForm, Map<String, String> forms, boolean realtime) {
        if (StringUtils.isBlank(selectedForm)) {
            return new HistoryFormLabels(null, null);
        }
        List<String> codes = Arrays.stream(selectedForm.split(";"))
                .map(String::trim)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        // 301 保留原年度附件入口；目录缺项时保留原 code，避免静默缩小通知范围。
        String names = codes.stream()
                .map(code -> !realtime && "3010000".equals(code) ? "其他" : forms.getOrDefault(code, code))
                .collect(Collectors.joining(";"));
        return new HistoryFormLabels(StringUtils.defaultIfBlank(String.join(";", codes), null),
                StringUtils.defaultIfBlank(names, null));
    }

    private record HistoryFormLabels(String codes, String names) {
    }

    private void fillSubVersionName(List<ReportListVo> children) {
        for (int i = 0; i < children.size(); i++) {
            children.get(i).setSubVersionName("sub版本" + (children.size() - i));
        }
    }

    @Override
    public List<String> getCsrcRegionName() {
        //查询当前登录用户的辖区
        getCurrentUserRegionQuery();
        return indicatorDataDao.getCsrcRegionName(getCurrentUserRegionQuery());
    }

    @Override
    public IndicatorCardVo getIndicatorCard(String noticeId) {

        // 查询年度通知机构及审批状态
        List<WorkNoticeOrgInfo> orgInfoList = Optional.ofNullable(workNoticeDao.getOrgAuditStatusByYear(noticeId))
                .orElseGet(Collections::emptyList);

        List<WorkNoticeOrgInfo> validOrgInfoList = orgInfoList.stream()
                .filter(Objects::nonNull)
                .filter(orgInfo -> StringUtils.isNotBlank(orgInfo.getOrgCode()))
                .collect(Collectors.toList());

        Set<String> submittedStatuses = Set.of("SUBMITTED", "REJECT", "PASS", "SEALED");
        long submittedOrgCount = validOrgInfoList.stream()
                .map(WorkNoticeOrgInfo::getAuditStatus)
                .filter(StringUtils::isNotBlank)
                .map(String::trim)
                .filter(submittedStatuses::contains)
                .count();
        long overdueUnsubmittedOrgCount = validOrgInfoList.stream()
                .map(WorkNoticeOrgInfo::getAuditStatus)
                .filter("OVERDUE"::equals)
                .count();
        long pendingReviewUpdateCount = validOrgInfoList.stream()
                .map(WorkNoticeOrgInfo::getAuditStatus)
                .filter("SUBMITTED"::equals)
                .count();
        long passOrgCount = validOrgInfoList.stream()
                .map(WorkNoticeOrgInfo::getAuditStatus)
                .filter("PASS"::equals)
                .count();
        long nonSubmittedCount = validOrgInfoList.stream()
                .map(WorkNoticeOrgInfo::getAuditStatus)
                .filter("NON_SUBMITTED"::equals)
                .count();

        IndicatorCardVo indicatorCardVo = new IndicatorCardVo();
        indicatorCardVo.setYear(validOrgInfoList.get(0).getReportYear());
        indicatorCardVo.setCurrentYearNotifiedOrgCount(validOrgInfoList.size());
        indicatorCardVo.setSubmittedOrgCount(Math.toIntExact(submittedOrgCount));
        indicatorCardVo.setOverdueUnsubmittedOrgCount(Math.toIntExact(overdueUnsubmittedOrgCount));
        indicatorCardVo.setPendingReviewUpdateCount(Math.toIntExact(pendingReviewUpdateCount));
        indicatorCardVo.setPassOrgCount(Math.toIntExact(passOrgCount));
        indicatorCardVo.setNonSubmittedCount(Math.toIntExact(nonSubmittedCount));
        return indicatorCardVo;
    }

    @Override
    public List<RegulatorReportListVo> getRegulatorReportList(RegulatorReportListQuery query) {
        if (StringUtils.isBlank(query.getCsrcRegionName())) {
            //判断当前登录用户的证监局
            query.setIdIssAgcy(getCurrentUserRegionQuery());
        }
        if (StringUtils.isNotBlank(query.getNoticeId()) && "变更".equals(query.getNoticeId())) {
            query.setNoticeId(null);
            query.setVersionType("REALTIME");
        }
        List<RegulatorReportListVo> rows = indicatorDataDao.selectRegulatorReportList(query);
        if (CollectionUtils.isNotEmpty(rows)) {
            Map<String, String> realtimeForms = queryHistoryForms("变更");
            Map<String, String> noticeForms = queryHistoryForms("定期");
            noticeForms.putAll(realtimeForms);
            HistoryFormLabels realtimeLabels = buildHistoryFormLabels(
                    String.join(";", realtimeForms.keySet()), realtimeForms, true);
            for (RegulatorReportListVo row : rows) {
                HistoryFormLabels labels = "REALTIME".equals(row.getVersionType()) ? realtimeLabels
                        : buildHistoryFormLabels(row.getSelectedForm(), noticeForms, false);
                row.setSelectedForm(labels.codes());
                row.setSelectedFormNames(labels.names());
            }
        }
        return rows;

    }

    @Override
    public DocUtil.DownloadFile downloadRegulatorReportList(RegulatorReportListQuery query) {
        List<RegulatorReportListVo> reportList = this.getRegulatorReportList(query);
        List<List<String>> rows = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(reportList)) {
            for (RegulatorReportListVo report : reportList) {
                rows.add(List.of(
                        exportText(report.getTitle()),
                        report.getStartMonth() != null && report.getEndMonth() != null
                                ? report.getStartMonth() + " 至 " + report.getEndMonth()
                                : exportText(report.getReportYear()),
                        exportText(report.getOrgName()),
                        exportText(report.getOrgCode()),
                        exportText(report.getOrgType()),
                        exportText(report.getCsrcRegionName()),
                        exportDateTime(report.getUpdateTime()),
                        reportStatusLabel(report.getStatus())
                ));
            }
        }

        return DocUtil.buildXlsxDownloadFile(
                "报送结果.xlsx",
                List.of(new DocUtil.SheetData(
                        "报送结果",
                        REGULATOR_REPORT_LIST_EXPORT_HEADERS,
                        rows
                ))
        );
    }

    private String exportText(String value) {
        return StringUtils.defaultString(value);
    }

    private String exportDateTime(LocalDateTime value) {
        return value == null ? "" : value.format(RegexValidateUtils.DATE_TIME);
    }

    private String reportStatusLabel(String value) {
        switch (StringUtils.defaultString(value)) {
            case "NON_SUBMITTED":
                return "待提交";
            case "SUBMITTED":
                return "待审核";
            case "REJECT":
                return "已驳回";
            case "PASS":
                return "已通过";
            case "SEALED":
                return "已封版";
            case "OVERDUE":
                return "已延期";
            default:
                return exportText(value);
        }
    }

    @Override
    public List<DictItemInfo> getOrgTypeDict() {
        return indicatorDataDao.getDictItemByDictCode("ORG_TYPE");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String regulatorBatchAudit(RegulatorAuditRequest request) {
        validateRegulatorAuditRequest(request);
        String userId = getCurrentUserId();
        request.setUserId(userId);
        String opinion = StringUtils.trimToNull(request.getOpinion());
        batchUpdateRegulatorAuditStatus(request.getAuditList(), request.getAuditStatus(), opinion, userId);
        if ("PASS".equals(request.getAuditStatus())) {
            log.info("审批通过的数据共{}条", request.getAuditList().size());
            // 月度任务仅更新审核状态，不同步指标数据
            List<RegulatorAuditOrgRequest> synchronizeAuditList = excludeMonthlyNoticeAudits(request.getAuditList());

            log.info("要同步的数据{}条", synchronizeAuditList.size());
            // 审核事务提交后，异步同步通知关联表单和无通知的实时表单数据
            asyncSynchronizeData(synchronizeAuditList);
        }

        return "审核成功";
    }

    @Override
    public String regulatorBatchUrge(List<RegulatorAuditOrgRequest> request) {
        validateRegulatorUrgeRequest(request);
        for (int start = 0; start < request.size(); start += REGULATOR_AUDIT_BATCH_SIZE) {
            int end = Math.min(start + REGULATOR_AUDIT_BATCH_SIZE, request.size());
            workNoticeDao.batchUpdateUrge(
                    request.subList(start, end)
            );
        }
        return "催办成功";
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String regulatorBatchSeal(RegulatorAuditOrgRequest request) {
        RegulatorReportListQuery query = new RegulatorReportListQuery();
        query.setNoticeId(request.getNoticeId());
        List<RegulatorReportListVo> regulatorReportList = this.getRegulatorReportList(query);
        if (CollectionUtils.isNotEmpty(regulatorReportList)) {
            String annualTable = recordTableName(true);
            String realTimeTable = recordTableName(false);
            for (int start = 0; start < regulatorReportList.size(); start += REGULATOR_AUDIT_BATCH_SIZE) {
                int end = Math.min(start + REGULATOR_AUDIT_BATCH_SIZE, regulatorReportList.size());
                //新增：封板操作只对审核通过的机构进行状态调整
                workNoticeDao.batchUpdateSealByVersion(annualTable,
                        regulatorReportList.subList(start, end)
                );
                //实时表的下发通知的报送数据也进行封版
                workNoticeDao.batchUpdateSealByVersion(realTimeTable,
                        regulatorReportList.subList(start, end)
                );
            }
        }
        return "封版成功";
    }

    private String recordTableName(boolean annual) {
        return annual
                ? "TSGZ_ANNUAL_INDICATOR_REPORT_RECORD"
                : "TSGZ_REALTIME_INDICATOR_REPORT_RECORD";
    }


    @Override
    public List<String> regulatorGetReportYear() {
        return workNoticeDao.getAllReportYear();
    }


    /**
     * 分批更新监管端审核状态，避免审核对象超过 1000 条时单条 SQL 条件过长。
     *
     * @param auditList   审核对象列表
     * @param auditStatus 审核状态
     * @param opinion     审批意见
     * @param userId      当前登录用户 ID
     */
    private void batchUpdateRegulatorAuditStatus(
            List<RegulatorAuditOrgRequest> auditList,
            String auditStatus,
            String opinion,
            String userId
    ) {
        List<RegulatorAuditOrgRequest> noticeAuditList = auditList.stream()
                .filter(item -> "NOTICE".equals(item.getVersionType()))
                .collect(Collectors.toList());
        List<RegulatorAuditOrgRequest> realtimeAuditList = auditList.stream()
                .filter(item -> "REALTIME".equals(item.getVersionType()))
                .collect(Collectors.toList());

        batchUpdateNoticeAuditStatus(noticeAuditList, auditStatus, opinion, userId);
        batchUpdateRealtimeAuditStatus(realtimeAuditList, auditStatus, opinion);
    }

    private void batchUpdateNoticeAuditStatus(
            List<RegulatorAuditOrgRequest> noticeAuditList,
            String auditStatus,
            String opinion,
            String userId
    ) {
        if (CollectionUtils.isEmpty(noticeAuditList)) {
            return;
        }

        // 一个通知可能只包含年度表单、只包含实时表单，也可能同时包含两类表单。
        // 先按通知配置分组：混合表单会同时进入两个分组，分别更新并校验对应的表。
        Map<String, List<String>> noticeFormMap = loadNoticeFormCodeMap(noticeAuditList);
        List<RegulatorAuditOrgRequest> annualAuditList = new ArrayList<>(noticeAuditList.size());
        List<RegulatorAuditOrgRequest> realtimeAuditList = new ArrayList<>(noticeAuditList.size());
        for (RegulatorAuditOrgRequest auditOrg : noticeAuditList) {
            List<String> formCodes = noticeFormMap.get(auditOrg.getNoticeId());
            if (CollectionUtils.isEmpty(formCodes)) {
                throw new BizException("200001", "通知任务表单不存在或未配置: " + auditOrg.getNoticeId());
            }
            boolean hasAnnualForm = hasFormCategory(formCodes, ANNUAL_FORM_CODES);
            boolean hasRealtimeForm = hasFormCategory(formCodes, REALTIME_FORM_CODES);
            if (!hasAnnualForm && !hasRealtimeForm) {
                throw new BizException("200001", "通知任务未配置可审核的表单: " + auditOrg.getNoticeId());
            }
            if (hasAnnualForm) {
                annualAuditList.add(auditOrg);
            }
            if (hasRealtimeForm) {
                realtimeAuditList.add(auditOrg);
            }
        }

        int noticeOrgUpdateCount = 0;
        for (int start = 0; start < noticeAuditList.size(); start += REGULATOR_AUDIT_BATCH_SIZE) {
            int end = Math.min(start + REGULATOR_AUDIT_BATCH_SIZE, noticeAuditList.size());
            noticeOrgUpdateCount += workNoticeDao.batchUpdateRegulatorAuditStatus(
                    noticeAuditList.subList(start, end),
                    auditStatus,
                    opinion,
                    userId
            );
        }
        if (noticeOrgUpdateCount != noticeAuditList.size()) {
            throw new BizException("200001", "存在非待审核或版本不存在的通知任务审核记录");
        }

        int annualRecordUpdateCount = batchUpdateReportAuditStatus(
                recordTableName(true), annualAuditList, auditStatus, opinion);
        if (annualRecordUpdateCount != annualAuditList.size()) {
            throw new BizException("200001", "存在非待审核或版本不存在的年度表单审核记录");
        }

        int realtimeRecordUpdateCount = batchUpdateReportAuditStatus(
                recordTableName(false), realtimeAuditList, auditStatus, opinion);
        if (realtimeRecordUpdateCount != realtimeAuditList.size()) {
            throw new BizException("200001", "存在非待审核或版本不存在的实时表单审核记录");
        }
    }

    /**
     * 判断通知下发的表单是否属于指定一级分类。
     * <p>
     * 普通二级表单代码与一级分类共享前五位，例如 1020101 属于 1020100。
     *
     * @param formCodes    通知下发的表单代码
     * @param categoryCodes 一级分类编码
     * @return 是否包含指定分类的表单
     */
    private boolean hasFormCategory(List<String> formCodes, List<String> categoryCodes) {
        for (String formCode : formCodes) {
            String categoryPrefix = StringUtils.left(StringUtils.trimToNull(formCode), 5);
            if (StringUtils.length(categoryPrefix) < 5) {
                continue;
            }
            if (categoryCodes.stream().anyMatch(categoryCode -> StringUtils.startsWith(categoryCode, categoryPrefix))) {
                return true;
            }
        }
        return false;
    }

    /**
     * 查询通知下发的表单代码，供审核时区分年度、实时和混合表单。
     *
     * @param auditList 通知任务审核记录
     * @return 通知 ID 与表单代码的映射
     */
    private Map<String, List<String>> loadNoticeFormCodeMap(List<RegulatorAuditOrgRequest> auditList) {
        List<String> noticeIds = auditList.stream()
                .map(RegulatorAuditOrgRequest::getNoticeId)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        Map<String, List<String>> noticeFormMap = new HashMap<>();
        for (int start = 0; start < noticeIds.size(); start += SYNC_QUERY_BATCH_SIZE) {
            int end = Math.min(start + SYNC_QUERY_BATCH_SIZE, noticeIds.size());
            List<WorkNoticeInfo> noticeList = workNoticeDao.selectNoticeFormsByIds(noticeIds.subList(start, end));
            for (WorkNoticeInfo notice : CollectionUtils.emptyIfNull(noticeList)) {
                if (notice == null || StringUtils.isBlank(notice.getNoticeId())) {
                    continue;
                }
                List<String> formCodes = splitSelectedFormCodes(notice.getSelectedForm());
                if (CollectionUtils.isNotEmpty(formCodes)) {
                    noticeFormMap.put(notice.getNoticeId(), formCodes);
                }
            }
        }
        return noticeFormMap;
    }

    /**
     * 分批更新报表记录的审核状态。
     *
     * @param tableName   报表记录表名
     * @param auditList   审核记录
     * @param auditStatus 审核状态
     * @param opinion     审批意见
     * @return 实际更新条数
     */
    private int batchUpdateReportAuditStatus(
            String tableName,
            List<RegulatorAuditOrgRequest> auditList,
            String auditStatus,
            String opinion
    ) {
        int updateCount = 0;
        for (int start = 0; start < auditList.size(); start += REGULATOR_AUDIT_BATCH_SIZE) {
            int end = Math.min(start + REGULATOR_AUDIT_BATCH_SIZE, auditList.size());
            updateCount += indicatorDataDao.batchUpdateAnnualReportAuditStatus(
                    tableName,
                    auditList.subList(start, end),
                    auditStatus,
                    opinion
            );
        }
        return updateCount;
    }

    private void batchUpdateRealtimeAuditStatus(
            List<RegulatorAuditOrgRequest> realtimeAuditList,
            String auditStatus,
            String opinion
    ) {
        if (CollectionUtils.isEmpty(realtimeAuditList)) {
            return;
        }
        int realtimeRecordUpdateCount = 0;
        for (int start = 0; start < realtimeAuditList.size(); start += REGULATOR_AUDIT_BATCH_SIZE) {
            int end = Math.min(start + REGULATOR_AUDIT_BATCH_SIZE, realtimeAuditList.size());
            realtimeRecordUpdateCount += indicatorDataDao.batchUpdateRealtimeReportAuditStatus(
                    realtimeAuditList.subList(start, end),
                    auditStatus,
                    opinion
            );
        }
        if (realtimeRecordUpdateCount != realtimeAuditList.size()) {
            throw new BizException("200001", "存在非待审核或版本不存在的实时更新审核记录");
        }
    }

    /**
     * 校验监管端批量审核参数。
     *
     * @param request 批量审核参数
     */
    private void validateRegulatorAuditRequest(RegulatorAuditRequest request) {
        if (request == null) {
            throw new BizException("200001", "审核参数不能为空");
        }
        if (CollectionUtils.isEmpty(request.getAuditList())) {
            throw new BizException("200001", "审核对象不能为空");
        }
        String auditStatus = StringUtils.upperCase(StringUtils.trim(request.getAuditStatus()));
        request.setAuditStatus(auditStatus);
        if (!"REJECT".equals(auditStatus) && !"PASS".equals(auditStatus)) {
            throw new BizException("200001", "审核状态只能为REJECT或PASS");
        }

        String opinion = StringUtils.trimToNull(request.getOpinion());
        if ("REJECT".equals(auditStatus) && StringUtils.isBlank(opinion)) {
            throw new BizException("200001", "退回时审批意见不能为空");
        }
        if (StringUtils.length(opinion) > 500) {
            throw new BizException("200001", "审批意见不能超过500个字符");
        }

        for (int i = 0; i < request.getAuditList().size(); i++) {
            RegulatorAuditOrgRequest auditOrg = request.getAuditList().get(i);
            if (auditOrg == null) {
                throw new BizException("200001", "第" + (i + 1) + "个审核对象不能为空");
            }
            if (StringUtils.isBlank(auditOrg.getOrgCode())) {
                throw new BizException("200001", "第" + (i + 1) + "个审核对象机构代码不能为空");
            }
            String versionType = StringUtils.upperCase(StringUtils.trim(auditOrg.getVersionType()));
            auditOrg.setVersionType(versionType);
            if (!"NOTICE".equals(versionType) && !"REALTIME".equals(versionType)) {
                throw new BizException("200001", "第" + (i + 1) + "个审核对象版本类型只能为NOTICE或REALTIME");
            }
            if (StringUtils.isBlank(auditOrg.getReportVersion())) {
                throw new BizException("200001", "第" + (i + 1) + "个审核对象版本号不能为空");
            }
        }
    }

    /**
     * 校验监管端批量催办参数。
     *
     * @param request 批量催办对象列表
     */
    private void validateRegulatorUrgeRequest(List<RegulatorAuditOrgRequest> request) {
        if (CollectionUtils.isEmpty(request)) {
            throw new BizException("200001", "请勾选数据");
        }
        for (int i = 0; i < request.size(); i++) {
            RegulatorAuditOrgRequest urgeOrg = request.get(i);
            if (urgeOrg == null) {
                throw new BizException("200001", "第" + (i + 1) + "个催办对象不能为空");
            }
            if (StringUtils.isBlank(urgeOrg.getNoticeId())) {
                throw new BizException("200001", "第" + (i + 1) + "个催办对象通知id不能为空");
            }
            if (StringUtils.isBlank(urgeOrg.getOrgCode())) {
                throw new BizException("200001", "第" + (i + 1) + "个催办对象机构代码不能为空");
            }
        }
    }

    /**
     * 排除月度任务的审核记录，月度任务只更新审核状态，不参与指标数据同步。
     *
     * @param auditList 审核记录列表
     * @return 需要同步的审核记录列表
     */
    private List<RegulatorAuditOrgRequest> excludeMonthlyNoticeAudits(
            List<RegulatorAuditOrgRequest> auditList
    ) {
        boolean hasNoticeAudit = auditList.stream()
                .anyMatch(item -> item != null && "NOTICE".equals(item.getVersionType()));
        if (!hasNoticeAudit) {
            return auditList;
        }
        List<String> monthlyNoticeIds = workNoticeDao.selectMonthlyNoticeIds();
        if (CollectionUtils.isEmpty(monthlyNoticeIds)) {
            return auditList;
        }
        Set<String> monthlyNoticeIdSet = new HashSet<>(monthlyNoticeIds);
        return auditList.stream()
                .filter(item -> item == null
                        || !"NOTICE".equals(item.getVersionType())
                        || !monthlyNoticeIdSet.contains(item.getNoticeId()))
                .collect(Collectors.toList());
    }

    /**
     * 提交异步同步任务。
     * <p>
     * 当前方法通常在审核事务内调用，因此优先等事务提交成功后再启动同步，避免异步线程读到未提交数据。
     *
     * @param auditList 审核记录列表
     */
    private void asyncSynchronizeData(List<RegulatorAuditOrgRequest> auditList) {
        if (CollectionUtils.isEmpty(auditList)) {
            return;
        }

        List<RegulatorAuditOrgRequest> syncAuditList = new ArrayList<>(auditList);
        Runnable task = () -> {
            try {
                synchronizeData(syncAuditList);
            } catch (Exception e) {
                log.error("审核通过数据异步同步表单数据失败", e);
            }
        };

        // 异步任务优先在事务提交成功后执行，避免读取未提交数据
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    submitSynchronizeTask(task);
                }
            });
            return;
        }

        submitSynchronizeTask(task);
    }

    /**
     * 提交同步任务到指标数据同步线程池。
     *
     * @param task 同步任务
     */
    private void submitSynchronizeTask(Runnable task) {
        try {
            indicatorDataSyncExecutor.execute(task);
        } catch (Exception e) {
            log.error("提交审核通过数据异步同步任务失败", e);
        }
    }

    /**
     * 同步监管端审核通过的数据。
     * <p>
     * 年报数据和实时报送数据都会在这里统一触发，调用方负责决定同步时机。
     *
     * @param auditList 审核记录列表
     */
    private void synchronizeData(List<RegulatorAuditOrgRequest> auditList) {
        long methodStart = System.currentTimeMillis();
        int auditCount = CollectionUtils.size(auditList);
        long noticeCount = CollectionUtils.emptyIfNull(auditList).stream()
                .filter(Objects::nonNull)
                .map(RegulatorAuditOrgRequest::getNoticeId)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .count();
        long orgCount = CollectionUtils.emptyIfNull(auditList).stream()
                .filter(Objects::nonNull)
                .map(RegulatorAuditOrgRequest::getOrgCode)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .count();
        long versionCount = CollectionUtils.emptyIfNull(auditList).stream()
                .filter(Objects::nonNull)
                .map(RegulatorAuditOrgRequest::getReportVersion)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .count();
        String phase = "实时表单";
        log.info("审核通过数据同步开始：auditCount={}, noticeCount={}, orgCount={}, versionCount={}",
                auditCount, noticeCount, orgCount, versionCount);
        try {
            long phaseStart = System.currentTimeMillis();
            synchronizeRealTimeData(auditList);
            log.info("审核通过数据同步-实时表单完成：elapsedMs={}", System.currentTimeMillis() - phaseStart);

            phase = "年度表单";
            phaseStart = System.currentTimeMillis();
            synchronizeAnnualData(auditList);
            log.info("审核通过数据同步-年度表单完成：elapsedMs={}", System.currentTimeMillis() - phaseStart);

            log.info("审核通过数据同步完成：auditCount={}, noticeCount={}, orgCount={}, versionCount={}, elapsedMs={}",
                    auditCount, noticeCount, orgCount, versionCount, System.currentTimeMillis() - methodStart);
        } catch (RuntimeException e) {
            log.error("审核通过数据同步失败：phase={}, auditCount={}, noticeCount={}, orgCount={}, versionCount={}, elapsedMs={}",
                    phase, auditCount, noticeCount, orgCount, versionCount, System.currentTimeMillis() - methodStart, e);
            throw e;
        }
    }

    /**
     * 同步通知关联的年度和实时表单数据到指标数据表。
     * 使用通知 ID 和报送版本号筛选待同步记录。
     *
     * @param noticeAuditList 通知任务审核记录
     */
    @Override
    public void synchronizeAnnualData(List<RegulatorAuditOrgRequest> noticeAuditList) {
        List<RegulatorAuditOrgRequest> pendingSyncRequests = selectPendingSyncRequests(noticeAuditList, "NOTICE");
        if (CollectionUtils.isEmpty(pendingSyncRequests)) {
            return;
        }

        // 待同步请求已经按版本去重，年度、实时记录使用同一批版本号，保证混合通知的数据都能同步。
        List<String> versionList = pendingSyncRequests.stream()
                .map(RegulatorAuditOrgRequest::getReportVersion)
                .collect(Collectors.toList());
        Set<String> requestedNoticeIds = pendingSyncRequests.stream()
                .map(RegulatorAuditOrgRequest::getNoticeId)
                .collect(Collectors.toSet());
        List<IndicatorData> saveList = new ArrayList<>();
        Map<IndicatorDataSyncKey, Set<String>> deletePrefixMap = new LinkedHashMap<>();
        Map<String, List<String>> noticeFormMap = new HashMap<>();
        Set<String> queriedNoticeIds = new HashSet<>();

        // 每批查询后立即转换，避免同时持有全部年度和实时报送 JSON。
        for (int start = 0; start < versionList.size(); start += SYNC_QUERY_BATCH_SIZE) {
            int end = Math.min(start + SYNC_QUERY_BATCH_SIZE, versionList.size());
            List<String> currentVersions = versionList.subList(start, end);
            List<AnnualIndicatorReportRecord> annualList = indicatorReportRecordDao.selectAnnualByVersions(currentVersions);
            // 仅对实际存在的年度记录读取表单配置；同一通知跨批次出现时复用本次任务的查询结果。
            loadNoticeFormMap(annualList, requestedNoticeIds, noticeFormMap, queriedNoticeIds);
            for (AnnualIndicatorReportRecord record : CollectionUtils.emptyIfNull(annualList)) {
                if (record == null || StringUtils.isBlank(record.getOrgCode())
                        || StringUtils.isBlank(record.getReportYear())) {
                    continue;
                }

                List<String> formCodes = noticeFormMap.get(record.getNoticeId());
                if (CollectionUtils.isEmpty(formCodes)) {
                    continue;
                }

                List<IndicatorData> indicatorDataList = toIndicatorDataList(record, formCodes);
                if (CollectionUtils.isNotEmpty(indicatorDataList)) {
                    saveList.addAll(indicatorDataList);
                    mergeDeleteCondition(deletePrefixMap, record.getOrgCode(), record.getReportYear(), indicatorDataList);
                }
            }

            List<RealtimeIndicatorReportRecord> realTimeList = indicatorReportRecordDao.selectRealTimeByVersions(currentVersions);
            for (RealtimeIndicatorReportRecord record : CollectionUtils.emptyIfNull(realTimeList)) {
                if (record == null || StringUtils.isBlank(record.getNoticeId())
                        || StringUtils.isBlank(record.getOrgCode()) || StringUtils.isBlank(record.getReportYear())) {
                    continue;
                }

                List<IndicatorData> indicatorDataList = toIndicatorDataList(record);
                if (CollectionUtils.isNotEmpty(indicatorDataList)) {
                    saveList.addAll(indicatorDataList);
                    mergeDeleteCondition(deletePrefixMap, record.getOrgCode(), record.getReportYear(), indicatorDataList);
                }
            }
        }

        replaceSynchronizedIndicatorData(saveList, deletePrefixMap, "任务表单");
    }

    @Override
    public List<RegulatorAuditOrgRequest> getVersionByNoticeId(String noticeId) {
        return indicatorReportRecordDao.getVersionByNoticeId(noticeId);
    }

    @Override
    public String getDataTypeByName(String dataName) {
        return indicatorDataDao.getDictDataTypeByName(dataName);
    }


    /**
     * 将实时表单报送记录同步到指标明细表。
     * <p>
     * 同步时先删除同机构、同年度下本次转换成功的实时表单指标分类，再插入新的指标明细数据。
     *
     * @param realtimeAuditList 实时表单审核记录
     */
    private void synchronizeRealTimeData(List<RegulatorAuditOrgRequest> realtimeAuditList) {
        // 按版本类型筛选实时表单请求，已同步版本由公共筛选逻辑排除。
        List<RegulatorAuditOrgRequest> pendingSyncRequests = selectPendingSyncRequests(realtimeAuditList, "REALTIME");
        if (CollectionUtils.isEmpty(pendingSyncRequests)) {
            return;
        }

        List<String> versionList = pendingSyncRequests.stream()
                .map(RegulatorAuditOrgRequest::getReportVersion)
                .collect(Collectors.toList());
        List<IndicatorData> saveList = new ArrayList<>();
        Map<IndicatorDataSyncKey, Set<String>> deletePrefixMap = new LinkedHashMap<>();
        // 分批限制查询参数和报送 JSON 加载量；删除范围跨批次归并，最后统一覆盖写入。
        for (int start = 0; start < versionList.size(); start += SYNC_QUERY_BATCH_SIZE) {
            int end = Math.min(start + SYNC_QUERY_BATCH_SIZE, versionList.size());
            List<RealtimeIndicatorReportRecord> realTimeList = indicatorReportRecordDao.selectRealTimeByVersions(
                    versionList.subList(start, end));
            for (RealtimeIndicatorReportRecord record : CollectionUtils.emptyIfNull(realTimeList)) {
                if (record == null || StringUtils.isBlank(record.getOrgCode())
                        || StringUtils.isBlank(record.getReportYear())) {
                    continue;
                }

                List<IndicatorData> indicatorDataList = toIndicatorDataList(record);
                if (CollectionUtils.isNotEmpty(indicatorDataList)) {
                    saveList.addAll(indicatorDataList);
                    mergeDeleteCondition(deletePrefixMap, record.getOrgCode(), record.getReportYear(), indicatorDataList);
                }
            }
        }

        replaceSynchronizedIndicatorData(saveList, deletePrefixMap, "实时表单");
    }


    /**
     * 筛选需要同步到指标明细表的审核记录。
     * <p>
     * 按 versionType 分流：NOTICE 为年度表单，REALTIME 为实时表单；报送版本号不能为空。
     * 已经同步到 TSGZ_INDICATOR_DATA 的版本会被跳过。
     *
     * @param auditList   审核记录列表
     * @param versionType 版本类型：NOTICE-年度表单，REALTIME-实时表单
     * @return 待同步的审核记录
     */
    private List<RegulatorAuditOrgRequest> selectPendingSyncRequests(
            List<RegulatorAuditOrgRequest> auditList, String versionType
    ) {
        if (CollectionUtils.isEmpty(auditList)) {
            return Collections.emptyList();
        }

        // 先筛选并按版本去重，再访问数据库；保留同一版本首次出现的审核请求及其顺序。
        Map<String, RegulatorAuditOrgRequest> validRequests = new LinkedHashMap<>();
        for (RegulatorAuditOrgRequest item : auditList) {
            if (item == null || StringUtils.isBlank(item.getReportVersion())
                    || !StringUtils.equals(versionType, item.getVersionType())) {
                continue;
            }
            validRequests.putIfAbsent(item.getReportVersion(), item);
        }
        if (validRequests.isEmpty()) {
            return Collections.emptyList();
        }

        // 只检查本次候选版本，避免每次同步都传输、构建全部历史版本的集合。
        List<String> candidateVersions = new ArrayList<>(validRequests.keySet());
        Set<String> synchronizedVersions = new HashSet<>();
        for (int start = 0; start < candidateVersions.size(); start += SYNC_QUERY_BATCH_SIZE) {
            int end = Math.min(start + SYNC_QUERY_BATCH_SIZE, candidateVersions.size());
            List<String> existingVersions = indicatorDataDao.selectExistingReportVersions(
                    candidateVersions.subList(start, end));
            synchronizedVersions.addAll(CollectionUtils.emptyIfNull(existingVersions));
        }
        return validRequests.values().stream()
                .filter(item -> !synchronizedVersions.contains(item.getReportVersion()))
                .collect(Collectors.toList());
    }

    /**
     * 按需加载年度记录对应的通知表单配置，缓存仅在本次同步任务内有效。
     *
     * @param annualList         当前批次年度记录
     * @param requestedNoticeIds 本次审核请求涉及的通知 ID，保持原有通知筛选范围
     * @param noticeFormMap      按通知 ID 缓存的表单代码
     * @param queriedNoticeIds   已查询的通知 ID，包含不存在或未配置表单的通知，避免重复查询
     */
    private void loadNoticeFormMap(
            List<AnnualIndicatorReportRecord> annualList,
            Set<String> requestedNoticeIds,
            Map<String, List<String>> noticeFormMap,
            Set<String> queriedNoticeIds
    ) {
        if (CollectionUtils.isEmpty(annualList)) {
            return;
        }
        List<String> noticeIds = annualList.stream()
                .filter(Objects::nonNull)
                .filter(record -> StringUtils.isNotBlank(record.getOrgCode())
                        && StringUtils.isNotBlank(record.getReportYear()))
                .map(AnnualIndicatorReportRecord::getNoticeId)
                .filter(StringUtils::isNotBlank)
                .filter(requestedNoticeIds::contains)
                .filter(noticeId -> !queriedNoticeIds.contains(noticeId))
                .distinct()
                .collect(Collectors.toList());
        for (int start = 0; start < noticeIds.size(); start += SYNC_QUERY_BATCH_SIZE) {
            int end = Math.min(start + SYNC_QUERY_BATCH_SIZE, noticeIds.size());
            List<String> currentNoticeIds = noticeIds.subList(start, end);
            // 专用查询只读取 noticeId、selectedForm，避免加载通知正文等无关字段。
            List<WorkNoticeInfo> noticeList = workNoticeDao.selectNoticeFormsByIds(currentNoticeIds);
            queriedNoticeIds.addAll(currentNoticeIds);
            for (WorkNoticeInfo notice : CollectionUtils.emptyIfNull(noticeList)) {
                if (notice == null || StringUtils.isBlank(notice.getNoticeId())) {
                    continue;
                }
                List<String> formCodes = splitSelectedFormCodes(notice.getSelectedForm());
                if (CollectionUtils.isNotEmpty(formCodes)) {
                    noticeFormMap.put(notice.getNoticeId(), formCodes);
                }
            }
        }
    }

    /**
     * 拆分通知配置中的表单代码。
     *
     * @param selectedForm 数据库中以分号分隔的表单代码
     * @return 表单代码列表
     */
    private List<String> splitSelectedFormCodes(String selectedForm) {
        if (StringUtils.isBlank(selectedForm)) {
            return Collections.emptyList();
        }
        return Arrays.stream(StringUtils.split(selectedForm, ';'))
                .map(StringUtils::trimToNull)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * 合并指标明细覆盖删除条件。
     * <p>
     * 删除范围由实际成功转换出的指标代码前五位反推，避免无效表单代码或解析失败的表单误删已有数据。
     *
     * @param deletePrefixMap   按机构、年度累积的指标前缀集合
     * @param orgCode           机构代码
     * @param reportYear        报送年度
     * @param indicatorDataList 已转换成功的指标明细数据
     */
    private void mergeDeleteCondition(
            Map<IndicatorDataSyncKey, Set<String>> deletePrefixMap,
            String orgCode,
            String reportYear,
            List<IndicatorData> indicatorDataList
    ) {
        if (StringUtils.isBlank(orgCode) || StringUtils.isBlank(reportYear)
                || CollectionUtils.isEmpty(indicatorDataList)) {
            return;
        }

        Set<String> indicatorCodePrefixes = indicatorDataList.stream()
                .filter(Objects::nonNull)
                .map(IndicatorData::getIndicatorCode)
                .filter(code -> StringUtils.length(code) >= 5)
                .map(code -> code.substring(0, 5))
                .collect(Collectors.toCollection(LinkedHashSet::new));
        if (indicatorCodePrefixes.isEmpty()) {
            return;
        }

        // 全程用 Set 归并，避免每条报送记录都将已累积的前缀在 List 和 Set 间复制。
        IndicatorDataSyncKey conditionKey = new IndicatorDataSyncKey(orgCode, reportYear);
        deletePrefixMap.computeIfAbsent(conditionKey, key -> new LinkedHashSet<>()).addAll(indicatorCodePrefixes);
    }

    /**
     * 以机构和年度作为覆盖范围的分组键，避免手工拼接字符串作为复合键。
     */
    private record IndicatorDataSyncKey(String orgCode, String reportYear) {
    }

    /**
     * 统一执行已转换指标的覆盖写入，删除和插入均沿用现有分批策略。
     *
     * @param saveList        所有查询批次转换成功的指标
     * @param deletePrefixMap 按机构、年度归并的指标前缀
     * @param sourceName      同步来源，用于记录完成日志
     */
    private void replaceSynchronizedIndicatorData(
            List<IndicatorData> saveList,
            Map<IndicatorDataSyncKey, Set<String>> deletePrefixMap,
            String sourceName
    ) {
        if (CollectionUtils.isEmpty(saveList) || deletePrefixMap.isEmpty()) {
            return;
        }
        List<IndicatorDataDeleteCondition> deleteConditions = new ArrayList<>(deletePrefixMap.size());
        deletePrefixMap.forEach((key, prefixes) -> {
            IndicatorDataDeleteCondition condition = new IndicatorDataDeleteCondition();
            condition.setOrgCode(key.orgCode());
            condition.setReportYear(key.reportYear());
            // 仅在交给 DAO 前转为 List，同一覆盖范围跨查询批次只生成一次删除条件。
            condition.setIndicatorCodePrefixes(new ArrayList<>(prefixes));
            deleteConditions.add(condition);
        });

        // 必须先汇总所有批次的删除范围，再统一删除、分批插入；逐批删写会删除前批刚插入的数据。
        int deleteCount = deleteIndicatorDataInChunks(deleteConditions);
        saveBatchInChunks(saveList);
        log.info("{}同步完成：deleteCount={}, addCount={}", sourceName, deleteCount, saveList.size());
    }

    /**
     * 按批次删除需要被同步数据覆盖的指标明细数据。
     *
     * @param deleteConditions 删除条件列表
     * @return 实际删除的数据条数
     */
    private int deleteIndicatorDataInChunks(List<IndicatorDataDeleteCondition> deleteConditions) {
        log.info("删除条件列表是：{}", deleteConditions);
        int deleteCount = 0;
        for (int start = 0; start < deleteConditions.size(); start += REGULATOR_AUDIT_BATCH_SIZE) {
            int end = Math.min(start + REGULATOR_AUDIT_BATCH_SIZE, deleteConditions.size());
            deleteCount += indicatorDataDao.deleteByConditions(deleteConditions.subList(start, end));
        }
        return deleteCount;
    }

    /**
     * 获取当前登录用户 ID，作为监管端审核操作人。
     *
     * @return 当前登录用户 ID
     */
    private String getCurrentUserId() {
        TrustedPrincipal currentUser = AuthContextHolder.getPrincipal();
        if (currentUser == null || StringUtils.isBlank(currentUser.getUserNo())) {
            throw new BizException("200001", "获取用户信息失败");
        }
        return currentUser.getUserNo();
    }


    /**
     * 获取当前登录证监局用户所属辖区。
     *
     * @return 证监局用户的 idIssAgcy，例如“上海”“北京”；非证监局用户返回空
     */
    @Override
    public String getCurrentUserRegionQuery() {
        String name = null;
        TrustedPrincipal principal = currentPrincipal();
        String roleNames = currentRoleNames(principal);
        if (roleNames.contains("证监局")) {
            name = currentIdIssAgcy(principal);
        }
        return name;
    }

    private String currentRoleNames(TrustedPrincipal principal) {
        if (principal == null || org.springframework.util.CollectionUtils.isEmpty(principal.getAuthRoles())) {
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

    private TrustedPrincipal currentPrincipal() {
        try {
            return AuthContextHolder.getPrincipal();
        } catch (RuntimeException ignored) {
            return null;
        }
    }


    private List<IndicatorData> convertFormDataToIndicatorData(
            String categoryCode,
            JsonNode data,
            String orgCode,
            String reportYear,
            String reportPeriod,
            boolean validate,
            String orgType
    ) {
        if (StringUtils.isBlank(categoryCode) || data == null || data.isNull()
                || data.isMissingNode() || data.isEmpty() || CATEGORY_CUSTOM_FORM.equals(categoryCode)) {
            return Collections.emptyList();
        }

        switch (categoryCode) {
            case CATEGORY_ORG_BASIC: {
                OrgBasicInfoDTO orgBasicInfo = objectMapper.convertValue(data, OrgBasicInfoDTO.class);
                if (validate) {
                    orgBasicInfo.validate("save", orgType);
                }
                // 公司名称使用注解中的指标代码，通过父级 ID 区分每一项。
                List<IndicatorData> dataList = toIndicatorDataList(
                        orgBasicInfo, orgCode, reportYear, reportPeriod, null, Set.of("1010109"));
                long parentId = 101000001L;
                for (IndicatorData item : dataList) {
                    if ("1010109".equals(item.getIndicatorCode())) {
                        item.setParentId(String.valueOf(parentId++));
                    }
                }
                return dataList;
            }
            case CATEGORY_STAFF_INPUT:
                return convertSingle(data, orgCode, reportYear, reportPeriod, StaffInput.class, orgType, validate);
            case CATEGORY_IT_GOV_COMMITTEE: {
                ItGovCommittee committee = objectMapper.convertValue(data, ItGovCommittee.class);
                if (validate) {
                    committee.validate("save", orgType);
                }
                List<IndicatorData> dataList = new ArrayList<>(
                        toIndicatorDataList(committee, orgCode, reportYear, reportPeriod, null));
                appendChildList(dataList, committee.getCommitteeMeetings(), orgCode, reportYear,
                        reportPeriod, ORG_COMMITTEE_MEETING_PARENT_PREFIX);
                return dataList;
            }
            case CATEGORY_IT_LEADER:
                return convertSingle(data, orgCode, reportYear, reportPeriod, ItLeaderInfo.class, orgType, validate);
            case CATEGORY_IT_DEPARTMENT: {
                List<DepartmentDutyInfo> departments = objectMapper.convertValue(data,
                        new TypeReference<List<DepartmentDutyInfo>>() {
                        });
                if (validate) {
                    validateList(departments, "save", orgType);
                }

                List<IndicatorData> dataList = new ArrayList<>();
                long relationCode = 102040201L;
                for (int index = 0; index < departments.size(); index++) {
                    DepartmentDutyInfo department = departments.get(index);
                    if (department == null) {
                        continue;
                    }
                    String parentId = categoryCode + String.format("%02d", index + 1);
                    List<IndicatorData> departmentData = toIndicatorDataList(
                            department, orgCode, reportYear, reportPeriod, parentId, Set.of("1020402"));
                    for (IndicatorData item : departmentData) {
                        if ("1020402".equals(item.getIndicatorCode())) {
                            if (StringUtils.isBlank(item.getIndicatorValue())) {
                                continue;
                            }
                            String itemParentId = String.valueOf(relationCode++);
                            dataList.add(buildRelationIndicatorData(
                                    orgCode, reportYear, reportPeriod, parentId, itemParentId));
                            item.setParentId(itemParentId);
                        }
                        dataList.add(item);
                    }
                }
                return dataList;
            }
            case CATEGORY_CAPITAL_INVESTMENT:
                return convertSingle(data, orgCode, reportYear, reportPeriod, CapitalInvestmentDTO.class, orgType, validate);
            case CATEGORY_INTERNET_RESOURCE: {
                InternetResourceInfoDTO resources = objectMapper.convertValue(
                        InternetResourceFormData.normalize(data), InternetResourceInfoDTO.class);
                if (validate) {
                    resources.validate("save", orgType);
                }
                List<IndicatorData> dataList = new ArrayList<>();
                appendChildList(dataList, resources.getExitAddresses(), orgCode, reportYear, reportPeriod, categoryCode);
                // 每个主域名使用独立父级编号，保留台账查询使用的原始指标代码。
                int index = 1;
                for (String domain : CollectionUtils.emptyIfNull(resources.getMainDomain())) {
                    if (StringUtils.isNotBlank(domain)) {
                        String parentId = INTERNET_MAIN_DOMAIN_CODE + String.format("%02d", index++);
                        dataList.add(buildIndicatorData(orgCode, reportYear, reportPeriod, parentId,
                                INTERNET_MAIN_DOMAIN_CODE, domain, null));
                    }
                }
                return dataList;
            }
            case CATEGORY_CLOUD_PLATFORM:
            case CATEGORY_NETWORK_DEVICE:
            case CATEGORY_WEBSITE: {
                Class<?> itemType = switch (categoryCode) {
                    case CATEGORY_CLOUD_PLATFORM -> CloudPlatformInfo.class;
                    case CATEGORY_NETWORK_DEVICE -> NetDeviceInfo.class;
                    default -> WebsiteDTO.class;
                };
                List<?> items = objectMapper.convertValue(data,
                        objectMapper.getTypeFactory().constructCollectionType(List.class, itemType));
                if (validate) {
                    validateList(items, "save", orgType);
                }
                List<IndicatorData> dataList = new ArrayList<>();
                long parentId = CATEGORY_WEBSITE.equals(categoryCode)
                        ? 108010001L : Long.parseLong(categoryCode) * 100 + 1;
                for (Object item : items) {
                    dataList.addAll(toIndicatorDataList(item, orgCode, reportYear, reportPeriod,
                            String.valueOf(parentId++)));
                }
                return dataList;
            }
            case CATEGORY_AI_MODEL: {
                List<AiModelInfo> items = objectMapper.convertValue(data,
                        new TypeReference<List<AiModelInfo>>() {
                        });
                if (validate) {
                    validateList(items, "save", orgType);
                }
                List<IndicatorData> dataList = new ArrayList<>();
                long parentId = Long.parseLong(categoryCode) * 100 + 1;
                Set<String> multiValueCodes = Set.of("1090104", "1090105", "1090106");
                Map<String, Integer> relationCounts = new HashMap<>();
                for (AiModelInfo item : items) {
                    if (item == null) {
                        continue;
                    }
                    String itemParentId = String.valueOf(parentId++);
                    List<IndicatorData> modelData = toIndicatorDataList(
                            item, orgCode, reportYear, reportPeriod, itemParentId, multiValueCodes);
                    for (IndicatorData indicatorData : modelData) {
                        String code = indicatorData.getIndicatorCode();
                        if (multiValueCodes.contains(code)) {
                            if (StringUtils.isBlank(indicatorData.getIndicatorValue())) {
                                continue;
                            }
                            int relationIndex = relationCounts.merge(code, 1, Integer::sum);
                            String childParentId = code + String.format(Locale.ROOT, "%02d", relationIndex);
                            dataList.add(buildRelationIndicatorData(
                                    orgCode, reportYear, reportPeriod, itemParentId, childParentId));
                            indicatorData.setParentId(childParentId);
                            if (!AiModelInfo.isOtherOption(indicatorData.getIndicatorValue())) {
                                indicatorData.setRemark(null);
                            }
                        }
                        dataList.add(indicatorData);
                    }
                }
                return dataList;
            }
            case CATEGORY_NETWORK_SECURITY: {
                NetworkSecurityProtectionInfo protection = objectMapper.convertValue(data, NetworkSecurityProtectionInfo.class);
                if (validate) {
                    protection.validate("save", orgType);
                }
                // 每类安全产品使用独立的父级 ID 序列。
                List<IndicatorData> dataList = new ArrayList<>();
                Map<Long, List<?>> productsByParentId = new LinkedHashMap<>();
                productsByParentId.put(112050101L, protection.getNetworkSecurityProducts());
                productsByParentId.put(112050401L, protection.getEndpointSecurityProducts());
                productsByParentId.put(112050701L, protection.getDataSecurityProducts());
                productsByParentId.put(112051001L, protection.getDevelopmentSecurityProducts());
                productsByParentId.put(112051301L, protection.getCloudSecurityProducts());
                productsByParentId.put(112051601L, protection.getApplicationSecurityProducts());
                productsByParentId.put(112051901L, protection.getSecurityManagementOperationProducts());
                productsByParentId.put(112052201L, protection.getSecurityServices());
                for (Map.Entry<Long, List<?>> entry : productsByParentId.entrySet()) {
                    long parentId = entry.getKey();
                    for (Object product : CollectionUtils.emptyIfNull(entry.getValue())) {
                        dataList.addAll(toIndicatorDataList(product, orgCode, reportYear, reportPeriod,
                                String.valueOf(parentId++)));
                    }
                }
                return dataList;
            }

            case CATEGORY_COMPUTER_ROOM: {
                List<ComputerRoomDTO> rooms = objectMapper.convertValue(data,
                        new TypeReference<List<ComputerRoomDTO>>() {
                        });
                if (validate) {
                    validateList(rooms, "save", orgType);
                }

                List<IndicatorData> dataList = new ArrayList<>();
                long relationCode = 112010201L;
                for (int index = 0; index < rooms.size(); index++) {
                    ComputerRoomDTO room = rooms.get(index);
                    if (room == null) {
                        continue;
                    }
                    String parentId = categoryCode + String.format("%02d", index + 1);
                    List<IndicatorData> roomData = toIndicatorDataList(
                            room, orgCode, reportYear, reportPeriod, parentId,
                            COMPUTER_ROOM_LIST_CODES_WITHOUT_INDEX);
                    for (IndicatorData item : roomData) {
                        if ("1120102".equals(item.getIndicatorCode())) {
                            String itemParentId = String.valueOf(relationCode++);
                            dataList.add(buildRelationIndicatorData(
                                    orgCode, reportYear, reportPeriod, parentId, itemParentId));
                            item.setParentId(itemParentId);
                        }
                        dataList.add(item);
                    }
                }
                return dataList;
            }
            case CATEGORY_IMPORTANT_SYSTEM: {
                List<ImportantSystemInfo> systems = objectMapper.convertValue(data,
                        new TypeReference<List<ImportantSystemInfo>>() {
                        });
                if (validate) {
                    validateList(systems, "save", orgType);
                    validateImportantSystemNameUnique(systems);
                }

                List<IndicatorData> dataList = new ArrayList<>();
                long systemCategoryRelationCode = 106060201L;
                long drillRelationCode = 106080001L;
                Map<String, Long> productRelationCodes = new LinkedHashMap<>();
                productRelationCodes.put("1060401", 106040101L);
                productRelationCodes.put("1060403", 106040301L);
                productRelationCodes.put("1060405", 106040501L);
                productRelationCodes.put("1060407", 106040701L);
                productRelationCodes.put("1060410", 106041001L);

                Map<String, String> domesticCodeByProductCode = new LinkedHashMap<>();
                domesticCodeByProductCode.put("1060401", "1060411");
                domesticCodeByProductCode.put("1060403", "1060412");
                domesticCodeByProductCode.put("1060405", "1060413");
                domesticCodeByProductCode.put("1060407", "1060414");
                domesticCodeByProductCode.put("1060410", "1060416");

                for (int index = 0; index < systems.size(); index++) {
                    ImportantSystemInfo system = systems.get(index);
                    if (system == null) {
                        continue;
                    }
                    String parentId = categoryCode + String.format("%02d", index + 1);
                    // 普通字段按注解转换，字段名形式的产品指标在后续拆分为名称和版本。
                    for (Field field : ImportantSystemInfo.class.getDeclaredFields()) {
                        IndicatorCode annotation = field.getAnnotation(IndicatorCode.class);
                        if (annotation == null || annotation.value().equals(field.getName())) {
                            continue;
                        }
                        Object value = getFieldValue(system, field);
                        if (isEmptyIndicatorValue(value)) {
                            continue;
                        }
                        if ("1060602".equals(annotation.value()) && value instanceof Collection<?> categories) {
                            for (Object category : categories) {
                                if (isEmptyIndicatorValue(category)) {
                                    continue;
                                }
                                String itemParentId = String.valueOf(systemCategoryRelationCode++);
                                dataList.add(buildRelationIndicatorData(
                                        orgCode, reportYear, reportPeriod, parentId, itemParentId));
                                addIndicatorData(dataList, orgCode, reportYear, reportPeriod,
                                        itemParentId, annotation.value(), category, null, false);
                            }
                        } else {
                            addIndicatorData(dataList, orgCode, reportYear, reportPeriod,
                                    parentId, annotation.value(), value, null, false);
                        }
                    }

                    Map<String, List<?>> productsByCode = new LinkedHashMap<>();
                    productsByCode.put("1060401", system.getOs());
                    productsByCode.put("1060403", system.getDb());
                    productsByCode.put("1060405", system.getMiddleware());
                    productsByCode.put("1060407", system.getCpu());
                    productsByCode.put("1060410", system.getServerVendor());

                    for (Map.Entry<String, List<?>> entry : productsByCode.entrySet()) {
                        for (Object product : CollectionUtils.emptyIfNull(entry.getValue())) {
                            String itemParentId = String.valueOf(productRelationCodes.get(entry.getKey()));
                            List<IndicatorData> productData = new ArrayList<>();
                            if (product instanceof com.szkingdom.module.dataReport.dto.form.LevelSon.ProductNameVersion productVersion) {
                                if (!isEmptyIndicatorValue(productVersion.getDictValue())) {
                                    productData.add(buildIndicatorData(orgCode, reportYear, reportPeriod, itemParentId,
                                            entry.getKey(), productVersion.getDictValue(), productVersion.getActualValue()));
                                }
                                if (!isEmptyIndicatorValue(productVersion.getVersion())) {
                                    productData.add(buildIndicatorData(orgCode, reportYear, reportPeriod, itemParentId,
                                            String.valueOf(Integer.parseInt(entry.getKey()) + 1), productVersion.getVersion(), null));
                                }
                                if (!isEmptyIndicatorValue(productVersion.getIsDomestic())) {
                                    productData.add(buildIndicatorData(orgCode, reportYear, reportPeriod, itemParentId,
                                            domesticCodeByProductCode.get(entry.getKey()), productVersion.getIsDomestic(), null));
                                }
                            } else if (product instanceof com.szkingdom.module.dataReport.dto.form.LevelSon.ProductName productName) {
                                if (!isEmptyIndicatorValue(productName.getDictValue())) {
                                    productData.add(buildIndicatorData(orgCode, reportYear, reportPeriod, itemParentId,
                                            entry.getKey(), productName.getDictValue(), productName.getActualValue()));
                                }
                                if (!isEmptyIndicatorValue(productName.getIsDomestic())) {
                                    productData.add(buildIndicatorData(orgCode, reportYear, reportPeriod, itemParentId,
                                            domesticCodeByProductCode.get(entry.getKey()), productName.getIsDomestic(), null));
                                }
                            }
                            productRelationCodes.put(entry.getKey(), Long.parseLong(itemParentId) + 1);
                            if (!productData.isEmpty()) {
                                dataList.add(buildRelationIndicatorData(
                                        orgCode, reportYear, reportPeriod, parentId, itemParentId));
                                dataList.addAll(productData);
                            }
                        }
                    }

                    // 应急演练在整个表单内连续编号，复用通用转换读取场景范围的自定义值。
                    for (EmergencyDrillInfo drill : CollectionUtils.emptyIfNull(system.getEmergencyDrill())) {
                        if (drill == null) {
                            continue;
                        }
                        String itemParentId = String.valueOf(drillRelationCode);
                        List<IndicatorData> drillData = toIndicatorDataList(
                                drill, orgCode, reportYear, reportPeriod, itemParentId);
                        if (drillData.isEmpty()) {
                            continue;
                        }
                        drillRelationCode++;
                        dataList.add(buildRelationIndicatorData(
                                orgCode, reportYear, reportPeriod, parentId, itemParentId));
                        dataList.addAll(drillData);
                    }
                }
                return dataList;
            }
            case CATEGORY_IMPORTANT_DATA: {
                List<ImportantDataInfo> importantData = objectMapper.convertValue(data,
                        new TypeReference<List<ImportantDataInfo>>() {
                        });
                if (validate) {
                    validateList(importantData, "save", orgType);
                }
                List<IndicatorData> dataList = new ArrayList<>();
                long storageParentId = 110020001L;
                int interactionIndex = 1;
                for (int index = 0; index < importantData.size(); index++) {
                    ImportantDataInfo item = importantData.get(index);
                    if (item == null) {
                        continue;
                    }
                    String parentId = categoryCode + String.format("%02d", index + 1);
                    dataList.addAll(toIndicatorDataList(item, orgCode, reportYear, reportPeriod, parentId));
                    for (var storageSystem : CollectionUtils.emptyIfNull(item.getStorageSystems())) {
                        if (storageSystem == null) {
                            continue;
                        }
                        String itemParentId = String.valueOf(storageParentId);
                        List<IndicatorData> storageData = toIndicatorDataList(
                                storageSystem, orgCode, reportYear, reportPeriod, itemParentId);
                        if (storageData.isEmpty()) {
                            continue;
                        }
                        storageParentId++;
                        dataList.add(buildRelationIndicatorData(
                                orgCode, reportYear, reportPeriod, parentId, itemParentId));
                        dataList.addAll(storageData);
                    }
                    for (var detail : CollectionUtils.emptyIfNull(item.getInteractionDetails())) {
                        if (detail == null || StringUtils.isBlank(detail.getInteraction())) {
                            continue;
                        }
                        String detailId = String.format(Locale.ROOT, "1100205%03d", interactionIndex++);
                        dataList.add(buildRelationIndicatorData(
                                orgCode, reportYear, reportPeriod, parentId, detailId));
                        dataList.addAll(toIndicatorDataList(detail, orgCode, reportYear, reportPeriod, detailId));
                    }
                }
                return dataList;
            }
            case CATEGORY_LEVEL_PROTECTION:
                return convertLevelProtection(data, orgCode, reportYear, reportPeriod, validate);
            case CATEGORY_CRYPTO_ASSESSMENT:
                return convertList(CryptoAssessmentFormData.normalize(data), orgCode, reportYear, reportPeriod,
                        new TypeReference<List<CryptoAssessmentDTO>>() {
                        }, categoryCode, null, validate);
            case CATEGORY_CRITICAL_ASSESSMENT:
                return convertList(data, orgCode, reportYear, reportPeriod, new TypeReference<List<CriticalAssessmentDTO>>() {
                }, categoryCode, null, validate);
            case CATEGORY_CYBER_DRILL: {
                CyberDrillDTO drill = objectMapper.convertValue(data, CyberDrillDTO.class);
                if (validate) {
                    drill.validate("save", null);
                }
                List<IndicatorData> dataList = toIndicatorDataList(
                        drill, orgCode, reportYear, reportPeriod, categoryCode);
                appendChildList(dataList, drill.applicableDrillDetails(), orgCode, reportYear, reportPeriod, categoryCode);
                return dataList;
            }
            case CATEGORY_RISK_AUDIT:
                return convertList(data, orgCode, reportYear, reportPeriod, new TypeReference<List<RiskAuditDTO>>() {
                }, categoryCode, null, validate);
            case CATEGORY_CHANGE_PLAN:
                return convertList(data, orgCode, reportYear, reportPeriod, new TypeReference<List<ChangePlanDTO>>() {
                }, CHANGE_PLAN_PARENT_PREFIX, null, validate);
            case CATEGORY_CHANGE_RECORD:
                return convertList(data, orgCode, reportYear, reportPeriod, new TypeReference<List<ChangeRecordDTO>>() {
                }, CHANGE_RECORD_PARENT_PREFIX, null, validate);
            case CATEGORY_SUPPLY_CHAIN:
                return convertSupplyChain(data, orgCode, reportYear, reportPeriod, validate);
            default:
                return Collections.emptyList();
        }
    }

    private <T> List<IndicatorData> convertSingle(
            JsonNode data,
            String orgCode,
            String reportYear,
            String reportPeriod,
            Class<T> valueType,
            String orgType,
            boolean validate
    ) {
        T target = objectMapper.convertValue(data, valueType);
        if (validate && target instanceof IndicatorValidatable validatable) {
            validatable.validate("save", orgType);
        }
        return toIndicatorDataList(target, orgCode, reportYear, reportPeriod, null);
    }


    private <T> List<IndicatorData> convertList(
            JsonNode data,
            String orgCode,
            String reportYear,
            String reportPeriod,
            TypeReference<List<T>> typeReference,
            String prefix,
            String orgType,
            boolean validate
    ) {
        return convertList(
                data,
                orgCode,
                reportYear,
                reportPeriod,
                typeReference,
                prefix,
                orgType,
                validate,
                Collections.emptySet()
        );
    }

    private <T> List<IndicatorData> convertList(
            JsonNode data,
            String orgCode,
            String reportYear,
            String reportPeriod,
            TypeReference<List<T>> typeReference,
            String prefix,
            String orgType,
            boolean validate,
            Set<String> collectionCodesWithoutIndex
    ) {
        List<T> list = objectMapper.convertValue(data, typeReference);
        if (validate) {
            validateList(list, "save", orgType);
        }
        List<IndicatorData> dataList = new ArrayList<>();
        appendChildList(dataList, list, orgCode, reportYear, reportPeriod, prefix, collectionCodesWithoutIndex);
        return dataList;
    }


    private List<IndicatorData> convertLevelProtection(
            JsonNode data,
            String orgCode,
            String reportYear,
            String reportPeriod,
            boolean validate
    ) {
        LevelProtectionDTO item = objectMapper.convertValue(LevelProtectionFormData.normalize(data), LevelProtectionDTO.class);
        if (item == null) {
            return Collections.emptyList();
        }
        if (validate) {
            item.validate("save", null);
        }

        List<IndicatorData> dataList = new ArrayList<>();
        dataList.addAll(toIndicatorDataList(item, orgCode, reportYear, reportPeriod, CATEGORY_LEVEL_PROTECTION));

        List<LevelProtectionSystemInfo> systemList = item.getLevelProtectionSystems();
        if (CollectionUtils.isEmpty(systemList)) {
            return dataList;
        }

        int index = 1;
        for (LevelProtectionSystemInfo systemInfo : systemList) {
            if (systemInfo == null) {
                continue;
            }
            String parentId = CATEGORY_LEVEL_PROTECTION + String.format("%02d", index++);
            dataList.addAll(toIndicatorDataList(
                    systemInfo,
                    orgCode,
                    reportYear,
                    reportPeriod,
                    parentId,
                    LEVEL_PROTECTION_LIST_CODES_WITHOUT_INDEX
            ));
        }
        return dataList;
    }

    private List<IndicatorData> convertSupplyChain(
            JsonNode data,
            String orgCode,
            String reportYear,
            String reportPeriod,
            boolean validate
    ) {
        SupplyChainDTO supplyChain = objectMapper.convertValue(data, SupplyChainDTO.class);
        if (supplyChain == null) {
            return Collections.emptyList();
        }

        if (validate) {
            validateList(supplyChain.getNetDevices(), "save", null);
            validateList(supplyChain.getCloudPlatforms(), "save", null);
            validateList(supplyChain.getSecurityDevices(), "save", null);
            validateList(supplyChain.getEndpointProducts(), "save", null);
        }
        List<IndicatorData> dataList = new ArrayList<>();
        appendChildList(dataList, supplyChain.getNetDevices(), orgCode, reportYear, reportPeriod, "2080100");
        appendChildList(dataList, supplyChain.getCloudPlatforms(), orgCode, reportYear, reportPeriod, "2080200");
        appendChildList(dataList, supplyChain.getSecurityDevices(), orgCode, reportYear, reportPeriod, "2080300");
        appendChildList(dataList, supplyChain.getEndpointProducts(), orgCode, reportYear, reportPeriod, "2080400");
        return dataList;
    }


    /**
     * 校验重要信息系统名称不能重复，空名称不参与重复校验。
     *
     * @param list 重要信息系统列表
     */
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
                throw new BizException("200001", "系统名称不能重复：" + name);
            }
        }
    }


    /**
     * 将子级列表数据追加转换为指标数据。
     * <p>
     * 每个子项会根据指定前缀生成父级 ID，格式为：
     * prefix + 两位序号，例如 102020001、102020002。
     *
     * @param dataList     待追加的指标数据列表
     * @param sourceList   原始子级数据列表
     * @param orgCode      机构编码
     * @param reportYear   报告年份
     * @param reportPeriod 报告期
     * @param prefix       父级 ID 前缀
     * @param <T>          子级数据类型
     */
    private <T> void appendChildList(
            List<IndicatorData> dataList,
            List<T> sourceList,
            String orgCode,
            String reportYear,
            String reportPeriod,
            String prefix
    ) {
        appendChildList(
                dataList,
                sourceList,
                orgCode,
                reportYear,
                reportPeriod,
                prefix,
                Collections.emptySet()
        );
    }

    private <T> void appendChildList(
            List<IndicatorData> dataList,
            List<T> sourceList,
            String orgCode,
            String reportYear,
            String reportPeriod,
            String prefix,
            Set<String> collectionCodesWithoutIndex
    ) {
        if (CollectionUtils.isEmpty(sourceList)) {
            return;
        }

        int index = 1;
        for (T item : sourceList) {
            String parentId = prefix + String.format("%02d", index++);
            dataList.addAll(toIndicatorDataList(
                    item,
                    orgCode,
                    reportYear,
                    reportPeriod,
                    parentId,
                    collectionCodesWithoutIndex
            ));
        }
    }

    private <T> void validateList(List<T> list, String type, String orgType) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }


        for (int i = 0; i < list.size(); i++) {
            T item = list.get(i);
            if (!(item instanceof IndicatorValidatable)) {
                continue;
            }

            try {
                ((IndicatorValidatable) item).validate(type, orgType);
            } catch (BizException e) {
                throw new BizException("200001", "第" + (i + 1) + "条：" + e.getMessage());
            }
        }
    }


    /**
     * @param key        Redis锁的key
     * @param expireTime 锁过期时间，单位：秒
     * @return 加锁成功返回true，加锁失败返回false
     * @description: 通过Redis加锁，false说明锁已存在
     */
    public boolean lock(String key, long expireTime) {
        Boolean success = redisTemplate.opsForValue().setIfAbsent(key, "1", expireTime, TimeUnit.SECONDS);

        return Boolean.TRUE.equals(success);
    }

    /**
     * @param key Redis锁的key
     * @description: 通过Redis释放锁
     */
    public void unlock(String key) {
        redisTemplate.delete(key);
    }
}
