package com.szkingdom.module.dataReport.dto.orgAsset;

import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.dataReport.annotation.IndicatorCode;
import com.szkingdom.module.dataReport.dto.form.DepartmentDutyInfo;
import com.szkingdom.module.dataReport.util.RegexValidateUtils;
import com.szkingdom.module.dataReport.validator.IndicatorValidatable;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

@Data
@Schema(description = "分管领导和部门信息")
public class LeaderAndDepartmentDTO implements IndicatorValidatable {

    @IndicatorCode("1110101")
    @Schema(description = "姓名")
    private String name;

    @IndicatorCode("1110102")
    @Schema(description = "工作电话")
    private String workPhone;

    @IndicatorCode("1110103")
    @Schema(description = "手机")
    private String mobilePhone;

    @IndicatorCode("1110104")
    @Schema(description = "邮箱")
    private String email;

    @IndicatorCode("1110105")
    @Schema(description = "职务")
    private String position;

    @IndicatorCode("1110106")
    @Schema(description = "从事信息技术相关工作年限")
    private String itWorkYears;

    @IndicatorCode("1110107")
    @Schema(description = "在证券监管机构、证券基金业自律组织任职年限")
    private String regulatorWorkYears;

    @Schema(description = "部门职责信息")
    private List<DepartmentDutyInfo> departmentDuties;

    @Override
    public void validate(String type, String orgType) {
        validateLengthFieldsIfPresent();
        validateFormatFieldsIfPresent();
        validateListItems(departmentDuties, "部门职责信息", type);

        if (!"submit".equals(type)) {
            return;
        }

        requirePresent(name, "姓名", null);
        requirePresent(workPhone, "工作电话", "PHONE");
        requirePresent(mobilePhone, "手机", "MOBILE_CN");
        requirePresent(email, "邮箱", "EMAIL");
        requirePresent(position, "职务", null);
        requirePresent(itWorkYears, "从事信息技术相关工作年限", "NUMBER_GT_ZERO");
        requirePresent(regulatorWorkYears, "在证券监管机构、证券基金业自律组织任职年限", "NUMBER_GT_ZERO");
    }

    private <T extends IndicatorValidatable> void validateListItems(List<T> items, String listName, String type) {
        if (CollectionUtils.isEmpty(items)) {
            return;
        }
        for (int i = 0; i < items.size(); i++) {
            try {
                items.get(i).validate(type, null);
            } catch (BizException e) {
                throw new BizException("200001", listName + "第" + (i + 1) + "条：" + e.getMessage());
            }
        }
    }

    private void validateFormatFieldsIfPresent() {
        validateFormatIfPresent(workPhone, "工作电话", "PHONE");
        validateFormatIfPresent(mobilePhone, "手机", "MOBILE_CN");
        validateFormatIfPresent(email, "邮箱", "EMAIL");
        validateFormatIfPresent(itWorkYears, "从事信息技术相关工作年限", "NUMBER_GT_ZERO");
        validateFormatIfPresent(regulatorWorkYears, "在证券监管机构、证券基金业自律组织任职年限", "NUMBER_GT_ZERO");
    }

    private void requirePresent(String value, String fieldName, String dataFormat) {
        if (StringUtils.isBlank(value)) {
            throw new BizException("200001", fieldName + "不能为空");
        }
        validateFormatIfPresent(value, fieldName, dataFormat);
    }

    private void validateLengthFieldsIfPresent() {
        validateLengthIfPresent(name, "姓名");
        validateLengthIfPresent(workPhone, "工作电话");
        validateLengthIfPresent(mobilePhone, "手机");
        validateLengthIfPresent(email, "邮箱");
        validateLengthIfPresent(position, "职务");
        validateLengthIfPresent(itWorkYears, "从事信息技术相关工作年限");
        validateLengthIfPresent(regulatorWorkYears, "在证券监管机构、证券基金业自律组织任职年限");
    }

    private void validateLengthIfPresent(String value, String fieldName) {
        if (StringUtils.isNotBlank(value) && value.length() > 500) {
            throw new BizException("200001", fieldName + "长度不能超过500");
        }
    }

    private void validateFormatIfPresent(String value, String fieldName, String dataFormat) {
        if (StringUtils.isBlank(value) || StringUtils.isBlank(dataFormat)) {
            return;
        }
        if (!RegexValidateUtils.validate(value, dataFormat)) {
            throw new BizException("200001", fieldName + "格式不符合要求");
        }
    }
}
