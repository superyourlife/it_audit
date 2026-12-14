package com.szkingdom.module.dataReport.dto.form;

import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.dataReport.annotation.IndicatorCode;
import com.szkingdom.module.dataReport.validator.IndicatorValidatable;
import com.szkingdom.module.dataReport.validator.ReportFieldValidation;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * 网络安全等级保护
 */
@Data
@Schema(description = "网络安全等级保护")
public class LevelProtectionDTO implements IndicatorValidatable {

    /** 是否覆盖公司所有信息系统 */
    @IndicatorCode("2010101")
    @Schema(description = "是否覆盖公司所有信息系统")
    private String coversAllInformationSystems;

    /** 未定级系统名称 */
    @IndicatorCode("2010107")
    @Schema(description = "未定级系统名称")
    private String systemNameLv0;

    /** 等保系统明细 */
    @Schema(description = "等保系统明细")
    private List<LevelProtectionSystemInfo> levelProtectionSystems;

    @Override
    public void validate(String type, String orgType) {
        validateLengthIfPresent(coversAllInformationSystems, "是否覆盖公司所有信息系统");
        boolean requiresSystemName = requiresUnclassifiedSystemName(coversAllInformationSystems);
        if (requiresSystemName) {
            validateLengthIfPresent(systemNameLv0, "未定级系统名称");
        }
        validateListItems(levelProtectionSystems, "等保系统明细", type, orgType);

        if (!"submit".equals(type)) {
            return;
        }

        requirePresent(coversAllInformationSystems, "是否覆盖公司所有信息系统");
        if (requiresSystemName) {
            requirePresent(systemNameLv0, "未定级系统名称");
        }
        requirePresent(levelProtectionSystems, "等保系统明细");
    }

    public static boolean requiresUnclassifiedSystemName(String coversAllInformationSystems) {
        return "否".equals(coversAllInformationSystems);
    }

    private void requirePresent(String value, String fieldName) {
        if (StringUtils.isBlank(value)) {
            ReportFieldValidation.reject(fieldName, fieldName + "不能为空");
        }
    }

    private void requirePresent(List<?> values, String fieldName) {
        if (CollectionUtils.isEmpty(values)) {
            ReportFieldValidation.reject(fieldName, fieldName + "不能为空");
        }
    }

    private void validateLengthIfPresent(String value, String fieldName) {
        if (StringUtils.isNotBlank(value) && value.length() > 500) {
            ReportFieldValidation.reject(fieldName, fieldName + "长度不能超过500");
        }
    }

    private <T extends IndicatorValidatable> void validateListItems(
            List<T> items, String listName, String type, String orgType) {
        if (CollectionUtils.isEmpty(items)) {
            return;
        }

        for (int i = 0; i < items.size(); i++) {
            T item = items.get(i);
            if (item == null) {
                if ("submit".equals(type)) {
                    throw new BizException("200001", listName + "第" + (i + 1) + "条不能为空");
                }
                continue;
            }

            try {
                item.validate(type, orgType);
            } catch (BizException e) {
                throw new BizException("200001", listName + "第" + (i + 1) + "条：" + e.getMessage());
            }
        }
    }
}
