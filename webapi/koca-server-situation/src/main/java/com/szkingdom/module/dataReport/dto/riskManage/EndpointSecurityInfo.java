package com.szkingdom.module.dataReport.dto.riskManage;

import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.dataReport.annotation.IndicatorCode;
import com.szkingdom.module.dataReport.util.RegexValidateUtils;
import com.szkingdom.module.dataReport.validator.IndicatorValidatable;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

@Data
@Schema(description = "主机/终端安全产品明细")
public class EndpointSecurityInfo implements IndicatorValidatable {

    @IndicatorCode("2080401")
    @Schema(description = "主机/终端安全设备类型")
    private String type;

    @IndicatorCode("2080402")
    @Schema(description = "主机/终端安全设备供应商名称")
    private String vendor;

    @Schema(description = "主机/终端安全设备供应商名称自定义值")
    private String vendorValue;

    @IndicatorCode("2080403")
    @Schema(description = "主机/终端安全设备供应商统一社会信用代码")
    private String creditCode;

    @Override
    public void validate(String action, String orgType) {
        validateLengthFieldsIfPresent();
        validateFormatIfPresent(creditCode, "主机/终端安全设备供应商统一社会信用代码", "USCC");

        if (!"submit".equals(action)) {
            return;
        }

        requirePresent(type, "主机/终端安全设备类型");
        requirePresent(vendor, "主机/终端安全设备供应商名称");
        requireOtherValue();
    }

    private void requireOtherValue() {
        if ("其他".equals(vendor)) {
            requirePresent(vendorValue, "主机/终端安全设备供应商名称自定义值");
        }
    }

    private void validateLengthFieldsIfPresent() {
        validateLengthIfPresent(type, "主机/终端安全设备类型");
        validateLengthIfPresent(vendor, "主机/终端安全设备供应商名称");
        validateLengthIfPresent(vendorValue, "主机/终端安全设备供应商名称自定义值");
        validateLengthIfPresent(creditCode, "主机/终端安全设备供应商统一社会信用代码");
    }

    private void requirePresent(String value, String fieldName) {
        if (StringUtils.isBlank(value)) {
            throw new BizException("200001", fieldName + "不能为空");
        }
    }

    private void validateLengthIfPresent(String value, String fieldName) {
        if (StringUtils.isNotBlank(value) && value.length() > 500) {
            throw new BizException("200001", fieldName + "长度不能超过500");
        }
    }

    private void validateFormatIfPresent(String value, String fieldName, String dataFormat) {
        if (StringUtils.isBlank(value)) {
            return;
        }
        if (!RegexValidateUtils.validate(value, dataFormat)) {
            throw new BizException("200001", fieldName + "格式不符合要求");
        }
    }
}
