package com.szkingdom.module.dataReport.dto.form;

import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.dataReport.annotation.IndicatorCode;
import com.szkingdom.module.dataReport.util.RegexValidateUtils;
import com.szkingdom.module.dataReport.validator.IndicatorValidatable;
import com.szkingdom.module.dataReport.validator.ReportFieldValidation;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * 门户网站
 */
@Data
@Schema(description = "门户网站")
public class WebsiteDTO implements IndicatorValidatable {

    /** 门户网站网址 */
    @IndicatorCode("1080101")
    @Schema(description = "门户网站网址")
    private String url;

    /** 开发模式 */
    @IndicatorCode("1080102")
    @Schema(description = "开发模式")
    private String devMode;

    /** 信息技术服务商名称 */
    @IndicatorCode("1080103")
    @Schema(description = "信息技术服务商名称")
    private String vendorName;

    /** 信息技术服务商统一社会信用代码 */
    @IndicatorCode("1080104")
    @Schema(description = "信息技术服务商统一社会信用代码")
    private String vendorCode;

    /** 防篡改系统供应商名称 */
    @IndicatorCode("1080105")
    @Schema(description = "防篡改系统供应商名称")
    private String tamperProofVendorName;

    /** 防篡改系统供应商统一社会信用代码 */
    @IndicatorCode("1080106")
    @Schema(description = "防篡改系统供应商统一社会信用代码")
    private String tamperProofVendorCode;

    @Override
    public void validate(String type, String orgType) {
        validateLengthFieldsIfPresent();
        if (requiresVendor() || !"无".equals(vendorCode)) {
            validateFormatIfPresent(vendorCode, "信息技术服务商统一社会信用代码", "USCC");
        }
        if (!"自建".equals(tamperProofVendorCode) && !"无".equals(tamperProofVendorCode)) {
            validateFormatIfPresent(tamperProofVendorCode, "防篡改系统供应商统一社会信用代码", "USCC");
        }

        if (!"submit".equals(type)) {
            return;
        }

        requirePresent(url, "门户网站网址");
        requirePresent(devMode, "开发模式");
        validateVendorRequired();
        requirePresent(tamperProofVendorName, "防篡改系统供应商名称");
        requirePresent(tamperProofVendorCode, "防篡改系统供应商统一社会信用代码");
    }

    private void validateVendorRequired() {
        if (requiresVendor()) {
            requirePresent("无".equals(StringUtils.trim(vendorName)) ? null : vendorName, "信息技术服务商名称");
            requirePresent(vendorCode, "信息技术服务商统一社会信用代码");
            return;
        }
        if (!"无".equals(vendorName)) {
            throw new BizException("200001", "当前开发模式的信息技术服务商名称只能填写无");
        }
        if (!"无".equals(vendorCode)) {
            throw new BizException("200001", "当前开发模式的信息技术服务商统一社会信用代码只能填写无");
        }
    }

    private boolean requiresVendor() {
        // 兼容已保存的门户网站外包记录。
        return List.of("联合开发", "外包开发", "外购", "整体外包", "部分外包")
                .contains(StringUtils.trimToEmpty(devMode));
    }

    private void validateLengthFieldsIfPresent() {
        validateLengthIfPresent(url, "门户网站网址");
        validateLengthIfPresent(devMode, "开发模式");
        validateLengthIfPresent(vendorName, "信息技术服务商名称");
        validateLengthIfPresent(vendorCode, "信息技术服务商统一社会信用代码");
        validateLengthIfPresent(tamperProofVendorName, "防篡改系统供应商名称");
        validateLengthIfPresent(tamperProofVendorCode, "防篡改系统供应商统一社会信用代码");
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
