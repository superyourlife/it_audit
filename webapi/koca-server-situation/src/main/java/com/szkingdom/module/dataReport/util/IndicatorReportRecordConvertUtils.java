package com.szkingdom.module.dataReport.util;

import com.szkingdom.module.dataReport.model.AnnualIndicatorReportRecord;
import com.szkingdom.module.dataReport.model.RealtimeIndicatorReportRecord;
import com.szkingdom.module.dataReport.vo.response.IndicatorInfoVo;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static com.szkingdom.module.dataReport.constant.DataReportCategoryConstants.*;

/**
 * 按一级分类编码在年度、实时报送记录与单表单数据之间转换。
 */
public final class IndicatorReportRecordConvertUtils {

    /** 此工具类仅提供静态方法。 */
    private IndicatorReportRecordConvertUtils() {
    }

    /**
     * 按实时表单配置顺序提取非空白表单 JSON，并保留记录的机构、年度和版本。
     *
     * @param record 实时报送记录
     * @return 已提取的表单数据，记录为空时返回空列表
     */
    public static List<RecordFormData> extractRealtimeFormData(RealtimeIndicatorReportRecord record) {
        if (record == null) {
            return Collections.emptyList();
        }

        List<RecordFormData> formDataList = new ArrayList<>();
        for (String categoryCode : REALTIME_FORM_CODES) {
            addRealtimeFormData(formDataList, record, categoryCode);
        }
        return formDataList;
    }

    /**
     * 提取指定年度表单的非空白 JSON，并保留记录的机构、年度和版本。
     *
     * @param record 年度报送记录
     * @param formCodeList 一级分类编码列表，列表为空或各项均为空白时按默认年度表单配置提取
     * @return 已提取的表单数据，记录为空时返回空列表
     */
    public static List<RecordFormData> extractAnnualFormData(
            AnnualIndicatorReportRecord record,
            List<String> formCodeList
    ) {
        if (record == null) {
            return Collections.emptyList();
        }

        List<RecordFormData> formDataList = new ArrayList<>();
        for (String categoryCode : resolveAnnualFormCodes(formCodeList)) {
            addAnnualFormData(formDataList, record, categoryCode);
        }
        return formDataList;
    }

    /**
     * 将实时表单 JSON 写入新记录的对应字段，跳过空条目和未识别的分类编码。
     *
     * @param valueList 按一级分类提供的指标数据，指标值为表单 JSON 字符串
     * @return 填充表单字段的实时报送记录，列表为空时返回新建的空记录
     */
    public static RealtimeIndicatorReportRecord convertToRealtimeIndicator(List<IndicatorInfoVo> valueList) {
        RealtimeIndicatorReportRecord record = new RealtimeIndicatorReportRecord();
        if (CollectionUtils.isEmpty(valueList)) {
            return record;
        }

        for (IndicatorInfoVo item : valueList) {
            if (item == null || StringUtils.isBlank(item.getIndicatorCode())) {
                continue;
            }

            String value = item.getIndicatorValue();
            switch (item.getIndicatorCode()) {
                case CATEGORY_IT_LEADER:
                    record.setItExecutive(value);
                    break;
                case CATEGORY_IT_DEPARTMENT:
                    record.setItDeptInfo(value);
                    break;
                case CATEGORY_INTERNET_RESOURCE:
                    record.setInternetRes(value);
                    break;
                case CATEGORY_WEBSITE:
                    record.setWebsite(value);
                    break;
                case CATEGORY_CHANGE_RECORD:
                    record.setSystemChange(value);
                    break;
                default:
                    break;
            }
        }

        return record;
    }



