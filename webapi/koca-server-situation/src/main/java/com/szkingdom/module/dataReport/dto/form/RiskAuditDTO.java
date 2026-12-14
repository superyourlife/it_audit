package com.szkingdom.module.dataReport.dto.form;

import com.szkingdom.module.dataReport.annotation.IndicatorCode;
import com.szkingdom.module.dataReport.util.RegexValidateUtils;
import com.szkingdom.module.dataReport.validator.IndicatorValidatable;
import com.szkingdom.module.dataReport.validator.ReportFieldValidation;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/**
 * 风险与审计
 */
@Data
@Schema(description = "风险与审计")
public class RiskAuditDTO implements IndicatorValidatable {

    /** 信息技术审计类型 */
    @IndicatorCode("2010501")
    @Schema(description = "信息技术审计类型")
    private String type;

    /** 信息技术审计范围 */
    @IndicatorCode(value = "2010502", customValueWhenOther = true)
    @Schema(description = "信息技术审计范围")
    private String scope;

    /** 信息技术审计范围自定义值 */
    @Schema(description = "信息技术审计范围自定义值")
    private String scopeValue;

    /** 信息技术审计覆盖时间范围 */
    @IndicatorCode("2010503")
    @Schema(description = "信息技术审计覆盖时间范围")
    private String period;

    @Override
    public void validate(String type, String orgType) {
        validateLengthFieldsIfPresent();
        validateFormatFieldsIfPresent();

        if (!"submit".equals(type)) {
            return;
        }
        requirePresent(this.type, "信息技术审计类型", null);
        if (!"未开展".equals(this.type)) {
            requirePresent(scope, "信息技术审计范围", null);
            requireOtherValue();
            requirePresent(period, "信息技术审计覆盖时间范围", RegexValidateUtils.TYPE_DATE_RANGE_YYYY_MM);
        }
    }

    private void requireOtherValue() {
        if ("其他".equals(scope)) {
            requirePresent(scopeValue, "信息技术审计范围自定义值", null);
        }
    }

    private void validateLengthFieldsIfPresent() {
        validateLengthIfPresent(this.type, "信息技术审计类型");
        validateLengthIfPresent(scope, "信息技术审计范围");
        validateLengthIfPresent(scopeValue, "信息技术审计范围自定义值");
        validateLengthIfPresent(period, "信息技术审计覆盖时间范围");
    }

    private void validateFormatFieldsIfPresent() {
        validateFormatIfPresent(period, "信息技术审计覆盖时间范围", RegexValidateUtils.TYPE_DATE_RANGE_YYYY_MM);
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
