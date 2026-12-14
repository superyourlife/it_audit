package com.szkingdom.module.dataReport.dto.form;

import com.szkingdom.module.dataReport.annotation.IndicatorCode;
import com.szkingdom.module.dataReport.util.DictionarySelection;
import com.szkingdom.module.dataReport.util.RegexValidateUtils;
import com.szkingdom.module.dataReport.validator.IndicatorValidatable;
import com.szkingdom.module.dataReport.validator.ReportFieldValidation;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/**
 * 网络设备明细
 */
@Data
@Schema(description = "网络设备明细")
public class NetDeviceInfo implements IndicatorValidatable {

    /** 网络设备类型 */
    @IndicatorCode(value = "1120401", customValueWhenOther = true)
    @Schema(description = "网络设备类型")
    private String type;

    @Schema(description = "网络设备类型自定义的值")
    private String typeValue;

    /** 网络设备供应商名称 */
    @IndicatorCode(value = "1120402", customValueWhenOther = true)
    @Schema(description = "网络设备供应商名称")
    private String vendor;

    /** 网络设备供应商名称自定义值 */
    @Schema(description = "网络设备供应商名称自定义值")
    private String vendorValue;

    /** 网络设备供应商统一社会信用代码 */
    @IndicatorCode("1120403")
    @Schema(description = "网络设备供应商统一社会信用代码")
    private String creditCode;

    /** 是否国产 */
    @IndicatorCode("1120404")
    @Schema(description = "是否国产")
    private String isDomestic;

    @Override
    public void validate(String action, String orgType) {
        validateLengthFieldsIfPresent();
        boolean otherVendor = "其他".equals(vendor);
        if (otherVendor) {
            validateLengthIfPresent(creditCode, "网络设备供应商统一社会信用代码");
            validateFormatIfPresent(creditCode, "网络设备供应商统一社会信用代码", RegexValidateUtils.TYPE_USCC);
        }

        if (!"submit".equals(action)) {
            return;
        }

        requirePresent(type, "网络设备类型");
        if (DictionarySelection.hasOther(type)) {
            requirePresent(typeValue, "网络设备类型自定义的值");
        }
        requirePresent(vendor, "网络设备供应商名称");
        if (otherVendor) {
            requirePresent(vendorValue, "网络设备供应商名称自定义值");
            requirePresent(creditCode, "网络设备供应商统一社会信用代码");
            requirePresent(isDomestic, "是否国产");
        }
    }

    private void validateLengthFieldsIfPresent() {
        validateLengthIfPresent(type, "网络设备类型");
        validateLengthIfPresent(typeValue, "网络设备类型自定义的值");
        validateLengthIfPresent(vendor, "网络设备供应商名称");
        validateLengthIfPresent(vendorValue, "网络设备供应商名称自定义值");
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
