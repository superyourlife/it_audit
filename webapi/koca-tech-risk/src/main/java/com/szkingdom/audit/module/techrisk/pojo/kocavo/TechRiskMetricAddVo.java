/*
 * <p>文件名称: TechRiskMetricAddVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetricUsage;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Data
@ApiModel("新增科技风险指标入参")
public class TechRiskMetricAddVo {

    @NotBlank(message = "领域主键不能为空")
    @ApiModelProperty(value = "领域主键", required = true)
    private String domainId;

    @NotBlank(message = "指标类型主键不能为空")
    @ApiModelProperty(value = "指标类型主键", required = true)
    private String typeId;

    @NotBlank(message = "指标名称不能为空")
    @Size(max = 200, message = "指标名称不能超过200个字符")
    @ApiModelProperty(value = "指标名称", required = true)
    private String metricName;

    @NotBlank(message = "指标编码不能为空")
    @Size(max = 100, message = "指标编码不能超过100个字符")
    @ApiModelProperty(value = "指标编码", required = true)
    private String metricCode;

    @NotBlank(message = "数据类型不能为空")
    @Pattern(regexp = "NUMBER|STRING|BOOLEAN", message = "数据类型不合法")
    @ApiModelProperty(value = "数据类型", required = true)
    private String dataType;

    @NotBlank(message = "指标来源类型不能为空")
    @Pattern(regexp = "FIXED|FORMULA", message = "指标来源类型不合法")
    @ApiModelProperty(value = "指标来源类型", required = true)
    private String sourceType;

    @NotNull(message = "指标用途不能为空")
    @Min(value = 1, message = "指标用途不合法")
    @Max(value = 2, message = "指标用途只能是评分或统计")
    @ApiModelProperty(value = "指标用途：1参与评分、2参与统计", required = true)
    private Integer metricUsage;

    @ApiModelProperty("指标说明")
    @Size(max = 1000, message = "指标说明不能超过1000个字符")
    private String metricDesc;

    @ApiModelProperty("公式内容")
    @Size(max = 2000, message = "公式内容不能超过2000个字符")
    private String formulaContent;

    @ApiModelProperty("固定指标取数处理类 Spring Bean Code")
    @Size(max = 100, message = "处理类 Bean Code 不能超过100个字符")
    @Pattern(regexp = "[A-Za-z][A-Za-z0-9_.-]*", message = "处理类 Bean Code 格式不合法")
    private String handlerCode;

    @ApiModelProperty("统计指标取值处理类 Spring Bean Code")
    @Size(max = 100, message = "统计处理类 Bean Code 不能超过100个字符")
    @Pattern(regexp = "[A-Za-z][A-Za-z0-9_.-]*", message = "统计处理类 Bean Code 格式不合法")
    private String statHandlerCode;

    @ApiModelProperty("统计取值来源：STAT_HANDLER、SCORING_METRIC_REFERENCE")
    @Pattern(regexp = "STAT_HANDLER|SCORING_METRIC_REFERENCE", message = "统计取值来源不合法")
    private String statSourceType;

    @ApiModelProperty("引用的评分指标主键")
    @Size(max = 32, message = "引用评分指标主键不能超过32个字符")
    private String referencedScoringMetricId;

    @ApiModelProperty("状态：1启用，0停用")
    @Pattern(regexp = "[01]", message = "状态只能是0或1")
    private String state;

    // 以下为机构风险详情页元数据。修改时传null表示保持原值，传空字符串表示清空。

    @ApiModelProperty("计算方式说明")
    @Size(max = 2000, message = "计算方式说明不能超过2000个字符")
    private String calcDesc;

    @ApiModelProperty("合规要求")
    @Size(max = 2000, message = "合规要求不能超过2000个字符")
    private String complianceRequirement;

    @ApiModelProperty("合规取值")
    @Size(max = 200, message = "合规取值不能超过200个字符")
    private String complianceValue;

    @ApiModelProperty("展示单位")
    @Size(max = 32, message = "展示单位不能超过32个字符")
    private String displayUnit;

    @ApiModelProperty("结果类型：NUMBER、BOOLEAN、ENUM、NUMBER_BINNED，空表示按数据类型推断")
    @Pattern(regexp = "|NUMBER|BOOLEAN|ENUM|NUMBER_BINNED", message = "结果类型不合法")
    private String resultType;

    @ApiModelProperty("枚举字典项，按展示顺序的JSON数组，例如[\"每日\",\"每周\"]")
    @Size(max = 1000, message = "枚举字典项不能超过1000个字符")
    private String enumOptions;

    @ApiModelProperty("是否在机构风险详情页展示：1展示、0不展示")
    @Pattern(regexp = "[01]?", message = "详情页展示标记只能是0或1")
    private String detailVisible;

    @AssertTrue(message = "固定指标必须填写处理类 Bean Code，运算指标必须填写公式")
    @ApiModelProperty(hidden = true)
    public boolean isSourceConfigurationValid() {
        if (metricUsage == null || !TechRiskMetricUsage.supportsScore(metricUsage)) {
            return true;
        }
        if ("FIXED".equals(sourceType)) {
            return handlerCode != null && !handlerCode.trim().isEmpty();
        }
        if ("FORMULA".equals(sourceType)) {
            return formulaContent != null && !formulaContent.trim().isEmpty();
        }
        return true;
    }

    /** 判断参与统计的指标是否选择了独立统计处理器。 */
    @AssertTrue(message = "参与统计时必须配置统计处理类或引用评分指标")
    @ApiModelProperty(hidden = true)
    public boolean isStatHandlerConfigurationValid() {
        // 统计用途由第二位控制，未参与统计时不约束统计处理器。
        if (metricUsage == null || !TechRiskMetricUsage.supportsStat(metricUsage)) { return true; }
        if ("FORMULA".equals(sourceType)) { return true; }
        if ("SCORING_METRIC_REFERENCE".equals(statSourceType)) {
            return referencedScoringMetricId != null && !referencedScoringMetricId.trim().isEmpty();
        }
        return (statSourceType == null || "STAT_HANDLER".equals(statSourceType))
            && statHandlerCode != null && !statHandlerCode.trim().isEmpty();
    }

    /** 枚举型结果必须配置JSON数组形式的字典项，详情页按此顺序计数和展示。 */
    @AssertTrue(message = "枚举型结果必须配置JSON数组形式的字典项")
    @ApiModelProperty(hidden = true)
    public boolean isEnumOptionsConfigurationValid() {
        if (!"ENUM".equals(resultType)) { return true; }
        String options = enumOptions == null ? "" : enumOptions.trim();
        return options.startsWith("[") && options.endsWith("]") && options.length() > 2;
    }

}
