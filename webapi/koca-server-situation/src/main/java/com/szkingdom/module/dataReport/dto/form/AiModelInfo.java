package com.szkingdom.module.dataReport.dto.form;

import com.szkingdom.koca.core.exception.BizException;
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
 * 人工智能模型信息
 */
@Data
@Schema(description = "人工智能模型信息")
public class AiModelInfo implements IndicatorValidatable {

    /** 应用名称 */
    @IndicatorCode("1090111")
    @Schema(description = "应用名称")
    private String appName;

    /** 模型名称 */
    @IndicatorCode("1090101")
    @Schema(description = "模型名称")
    private String name;

    /** 建设模式 */
    @IndicatorCode("1090102")
    @Schema(description = "建设模式")
    private String buildMode;

    /** 是否国产 */
    @IndicatorCode("1090113")
    @Schema(description = "是否国产")
    private String isDomestic;

    /** 服务商名称 */
    @IndicatorCode("1090103")
    @Schema(description = "服务商名称")
    private String vendorName;

    /** 信息技术服务商统一社会信用代码 */
    @IndicatorCode("1090112")
    @Schema(description = "信息技术服务商统一社会信用代码")
    private String vendorCode;

    /** 主要功能 */
    @IndicatorCode(value = "1090104", customValueWhenOther = true)
    @Schema(description = "主要功能")
    private List<String> mainFunction;

    /** 主要功能自定义的值 */
    @Schema(description = "主要功能自定义的值")
    private String mainFunctionValue;

    /** 应用场景 */
    @IndicatorCode(value = "1090105", customValueWhenOther = true)
    @Schema(description = "应用场景")
    private List<String> scenario;

    /** 应用场景自定义的值 */
    @Schema(description = "应用场景自定义的值")
    private String scenarioValue;

    /** 应用模式 */
    @IndicatorCode("1090106")
    @Schema(description = "应用模式")
    private List<String> appMode;

    /** 服务对象数量级 */
    @IndicatorCode("1090107")
    @Schema(description = "服务对象数量级")
    private String serviceScale;

    /** 是否涉及交易执行 */
    @IndicatorCode("1090108")
    @Schema(description = "是否涉及交易执行")
    private String tradingExecution;

    /** 如涉及交易，服务的客户量 */
    @IndicatorCode("1090109")
    @Schema(description = "如涉及交易，服务的客户量")
    private String customerCount;

    /** 上线时间 */
    @IndicatorCode("1090110")
    @Schema(description = "上线时间")
    private String onlineDate;

    /** 是否开展安全评估 */
    @IndicatorCode("1090201")
    @Schema(description = "是否开展安全评估")
    private String securityAssessmentDone;

    /** 评估机构名称 */
    @IndicatorCode("1090204")
    @Schema(description = "评估机构名称")
    private String evaluationOrg;

    /** 评估机构统一社会信用代码 */
    @IndicatorCode("1090205")
    @Schema(description = "评估机构统一社会信用代码")
    private String evaluationOrgCode;

    /** 评估时间 */
    @IndicatorCode("1090206")
    @Schema(description = "评估时间")
    private String evaluationDate;

    /** 评估结论 */
    @IndicatorCode("1090207")
    @Schema(description = "评估结论")
    private String evaluationResult;

    /** 是否已向监管部门备案 */
    @IndicatorCode("1090301")
    @Schema(description = "是否已向监管部门备案")
    private String filed;

    /** 备案编号 */
    @IndicatorCode("1090302")
    @Schema(description = "备案编号")
    private String filingNo;

    /** 备案日期 */
    @IndicatorCode("1090303")
    @Schema(description = "备案日期")
    private String filingDate;

    @Override
    public void validate(String type, String orgType) {
        validateLengthFieldsIfPresent();
        validateFormatFieldsIfPresent();

        if (!"submit".equals(type)) {
            return;
        }

        validateRequiredFields();
    }

    private void validateRequiredFields() {
        requirePresent(appName, "应用名称");
        requirePresent(name, "模型名称");
        requirePresent(buildMode, "建设模式");
        validateBuildModeRequired();
        requirePresent(vendorCode, "信息技术服务商统一社会信用代码");
        requirePresent(mainFunction, "主要功能");
        validateOtherValueRequired(mainFunction, mainFunctionValue, "主要功能自定义的值");
        requirePresent(scenario, "应用场景");
        validateOtherValueRequired(scenario, scenarioValue, "应用场景自定义的值");
        requirePresent(appMode, "应用模式");
        requirePresent(serviceScale, "服务对象数量级");
        requirePresent(tradingExecution, "是否涉及交易执行");
        validateCustomerCountRequired();
        requirePresent(onlineDate, "上线时间");
        validateEvaluationRequired();
        requirePresent(filed, "是否已向监管部门备案");
        validateFilingRequired();
    }

    private void validateEvaluationRequired() {
        requirePresent(securityAssessmentDone, "是否开展安全评估");
        if (!"是".equals(securityAssessmentDone)) {
            return;
        }

        requirePresent(evaluationOrg, "评估机构名称");
        requirePresent(evaluationDate, "评估时间");
        requirePresent(evaluationResult, "评估结论");
    }

    private void validateCustomerCountRequired() {
        if ("是".equals(tradingExecution)) {
            requirePresent(customerCount, "如涉及交易，服务的客户量");
            return;
        }
        if (StringUtils.isNotBlank(customerCount)) {
            throw new BizException("200001", "是否涉及交易执行不为是时，如涉及交易，服务的客户量必须为空");
        }
    }

