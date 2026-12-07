package com.szkingdom.module.dataReport.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class RegionCode {

    @Schema(description = "行政区划代码，省级如110000，市级如110100")
    private String regionCode;

    @Schema(description = "上级行政区划代码，省级为空")
    private String parentRegionCode;

    @Schema(description = "行政区划全称，如广东省、广州市")
    private String regionName;

    @Schema(description = "行政区划简称，如广东、广州")
    private String regionShortName;

    @Schema(description = "行政区划层级：PROVINCE-省级，CITY-市级")
    private String regionLevel;

    @Schema(description = "行政区划类型：省、自治区、直辖市、特别行政区、地级市")
    private String regionType;

    @Schema(description = "排序号")
    private Integer sortNo;

    @Schema(description = "是否启用：Y-启用，N-停用")
    private String enabledFlag;

    @Schema(description = "生效日期")
    private LocalDate effectiveDate;

    @Schema(description = "失效日期")
    private LocalDate expireDate;

    @Schema(description = "创建人ID")
    private String createdUserId;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新人ID")
    private String updatedUserId;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}