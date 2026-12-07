package com.szkingdom.module.dataReport.dto.riskManage;

import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.dataReport.dto.form.CloudPlatformInfo;
import com.szkingdom.module.dataReport.dto.form.NetDeviceInfo;
import com.szkingdom.module.dataReport.validator.IndicatorValidatable;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;

@Data
@Schema(description = "供应链安全")
public class SupplyChainDTO implements IndicatorValidatable {

    @Schema(description = "网络设备明细")
    private List<NetDeviceInfo> netDevices;

    @Schema(description = "云平台明细")
    private List<CloudPlatformInfo> cloudPlatforms;

    @Schema(description = "网络安全设备明细")
    private List<SecurityDeviceInfo> securityDevices;

    @Schema(description = "主机/终端安全产品明细")
    private List<EndpointSecurityInfo> endpointProducts;

    @Override
    public void validate(String type, String orgType) {
        validateListItems(netDevices, "网络设备明细", type, orgType);
        validateListItems(cloudPlatforms, "云平台明细", type, orgType);
        validateListItems(securityDevices, "网络安全设备明细", type, orgType);
        validateListItems(endpointProducts, "主机/终端安全产品明细", type, orgType);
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
