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
 * 资金投入
 */
@Data
@Schema(description = "资金投入")
public class CapitalInvestmentDTO implements IndicatorValidatable {

    /** 年度信息技术投入总金额（万元） */
    @IndicatorCode(value = "1030101", remarkWhenZero = true)
    @Schema(description = "年度信息技术投入总金额（万元）")
    private String lastYearItInvestmentAmount;

    /** 年度信息技术投入总金额（万元）-备注 */
    @Schema(description = "年度信息技术投入总金额（万元）-备注")
    private String lastYearItInvestmentAmountRemark;

    /** 年度净利润（万元） */
    @IndicatorCode("1030102")
    @Schema(description = "年度净利润（万元）")
    private String lastYearNetProfit;

    /** 年度营业收入（万元） */
    @IndicatorCode("1030103")
    @Schema(description = "年度营业收入（万元）")
    private String lastYearOperatingIncome;

    /** 年度网络安全投入（万元） */
    @IndicatorCode(value = "1030104", remarkWhenZero = true)
    @Schema(description = "年度网络安全投入（万元）")
    private String lastYearNetworkSecurityInvestment;

    /** 年度网络安全投入（万元）-备注 */
    @Schema(description = "年度网络安全投入（万元）-备注")
    private String lastYearNetworkSecurityInvestmentRemark;

    /** IT资产总值（万元） */
    @IndicatorCode("1030105")
    @Schema(description = "IT资产总值（万元）")
    private String itAssetTotalValue;

    @Override
    public void validate(String type, String orgType) {
        validateLengthFieldsIfPresent();
        validateFormatFieldsIfPresent();
        validateRemarkIfPresent(lastYearItInvestmentAmount, lastYearItInvestmentAmountRemark, "年度信息技术投入总金额备注");
        validateRemarkIfPresent(lastYearNetworkSecurityInvestment, lastYearNetworkSecurityInvestmentRemark, "年度网络安全投入备注");

        if (!"submit".equals(type)) {
            return;
        }

        requirePresent(lastYearItInvestmentAmount, "年度信息技术投入总金额", "NON_NEGATIVE_NUMBER_EXACT_TWO_DECIMAL_PLACES");
        requirePresent(lastYearNetProfit, "年度净利润", RegexValidateUtils.TYPE_NUMBER_EXACT_TWO_DECIMAL_PLACES);
        requirePresent(lastYearOperatingIncome, "年度营业收入", "NON_NEGATIVE_NUMBER_EXACT_TWO_DECIMAL_PLACES");
        requirePresent(lastYearNetworkSecurityInvestment, "年度网络安全投入", "NON_NEGATIVE_NUMBER_EXACT_TWO_DECIMAL_PLACES");
        requirePresent(itAssetTotalValue, "IT资产总值", "NON_NEGATIVE_NUMBER_EXACT_TWO_DECIMAL_PLACES");
    }

    private void validateFormatFieldsIfPresent() {
        validateFormatIfPresent(lastYearItInvestmentAmount, "年度信息技术投入总金额", "NON_NEGATIVE_NUMBER_EXACT_TWO_DECIMAL_PLACES");
        validateFormatIfPresent(lastYearNetProfit, "年度净利润", RegexValidateUtils.TYPE_NUMBER_EXACT_TWO_DECIMAL_PLACES);
        validateFormatIfPresent(lastYearOperatingIncome, "年度营业收入", "NON_NEGATIVE_NUMBER_EXACT_TWO_DECIMAL_PLACES");
        validateFormatIfPresent(lastYearNetworkSecurityInvestment, "年度网络安全投入", "NON_NEGATIVE_NUMBER_EXACT_TWO_DECIMAL_PLACES");
        validateFormatIfPresent(itAssetTotalValue, "IT资产总值", "NON_NEGATIVE_NUMBER_EXACT_TWO_DECIMAL_PLACES");
    }

    private void requirePresent(String value, String fieldName, String dataFormat) {
        if (StringUtils.isBlank(value)) {
            ReportFieldValidation.reject(fieldName, fieldName + "不能为空");
        }
        validateFormatIfPresent(value, fieldName, dataFormat);
    }

    private void validateLengthFieldsIfPresent() {
        validateLengthIfPresent(lastYearItInvestmentAmount, "年度信息技术投入总金额");
        validateLengthIfPresent(lastYearNetProfit, "年度净利润");
        validateLengthIfPresent(lastYearOperatingIncome, "年度营业收入");
        validateLengthIfPresent(lastYearNetworkSecurityInvestment, "年度网络安全投入");
        validateLengthIfPresent(itAssetTotalValue, "IT资产总值");
    }

    private void validateLengthIfPresent(String value, String fieldName) {
        if (StringUtils.isNotBlank(value) && value.length() > 500) {
            ReportFieldValidation.reject(fieldName, fieldName + "长度不能超过500");
        }
    }

    private void validateRemarkIfPresent(String amount, String remark, String fieldName) {
        if (remark != null && remark.length() > 500) {
            ReportFieldValidation.reject(fieldName, fieldName + "长度不能超过500");
        }
        if (StringUtils.isNotBlank(remark) && !"0.00".equals(amount)) {
            throw new BizException("200001", "只有对应金额为0.00时，" + fieldName + "才能有值");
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
