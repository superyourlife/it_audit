package com.szkingdom.module.safeManage.vo.request;

import com.szkingdom.module.safeManage.model.AppSecurityAttachment;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.List;

@Data
@Schema(description = "仅编辑已导入的名单记录")
public class AppSecurityFilingSaveRequest {
    @Schema(description = "编辑时必填的记录ID")
    private String id;

    @Schema(description = "App 名称")
    private String appName;

    @Schema(description = "APP编码，非必填")
    private String appCode;

    @Schema(description = "机构名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String org;

    @Schema(description = "统一社会信用代码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String unifiedSocialCreditCode;

    @Schema(description = "机构类型：证券、基金、期货、会管单位")
    private String orgType;

    @Schema(description = "机构注册地（省/市）")
    private String regProvinceCity;

    @Schema(description = "机构注册地（市）")
    private String regCity;

    @Schema(description = "所属证监局")
    private String bureau;

    @Schema(description = "适用移动平台类型，多项以/分隔", example = "Android/iOS/其它")
    private String platform;

    @Schema(description = "其它平台具体内容")
    private String other;

    @Schema(description = "是否通过证券期货业 App 安全认证")
    private String certified;

    @Schema(description = "认证证书编号")
    private String certNo;

    @Schema(description = "公示状态")
    private String publicStatus;

    @Schema(description = "公示时间")
    private String publicDate;

    @Schema(description = "支持华为手机应用市场下载：是、否，非必填")
    private String huaweiMarketDownload;

    @Schema(description = "检测支持IPV6访问的应用流量占比，0至100，不带百分号，非必填")
    private String ipv6TrafficRatio;

    @Schema(description = "检测时间，yyyy-MM-dd或yyyy年M月d日，非必填")
    private String detectionDate;

    @Schema(description = "备注")
    private String remark;

}
