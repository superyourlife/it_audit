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

public final class IndicatorReportRecordConvertUtils {

    private IndicatorReportRecordConvertUtils() {
    }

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
                case CATEGORY_ORG_BASIC:
                    record.setOrgInfo(value);
                    break;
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

    private static void addRealtimeFormData(
            List<RecordFormData> formDataList,
            RealtimeIndicatorReportRecord record,
            String categoryCode
    ) {
        switch (categoryCode) {
            case CATEGORY_ORG_BASIC:
                addIfNotBlank(formDataList, categoryCode, record.getOrgCode(), record.getReportYear(), record.getReportVersion(), record.getOrgInfo());
                break;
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

    private static void addAnnualFormData(
            List<RecordFormData> formDataList,
            AnnualIndicatorReportRecord record,
            String categoryCode
    ) {
        switch (categoryCode) {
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

    public record RecordFormData(String categoryCode, String orgCode, String reportYear, String reportVersion, String value) {
    }
}
