package com.szkingdom.module.dataReport.dto.form;

import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.dataReport.annotation.IndicatorCode;
import com.szkingdom.module.dataReport.dto.form.LevelSon.DataInteractionInfo;
import com.szkingdom.module.dataReport.dto.form.LevelSon.DataStorageSystemInfo;
import com.szkingdom.module.dataReport.dto.orgAsset.DictionaryLevel;
import com.szkingdom.module.dataReport.util.RegexValidateUtils;
import com.szkingdom.module.dataReport.validator.IndicatorValidatable;
import com.szkingdom.module.dataReport.validator.ReportFieldValidation;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 重要及核心数据信息
 */
@Data
@Schema(description = "重要及核心数据信息")
public class ImportantDataInfo implements IndicatorValidatable {

    /** 数据名称 */
    @IndicatorCode(value = "1100101", customValueWhenOther = true)
    @Schema(description = "数据名称")
    private String name;

    private String nameValue;

    /** 数据分类 */
    @IndicatorCode("1100102")
    @Schema(description = "数据分类")
    private String category;

    /** 数据总量（GB） */
    @IndicatorCode("1100103")
    @Schema(description = "数据总量（GB）")
    private String totalGb;

    /** 个人信息总量（万条） */
    @IndicatorCode("1100104")
    @Schema(description = "个人信息总量（万条）")
    private String personalInfoTotal;

    /** 数据存储系统信息 */
    @Schema(description = "数据存储系统信息")
    private List<DataStorageSystemInfo> storageSystems;

    /** 数据存储的云平台 */
    @IndicatorCode("1100203")
    @Schema(description = "数据存储的云平台")
    private String cloudPlatform;

    /** 数据存储的位置 */
    @IndicatorCode("1100204")
    @Schema(description = "数据存储的位置")
    private String storageLocation;

    /** 与其他数据处理者的交互明细 */
    @Schema(description = "与其他数据处理者的交互明细")
    private List<DataInteractionInfo> interactionDetails;

    /** 是否涉及数据出境 */
    @IndicatorCode("1100301")
    @Schema(description = "是否涉及数据出境")
    private String exportSecurityAssessmentFiled;

    /** 数据出境安全评估时间 */
    @IndicatorCode("1100302")
    @Schema(description = "数据出境安全评估时间")
    private String exportSecurityAssessmentDate;

    /** 是否开展数据安全风险评估 */
    @IndicatorCode("1100401")
    @Schema(description = "是否开展数据安全风险评估")
    private String riskAssessmentDone;

    /** 数据安全风险评估的时间 */
    @IndicatorCode("1100402")
    @Schema(description = "数据安全风险评估的时间")
    private String riskAssessmentDate;

    /** 数据安全风险评估的机构名称 */
    @IndicatorCode("1100403")
    @Schema(description = "数据安全风险评估的机构名称")
    private String riskAssessmentOrg;

    /** 数据安全风险评估的机构统一社会信用代码 */
    @IndicatorCode("1100404")
    @Schema(description = "数据安全风险评估的机构统一社会信用代码")
    private String riskAssessmentOrgCode;

    /** 数据安全风险评估的结论 */
    @IndicatorCode("1100405")
    @Schema(description = "数据安全风险评估的结论")
    private String riskAssessmentResult;

    @Override
    public void validate(String type, String orgType) {
        validateLengthFieldsIfPresent();
        validateFormatFieldsIfPresent();
        validateStorageSystems(type);
        validateInteractionDetails("submit".equals(type));
        validateRiskAssessment();

        if (!"submit".equals(type)) {
            return;
        }

        validateRequiredFields();
    }

    private void validateRequiredFields() {
        requirePresent(name, "数据名称");
        requirePresent(category, "数据分类");
        requirePresent(totalGb, "数据总量（GB）");
        requirePresent(personalInfoTotal, "个人信息总量（万条）");
        if (CollectionUtils.isEmpty(storageSystems)) {
            throw new BizException("200001", "数据存储系统信息不能为空");
        }
        requirePresent(cloudPlatform, "数据存储的云平台");
        requirePresent(storageLocation, "数据存储的位置");
        requirePresent(exportSecurityAssessmentFiled, "是否涉及数据出境");
        validateExportSecurityAssessmentRequired();
        requirePresent(riskAssessmentDone, "是否开展数据安全风险评估");
    }

    private void validateStorageSystems(String type) {
        if (CollectionUtils.isEmpty(storageSystems)) {
            return;
        }
        for (int i = 0; i < storageSystems.size(); i++) {
            DataStorageSystemInfo item = storageSystems.get(i);
            if (item == null) {
                throw new BizException("200001", "数据存储系统信息第" + (i + 1) + "条不能为空");
            }
            try {
                validateLengthIfPresent(item.getSystemName(), "数据主要存储的应用系统名称");
                validateLengthIfPresent(item.getProtectionLevel(), "该系统的等保定级");
                if ("submit".equals(type)) {
                    requirePresent(item.getSystemName(), "数据主要存储的应用系统名称");
                    requirePresent(item.getProtectionLevel(), "该系统的等保定级");
                }
            } catch (BizException e) {
                throw new BizException("200001", "数据存储系统信息第" + (i + 1) + "条：" + e.getMessage());
            }
        }
    }

