package com.szkingdom.module.dataReport.dto.form;

import com.szkingdom.module.dataReport.annotation.IndicatorCode;
import com.szkingdom.module.dataReport.util.RegexValidateUtils;
import com.szkingdom.module.dataReport.validator.IndicatorValidatable;
import com.szkingdom.module.dataReport.validator.ReportFieldValidation;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/**
 * 委员会会议信息
 */
@Data
@Schema(description = "委员会会议信息")
public class CommitteeMeetingInfo implements IndicatorValidatable {

    /** 委员会会议时间 */
    @IndicatorCode("1020204")
    @Schema(description = "委员会会议时间")
    private String time;

    /** 委员会会议主要议题 */
    @IndicatorCode("1020205")
    @Schema(description = "委员会会议主要议题")
    private String mainTopics;

    @Override
    public void validate(String type, String orgType) {
        validateLengthFieldsIfPresent();
        validateFormatIfPresent(time, "委员会会议时间", "DATE_YYYY_MM_DD");

        if (!"submit".equals(type)) {
            return;
        }

        requirePresent(time, "委员会会议时间", "DATE_YYYY_MM_DD");
        requirePresent(mainTopics, "委员会会议主要议题", null);
    }

    private void requirePresent(String value, String fieldName, String dataFormat) {
        if (StringUtils.isBlank(value)) {
            ReportFieldValidation.reject(fieldName, fieldName + "不能为空");
        }
        validateFormatIfPresent(value, fieldName, dataFormat);
    }

    private void validateLengthFieldsIfPresent() {
        validateLengthIfPresent(mainTopics, "委员会会议主要议题", 50);
    }

    private void validateLengthIfPresent(String value, String fieldName, int length) {
        if (StringUtils.isNotBlank(value) && value.length() > length) {
            ReportFieldValidation.reject(fieldName, fieldName + "长度不能超过" + length);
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
