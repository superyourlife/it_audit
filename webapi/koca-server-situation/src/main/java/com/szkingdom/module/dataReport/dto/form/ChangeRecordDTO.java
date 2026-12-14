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
 * 重大变更记录
 */
@Data
@Schema(description = "重大变更记录")
public class ChangeRecordDTO implements IndicatorValidatable {



    /** 是否是年初计划变更事项 */
    @IndicatorCode("2020208")
    @Schema(description = "是否是年初计划变更事项")
    private String yearStartPlannedChange;

    /** 重大变更类型 */
    @IndicatorCode(value = "2020201", customValueWhenOther = true)
    @Schema(description = "重大变更类型")
    private String type;

    private String typeValue;

    /** 变更重要信息系统名称 */
    @IndicatorCode("2020202")
    @Schema(description = "变更重要信息系统名称")
    private String name;

    /** 重大变更原因及情况概述 */
    @IndicatorCode("2020203")
    @Schema(description = "重大变更原因及情况概述")
    private String summary;

    /** 重大变更结果 */
    @IndicatorCode("2020204")
    @Schema(description = "重大变更结果")
    private String result;

    /** 是否紧急变更 */
    @IndicatorCode("2020205")
    @Schema(description = "是否紧急变更")
    private String emergency;

    /** 实际变更时间 */
    @IndicatorCode("2020207")
    @Schema(description = "实际变更时间")
    private String actualPeriod;

    @Override
    public void validate(String action, String orgType) {
        validateLengthFieldsIfPresent();
        validateFormatFieldsIfPresent();

        if (!"submit".equals(action)) {
            return;
        }

        requirePresent(type, "重大变更类型", null);
        requirePresent(name, "变更重要信息系统名称", null);
        requirePresent(summary, "重大变更原因及情况概述", null);
        requirePresent(result, "重大变更结果", null);
        requirePresent(emergency, "是否紧急变更", null);
        requirePresent(actualPeriod, "实际变更时间", "DATE_RANGE_YYYY_MM_DD");
        requirePresent(yearStartPlannedChange, "是否是年初计划变更事项", null);
    }

    private void validateLengthFieldsIfPresent() {
        validateLengthIfPresent(type, "重大变更类型");
        validateLengthIfPresent(name, "变更重要信息系统名称");
        if (StringUtils.isNotBlank(summary) && summary.length() > 100) {
            throw new BizException("200001", "重大变更原因及情况概述长度不能超过100");
        }
        if (StringUtils.isNotBlank(result) && result.length() > 100) {
            throw new BizException("200001", "重大变更结果长度不能超过100");
        }
        validateLengthIfPresent(emergency, "是否紧急变更");
        validateLengthIfPresent(actualPeriod, "实际变更时间");
        validateLengthIfPresent(yearStartPlannedChange, "是否是年初计划变更事项");
    }

    private void validateFormatFieldsIfPresent() {
        validateFormatIfPresent(actualPeriod, "实际变更时间", "DATE_RANGE_YYYY_MM_DD");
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
