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
 * @description:
 * @author: wenyiwu
 * @date: 2026/7/10 11:41
 */
@Data
@Schema(description = "机构基本信息")
public class OrgBasicInfoDTO implements IndicatorValidatable {

    /** 机构代码 */
    @Schema(description = "机构代码")
    private String orgCode;

    /** 机构名称 */
    @Schema(description = "机构名称")
    @IndicatorCode("1010101")
    private String orgFullName;

    /** 机构简称 */
    @Schema(description = "机构简称")
    @IndicatorCode("1010102")
    private String orgShortName;

    /** 统一社会信用代码 */
    @Schema(description = "统一社会信用代码")
    @IndicatorCode("1010103")
    private String unifiedSocialCreditCode;

    /** 机构类型 */
    @Schema(description = "机构类型")
    @IndicatorCode("1010104")
    private String orgType;

    /** 机构成立日期 */
    @Schema(description = "机构成立日期")
    @IndicatorCode("1010105")
    private String establishmentDate;

    /** 机构注册资本（万元） */
    @Schema(description = "机构注册资本（万元）")
    @IndicatorCode("1010106")
    private String registeredCapital;

    /** 所属证监局名称 */
    @Schema(description = "所属证监局名称")
    @IndicatorCode("1010107")
    private String regionName;

    /** 是否有科技子公司 */
    @Schema(description = "是否有科技子公司")
    @IndicatorCode("1010108")
    private String haveSub;

    /** 科技子公司名称 */
    @Schema(description = "科技子公司名称")
    @IndicatorCode("1010109")
    private List<String> companyName;

    /** 是否为关基单位 */
    @Schema(description = "是否为关基单位")
    private String isCiUnit;

    /** 机构类型父级 */
    @Schema(description = "机构类型父级")
    private String orgTypeParent;

    @Override
    public void validate(String type, String orgType) {
        validateLengthFieldsIfPresent();

        if (!"submit".equals(type)) {
            return;
        }

        requirePresent(orgFullName, "机构名称", null);
        requirePresent(orgShortName, "机构简称", null);
        requirePresent(unifiedSocialCreditCode, "统一社会信用代码", null);
        requirePresent(orgType, "机构类型", null);
        requirePresent(establishmentDate, "机构成立日期", "DATE_YYYY_MM_DD");
        requirePresent(registeredCapital, "机构注册资本", "NUMBER_GT_ZERO");
        requirePresent(regionName, "所属证监局名称", null);
        requirePresent(haveSub, "是否有科技子公司", null);
        validateCompanyNameByHaveSub();
    }

    /**
     * 校验科技子公司名称：有科技子公司时必填，无科技子公司时必不填
     */
    private void validateCompanyNameByHaveSub() {
        if ("是".equals(haveSub)) {
            if (CollectionUtils.isEmpty(companyName)) {
                throw new BizException("200001", "科技子公司名称不能为空");
            }
            for (String name : companyName) {
                requirePresent(name, "科技子公司名称", null);
            }
            return;
        }
        if ("否".equals(haveSub)) {
            requireBlank(companyName, "科技子公司名称");
        }
    }

    /**
     * 校验字符串必填和数据格式
     *
     * @param value      字段值
     * @param fieldName  字段名提示的时候用
     * @param dataFormat 数据格式
     */
    private void requirePresent(String value, String fieldName, String dataFormat) {
        if (StringUtils.isBlank(value)) {
            ReportFieldValidation.reject(fieldName, fieldName + "不能为空");
        }
        if (StringUtils.isNotBlank(dataFormat) && !RegexValidateUtils.validate(value, dataFormat)) {
            ReportFieldValidation.reject(fieldName, fieldName + "格式不符合要求");
        }
    }

    /**
     * 校验列表必不填
     *
     * @param value     字段值
     * @param fieldName 字段名提示的时候用
     */
    private void requireBlank(List<String> value, String fieldName) {
        if (CollectionUtils.isNotEmpty(value)) {
            throw new BizException("200001", "是否有科技子公司为否时，" + fieldName + "必须为空");
        }
    }

    private void validateLengthFieldsIfPresent() {
        validateLengthIfPresent(orgCode, "机构代码");
        validateLengthIfPresent(orgFullName, "机构名称");
        validateLengthIfPresent(orgShortName, "机构简称");
        validateLengthIfPresent(unifiedSocialCreditCode, "统一社会信用代码");
        validateLengthIfPresent(orgType, "机构类型");
        validateLengthIfPresent(establishmentDate, "机构成立日期");
        validateLengthIfPresent(registeredCapital, "机构注册资本");
        validateLengthIfPresent(regionName, "所属证监局名称");
        validateLengthIfPresent(haveSub, "填报方式");
    }

    private void validateLengthIfPresent(String value, String fieldName) {
        if (StringUtils.isNotBlank(value) && value.length() > 500) {
            ReportFieldValidation.reject(fieldName, fieldName + "长度不能超过500");
        }
    }
}
