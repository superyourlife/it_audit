package com.szkingdom.module.dataReport.dto.form;

import com.szkingdom.module.dataReport.annotation.IndicatorCode;
import com.szkingdom.module.dataReport.util.RegexValidateUtils;
import com.szkingdom.module.dataReport.validator.IndicatorValidatable;
import com.szkingdom.module.dataReport.validator.ReportFieldValidation;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/**
 * 分管信息技术的公司领导
 */
@Data
@Schema(description = "分管信息技术的公司领导")
public class ItLeaderInfo implements IndicatorValidatable {

    /** 姓名 */
    @IndicatorCode("1020301")
    @Schema(description = "姓名")
    private String name;

    /** 职务 */
    @IndicatorCode("1020302")
    @Schema(description = "职务")
    private String position;

    /** 工作电话 */
    @IndicatorCode("1020303")
    @Schema(description = "工作电话")
    private String workPhone;

    /** 手机 */
    @IndicatorCode("1020304")
    @Schema(description = "手机")
    private String mobilePhone;

    /** 邮箱 */
    @IndicatorCode("1020305")
    @Schema(description = "邮箱")
    private String email;

    /**
     *
     * @param type 类型：save-保存，submit-提交审核
     * @param bizType 业务类型
     */
    @Override
    public void validate(String type, String bizType) {
        validateLengthFieldsIfPresent();
        validateFormatFieldsIfPresent();

        if (!"submit".equals(type)) {
            return;
        }

        requirePresent(name, "姓名", null);
        requirePresent(position, "职务", null);
        requirePresent(workPhone, "工作电话", "PHONE");
        requirePresent(mobilePhone, "手机", "MOBILE_CN");
        requirePresent(email, "邮箱", "EMAIL");
    }

    private void validateFormatFieldsIfPresent() {
        validateFormatIfPresent(workPhone, "工作电话", "PHONE");
        validateFormatIfPresent(mobilePhone, "手机", "MOBILE_CN");
        validateFormatIfPresent(email, "邮箱", "EMAIL");
    }

    private void requirePresent(String value, String fieldName, String dataFormat) {
        if (StringUtils.isBlank(value)) {
            ReportFieldValidation.reject(fieldName, fieldName + "不能为空");
        }
        validateFormatIfPresent(value, fieldName, dataFormat);
    }

    private void validateLengthFieldsIfPresent() {
        validateLengthIfPresent(name, "姓名");
        validateLengthIfPresent(position, "职务");
        validateLengthIfPresent(workPhone, "工作电话");
        validateLengthIfPresent(mobilePhone, "手机");
        validateLengthIfPresent(email, "邮箱");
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
