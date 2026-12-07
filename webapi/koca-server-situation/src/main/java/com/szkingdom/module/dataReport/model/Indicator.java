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
public class Indicator {

    @Schema(description = "指标代码")
    private String indicatorCode;

    @Schema(description = "父级指标代码")
    private String parentCode;

    @Schema(description = "业务类型：填报项、压力测试指标")
    private String businessType;

    @Schema(description = "指标名称")
    private String indicatorName;

    @Schema(description = "指标等级（1=一级，2=二级...）")
    private String indicatorLevel;

    @Schema(description = "更新频率（实时/日/周/月/季度/年）")
    private String updateFrequency;

    @Schema(description = "指标填报说明")
    private String description;

    @Schema(description = "指标类型：机构资产底数、科技风险管理情况")
    private String indicatorType;

    @Schema(description = "填报内容是否是文件：Y-是，N-否")
    private String isFile;

    @Schema(description = "是否启用：Y-启用，N-停用")
    private String enabledFlag;

    @Schema(description = "排序号")
    private Integer sortNo;

    @Schema(description = "限制条件")
    private String limitRule;

    @Schema(description = "备注")
    private String remark;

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