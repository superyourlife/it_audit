package com.szkingdom.module.dataReport.dto.form;

import com.szkingdom.module.dataReport.annotation.IndicatorCode;
import com.szkingdom.module.dataReport.dto.orgAsset.DictionaryLevel;
import com.szkingdom.module.dataReport.util.RegexValidateUtils;
import com.szkingdom.module.dataReport.validator.IndicatorValidatable;
import com.szkingdom.module.dataReport.validator.ReportFieldValidation;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * 机房
 */
@Data
@Schema(description = "机房")
public class ComputerRoomDTO implements IndicatorValidatable {

    /** 机房名称 */
    @IndicatorCode("1120101")
    @Schema(description = "机房名称")
    private String roomName;

    /** 机房等级 */
    @IndicatorCode("1120102")
    @Schema(description = "机房等级")
    private List<DictionaryLevel> roomLevels;

    /** 机房运营模式 */
    @IndicatorCode("1120103")
    @Schema(description = "机房运营模式")
    private String operateMode;

    /** 机房地址 */
    @IndicatorCode("1120104")
    @Schema(description = "机房地址")
    private String address;

    /** 机柜数量 */
    @IndicatorCode("1120105")
    @Schema(description = "机柜数量")
    private String cabinetCount;

    @Override
    public void validate(String type, String orgType) {
        validateLengthFieldsIfPresent();
        validateFormatIfPresent(cabinetCount, "机柜数量", "NON_NEGATIVE_INTEGER");

        if (!"submit".equals(type)) {
            return;
        }

        requirePresent(roomName, "机房名称", null);
        requirePresentDictionaryLevels(roomLevels, "机房等级");
        requirePresent(operateMode, "机房运营模式", null);
        requirePresent(address, "机房地址", null);
        // requirePresent(cabinetCount, "机柜数量", "NON_NEGATIVE_INTEGER");
    }

    private void requirePresent(String value, String fieldName, String dataFormat) {
        if (StringUtils.isBlank(value)) {
            ReportFieldValidation.reject(fieldName, fieldName + "不能为空");
        }
        validateFormatIfPresent(value, fieldName, dataFormat);
    }

    private void requirePresentDictionaryLevels(List<DictionaryLevel> values, String fieldName) {
        if (CollectionUtils.isEmpty(values)) {
            ReportFieldValidation.reject(fieldName, fieldName + "不能为空");
            return;
        }
        for (DictionaryLevel value : values) {
            if (value == null || StringUtils.isBlank(value.getItemName())) {
                ReportFieldValidation.reject(fieldName, fieldName + "不能为空");
            }
        }
    }

    private void validateLengthFieldsIfPresent() {
        validateLengthIfPresent(roomName, "机房名称");
        validateLengthIfPresent(operateMode, "机房运营模式");
        validateLengthIfPresent(address, "机房地址");
        validateLengthIfPresent(cabinetCount, "机柜数量");
        validateDictionaryLevelsLengthIfPresent(roomLevels, "机房等级");
        //字典值长度不会超过500
        // validateLengthIfPresent(roomLevels, "机房等级");
    }

    private void validateLengthIfPresent(String value, String fieldName) {
        if (StringUtils.isNotBlank(value) && value.length() > 500) {
            ReportFieldValidation.reject(fieldName, fieldName + "长度不能超过500");
        }
    }

    private void validateDictionaryLevelsLengthIfPresent(List<DictionaryLevel> values, String fieldName) {
        if (CollectionUtils.isEmpty(values)) {
            return;
        }
        for (DictionaryLevel value : values) {
            if (value == null) {
                continue;
            }
            validateLengthIfPresent(value.getItemName(), fieldName);
            validateLengthIfPresent(value.getParentItemName(), fieldName);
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
