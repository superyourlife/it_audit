package com.szkingdom.module.dataReport.dto.form;

import com.szkingdom.module.dataReport.annotation.IndicatorCode;
import com.szkingdom.module.dataReport.util.RegexValidateUtils;
import com.szkingdom.module.dataReport.validator.IndicatorValidatable;
import com.szkingdom.module.dataReport.validator.ReportFieldValidation;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/**
 * 人员投入
 */
@Data
@Schema(description = "人员投入")
public class StaffInput implements IndicatorValidatable {

    /** 公司正式员工总人数 */
    @IndicatorCode("1020101")
    @Schema(description = "公司正式员工总人数")
    private String employees;

    /** IT人员总人数 */
    @IndicatorCode(value = "1020102", remarkWhenZero = true)
    @Schema(description = "IT人员总人数")
    private String itEmployees;

    /** IT人员总人数-备注 */
    @Schema(description = "IT人员总人数-备注")
    private String itEmployeesRemark;

    /** 网络安全人员人数 */
    @IndicatorCode(value = "1020103", remarkWhenZero = true)
    @Schema(description = "网络安全人员人数")
    private String securityEmployees;

    /** 网络安全人员人数-备注 */
    @Schema(description = "网络安全人员人数-备注")
    private String securityEmployeesRemark;

    /** IT常驻外包人员总数 */
    @IndicatorCode("1020106")
    @Schema(description = "IT常驻外包人员总数")
    private String outsourcingEmployees;

    /** 面向公司全体员工的信息安全培训次数 */
    @IndicatorCode("1020107")
    @Schema(description = "面向公司全体员工的信息安全培训次数")
    private String trainingCount;

    /**
     * @param type    类型：save-保存，submit-提交审核
     * @param haveSub 是否有科技子公司（人员投入不涉及科技子公司字段，保留参数以匹配接口）
     */
    @Override
    public void validate(String type, String haveSub) {
        validateLengthFieldsIfPresent();
        validateFormatFieldsIfPresent();

        validateRemarkIfZero(itEmployees, itEmployeesRemark, "IT人员总人数", "IT人员总人数-备注");
        validateRemarkIfZero(securityEmployees, securityEmployeesRemark, "网络安全人员人数", "网络安全人员人数-备注");
        if (!"submit".equals(type)) {
            return;
        }

        requirePresent(employees, "公司正式员工总人数", "POSITIVE_INTEGER");
        requirePresent(itEmployees, "IT人员总人数", "NON_NEGATIVE_INTEGER");
        requirePresent(securityEmployees, "网络安全人员人数", "NON_NEGATIVE_INTEGER");
        requirePresent(outsourcingEmployees, "IT常驻外包人员总数", "NON_NEGATIVE_INTEGER");
        requirePresent(trainingCount, "面向公司全体员工的信息安全培训次数", "NON_NEGATIVE_INTEGER");


    }

    private void validateRemarkIfZero(String value, String remark, String fieldName, String remarkFieldName) {
        if (StringUtils.isNotBlank(value)) {
            if ("0".equals(value) && StringUtils.isBlank(remark)) {
                ReportFieldValidation.reject(fieldName, fieldName + "为0时，" + remarkFieldName + "不能为空");
            }
        }
    }

    private void validateFormatFieldsIfPresent() {
        validateFormatIfPresent(employees, "公司正式员工总人数", "POSITIVE_INTEGER");
        validateFormatIfPresent(itEmployees, "IT人员总人数", "NON_NEGATIVE_INTEGER");
        validateFormatIfPresent(securityEmployees, "网络安全人员人数", "NON_NEGATIVE_INTEGER");
        validateFormatIfPresent(outsourcingEmployees, "IT常驻外包人员总数", "NON_NEGATIVE_INTEGER");
        validateFormatIfPresent(trainingCount, "面向公司全体员工的信息安全培训次数", "NON_NEGATIVE_INTEGER");
    }

    private void requirePresent(String value, String fieldName, String dataFormat) {
        if (StringUtils.isBlank(value)) {
            ReportFieldValidation.reject(fieldName, fieldName + "不能为空");
        }
        validateFormatIfPresent(value, fieldName, dataFormat);
    }

    private void validateLengthFieldsIfPresent() {
        validateLengthIfPresent(employees, "公司正式员工总人数");
        validateLengthIfPresent(itEmployees, "IT人员总人数");
        validateLengthIfPresent(securityEmployees, "网络安全人员人数");
        validateLengthIfPresent(outsourcingEmployees, "IT常驻外包人员总数");
        validateLengthIfPresent(trainingCount, "面向公司全体员工的信息安全培训次数");
        validateLengthIfPresent(itEmployeesRemark, "IT人员总人数-备注");
        validateLengthIfPresent(securityEmployeesRemark, "网络安全人员人数-备注");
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
