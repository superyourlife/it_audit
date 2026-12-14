package com.szkingdom.module.dataReport.dto.form;

import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.dataReport.annotation.IndicatorCode;
import com.szkingdom.module.dataReport.util.RegexValidateUtils;
import com.szkingdom.module.dataReport.validator.IndicatorValidatable;
import com.szkingdom.module.dataReport.validator.ReportFieldValidation;
import com.szkingdom.module.warnNotice.dto.WarnNoticeAttachmentDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/**
 * 攻防演习明细
 */
@Data
@Schema(description = "攻防演习明细")
public class CyberDrillDetailDTO implements IndicatorValidatable {

    public static final String RECTIFICATION_CODE = "2010405";
    private static final String RECTIFICATION_TEXT = "txt";
    private static final String RECTIFICATION_FILE = "file";

    /** 参加的攻防演习活动级别 */
    @IndicatorCode("2010401")
    @Schema(description = "参加的攻防演习活动级别")
    private String drillLevel;

    /** 攻防演习活动的起止时间 */
    @IndicatorCode("2010402")
    @Schema(description = "攻防演习活动的起止时间")
    private String drillPeriod;

    /** 攻防演习活动的成绩 */
    @IndicatorCode("2010403")
    @Schema(description = "攻防演习活动的成绩")
    private String drillResult;

    /** 攻防演习活动的问题事项 */
    @IndicatorCode("2010404")
    @Schema(description = "攻防演习活动的问题事项")
    private String issues;

    /** 攻防演习活动的整改情况 */
    @IndicatorCode(RECTIFICATION_CODE)
    @Schema(description = "攻防演习活动的整改情况")
    private String rectification;

    @Schema(description = "整改情况填写方式", allowableValues = {"txt", "file"}, defaultValue = "txt")
    private String rectificationType;

    @Schema(description = "整改情况附件，每条明细最多一个")
    private WarnNoticeAttachmentDto rectificationAttachment;

    public String rectificationMode() {
        return StringUtils.defaultIfEmpty(rectificationType, RECTIFICATION_TEXT);
    }

    public boolean usesRectificationFile() {
        return RECTIFICATION_FILE.equals(rectificationMode());
    }

    public String rectificationIndicatorRemark() {
        if (usesRectificationFile()) {
            return rectificationAttachment == null ? null : rectificationAttachment.getFileId();
        }
        return rectification;
    }

    @Override
    public void validate(String type, String orgType) {
        validateLengthFieldsIfPresent();
        validateFormatFieldsIfPresent();
        boolean submit = "submit".equals(type);
        validateRectification(submit);

        if (!submit) {
            return;
        }

        requirePresent(drillLevel, "参加的攻防演习活动级别", null);
        requirePresent(drillPeriod, "攻防演习活动的起止时间", "DATE_RANGE_YYYY_MM_DD");
        requirePresent(drillResult, "攻防演习活动的成绩", null);
        requirePresent(issues, "攻防演习活动的问题事项", null);
    }

    private void validateRectification(boolean submit) {
        if (usesRectificationFile()) {
            if (StringUtils.isNotBlank(rectification)) {
                throw new BizException("200001", "整改情况上传附件时不能同时填写文本");
            }
            if (submit || rectificationAttachment != null) {
                requirePresent(rectificationIndicatorRemark(), "整改情况附件文件ID", null);
            }
        } else if (RECTIFICATION_TEXT.equals(rectificationMode())) {
            if (rectificationAttachment != null) {
                throw new BizException("200001", "整改情况填写文本时不能同时上传附件");
            }
            if (submit) {
                requirePresent(rectification, "攻防演习活动的整改情况", null);
            }
        } else {
            throw new BizException("200001", "整改情况填写方式只能选择文本或附件");
        }
    }

    private void validateLengthFieldsIfPresent() {
        validateLengthIfPresent(drillLevel, "参加的攻防演习活动级别");
        validateLengthIfPresent(drillPeriod, "攻防演习活动的起止时间");
        validateLengthIfPresent(drillResult, "攻防演习活动的成绩");
        validateLengthIfPresent(issues, "攻防演习活动的问题事项");
        validateLengthIfPresent(rectification, "攻防演习活动的整改情况");
    }

    private void validateFormatFieldsIfPresent() {
        validateFormatIfPresent(drillPeriod, "攻防演习活动的起止时间", "DATE_RANGE_YYYY_MM_DD");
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
