package com.szkingdom.module.dataReport.dto.form;

import com.szkingdom.module.dataReport.annotation.IndicatorCode;
import com.szkingdom.module.dataReport.util.RegexValidateUtils;
import com.szkingdom.module.dataReport.validator.IndicatorValidatable;
import com.szkingdom.module.dataReport.validator.ReportFieldValidation;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/**
 * 等保系统明细
 */
@Data
@Schema(description = "等保系统明细")
public class LevelProtectionSystemInfo implements IndicatorValidatable {

    /** 等级保护备案系统名称 */
    @IndicatorCode("2010102")
    @Schema(description = "等级保护备案系统名称")
    private String filedSystemName;

    /** 等级保护备案证书编号 */
    @IndicatorCode("2010103")
    @Schema(description = "等级保护备案证书编号")
    private String filingCertificateNo;

    /** 等级保护定级级别 */
    @IndicatorCode("2010104")
    @Schema(description = "等级保护定级级别")
    private String classificationLevel;

    /** 等级保护定级日期 */
    @IndicatorCode("2010105")
    @Schema(description = "等级保护定级日期")
    private String classificationDate;

    /** 等级保护测评报告日期 */
    @IndicatorCode("2010106")
    @Schema(description = "等级保护测评报告日期")
    private String assessmentReportDate;

    @Override
    public void validate(String type, String orgType) {
        validateLengthIfPresent(filedSystemName, "等级保护备案系统名称");
        validateLengthIfPresent(classificationLevel, "等级保护定级级别");
        boolean requiresFilingDetails = requiresFilingDetails(classificationLevel);
        if (requiresFilingDetails) {
            validateLengthIfPresent(filingCertificateNo, "等级保护备案证书编号");
            validateLengthIfPresent(classificationDate, "等级保护定级日期");
            validateLengthIfPresent(assessmentReportDate, "等级保护测评报告日期");
            validateFormatFieldsIfPresent();
        }

        if (!"submit".equals(type)) {
            return;
        }

        requirePresent(filedSystemName, "等级保护备案系统名称");
        requirePresent(classificationLevel, "等级保护定级级别");
        if (requiresFilingDetails) {
            requirePresent(filingCertificateNo, "等级保护备案证书编号");
            requirePresent(classificationDate, "等级保护定级日期");
            requirePresent(assessmentReportDate, "等级保护测评报告日期");
        }
    }

    public static boolean requiresFilingDetails(String classificationLevel) {
        return StringUtils.isNotBlank(classificationLevel) && !"未定级".equals(classificationLevel.trim());
    }

    private void validateFormatFieldsIfPresent() {
        validateFormatIfPresent(classificationDate, "等级保护定级日期", "DATE_YYYY_MM");
        if (!"无".equals(assessmentReportDate)) {
            validateFormatIfPresent(assessmentReportDate, "等级保护测评报告日期", "DATE_YYYY_MM");
        }
    }

    private void requirePresent(String value, String fieldName) {
        if (StringUtils.isBlank(value)) {
            ReportFieldValidation.reject(fieldName, fieldName + "不能为空");
        }
    }



    private void validateLengthIfPresent(String value, String fieldName) {
        if (StringUtils.isNotBlank(value) && value.length() > 500) {
            ReportFieldValidation.reject(fieldName, fieldName + "长度不能超过500");
        }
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
