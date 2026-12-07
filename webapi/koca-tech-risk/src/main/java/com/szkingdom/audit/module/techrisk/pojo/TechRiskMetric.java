/*
 * <p>文件名称: TechRiskMetric.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricAddVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricModifyVo;
import com.szkingdom.koca.idgenerator.IdGenerator;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.beans.BeanUtils;
import org.springframework.util.Assert;

import jakarta.validation.constraints.NotBlank;
import java.sql.Timestamp;

/** 科技风险指标。 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "TechRiskMetric", description = "科技风险指标")
public class TechRiskMetric extends TechRiskBaseEntity {

    @ApiModelProperty("所属领域主键")
    @NotBlank(message = "领域主键不能为空")
    private String domainId;

    @ApiModelProperty("指标类型主键")
    @NotBlank(message = "指标类型主键不能为空")
    private String typeId;

    @ApiModelProperty("指标名称")
    @NotBlank(message = "指标名称不能为空")
    private String metricName;

    @ApiModelProperty("指标编码")
    @NotBlank(message = "指标编码不能为空")
    private String metricCode;

    @ApiModelProperty("数据类型：NUMBER、STRING、BOOLEAN")
    private String dataType;

    @ApiModelProperty("指标说明")
    private String metricDesc;

    @ApiModelProperty("指标来源类型：FIXED、FORMULA")
    private String sourceType;

    @ApiModelProperty("指标用途：1参与评分、2参与统计；3仅兼容历史数据")
    private Integer metricUsage;

    @ApiModelProperty("固定指标取数处理类 Spring Bean Code")
    private String handlerCode;

    @ApiModelProperty("统计指标取值处理类 Spring Bean Code")
    private String statHandlerCode;

    @ApiModelProperty("统计取值来源：STAT_HANDLER、SCORING_METRIC_REFERENCE")
    private String statSourceType;

    @ApiModelProperty("引用的评分指标主键")
    private String referencedScoringMetricId;

    @ApiModelProperty("公式内容")
    private String formulaContent;

    @ApiModelProperty("验证状态：PENDING待验证、NORMAL正常")
    private String verifyStatus;

    @ApiModelProperty("计算方式说明")
    private String calcDesc;

    @ApiModelProperty("合规要求")
    private String complianceRequirement;

    @ApiModelProperty("合规取值，为空时详情页显示“原表未填写”")
    private String complianceValue;

    @ApiModelProperty("展示单位")
    private String displayUnit;

    @ApiModelProperty("结果类型：NUMBER、BOOLEAN、ENUM、NUMBER_BINNED；为空时按数据类型推断")
    private String resultType;

    @ApiModelProperty("枚举字典项，按展示顺序的JSON数组")
    private String enumOptions;

    @ApiModelProperty("是否在机构风险详情页展示：1展示、0不展示（指标依赖的输入项）")
    private String detailVisible;

    public static TechRiskMetric createFrom(TechRiskMetricAddVo addVo, String userNo,
        IdGenerator idGenerator) {
        TechRiskMetric metric = new TechRiskMetric();
        BeanUtils.copyProperties(addVo, metric);
        metric.setId(idGenerator.getId("TECH_RISK_METRIC"));
        metric.setState(addVo.getState() == null ? "1" : addVo.getState());
        metric.setVerifyStatus("PENDING");
        metric.setCreatedUserNo(userNo);
        metric.setGmtCreated(new Timestamp(System.currentTimeMillis()));
        metric.setRevision(0);
        metric.normalizeSourceConfiguration();
        metric.normalizeDetailMetadata();
        return metric;
    }

    public void updateFrom(TechRiskMetricModifyVo modifyVo, String userNo) {
        // 第一步：记住详情页元数据，未提交（null）的字段保持原值，兼容尚未改造的前端和初始化脚本写入的数据。
        String[] previousMetadata = {calcDesc, complianceRequirement, complianceValue, displayUnit,
            resultType, enumOptions, detailVisible};
        BeanUtils.copyProperties(modifyVo, this);
        calcDesc = keepWhenAbsent(modifyVo.getCalcDesc(), previousMetadata[0]);
        complianceRequirement = keepWhenAbsent(modifyVo.getComplianceRequirement(), previousMetadata[1]);
        complianceValue = keepWhenAbsent(modifyVo.getComplianceValue(), previousMetadata[2]);
        displayUnit = keepWhenAbsent(modifyVo.getDisplayUnit(), previousMetadata[3]);
        resultType = keepWhenAbsent(modifyVo.getResultType(), previousMetadata[4]);
        enumOptions = keepWhenAbsent(modifyVo.getEnumOptions(), previousMetadata[5]);
        detailVisible = keepWhenAbsent(modifyVo.getDetailVisible(), previousMetadata[6]);
        // 第二步：统一清理来源配置和元数据格式。
        normalizeSourceConfiguration();
        normalizeDetailMetadata();
        setModifiedUserNo(userNo);
        setGmtModified(new Timestamp(System.currentTimeMillis()));
    }

    /** 提交值为null表示不修改；空字符串表示清空，由normalizeDetailMetadata转为null。 */
    private static String keepWhenAbsent(String submitted, String previous) {
        return submitted == null ? previous : submitted;
    }

    /** 规范化详情页元数据：空白转null，展示标记默认展示，非枚举结果不保留字典项。 */
    public void normalizeDetailMetadata() {
        calcDesc = blankToNull(calcDesc);
        complianceRequirement = blankToNull(complianceRequirement);
        complianceValue = blankToNull(complianceValue);
        displayUnit = blankToNull(displayUnit);
        resultType = blankToNull(resultType);
        enumOptions = blankToNull(enumOptions);
        detailVisible = "0".equals(detailVisible) ? "0" : "1";
        if (!TechRiskMetricResultType.ENUM.equals(resultType)) {
            enumOptions = null;
        }
    }

    /** 结果类型为空时按数据类型推断：BOOLEAN为是否型，其余为数值型。 */
    public String resolveResultType() {
        return TechRiskMetricResultType.resolve(resultType, getDataType());
    }

    private static String blankToNull(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }

    /** 保留当前来源类型对应的配置，防止失效配置落库。 */
    public void normalizeSourceConfiguration() {
        // 第一步：兼容历史调用和旧对象，缺失用途时按评分指标处理。
        if (metricUsage == null) {
            metricUsage = TechRiskMetricUsage.SCORE;
        }
        Assert.isTrue(TechRiskMetricUsage.isSingleUsage(metricUsage), "指标用途只能是评分或统计");
        // 第二步：未参与评分时清理评分取值和公式配置。
        if (!TechRiskMetricUsage.supportsScore(metricUsage) && !"FORMULA".equals(sourceType)) {
            handlerCode = null;
            formulaContent = null;
        } else if ("FIXED".equals(sourceType)) {
            formulaContent = null;
        } else if ("FORMULA".equals(sourceType)) {
            handlerCode = null;
        }
        // 第三步：未参与统计时清理统计处理器，避免失效配置继续落库。
        if (!TechRiskMetricUsage.supportsStat(metricUsage)) {
            statHandlerCode = null;
            statSourceType = null;
            referencedScoringMetricId = null;
        } else if ("SCORING_METRIC_REFERENCE".equals(statSourceType)) {
            statHandlerCode = null;
        } else {
            statSourceType = "STAT_HANDLER";
            referencedScoringMetricId = null;
        }
    }

    /** 是否已通过真实对象和时间策略的数据获取测试。 */
    public boolean isVerified() {
        return "NORMAL".equals(verifyStatus);
    }

    /** 将指标标记为正常。 */
    public void markNormal(String userNo) {
        updateVerifyStatus("NORMAL", userNo);
    }

    /** 将指标标记为待验证。 */
    public void markPending(String userNo) {
        updateVerifyStatus("PENDING", userNo);
    }

    /** 恢复作废指标，但要求重新验证真实取数后才能用于模型。 */
    public void restore(String userNo) {
        setState("1");
        markPending(userNo);
    }

    private void updateVerifyStatus(String status, String userNo) {
        verifyStatus = status;
        setModifiedUserNo(userNo);
        setGmtModified(new Timestamp(System.currentTimeMillis()));
    }

}
