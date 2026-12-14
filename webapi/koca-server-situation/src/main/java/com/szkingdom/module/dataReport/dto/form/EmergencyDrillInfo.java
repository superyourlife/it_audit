package com.szkingdom.module.dataReport.dto.form;

import com.szkingdom.module.dataReport.annotation.IndicatorCode;
import com.szkingdom.module.dataReport.util.RegexValidateUtils;
import com.szkingdom.module.dataReport.validator.IndicatorValidatable;
import com.szkingdom.module.dataReport.validator.ReportFieldValidation;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/**
 * 重要信息系统应急演练
 */
@Data
@Schema(description = "重要信息系统应急演练")
public class EmergencyDrillInfo implements IndicatorValidatable {

    /** 应急演练时间 */
    @IndicatorCode("1060801")
    @Schema(description = "应急演练时间")
    private String drillDate;

    /** 应急演练场景范围 */
    @IndicatorCode(value = "1060802", customValueWhenOther = true)
    @Schema(description = "应急演练场景范围")
    private String drillScope;

    /** 应急演练的场景范围自定义的值 */
    @Schema(description = "应急演练的场景范围自定义的值")
    private String drillScopeValue;

    @Override
    public void validate(String type, String orgType) {
        validateLengthFieldsIfPresent();
        validateFormatFieldsIfPresent();

        if (!"submit".equals(type)) {
            return;
        }

        requirePresent(drillDate, "应急演练时间");
        validateDrillScopeRequired();
        requireOtherValue(drillScope, drillScopeValue, "应急演练的场景范围自定义的值");
    }

    /**
     * 应急演练时间不为“无”时，应急演练场景范围必填。
     */
    private void validateDrillScopeRequired() {
        if (!"无".equals(drillDate)) {
            requirePresent(drillScope, "应急演练场景范围");
        }
    }

    private void requireOtherValue(String value, String otherValue, String fieldName) {
        if ("其他".equals(value)) {
            requirePresent(otherValue, fieldName);
        }
    }

    private void requirePresent(String value, String fieldName) {
        if (StringUtils.isBlank(value)) {
            ReportFieldValidation.reject(fieldName, fieldName + "不能为空");
        }
    }

    private void validateLengthFieldsIfPresent() {
        validateLengthIfPresent(drillDate, "应急演练时间");
        validateLengthIfPresent(drillScope, "应急演练场景范围");
        validateLengthIfPresent(drillScopeValue, "应急演练的场景范围自定义的值");
    }

    private void validateLengthIfPresent(String value, String fieldName) {
        if (StringUtils.isNotBlank(value) && value.length() > 500) {
            ReportFieldValidation.reject(fieldName, fieldName + "长度不能超过500");
        }
    }

    private void validateFormatFieldsIfPresent() {
        if (!"无".equals(drillDate)) {
            validateFormatIfPresent(drillDate, "应急演练时间", "DATE_YYYY_MM");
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
