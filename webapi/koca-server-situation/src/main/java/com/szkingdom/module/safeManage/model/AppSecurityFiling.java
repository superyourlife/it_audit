package com.szkingdom.module.safeManage.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
public class AppSecurityFiling extends AppSecurityRecord {
    @Schema(description = "App 名称")
    private String appName;

    @Schema(description = "APP编码")
    private String appCode;

    @Schema(description = "机构名称")
    private String org;

    @Schema(description = "统一社会信用代码")
    private String unifiedSocialCreditCode;

    @Schema(description = "机构类型")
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
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate publicDate;

    @Schema(description = "支持华为手机应用市场下载：是、否")
    private String huaweiMarketDownload;

    @Schema(description = "检测支持IPV6访问的应用流量占比，0至100，不带百分号")
    private String ipv6TrafficRatio;

    @Schema(description = "检测时间")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate detectionDate;

    @Schema(description = "备注")
    private String remark;

    @JsonIgnore
    private Integer sourceOrder;

}
