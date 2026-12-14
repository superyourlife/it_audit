package com.szkingdom.module.dataReport.dto.form.netSec;

import com.szkingdom.module.dataReport.annotation.IndicatorCode;
import com.szkingdom.module.dataReport.util.RegexValidateUtils;
import com.szkingdom.module.dataReport.validator.IndicatorValidatable;
import com.szkingdom.module.dataReport.validator.ReportFieldValidation;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/**
 * 安全管理和运营产品信息
 */
@Data
@Schema(description = "安全管理和运营产品信息")
public class SecurityManagementOperationProductInfo implements IndicatorValidatable {

    /** 安全管理和运营产品类型 */
    @IndicatorCode(value = "1120519", customValueWhenOther = true)
    @Schema(description = "安全管理和运营产品类型")
    private String securityManagementOperationType;

    private String securityManagementOperationTypeValue;

    /** 安全管理和运营产品供应商名称 */
    @IndicatorCode(value = "1120520", customValueWhenOther = true)
    @Schema(description = "安全管理和运营产品供应商名称")
    private String securityManagementOperationVendor;

    /** 安全管理和运营产品供应商名称自定义值 */
    @Schema(description = "安全管理和运营产品供应商名称自定义值")
    private String securityManagementOperationVendorValue;

    /** 安全管理和运营产品供应商统一社会信用代码 */
    @IndicatorCode("1120521")
    @Schema(description = "安全管理和运营产品供应商统一社会信用代码")
    private String securityManagementOperationCreditCode;

    /** 是否国产 */
    @IndicatorCode("1120531")
    @Schema(description = "是否国产")
    private String isDomestic;

    @Override
    public void validate(String action, String orgType) {
        validateLengthFieldsIfPresent();
        boolean otherVendor = "其他".equals(securityManagementOperationVendor);
        if (otherVendor) {
            validateLengthIfPresent(securityManagementOperationCreditCode, "安全管理和运营产品供应商统一社会信用代码");
            validateFormatIfPresent(securityManagementOperationCreditCode, "安全管理和运营产品供应商统一社会信用代码",
                    RegexValidateUtils.TYPE_USCC);
        }

        if (!"submit".equals(action)) {
            return;
        }

        requirePresent(securityManagementOperationType, "安全管理和运营产品类型");
        requirePresent(securityManagementOperationVendor, "安全管理和运营产品供应商名称");
        if (otherVendor) {
            requirePresent(securityManagementOperationVendorValue, "安全管理和运营产品供应商名称自定义值");
            requirePresent(securityManagementOperationCreditCode, "安全管理和运营产品供应商统一社会信用代码");
            requirePresent(isDomestic, "是否国产");
        }
    }

    private void validateLengthFieldsIfPresent() {
        validateLengthIfPresent(securityManagementOperationType, "安全管理和运营产品类型");
        validateLengthIfPresent(securityManagementOperationVendor, "安全管理和运营产品供应商名称");
        validateLengthIfPresent(securityManagementOperationVendorValue, "安全管理和运营产品供应商名称自定义值");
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
