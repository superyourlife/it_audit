package com.szkingdom.module.dataReport.dto.form;

import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.dataReport.dto.form.netSec.ApplicationSecurityProductInfo;
import com.szkingdom.module.dataReport.dto.form.netSec.CloudSecurityProductInfo;
import com.szkingdom.module.dataReport.dto.form.netSec.DataSecurityProductInfo;
import com.szkingdom.module.dataReport.dto.form.netSec.DevelopmentSecurityProductInfo;
import com.szkingdom.module.dataReport.dto.form.netSec.EndpointSecurityProductInfo;
import com.szkingdom.module.dataReport.dto.form.netSec.NetworkSecurityProductInfo;
import com.szkingdom.module.dataReport.dto.form.netSec.SecurityManagementOperationProductInfo;
import com.szkingdom.module.dataReport.dto.form.netSec.SecurityServiceInfo;
import com.szkingdom.module.dataReport.validator.IndicatorValidatable;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;

/**
 * 网络安全防护信息
 */
@Data
@Schema(description = "网络安全防护信息")
public class NetworkSecurityProtectionInfo implements IndicatorValidatable {

    /** 网络安全产品 */
    @Schema(description = "网络安全产品")
    private List<NetworkSecurityProductInfo> networkSecurityProducts;

    /** 主机/终端安全产品 */
    @Schema(description = "主机/终端安全产品")
    private List<EndpointSecurityProductInfo> endpointSecurityProducts;

    /** 数据安全产品 */
    @Schema(description = "数据安全产品")
    private List<DataSecurityProductInfo> dataSecurityProducts;

    /** 开发安全产品 */
    @Schema(description = "开发安全产品")
    private List<DevelopmentSecurityProductInfo> developmentSecurityProducts;

    /** 云安全产品 */
    @Schema(description = "云安全产品")
    private List<CloudSecurityProductInfo> cloudSecurityProducts;

    /** 应用安全产品 */
    @Schema(description = "应用安全产品")
    private List<ApplicationSecurityProductInfo> applicationSecurityProducts;

    /** 安全管理和运营产品 */
    @Schema(description = "安全管理和运营产品")
    private List<SecurityManagementOperationProductInfo> securityManagementOperationProducts;

    /** 安全服务 */
    @Schema(description = "安全服务")
    private List<SecurityServiceInfo> securityServices;

    @Override
    public void validate(String action, String orgType) {
        validateListItems(networkSecurityProducts, "网络安全产品", action, orgType);
        validateListItems(endpointSecurityProducts, "主机/终端安全产品", action, orgType);
        validateListItems(dataSecurityProducts, "数据安全产品", action, orgType);
        validateListItems(developmentSecurityProducts, "开发安全产品", action, orgType);
        validateListItems(cloudSecurityProducts, "云安全产品", action, orgType);
        validateListItems(applicationSecurityProducts, "应用安全产品", action, orgType);
        validateListItems(securityManagementOperationProducts, "安全管理和运营产品", action, orgType);
        validateListItems(securityServices, "安全服务", action, orgType);
    }

    private <T extends IndicatorValidatable> void validateListItems(
            List<T> items, String listName, String action, String orgType) {
        if (CollectionUtils.isEmpty(items)) {
            if ("submit".equals(action)) {
                throw new BizException("200001", listName + "不能为空");
            }
            return;
        }
        for (int i = 0; i < items.size(); i++) {
            T item = items.get(i);
            if (item == null) {
                throw new BizException("200001", listName + "第" + (i + 1) + "条不能为空");
            }
            try {
                item.validate(action, orgType);
            } catch (BizException e) {
                throw new BizException("200001", listName + "第" + (i + 1) + "条：" + e.getMessage());
            }
        }
    }
}
