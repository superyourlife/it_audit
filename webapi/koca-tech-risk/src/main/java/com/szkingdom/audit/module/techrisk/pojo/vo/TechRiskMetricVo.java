/*
 * <p>文件名称: TechRiskMetricVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.beans.BeanUtils;

@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("科技风险指标返回对象")
public class TechRiskMetricVo extends TechRiskMetric {

    @ApiModelProperty("指标类型名称")
    private String typeName;

    @ApiModelProperty("指标类型排序号")
    private Integer typeSortNo;

    @ApiModelProperty("上级指标类型名称（一级分类）")
    private String parentTypeName;

    @ApiModelProperty("上级指标类型排序号")
    private Integer parentTypeSortNo;

    public static TechRiskMetricVo from(TechRiskMetric metric) {
        TechRiskMetricVo vo = new TechRiskMetricVo();
        BeanUtils.copyProperties(metric, vo);
        return vo;
    }

}
