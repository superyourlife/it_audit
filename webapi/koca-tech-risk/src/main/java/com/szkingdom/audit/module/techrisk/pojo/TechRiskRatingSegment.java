/*
 * <p>文件名称: TechRiskRatingSegment.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRatingSegmentAddVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRatingSegmentModifyVo;
import com.szkingdom.koca.idgenerator.IdGenerator;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** 评级标准的单个得分区间。 */
@Data
@ApiModel("科技风险评级分段")
public class TechRiskRatingSegment {

    @ApiModelProperty("主键")
    private String id;

    @ApiModelProperty("评级标准主键")
    private String standardId;

    @NotBlank(message = "评级名称不能为空")
    @Size(max = 30, message = "评级名称不能超过30个字符")
    @ApiModelProperty(value = "等级名称", required = true)
    private String gradeName;

    @Digits(integer = 14, fraction = 4, message = "分数下限最多14位整数和4位小数")
    @ApiModelProperty("分数下限；空值表示负无穷（-∞），且下限必须不包含")
    private BigDecimal lowerScore;

    @ApiModelProperty(value = "下限是否包含：true包含，false不包含", required = true)
    private boolean lowerInclusive;

    @Digits(integer = 14, fraction = 4, message = "分数上限最多14位整数和4位小数")
    @ApiModelProperty("分数上限；空值表示正无穷（+∞），且上限必须不包含")
    private BigDecimal upperScore;

    @ApiModelProperty(value = "上限是否包含：true包含，false不包含", required = true)
    private boolean upperInclusive;

    @ApiModelProperty("排序号")
    private Integer sortNo;

    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "评级颜色必须为六位十六进制色值")
    @ApiModelProperty("评级展示颜色，如 #D93026")
    private String colorValue;

    public static TechRiskRatingSegment of(String gradeName, BigDecimal lowerScore,
        boolean lowerInclusive, BigDecimal upperScore, boolean upperInclusive) {
        TechRiskRatingSegment segment = new TechRiskRatingSegment();
        segment.setGradeName(gradeName);
        segment.setLowerScore(lowerScore);
        segment.setLowerInclusive(lowerInclusive);
        segment.setUpperScore(upperScore);
        segment.setUpperInclusive(upperInclusive);
        return segment;
    }

    public static TechRiskRatingSegment create(String standardId, TechRiskRatingSegment source,
        int sortNo, IdGenerator idGenerator) {
        boolean belongsToStandard = standardId.equals(source.getStandardId());
        String id = belongsToStandard && source.getId() != null
            ? source.getId() : idGenerator.getId("TECH_RISK_RATING_SEGMENT");
        return create(standardId, source, sortNo, id);
    }

    public static TechRiskRatingSegment create(String standardId, TechRiskRatingSegment source,
        int sortNo, String id) {
        TechRiskRatingSegment segment = of(source.getGradeName(), source.getLowerScore(),
            source.isLowerInclusive(), source.getUpperScore(), source.isUpperInclusive());
        segment.setId(id);
        segment.setStandardId(standardId);
        segment.setSortNo(sortNo);
        segment.setColorValue(source.getColorValue());
        return segment;
    }

    public static TechRiskRatingSegment createFrom(TechRiskRatingSegmentAddVo addVo,
        IdGenerator idGenerator) {
        TechRiskRatingSegment segment = of(addVo.getGradeName(), addVo.getLowerScore(),
            addVo.getLowerInclusive(), addVo.getUpperScore(), addVo.getUpperInclusive());
        segment.setId(idGenerator.getId("TECH_RISK_RATING_SEGMENT"));
        segment.setStandardId(addVo.getStandardId());
        segment.setColorValue(addVo.getColorValue());
        return segment;
    }

    public void updateFrom(TechRiskRatingSegmentModifyVo modifyVo) {
        gradeName = modifyVo.getGradeName();
        lowerScore = modifyVo.getLowerScore();
        lowerInclusive = modifyVo.getLowerInclusive();
        upperScore = modifyVo.getUpperScore();
        upperInclusive = modifyVo.getUpperInclusive();
        colorValue = modifyVo.getColorValue();
    }

    @JsonIgnore
    public String getLowerInclusiveFlag() {
        return lowerInclusive ? "1" : "0";
    }

    public void setLowerInclusiveFlag(String flag) {
        lowerInclusive = "1".equals(flag);
    }

    @JsonIgnore
    public String getUpperInclusiveFlag() {
        return upperInclusive ? "1" : "0";
    }

    public void setUpperInclusiveFlag(String flag) {
        upperInclusive = "1".equals(flag);
    }

}