    /**
     * 将年度表单 JSON 写入新记录的对应字段，跳过空条目和未识别的分类编码。
     *
     * @param valueList 按一级分类提供的指标数据，指标值为表单 JSON 字符串
     * @return 填充表单字段的年度报送记录，列表为空时返回新建的空记录
     */
    public static AnnualIndicatorReportRecord convertToAnnualIndicator(List<IndicatorInfoVo> valueList) {
        AnnualIndicatorReportRecord record = new AnnualIndicatorReportRecord();
        if (CollectionUtils.isEmpty(valueList)) {
            return record;
        }

        for (IndicatorInfoVo item : valueList) {
            if (item == null || StringUtils.isBlank(item.getIndicatorCode())) {
                continue;
            }

            String value = item.getIndicatorValue();
            switch (item.getIndicatorCode()) {
                case CATEGORY_ORG_BASIC:
                    record.setOrgInfo(value);
                    break;
                case CATEGORY_STAFF_INPUT:
                    record.setStaffInput(value);
                    break;
                case CATEGORY_IT_GOV_COMMITTEE:
                    record.setItGovCommittee(value);
                    break;
                case CATEGORY_CAPITAL_INVESTMENT:
                    record.setFundInvest(value);
                    break;
                case CATEGORY_COMPUTER_ROOM:
                    record.setMachineRoom(value);
                    break;
                case CATEGORY_CLOUD_PLATFORM:
                    record.setCloudPlatform(value);
                    break;
                case CATEGORY_NETWORK_DEVICE:
                    record.setNetworkDevice(value);
                    break;
                case CATEGORY_NETWORK_SECURITY:
                    record.setNetworkSecurity(value);
                    break;
                case CATEGORY_LEVEL_PROTECTION:
                    record.setLevelProtect(value);
                    break;
                case CATEGORY_CRYPTO_ASSESSMENT:
                    record.setCryptoAssess(value);
                    break;
                case CATEGORY_CRITICAL_ASSESSMENT:
                    record.setCiiProtect(value);
                    break;
                case CATEGORY_CYBER_DRILL:
                    record.setAttackDefense(value);
                    break;
                case CATEGORY_RISK_AUDIT:
                    record.setRiskAudit(value);
                    break;
                case CATEGORY_IMPORTANT_SYSTEM:
                    record.setImportantSystem(value);
                    break;
                case CATEGORY_AI_MODEL:
                    record.setAiModel(value);
                    break;
                case CATEGORY_IMPORTANT_DATA:
                    record.setImportantData(value);
                    break;
                case CATEGORY_CHANGE_PLAN:
                    record.setSystemChangePlan(value);
                    break;
                case CATEGORY_CUSTOM_FORM:
                    record.setOther(value);
                    break;
                default:
                    break;
            }
        }

        return record;
    }

    /**
     * 去除编码首尾空白，按首次出现的顺序去重，再筛选年度表单编码。
     *
     * @param formCodeList 待筛选的一级分类编码列表
     * @return 筛选后的编码列表；原列表为空或各项均为空白时返回默认年度表单编码列表
     */
    private static List<String> resolveAnnualFormCodes(List<String> formCodeList) {
        if (CollectionUtils.isEmpty(formCodeList)) {
            return ANNUAL_FORM_CODES;
        }

        Set<String> normalizedCodes = new LinkedHashSet<>();
        for (String formCode : formCodeList) {
            String categoryCode = StringUtils.trimToNull(formCode);
            if (categoryCode != null) {
                normalizedCodes.add(categoryCode);
            }
        }
        if (normalizedCodes.isEmpty()) {
            return ANNUAL_FORM_CODES;
        }

        List<String> annualFormCodes = new ArrayList<>();
        for (String categoryCode : normalizedCodes) {
            if (ANNUAL_FORM_CODES.contains(categoryCode)) {
                annualFormCodes.add(categoryCode);
            }
        }
        return annualFormCodes;
    }

    /**
     * 按分类编码读取实时报送记录的对应字段，字段非空白时追加到结果列表。
     *
     * @param formDataList 接收提取结果的列表
     * @param record 实时报送记录
     * @param categoryCode 实时表单的一级分类编码
     */
    private static void addRealtimeFormData(
            List<RecordFormData> formDataList,
            RealtimeIndicatorReportRecord record,
            String categoryCode
    ) {
        switch (categoryCode) {
            case CATEGORY_IT_LEADER:
                addIfNotBlank(formDataList, categoryCode, record.getOrgCode(), record.getReportYear(), record.getReportVersion(), record.getItExecutive());
                break;
            case CATEGORY_IT_DEPARTMENT:
                addIfNotBlank(formDataList, categoryCode, record.getOrgCode(), record.getReportYear(), record.getReportVersion(), record.getItDeptInfo());
                break;
            case CATEGORY_INTERNET_RESOURCE:
                addIfNotBlank(formDataList, categoryCode, record.getOrgCode(), record.getReportYear(), record.getReportVersion(), record.getInternetRes());
                break;
            case CATEGORY_WEBSITE:
                addIfNotBlank(formDataList, categoryCode, record.getOrgCode(), record.getReportYear(), record.getReportVersion(), record.getWebsite());
                break;
            case CATEGORY_CHANGE_RECORD:
                addIfNotBlank(formDataList, categoryCode, record.getOrgCode(), record.getReportYear(), record.getReportVersion(), record.getSystemChange());
                break;
            default:
                break;
        }
    }