    private void validateInteractionDetails(boolean submit) {
        if (CollectionUtils.isEmpty(interactionDetails)) {
            if (submit) {
                throw new BizException("200001", "与其他数据处理者的交互情况不能为空");
            }
            return;
        }

        Set<String> interactions = new HashSet<>();
        for (int i = 0; i < interactionDetails.size(); i++) {
            DataInteractionInfo detail = interactionDetails.get(i);
            String prefix = "交互明细第" + (i + 1) + "条：";
            if (detail == null) {
                if (submit) {
                    throw new BizException("200001", prefix + "请选择交互情况");
                }
                continue;
            }
            try {
                String interaction = StringUtils.trimToEmpty(detail.getInteraction());
                String processor = detail.getOtherDataProcessor();
                validateLengthIfPresent(interaction, "与其他数据处理者的交互情况");
                validateLengthIfPresent(processor, "其他数据处理者");
                if (submit) {
                    requirePresent(interaction, "与其他数据处理者的交互情况");
                }
                if (interaction.isEmpty()) {
                    continue;
                }
                if (!interactions.add(interaction)) {
                    throw new BizException("200001", "每种交互情况只能填写一次");
                }
                if (interactions.size() > 1 && interactions.contains(DataInteractionInfo.NO_INTERACTION)) {
                    throw new BizException("200001", "「无交互」不能与其他交互情况同时选择");
                }
                if (DataInteractionInfo.NO_INTERACTION.equals(interaction)) {
                    if (StringUtils.isNotBlank(processor)) {
                        throw new BizException("200001", "选择「无交互」时其他数据处理者必须为空");
                    }
                } else if (submit) {
                    requirePresent(processor, "其他数据处理者");
                }
            } catch (BizException e) {
                throw new BizException("200001", prefix + e.getMessage());
            }
        }
    }

    private void validateExportSecurityAssessmentRequired() {
        if ("是".equals(exportSecurityAssessmentFiled)) {
            requirePresent(exportSecurityAssessmentDate, "数据出境安全评估时间");
            return;
        }
        if (StringUtils.isNotBlank(exportSecurityAssessmentDate)) {
            throw new BizException("200001", "未涉及数据出境时，数据出境安全评估时间必须为空");
        }
    }

    private void validateRiskAssessment() {
        if (!"是".equals(riskAssessmentDone)) {
            return;
        }
        validateLengthIfPresent(riskAssessmentDate, "数据安全风险评估的时间");
        validateLengthIfPresent(riskAssessmentOrg, "数据安全风险评估的机构名称");
        validateLengthIfPresent(riskAssessmentOrgCode, "数据安全风险评估的机构统一社会信用代码");
        if (StringUtils.isNotBlank(riskAssessmentResult) && riskAssessmentResult.length() > 50) {
            throw new BizException("200001", "数据安全风险评估的结论长度不能超过50");
        }
        requirePresent(riskAssessmentDate, "数据安全风险评估的时间");
        requirePresent(riskAssessmentOrg, "数据安全风险评估的机构名称");
        requirePresent(riskAssessmentResult, "数据安全风险评估的结论");
        validateFormatIfPresent(riskAssessmentDate, "数据安全风险评估的时间", "DATE_YYYY_MM");
        validateFormatIfPresent(riskAssessmentOrgCode, "数据安全风险评估的机构统一社会信用代码", "USCC");
    }

    private void validateLengthFieldsIfPresent() {
        validateLengthIfPresent(name, "数据名称");
        validateLengthIfPresent(category, "数据分类");
        validateLengthIfPresent(totalGb, "数据总量（GB）");
        validateLengthIfPresent(personalInfoTotal, "个人信息总量（万条）");
        validateLengthIfPresent(cloudPlatform, "数据存储的云平台");
        validateLengthIfPresent(storageLocation, "数据存储的位置");
        validateLengthIfPresent(exportSecurityAssessmentFiled, "是否涉及数据出境");
        validateLengthIfPresent(exportSecurityAssessmentDate, "数据出境安全评估时间");
        validateLengthIfPresent(riskAssessmentDone, "是否开展数据安全风险评估");
    }

    private void validateFormatFieldsIfPresent() {
        validateFormatIfPresent(totalGb, "数据总量（GB）", "NUMBER_GT_ZERO");
        if (!"无".equals(personalInfoTotal)) {
            validateFormatIfPresent(personalInfoTotal, "个人信息总量（万条）", "NUMBER_GT_ZERO");
        }
        if (!"无".equals(exportSecurityAssessmentDate)) {
            validateFormatIfPresent(exportSecurityAssessmentDate, "数据出境安全评估时间", "DATE_YYYY_MM");
        }
    }

    private void requirePresent(String value, String fieldName) {
        if (StringUtils.isBlank(value)) {
            ReportFieldValidation.reject(fieldName, fieldName + "不能为空");
        }
    }

    private void requirePresent(DictionaryLevel value, String fieldName) {
        if (value == null || StringUtils.isBlank(value.getItemName())) {
            ReportFieldValidation.reject(fieldName, fieldName + "不能为空");
        }
    }

    private void validateLengthIfPresent(String value, String fieldName) {
        if (StringUtils.isNotBlank(value) && value.length() > 500) {
            ReportFieldValidation.reject(fieldName, fieldName + "长度不能超过500");
        }
    }

    private void validateLengthIfPresent(DictionaryLevel value, String fieldName) {
        if (value == null) {
            return;
        }
        validateLengthIfPresent(value.getItemName(), fieldName);
        validateLengthIfPresent(value.getParentItemName(), fieldName);
    }

    private void validateFormatIfPresent(String value, String fieldName, String dataFormat) {
        if (StringUtils.isBlank(value) || StringUtils.isBlank(dataFormat)) {
            return;
        }
        if (!RegexValidateUtils.validate(value, dataFormat)) {
            ReportFieldValidation.reject(fieldName, fieldName + "格式不符合要求");
        }
    }
}
