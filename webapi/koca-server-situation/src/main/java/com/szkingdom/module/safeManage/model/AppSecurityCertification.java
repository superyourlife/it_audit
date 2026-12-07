package com.szkingdom.module.safeManage.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
public class AppSecurityCertification extends AppSecurityRecord {
    @Schema(description = "App 产品名称")
    private String appName;

    @Schema(description = "APP编码")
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

    @Schema(description = "机构类型")
    private String orgType;

    @Schema(description = "所属证监局")
    private String bureau;

    @Schema(description = "检测机构")
    private String inspector;

    @Schema(description = "证书状态")
    private String status;

    @JsonIgnore
    private Integer sourceOrder;

}
