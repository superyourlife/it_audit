package com.szkingdom.module.dataReport.dto.form.netSec;

import com.szkingdom.module.dataReport.annotation.IndicatorCode;
import com.szkingdom.module.dataReport.util.RegexValidateUtils;
import com.szkingdom.module.dataReport.validator.IndicatorValidatable;
import com.szkingdom.module.dataReport.validator.ReportFieldValidation;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/**
 * 云安全产品信息
 */
@Data
@Schema(description = "云安全产品信息")
public class CloudSecurityProductInfo implements IndicatorValidatable {

    /** 云安全产品类型 */
    @IndicatorCode(value = "1120513", customValueWhenOther = true)
    @Schema(description = "云安全产品类型")
    private String cloudSecurityType;

    private String cloudSecurityTypeValue;

    /** 云安全产品供应商名称 */
    @IndicatorCode(value = "1120514", customValueWhenOther = true)
    @Schema(description = "云安全产品供应商名称")
    private String cloudSecurityVendor;

    /** 云安全产品供应商名称自定义值 */
    @Schema(description = "云安全产品供应商名称自定义值")
    private String cloudSecurityVendorValue;

    /** 云安全产品供应商统一社会信用代码 */
    @IndicatorCode("1120515")
    @Schema(description = "云安全产品供应商统一社会信用代码")
    private String cloudSecurityCreditCode;

    /** 是否国产 */
    @IndicatorCode("1120529")
    @Schema(description = "是否国产")
    private String isDomestic;

    @Override
    public void validate(String action, String orgType) {
        validateLengthFieldsIfPresent();
        boolean otherVendor = "其他".equals(cloudSecurityVendor);
        if (otherVendor) {
            validateLengthIfPresent(cloudSecurityCreditCode, "云安全产品供应商统一社会信用代码");
            validateFormatIfPresent(cloudSecurityCreditCode, "云安全产品供应商统一社会信用代码", RegexValidateUtils.TYPE_USCC);
        }

        if (!"submit".equals(action)) {
            return;
        }

        requirePresent(cloudSecurityType, "云安全产品类型");
        requirePresent(cloudSecurityVendor, "云安全产品供应商名称");
        if (otherVendor) {
            requirePresent(cloudSecurityVendorValue, "云安全产品供应商名称自定义值");
            requirePresent(cloudSecurityCreditCode, "云安全产品供应商统一社会信用代码");
            requirePresent(isDomestic, "是否国产");
        }
    }

    private void validateLengthFieldsIfPresent() {
        validateLengthIfPresent(cloudSecurityType, "云安全产品类型");
        validateLengthIfPresent(cloudSecurityVendor, "云安全产品供应商名称");
        validateLengthIfPresent(cloudSecurityVendorValue, "云安全产品供应商名称自定义值");
        validateLengthIfPresent(isDomestic, "是否国产");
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
        if (StringUtils.isBlank(value)) {
            return;
        }
        if (!RegexValidateUtils.validate(value, dataFormat)) {
            ReportFieldValidation.reject(fieldName, fieldName + "格式不符合要求");
        }
    }
}
