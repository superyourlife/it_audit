package com.szkingdom.module.dataReport.dto.form;

import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.dataReport.annotation.IndicatorCode;
import com.szkingdom.module.dataReport.validator.IndicatorValidatable;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * 攻防演习情况
 */
@Data
@Schema(description = "攻防演习情况")
public class CyberDrillDTO implements IndicatorValidatable {

    @IndicatorCode("2010406")
    @Schema(description = "是否参加攻防演习")
    private String participated;

    @Schema(description = "攻防演习明细")
    private List<CyberDrillDetailDTO> drillDetails;

    public static boolean requiresDrillDetails(String participated) {
        return "是".equals(participated);
    }

    public List<CyberDrillDetailDTO> applicableDrillDetails() {
        return requiresDrillDetails(participated) && drillDetails != null ? drillDetails : List.of();
    }

    @Override
    public void validate(String type, String orgType) {
        boolean submit = "submit".equals(type);
        if (StringUtils.isBlank(participated)) {
            if (submit) {
                throw new BizException("200001", "是否参加攻防演习不能为空");
            }
            return;
        }
        if (!requiresDrillDetails(participated)) {
            if (!"否".equals(participated)) {
                throw new BizException("200001", "是否参加攻防演习只能选择是或否");
            }
            return;
        }
        List<CyberDrillDetailDTO> details = applicableDrillDetails();
        if (submit && details.isEmpty()) {
            throw new BizException("200001", "请至少新增一条攻防演习明细");
        }
        for (CyberDrillDetailDTO detail : details) {
            if (detail == null) {
                throw new BizException("200001", "攻防演习明细不能为空");
            }
            detail.validate(type, orgType);
        }
    }
}
