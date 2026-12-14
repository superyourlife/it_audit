package com.szkingdom.module.dataReport.dto.form;

import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.dataReport.annotation.IndicatorCode;
import com.szkingdom.module.dataReport.util.RegexValidateUtils;
import com.szkingdom.module.dataReport.validator.IndicatorValidatable;
import com.szkingdom.module.dataReport.validator.ReportFieldValidation;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/**
 * 重大变更计划
 */
@Data
@Schema(description = "重大变更计划")
public class ChangePlanDTO implements IndicatorValidatable {

    /** 系统名称 */
    @IndicatorCode("2020101")
    @Schema(description = "系统名称")
    private String name;

    /** 是否为关键信息基础设施 */
    @IndicatorCode("2020102")
    @Schema(description = "是否为关键信息基础设施")
    private String critical;

    /** 变更类型 */
    @IndicatorCode(value = "2020103", customValueWhenOther = true)
    @Schema(description = "变更类型")
    private String type;

    private String typeValue;

    /** 变更内容 */
    @IndicatorCode("2020104")
    @Schema(description = "变更内容")
    private String content;

    /** 计划变更时间 */
    @IndicatorCode("2020105")
    @Schema(description = "计划变更时间")
    private String period;

    @Override
    public void validate(String action, String orgType) {
        validateLengthFieldsIfPresent();
        validateFormatFieldsIfPresent();

        if (!"submit".equals(action)) {
            return;
        }

        requirePresent(name, "系统名称", null);
        requirePresent(critical, "是否为关键信息基础设施", null);
        requirePresent(type, "变更类型", null);
        requirePresent(content, "变更内容", null);
        requirePresent(period, "计划变更时间", RegexValidateUtils.TYPE_DATE_YYYY_MM);
    }

    private void validateLengthFieldsIfPresent() {
        validateLengthIfPresent(name, "系统名称");
        validateLengthIfPresent(critical, "是否为关键信息基础设施");
        validateLengthIfPresent(type, "变更类型");
        if (StringUtils.isNotBlank(content) && content.length() > 100) {
            throw new BizException("200001", "变更内容长度不能超过100");
        }
        validateLengthIfPresent(period, "计划变更时间");
    }

    private void validateFormatFieldsIfPresent() {
        validateFormatIfPresent(period, "计划变更时间", RegexValidateUtils.TYPE_DATE_YYYY_MM);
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
