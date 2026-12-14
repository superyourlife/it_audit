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
 * 关基保护评估情况
 */
@Data
@Schema(description = "关基保护评估情况")
public class CriticalAssessmentDTO implements IndicatorValidatable {

    /** 关基保护评估机构 */
    @IndicatorCode("2010301")
    @Schema(description = "关基保护评估机构")
    private String assessmentOrg;

    /** 关基保护评估结果 */
    @IndicatorCode("2010302")
    @Schema(description = "关基保护评估结果")
    private String assessmentResult;

    /** 关基保护评估时间 */
    @IndicatorCode("2010303")
    @Schema(description = "关基保护评估时间")
    private String assessmentDate;

    @Override
    public void validate(String type, String orgType) {
        validateLengthFieldsIfPresent();
        validateFormatFieldsIfPresent();

        if (!"submit".equals(type)) {
            return;
        }

        requirePresent(assessmentOrg, "关基保护评估机构", null);
        requirePresent(assessmentResult, "关基保护评估结果", null);
        requirePresent(assessmentDate, "关基保护评估时间", "DATE_YYYY_MM");
    }

    private void validateLengthFieldsIfPresent() {
        validateLengthIfPresent(assessmentOrg, "关基保护评估机构");
        if (StringUtils.isNotBlank(assessmentResult) && assessmentResult.length() > 100) {
            throw new BizException("200001", "关基保护评估结果长度不能超过100");
        }
        validateLengthIfPresent(assessmentDate, "关基保护评估时间");
    }

    private void validateFormatFieldsIfPresent() {
        validateFormatIfPresent(assessmentDate, "关基保护评估时间", "DATE_YYYY_MM");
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
