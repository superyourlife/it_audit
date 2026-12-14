package com.szkingdom.module.dataReport.dto.form;

import com.szkingdom.module.dataReport.annotation.IndicatorCode;
import com.szkingdom.module.dataReport.validator.IndicatorValidatable;
import com.szkingdom.module.dataReport.validator.ReportFieldValidation;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 互联网资源信息
 */
@Data
@Schema(description = "互联网资源信息")
public class InternetResourceInfoDTO implements IndicatorValidatable {

    @Schema(description = "互联网出口地址明细")
    private List<ExitAddress> exitAddresses;

    /** 互联网主域名 */
    @IndicatorCode("1120302")
    @Schema(description = "互联网主域名")
    private List<String> mainDomain;

    @Override
    public void validate(String type, String orgType) {
        if (exitAddresses != null) {
            for (ExitAddress address : exitAddresses) {
                if (address != null) {
                    validateLengthIfPresent(address.getAddressSegment(), "互联网出口地址");
                    validateLengthIfPresent(address.getAddressRemark(), "地址备注");
                }
            }
        }
        if (mainDomain != null) {
            for (String domain : mainDomain) {
                validateLengthIfPresent(domain, "互联网主域名");
            }
        }
    }

    private static void validateLengthIfPresent(String value, String fieldName) {
        if (value != null && value.length() > 500) {
            ReportFieldValidation.reject(fieldName, fieldName + "长度不能超过500");
        }
    }

    @Data
    @Schema(description = "互联网出口地址明细")
    public static class ExitAddress {

        @IndicatorCode("1120301")
        @Schema(description = "互联网出口地址")
        private String addressSegment;

        @IndicatorCode("1120303")
        @Schema(description = "地址备注", maxLength = 500)
        private String addressRemark;
    }
}
