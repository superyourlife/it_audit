package com.szkingdom.module.dataReport.dto.form;

import com.szkingdom.module.dataReport.annotation.IndicatorCode;
import com.szkingdom.module.dataReport.util.RegexValidateUtils;
import com.szkingdom.module.dataReport.validator.IndicatorValidatable;
import com.szkingdom.module.dataReport.validator.ReportFieldValidation;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * 信息科技部门信息
 */
@Data
@Schema(description = "信息科技部门信息")
public class DepartmentDutyInfo implements IndicatorValidatable {

    /** 部门名称 */
    @IndicatorCode("1020401")
    @Schema(description = "部门名称")
    private String name;

    /** 部门职责类型 */
    @IndicatorCode("1020402")
    @Schema(description = "部门职责类型")
    private List<String> type;

    /** 部门职责简要描述 */
    @IndicatorCode("1020403")
    @Schema(description = "部门职责简要描述")
    private String description;

    /** 部门责任人姓名 */
    @IndicatorCode("1020404")
    @Schema(description = "部门责任人姓名")
    private String ownerName;

    /** 部门责任人职务 */
    @IndicatorCode("1020405")
    @Schema(description = "部门责任人职务")
    private String ownerPosition;

    /** 部门责任人工作电话 */
    @IndicatorCode("1020406")
    @Schema(description = "部门责任人工作电话")
    private String ownerWorkPhone;

    /** 部门责任人手机 */
    @IndicatorCode("1020407")
    @Schema(description = "部门责任人手机")
    private String ownerPhone;

    /** 部门责任人邮箱 */
    @IndicatorCode("1020408")
    @Schema(description = "部门责任人邮箱")
    private String ownerEmail;

    @Override
    public void validate(String type, String orgType) {
        validateLengthFieldsIfPresent();
        validateFormatFieldsIfPresent();

        if (!"submit".equals(type)) {
            return;
        }

        requirePresent(name, "部门名称", null);
        requirePresent(this.type, "部门职责类型");
        // requirePresent(description, "部门职责简要描述", null);
        requirePresent(ownerName, "部门责任人姓名", null);
        requirePresent(ownerWorkPhone, "部门责任人工作电话", "PHONE");
        requirePresent(ownerPhone, "部门责任人手机", "MOBILE_CN");
        requirePresent(ownerEmail, "部门责任人邮箱", "EMAIL");
        requirePresent(ownerPosition, "部门责任人职务", null);
    }

    private void validateFormatFieldsIfPresent() {
        validateFormatIfPresent(ownerWorkPhone, "部门责任人工作电话", "PHONE");
        validateFormatIfPresent(ownerPhone, "部门责任人手机", "MOBILE_CN");
        validateFormatIfPresent(ownerEmail, "部门责任人邮箱", "EMAIL");
    }

    private void requirePresent(String value, String fieldName, String dataFormat) {
        if (StringUtils.isBlank(value)) {
            ReportFieldValidation.reject(fieldName, fieldName + "不能为空");
        }
        validateFormatIfPresent(value, fieldName, dataFormat);
    }
    private void requirePresent(List<String> value, String fieldName) {
        if (CollectionUtils.isEmpty(value)) {
            ReportFieldValidation.reject(fieldName, fieldName + "不能为空");
        }
    }

    private void validateLengthFieldsIfPresent() {
        validateLengthIfPresent(name, "部门名称",500);
        validateLengthIfPresent(description, "部门职责简要描述",100);
        validateLengthIfPresent(ownerName, "部门责任人姓名",500);
        validateLengthIfPresent(ownerWorkPhone, "部门责任人工作电话",500);
        validateLengthIfPresent(ownerPhone, "部门责任人手机",500);
        validateLengthIfPresent(ownerEmail, "部门责任人邮箱",500);
        validateLengthIfPresent(ownerPosition, "部门责任人职务",500);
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
