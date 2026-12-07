package com.szkingdom.module.safeManage.vo.request;

import com.szkingdom.module.safeManage.model.AppSecurityAttachment;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.List;

@Data
@Schema(description = "仅编辑已导入的名单记录")
public class AppSecurityCertificationSaveRequest {
    @Schema(description = "编辑时必填的记录ID")
    private String id;

    @Schema(description = "App 产品名称")
    private String appName;

    @Schema(description = "APP编码，非必填")
    private String appCode;

    @Schema(description = "适用移动平台类型")
    private String platform;

    @Schema(description = "其它平台具体内容")
    private String other;

    @Schema(description = "App 版本号")
    private String version;

    @Schema(description = "证书编号")
    private String certNo;

    @Schema(description = "单位名称")
    private String org;

    @Schema(description = "机构类型：证券、基金、期货、会管单位")
    private String orgType;

    @Schema(description = "所属证监局")
    private String bureau;

    @Schema(description = "检测机构")
    private String inspector;

    @Schema(description = "证书状态")
    private String status;

}
