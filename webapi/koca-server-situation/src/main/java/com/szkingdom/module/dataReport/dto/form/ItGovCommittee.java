package com.szkingdom.module.dataReport.dto.form;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.dataReport.annotation.IndicatorCode;
import com.szkingdom.module.dataReport.dto.form.CommitteeMeetingInfo;
import com.szkingdom.module.dataReport.util.RegexValidateUtils;
import com.szkingdom.module.dataReport.validator.IndicatorValidatable;
import com.szkingdom.module.dataReport.validator.ReportFieldValidation;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * 信息技术治理委员会或类似机构
 */
@Data
@Schema(description = "信息技术治理委员会或类似机构")
@JsonIgnoreProperties(ignoreUnknown = true)
public class ItGovCommittee implements IndicatorValidatable {

    /** 委员会总人数 */
    @IndicatorCode("1020201")
    @Schema(description = "委员会总人数")
    private String committeeMembers;

    /** 委员会中信息技术相关人员人数 */
    @IndicatorCode("1020202")
    @Schema(description = "委员会中信息技术相关人员人数")
    private String committeeItMembers;

    /** 委员会会议次数 */
    @IndicatorCode("1020203")
    @Schema(description = "委员会会议次数")
    private String committeeMeetingCount;

    /** 委员会会议信息 */
    @Schema(description = "委员会会议信息")
    private List<CommitteeMeetingInfo> committeeMeetings;

    /**
     *
     * @param type 类型：save-保存，submit-提交审核
     * @param bizType 业务类型
     */
    @Override
    public void validate(String type, String bizType) {
        validateLengthFieldsIfPresent();
        validateFormatFieldsIfPresent();
        validateListItems(committeeMeetings, "委员会会议信息", type);

        if (!"submit".equals(type)) {
            return;
        }

        requirePresent(committeeMembers, "委员会总人数", "POSITIVE_INTEGER");
        requirePresent(committeeItMembers, "委员会中信息技术相关人员人数", "POSITIVE_INTEGER");
        requirePresent(committeeMeetingCount, "委员会会议次数", "POSITIVE_INTEGER");
    }

    private void validateFormatFieldsIfPresent() {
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
                items.get(i).validate(type, null);
            } catch (BizException e) {
                throw new BizException("200001", listName + "第" + (i + 1) + "条：" + e.getMessage());
            }
        }
    }

    private void requirePresent(String value, String fieldName, String dataFormat) {
        if (StringUtils.isBlank(value)) {
            ReportFieldValidation.reject(fieldName, fieldName + "不能为空");
        }
        validateFormatIfPresent(value, fieldName, dataFormat);
    }

    private void validateLengthFieldsIfPresent() {
        validateLengthIfPresent(committeeMembers, "委员会总人数");
        validateLengthIfPresent(committeeItMembers, "委员会中信息技术相关人员人数");
        validateLengthIfPresent(committeeMeetingCount, "委员会会议次数");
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