    /**
     * 按分类编码读取年度报送记录的对应字段，字段非空白时追加到结果列表。
     *
     * @param formDataList 接收提取结果的列表
     * @param record 年度报送记录
     * @param categoryCode 年度表单的一级分类编码
     */
    private static void addAnnualFormData(
            List<RecordFormData> formDataList,
            AnnualIndicatorReportRecord record,
            String categoryCode
    ) {
        switch (categoryCode) {
            case CATEGORY_ORG_BASIC:
                addIfNotBlank(formDataList, categoryCode, record.getOrgCode(), record.getReportYear(), record.getReportVersion(), record.getOrgInfo());
                break;
            case CATEGORY_STAFF_INPUT:
                addIfNotBlank(formDataList, categoryCode, record.getOrgCode(), record.getReportYear(), record.getReportVersion(), record.getStaffInput());
                break;
            case CATEGORY_IT_GOV_COMMITTEE:
                addIfNotBlank(formDataList, categoryCode, record.getOrgCode(), record.getReportYear(), record.getReportVersion(), record.getItGovCommittee());
                break;
            case CATEGORY_CAPITAL_INVESTMENT:
                addIfNotBlank(formDataList, categoryCode, record.getOrgCode(), record.getReportYear(), record.getReportVersion(), record.getFundInvest());
                break;
            case CATEGORY_COMPUTER_ROOM:
                addIfNotBlank(formDataList, categoryCode, record.getOrgCode(), record.getReportYear(), record.getReportVersion(), record.getMachineRoom());
                break;
            case CATEGORY_CLOUD_PLATFORM:
                addIfNotBlank(formDataList, categoryCode, record.getOrgCode(), record.getReportYear(), record.getReportVersion(), record.getCloudPlatform());
                break;
            case CATEGORY_NETWORK_DEVICE:
                addIfNotBlank(formDataList, categoryCode, record.getOrgCode(), record.getReportYear(), record.getReportVersion(), record.getNetworkDevice());
                break;
            case CATEGORY_NETWORK_SECURITY:
                addIfNotBlank(formDataList, categoryCode, record.getOrgCode(), record.getReportYear(), record.getReportVersion(), record.getNetworkSecurity());
                break;
            case CATEGORY_LEVEL_PROTECTION:
                addIfNotBlank(formDataList, categoryCode, record.getOrgCode(), record.getReportYear(), record.getReportVersion(), record.getLevelProtect());
                break;
            case CATEGORY_CRYPTO_ASSESSMENT:
                addIfNotBlank(formDataList, categoryCode, record.getOrgCode(), record.getReportYear(), record.getReportVersion(), record.getCryptoAssess());
                break;
            case CATEGORY_CRITICAL_ASSESSMENT:
                addIfNotBlank(formDataList, categoryCode, record.getOrgCode(), record.getReportYear(), record.getReportVersion(), record.getCiiProtect());
                break;
            case CATEGORY_CYBER_DRILL:
                addIfNotBlank(formDataList, categoryCode, record.getOrgCode(), record.getReportYear(), record.getReportVersion(), record.getAttackDefense());
                break;
            case CATEGORY_RISK_AUDIT:
                addIfNotBlank(formDataList, categoryCode, record.getOrgCode(), record.getReportYear(), record.getReportVersion(), record.getRiskAudit());
                break;
            case CATEGORY_IMPORTANT_SYSTEM:
                addIfNotBlank(formDataList, categoryCode, record.getOrgCode(), record.getReportYear(), record.getReportVersion(), record.getImportantSystem());
                break;
            case CATEGORY_AI_MODEL:
                addIfNotBlank(formDataList, categoryCode, record.getOrgCode(), record.getReportYear(), record.getReportVersion(), record.getAiModel());
                break;
            case CATEGORY_IMPORTANT_DATA:
                addIfNotBlank(formDataList, categoryCode, record.getOrgCode(), record.getReportYear(), record.getReportVersion(), record.getImportantData());
                break;
            case CATEGORY_CHANGE_PLAN:
                addIfNotBlank(formDataList, categoryCode, record.getOrgCode(), record.getReportYear(), record.getReportVersion(), record.getSystemChangePlan());
                break;
            case CATEGORY_CUSTOM_FORM:
                addIfNotBlank(formDataList, categoryCode, record.getOrgCode(), record.getReportYear(), record.getReportVersion(), record.getOther());
                break;
            default:
                break;
        }
    }

    /**
     * 为非空白表单 JSON 附加记录信息并加入结果列表。
     *
     * @param formDataList 接收提取结果的列表
     * @param categoryCode 一级分类编码
     * @param orgCode 机构编码
     * @param reportYear 报送年度
     * @param reportVersion 报送版本
     * @param value 表单 JSON 字符串
     */
    private static void addIfNotBlank(
            List<RecordFormData> formDataList,
            String categoryCode,
            String orgCode,
            String reportYear,
            String reportVersion,
            String value
    ) {
        if (StringUtils.isBlank(value)) {
            return;
        }
        formDataList.add(new RecordFormData(categoryCode, orgCode, reportYear, reportVersion, value));
    }

    /**
     * 从一条报送记录提取的单张表单及其来源信息。
     *
     * @param categoryCode 一级分类编码
     * @param orgCode 机构编码
     * @param reportYear 报送年度
     * @param reportVersion 报送版本
     * @param value 表单 JSON 字符串
     */
    public record RecordFormData(String categoryCode, String orgCode, String reportYear, String reportVersion, String value) {
    }
}
