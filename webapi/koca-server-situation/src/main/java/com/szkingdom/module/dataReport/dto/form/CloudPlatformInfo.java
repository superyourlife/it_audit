package com.szkingdom.module.dataReport.dto.form;

import com.szkingdom.module.dataReport.annotation.IndicatorCode;
import com.szkingdom.module.dataReport.util.RegexValidateUtils;
import com.szkingdom.module.dataReport.validator.IndicatorValidatable;
import com.szkingdom.module.dataReport.validator.ReportFieldValidation;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/**
 * 云平台明细
 */
@Data
@Schema(description = "云平台明细")
public class CloudPlatformInfo implements IndicatorValidatable {

    /** 云名称 */
    @IndicatorCode("1120201")
    @Schema(description = "云名称")
    private String cloudName;

    /** 云类型 */
    @IndicatorCode("1120202")
    @Schema(description = "云类型")
    private String cloudType;

    /** 云平台信息技术服务商名称 */
    @IndicatorCode(value = "1120203", customValueWhenOther = true)
    @Schema(description = "云平台信息技术服务商名称")
    private String brand;

    /** 云平台信息技术服务商名称自定义值 */
    @Schema(description = "云平台信息技术服务商名称自定义值")
    private String brandValue;

    /** 云平台信息技术服务商统一社会信用代码 */
    @IndicatorCode("1120204")
    @Schema(description = "云平台信息技术服务商统一社会信用代码")
    private String creditCode;

    /** 是否国产 */
    @IndicatorCode("1120205")
    @Schema(description = "是否国产")
    private String isDomestic;

    @Override
    public void validate(String type, String orgType) {
        validateLengthIfPresent(cloudName, "云名称");
        validateLengthIfPresent(cloudType, "云类型");
        validateLengthIfPresent(brand, "云平台信息技术服务商名称");
        validateLengthIfPresent(brandValue, "云平台信息技术服务商名称自定义值");
        validateLengthIfPresent(isDomestic, "是否国产");
        boolean otherVendor = "其他".equals(brand);
        if (otherVendor) {
            validateLengthIfPresent(creditCode, "云平台信息技术服务商统一社会信用代码");
            validateFormatIfPresent(creditCode, "云平台信息技术服务商统一社会信用代码", RegexValidateUtils.TYPE_USCC);
        }

        if (!"submit".equals(type)) {
            return;
        }

        requirePresent(cloudName, "云名称");
        requirePresent(cloudType, "云类型");
        requirePresent(brand, "云平台信息技术服务商名称");
        if (otherVendor) {
            requirePresent(brandValue, "云平台信息技术服务商名称自定义值");
            requirePresent(creditCode, "云平台信息技术服务商统一社会信用代码");
            requirePresent(isDomestic, "是否国产");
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
        if (StringUtils.isBlank(value)) {
            return;
        }
        if (!RegexValidateUtils.validate(value, dataFormat)) {
            ReportFieldValidation.reject(fieldName, fieldName + "格式不符合要求");
        }
    }
}
