package com.szkingdom.module.dataReport.dto.form.netSec;

import com.szkingdom.module.dataReport.annotation.IndicatorCode;
import com.szkingdom.module.dataReport.util.RegexValidateUtils;
import com.szkingdom.module.dataReport.validator.IndicatorValidatable;
import com.szkingdom.module.dataReport.validator.ReportFieldValidation;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/**
 * 安全服务信息
 */
@Data
@Schema(description = "安全服务信息")
public class SecurityServiceInfo implements IndicatorValidatable {

    /** 安全服务类型 */
    @IndicatorCode(value = "1120522", customValueWhenOther = true)
    @Schema(description = "安全服务类型")
    private String securityServiceType;

    private String securityServiceTypeValue;

    /** 安全服务供应商名称 */
    @IndicatorCode(value = "1120523", customValueWhenOther = true)
    @Schema(description = "安全服务供应商名称")
    private String securityServiceVendor;

    /** 安全服务供应商名称自定义值 */
    @Schema(description = "安全服务供应商名称自定义值")
    private String securityServiceVendorValue;

    /** 安全服务供应商统一社会信用代码 */
    @IndicatorCode("1120524")
    @Schema(description = "安全服务供应商统一社会信用代码")
    private String securityServiceCreditCode;

    /** 是否国产 */
    @IndicatorCode("1120532")
    @Schema(description = "是否国产")
    private String isDomestic;

    @Override
    public void validate(String action, String orgType) {
        validateLengthFieldsIfPresent();
        boolean otherVendor = "其他".equals(securityServiceVendor);
        if (otherVendor) {
            validateLengthIfPresent(securityServiceCreditCode, "安全服务供应商统一社会信用代码");
            validateFormatIfPresent(securityServiceCreditCode, "安全服务供应商统一社会信用代码", RegexValidateUtils.TYPE_USCC);
        }

        if (!"submit".equals(action)) {
            return;
        }

        requirePresent(securityServiceType, "安全服务类型");
        requirePresent(securityServiceVendor, "安全服务供应商名称");
        if (otherVendor) {
            requirePresent(securityServiceVendorValue, "安全服务供应商名称自定义值");
            requirePresent(securityServiceCreditCode, "安全服务供应商统一社会信用代码");
            requirePresent(isDomestic, "是否国产");
        }
    }

    private void validateLengthFieldsIfPresent() {
        validateLengthIfPresent(securityServiceType, "安全服务类型");
        validateLengthIfPresent(securityServiceVendor, "安全服务供应商名称");
        validateLengthIfPresent(securityServiceVendorValue, "安全服务供应商名称自定义值");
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
