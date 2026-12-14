package com.szkingdom.module.dataReport.dto.form.LevelSon;

import com.szkingdom.module.dataReport.annotation.IndicatorCode;
import com.szkingdom.module.dataReport.validator.IndicatorValidatable;
import com.szkingdom.module.dataReport.validator.ReportFieldValidation;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

/**
 * 供应链产品名称版本信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Schema(description = "供应链产品名称版本信息")
public class ProductNameVersion implements IndicatorValidatable {

    /** 字典值 */
    @IndicatorCode(value = "dictValue", customValueWhenOther = true, customValueField = "actualValue")
    @Schema(description = "字典值")
    private String dictValue;

    /** 实际值 */
    @Schema(description = "实际值")
    private String actualValue;

    /** 版本号 */
    @Schema(description = "版本号")
    private String version;

    /** 是否国产 */
    @Schema(description = "是否国产")
    private String isDomestic;

    @Override
    public void validate(String type, String orgType) {
        validateLengthFieldsIfPresent();

        if (!"submit".equals(type)) {
            return;
        }

        requirePresent(dictValue, "产品名称");
        requirePresent(version, "版本号");
        requireOtherValue(dictValue, actualValue, "产品名称自定义的值");
    }

    private void requireOtherValue(String value, String otherValue, String fieldName) {
        if ("其他".equals(value)) {
            requirePresent(otherValue, fieldName);
            requirePresent(isDomestic, "是否国产");
        }
    }

    private void requirePresent(String value, String fieldName) {
        if (StringUtils.isBlank(value)) {
            ReportFieldValidation.reject(fieldName, fieldName + "不能为空");
        }
    }

    private void validateLengthFieldsIfPresent() {
        validateLengthIfPresent(dictValue, "产品名称");
        validateLengthIfPresent(actualValue, "产品名称自定义的值");
        validateLengthIfPresent(version, "版本号");
        validateLengthIfPresent(isDomestic, "是否国产");
    }

    private void validateLengthIfPresent(String value, String fieldName) {
        if (StringUtils.isNotBlank(value) && value.length() > 500) {
            ReportFieldValidation.reject(fieldName, fieldName + "长度不能超过500");
        }
    }
}
