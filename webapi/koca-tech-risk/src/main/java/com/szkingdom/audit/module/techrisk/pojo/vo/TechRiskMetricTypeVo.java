/*
 * <p>文件名称: TechRiskMetricTypeVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetricType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.beans.BeanUtils;

@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("科技风险指标分类返回对象")
public class TechRiskMetricTypeVo extends TechRiskMetricType {

    @ApiModelProperty("直接关联的指标数量")
    private Integer metricCount;

    @ApiModelProperty("直接下级分类数量")
    private Integer childCount;

    public static TechRiskMetricTypeVo from(TechRiskMetricType metricType) {
        TechRiskMetricTypeVo vo = new TechRiskMetricTypeVo();
        BeanUtils.copyProperties(metricType, vo);
        return vo;
    }

}
