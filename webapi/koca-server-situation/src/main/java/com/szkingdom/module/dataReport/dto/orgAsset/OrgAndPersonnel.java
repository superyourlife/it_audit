package com.szkingdom.module.dataReport.dto.orgAsset;

import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.dataReport.annotation.IndicatorCode;
import com.szkingdom.module.dataReport.dto.form.CommitteeMeetingInfo;
import com.szkingdom.module.dataReport.util.RegexValidateUtils;
import com.szkingdom.module.dataReport.validator.IndicatorValidatable;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

@Data
@Schema(description = "组织和人员")
public class OrgAndPersonnel implements IndicatorValidatable {

    @IndicatorCode("1020101")
    @Schema(description = "公司正式员工总人数")
    private String employees;

    @IndicatorCode("1020102")
    @Schema(description = "正式人员中IT人员总人数")
    private String itEmployees;

    @IndicatorCode("1020103")
    @Schema(description = "正式IT人员中，网络安全人员人数")
    private String securityEmployees;

    @IndicatorCode("1020104")
    @Schema(description = "科技子公司IT总人员")
    private String subsidiaryItEmployees;

    @IndicatorCode("1020105")
    @Schema(description = "科技子公司网络安全人员")
    private String subsidiarySecurityEmployees;

    @IndicatorCode("1020106")
    @Schema(description = "IT常驻外包人员总数")
    private String outsourcingEmployees;

    @IndicatorCode("1020107")
    @Schema(description = "面向公司全体员工的信息安全培训次数")
    private String trainingCount;

    @IndicatorCode("1020201")
    @Schema(description = "委员会总人数")
    private String committeeMembers;

    @IndicatorCode("1020202")
    @Schema(description = "委员会中信息技术相关人员人数")
    private String committeeItMembers;

    @IndicatorCode("1020203")
    @Schema(description = "委员会会议次数")
    private String committeeMeetingCount;

    @Schema(description = "委员会会议信息")
    private List<CommitteeMeetingInfo> committeeMeetings;

    /**
     *
     * @param type 类型：save-保存，submit-提交审核
     * @param haveSub 是否有科技子公司
     */
    @Override
    public void validate(String type, String haveSub) {
        validateLengthFieldsIfPresent();
        validateSubsidiaryEmployeesRequired(haveSub);
        validateFormatFieldsIfPresent();
        validateListItems(committeeMeetings, "委员会会议信息", type);

        if (!"submit".equals(type)) {
            return;
        }

        requirePresent(employees, "公司正式员工总人数", "POSITIVE_INTEGER");
        requirePresent(itEmployees, "正式人员中IT人员总人数", "POSITIVE_INTEGER");
        requirePresent(securityEmployees, "正式IT人员中，网络安全人员人数", "POSITIVE_INTEGER");
        requirePresent(outsourcingEmployees, "IT常驻外包人员总数", "POSITIVE_INTEGER");
        requirePresent(trainingCount, "面向公司全体员工的信息安全培训次数", "POSITIVE_INTEGER");
        requirePresent(committeeMembers, "委员会总人数", "POSITIVE_INTEGER");
        requirePresent(committeeItMembers, "委员会中信息技术相关人员人数", "POSITIVE_INTEGER");
        requirePresent(committeeMeetingCount, "委员会会议次数", "POSITIVE_INTEGER");
    }

    private void validateSubsidiaryEmployeesRequired(String haveSub) {
        if ("是".equals(haveSub)) {
            requirePresent(subsidiaryItEmployees, "科技子公司IT人员总人数", "POSITIVE_INTEGER");
            requirePresent(subsidiarySecurityEmployees, "科技子公司网络安全人员人数", "POSITIVE_INTEGER");
            return;
        }
        if ("否".equals(haveSub)) {
            requireBlank(subsidiaryItEmployees, "科技子公司IT人员总人数");
            requireBlank(subsidiarySecurityEmployees, "科技子公司网络安全人员人数");
        }
    }

    private void validateFormatFieldsIfPresent() {
        validateFormatIfPresent(employees, "公司正式员工总人数", "POSITIVE_INTEGER");
        validateFormatIfPresent(itEmployees, "正式人员中IT人员总人数", "POSITIVE_INTEGER");
        validateFormatIfPresent(securityEmployees, "正式IT人员中，网络安全人员人数", "POSITIVE_INTEGER");
        validateFormatIfPresent(subsidiaryItEmployees, "科技子公司IT人员总人数", "POSITIVE_INTEGER");
        validateFormatIfPresent(subsidiarySecurityEmployees, "科技子公司网络安全人员人数", "POSITIVE_INTEGER");
        validateFormatIfPresent(outsourcingEmployees, "IT常驻外包人员总数", "POSITIVE_INTEGER");
        validateFormatIfPresent(trainingCount, "面向公司全体员工的信息安全培训次数", "POSITIVE_INTEGER");
        validateFormatIfPresent(committeeMembers, "委员会总人数", "POSITIVE_INTEGER");
        validateFormatIfPresent(committeeItMembers, "委员会中信息技术相关人员人数", "POSITIVE_INTEGER");
        validateFormatIfPresent(committeeMeetingCount, "委员会会议次数", "POSITIVE_INTEGER");
    }

    private <T extends IndicatorValidatable> void validateListItems(List<T> items, String listName, String type) {
        if (CollectionUtils.isEmpty(items)) {
            return;
        }
        for (int i = 0; i < items.size(); i++) {
            try {
                items.get(i).validate(type,null);
            } catch (BizException e) {
                throw new BizException("200001", listName + "第" + (i + 1) + "条：" + e.getMessage());
            }
        }
    }

    private void requirePresent(String value, String fieldName, String dataFormat) {
        if (StringUtils.isBlank(value)) {
            throw new BizException("200001", fieldName + "不能为空");
        }
        validateFormatIfPresent(value, fieldName, dataFormat);
    }

    private void requireBlank(String value, String fieldName) {
        if (StringUtils.isNotBlank(value)) {
            throw new BizException("200001", "是否有科技子公司为否时，" + fieldName + "必须为空");
        }
    }

    private void validateLengthFieldsIfPresent() {
        validateLengthIfPresent(employees, "公司正式员工总人数");
        validateLengthIfPresent(itEmployees, "正式人员中IT人员总人数");
        validateLengthIfPresent(securityEmployees, "正式IT人员中，网络安全人员人数");
        validateLengthIfPresent(subsidiaryItEmployees, "科技子公司IT总人员");
        validateLengthIfPresent(subsidiarySecurityEmployees, "科技子公司网络安全人员");
        validateLengthIfPresent(outsourcingEmployees, "IT常驻外包人员总数");
        validateLengthIfPresent(trainingCount, "面向公司全体员工的信息安全培训次数");
        validateLengthIfPresent(committeeMembers, "委员会总人数");
        validateLengthIfPresent(committeeItMembers, "委员会中信息技术相关人员人数");
        validateLengthIfPresent(committeeMeetingCount, "委员会会议次数");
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
