package com.szkingdom.module.dataReport.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class IndicatorData {

    @Schema(description = "ID主键")
    private Long id;

    @Schema(description = "机构代码")
    private String orgCode;

    @Schema(description = "报送年度")
    private String reportYear;

    @Schema(description = "报送期间，例如年报、季报、月报")
    private String reportPeriod;

    @Schema(description = "父级数据ID")
    private String parentId;

    @Schema(description = "指标代码，前三位匹配一级分类，前五位匹配二级分类，前七位匹配三级指标")
    private String indicatorCode;

    @Schema(description = "指标值")
    private String indicatorValue;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "报送版本")
    private String reportVersion;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}