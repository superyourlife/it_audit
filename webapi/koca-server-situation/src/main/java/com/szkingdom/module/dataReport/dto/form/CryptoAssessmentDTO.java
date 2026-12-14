package com.szkingdom.module.dataReport.dto.form;

import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.dataReport.annotation.IndicatorCode;
import com.szkingdom.module.dataReport.util.RegexValidateUtils;
import com.szkingdom.module.dataReport.validator.IndicatorValidatable;
import com.szkingdom.module.dataReport.validator.ReportFieldValidation;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/**
 * 商用密码应用安全评估
 */
@Data
@Schema(description = "商用密码应用安全评估")
public class CryptoAssessmentDTO implements IndicatorValidatable {

    private static final String ASSESSMENT_STATUS_LABEL = "开展商用密码应用安全评估情况";

    /** 等保三级及以上系统名称 */
    @IndicatorCode("2010201")
    @Schema(description = "等保三级及以上系统名称")
    private String systemName;

    /** 开展商用密码应用安全评估情况 */
    @IndicatorCode("2010202")
    @Schema(description = ASSESSMENT_STATUS_LABEL)
    private String assessmentDone;

    /** 商用密码应用安全评估机构 */
    @IndicatorCode("2010203")
    @Schema(description = "商用密码应用安全评估机构")
    private String assessmentOrg;

    /** 商用密码应用安全评估结果 */
    @IndicatorCode("2010204")
    @Schema(description = "商用密码应用安全评估结果")
    private String assessmentResult;

    /** 商用密码应用安全评估时间 */
    @IndicatorCode("2010205")
    @Schema(description = "商用密码应用安全评估时间")
    private String assessmentDate;

    @Override
    public void validate(String type, String orgType) {
        validateLengthIfPresent(systemName, "等保三级及以上系统名称");
        validateLengthIfPresent(assessmentDone, ASSESSMENT_STATUS_LABEL);
        boolean requiresDetails = requiresAssessmentDetails(assessmentDone);
        if (requiresDetails) {
            validateDetailFieldsIfPresent();
        }

        if (!"submit".equals(type)) {
            return;
        }

        requirePresent(systemName, "等保三级及以上系统名称", null);
        requirePresent(assessmentDone, ASSESSMENT_STATUS_LABEL, null);
        if (!requiresDetails) {
            return;
        }
        requirePresent(assessmentOrg, "商用密码应用安全评估机构", null);
        requirePresent(assessmentResult, "商用密码应用安全评估结果", null);
        requirePresent(assessmentDate, "商用密码应用安全评估时间", "DATE_YYYY_MM");
    }

    public static boolean requiresAssessmentDetails(String assessmentStatus) {
        return "完成系统商用密码评估，测评机构出具针对系统的商用密码应用安全性评估报告".equals(assessmentStatus)
                || "将评估报告报密码局备案".equals(assessmentStatus);
    }

    private void validateDetailFieldsIfPresent() {
        validateLengthIfPresent(assessmentOrg, "商用密码应用安全评估机构");
        if (StringUtils.isNotBlank(assessmentResult) && assessmentResult.length() > 100) {
            throw new BizException("200001", "商用密码应用安全评估结果长度不能超过100");
        }
        validateLengthIfPresent(assessmentDate, "商用密码应用安全评估时间");
        validateFormatIfPresent(assessmentDate, "商用密码应用安全评估时间", "DATE_YYYY_MM");
    }

    private void requirePresent(String value, String fieldName, String dataFormat) {
        if (StringUtils.isBlank(value)) {
            ReportFieldValidation.reject(fieldName, fieldName + "不能为空");
        }
        validateFormatIfPresent(value, fieldName, dataFormat);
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