    /** 校验不同建设模式下服务商名称和是否国产的必填规则。 */
    private void validateBuildModeRequired() {
        if ("合作开发".equals(buildMode) || "外购".equals(buildMode)) {
            requirePresent(vendorName, "信息技术服务商名称");
            requirePresent(isDomestic, "是否国产");
        }
        if ("自研".equals(buildMode)
                && StringUtils.isNotBlank(vendorName)
                && !"无".equals(vendorName)) {
            throw new BizException("200001", "建设模式为自研时，信息技术服务商名称只能为空或填写无");
        }
    }

    private void validateVendorCode() {
        if (StringUtils.isBlank(buildMode)) {
            return;
        }
        if ("合作开发".equals(buildMode) || "外购".equals(buildMode)) {
            if (!RegexValidateUtils.validate(vendorCode, RegexValidateUtils.TYPE_USCC)) {
                throw new BizException("200001", "信息技术服务商统一社会信用代码格式不符合要求");
            }
            return;
        }
        if (!"无".equals(vendorCode)) {
            throw new BizException("200001", "建设模式不为合作开发或外购时，信息技术服务商统一社会信用代码只能填写无");
        }
    }

    private void validateFilingRequired() {
        if ("是".equals(filed)) {
            requirePresent(filingNo, "备案编号");
            requirePresent(filingDate, "备案日期");
            return;
        }
        if (StringUtils.isNotBlank(filingNo)) {
            throw new BizException("200001", "是否已向监管部门备案不为是时，备案编号必须为空");
        }
        if (StringUtils.isNotBlank(filingDate)) {
            throw new BizException("200001", "是否已向监管部门备案不为是时，备案日期必须为空");
        }
    }

    private void validateLengthFieldsIfPresent() {
        validateLengthIfPresent(appName, "应用名称");
        validateLengthIfPresent(name, "模型名称");
        validateLengthIfPresent(buildMode, "建设模式");
        validateLengthIfPresent(isDomestic, "是否国产");
        validateLengthIfPresent(vendorName, "服务商名称");
        validateLengthIfPresent(vendorCode, "信息技术服务商统一社会信用代码");
        validateLengthIfPresent(mainFunction, "主要功能");
        validateLengthIfPresent(mainFunctionValue, "主要功能自定义的值");
        validateLengthIfPresent(scenario, "应用场景");
        validateLengthIfPresent(scenarioValue, "应用场景自定义的值");
        validateLengthIfPresent(appMode, "应用模式");
        validateLengthIfPresent(serviceScale, "服务对象数量级");
        validateLengthIfPresent(tradingExecution, "是否涉及交易执行");
        validateLengthIfPresent(customerCount, "如涉及交易，服务的客户量");
        validateLengthIfPresent(onlineDate, "上线时间");
        validateLengthIfPresent(securityAssessmentDone, "是否开展安全评估");
        validateLengthIfPresent(evaluationOrg, "评估机构名称");
        validateLengthIfPresent(evaluationOrgCode, "评估机构统一社会信用代码");
        validateLengthIfPresent(evaluationDate, "评估时间");
        if (StringUtils.isNotBlank(evaluationResult) && evaluationResult.length() > 50) {
            throw new BizException("200001", "评估结论长度不能超过50");
        }
        validateLengthIfPresent(filed, "是否已向监管部门备案");
        validateLengthIfPresent(filingNo, "备案编号");
        validateLengthIfPresent(filingDate, "备案日期");
    }

    private void validateFormatFieldsIfPresent() {
        validateVendorCode();
        validateFormatIfPresent(customerCount, "如涉及交易，服务的客户量", "POSITIVE_INTEGER");
        validateFormatIfPresent(onlineDate, "上线时间", "DATE_YYYY_MM");
        validateFormatIfPresent(evaluationOrgCode, "评估机构统一社会信用代码", RegexValidateUtils.TYPE_USCC);
        validateFormatIfPresent(evaluationDate, "评估时间", "DATE_YYYY_MM");
        validateFormatIfPresent(filingDate, "备案日期", "DATE_YYYY_MM");
    }

    private void requirePresent(String value, String fieldName) {
        if (StringUtils.isBlank(value)) {
            ReportFieldValidation.reject(fieldName, fieldName + "不能为空");
        }
    }

    private void requirePresent(List<String> values, String fieldName) {
        if (CollectionUtils.isEmpty(values) || values.stream().anyMatch(StringUtils::isBlank)) {
            ReportFieldValidation.reject(fieldName, fieldName + "不能为空");
        }
    }

    public static boolean isOtherOption(String value) {
        return "其他".equals(value) || "其它".equals(value);
    }

    private void validateOtherValueRequired(List<String> values, String otherValue, String fieldName) {
        if (CollectionUtils.isNotEmpty(values) && values.stream().anyMatch(AiModelInfo::isOtherOption)) {
            requirePresent(otherValue, fieldName);
        }
    }

    private void validateLengthIfPresent(String value, String fieldName) {
        if (StringUtils.isNotBlank(value) && value.length() > 500) {
            ReportFieldValidation.reject(fieldName, fieldName + "长度不能超过500");
        }
    }

    private void validateLengthIfPresent(List<String> values, String fieldName) {
        if (CollectionUtils.isEmpty(values)) {
            return;
        }
        for (String value : values) {
            validateLengthIfPresent(value, fieldName);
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
