/*
 * <p>文件名称: TechRiskMetricType.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricTypeAddVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricTypeModifyVo;
import com.szkingdom.koca.idgenerator.IdGenerator;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.beans.BeanUtils;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.sql.Timestamp;

/** 科技风险指标分类。 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "TechRiskMetricType", description = "科技风险指标分类")
public class TechRiskMetricType extends TechRiskBaseEntity {

    @ApiModelProperty("所属领域主键")
    @NotBlank(message = "领域主键不能为空")
    private String domainId;

    @ApiModelProperty("指标分类用途：1评分，2统计")
    @NotNull(message = "指标分类用途不能为空")
    @Min(value = 1, message = "指标分类用途不合法")
    @Max(value = 2, message = "指标分类用途不合法")
    private Integer typeUsage;

    @ApiModelProperty("父级分类主键")
    private String parentId;

    @ApiModelProperty("分类名称")
    @NotBlank(message = "指标分类名称不能为空")
    private String typeName;

    @ApiModelProperty("分类编码")
    @NotBlank(message = "指标分类编码不能为空")
    private String typeCode;

    @ApiModelProperty("排序号")
    private Integer sortNo;

    public static TechRiskMetricType createFrom(TechRiskMetricTypeAddVo addVo, String userNo,
        IdGenerator idGenerator) {
        TechRiskMetricType type = new TechRiskMetricType();
        BeanUtils.copyProperties(addVo, type);
        type.setId(idGenerator.getId("TECH_RISK_METRIC_TYPE"));
        type.setState(addVo.getState() == null ? "1" : addVo.getState());
        type.setCreatedUserNo(userNo);
        type.setGmtCreated(new Timestamp(System.currentTimeMillis()));
        type.setRevision(0);
        return type;
    }

    public void updateFrom(TechRiskMetricTypeModifyVo modifyVo, String userNo) {
        BeanUtils.copyProperties(modifyVo, this);
        setModifiedUserNo(userNo);
        setGmtModified(new Timestamp(System.currentTimeMillis()));
    }

}
