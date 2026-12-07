package com.szkingdom.module.editUser.vo;

import com.szkingdom.koca.admin.user.vo.response.UserResultVo;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 自定义人员综合信息查询结果。
 */
@Schema(description = "自定义人员综合信息查询结果")
public class UserQueryResultVo extends UserResultVo {

    /** 厂商名称，取自厂商主数据表. */
    @Schema(description = "厂商名称")
    private String vendorName;

    public String getVendorName() {
        return vendorName;
    }

    public void setVendorName(String vendorName) {
        this.vendorName = vendorName;
    }
}
