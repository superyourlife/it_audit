/*
 * <p>文件名称: TechRiskDomainVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskDomain;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.beans.BeanUtils;

@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("科技风险领域返回对象")
public class TechRiskDomainVo extends TechRiskDomain {
    @ApiModelProperty("对象数量")
    private Integer objectCount;
    @ApiModelProperty("指标数量")
    private Integer metricCount;
    @ApiModelProperty("跑分指标数量")
    private Integer scoreMetricCount;
    @ApiModelProperty("统计指标数量")
    private Integer statMetricCount;
    @ApiModelProperty("时间策略数量")
    private Integer strategyCount;
    @ApiModelProperty("评级标准数量")
    private Integer ratingCount;
    @ApiModelProperty("场景数量")
    private Integer sceneCount;

    @ApiModelProperty("关联模型数量")
    private Integer modelCount;

    public static TechRiskDomainVo from(TechRiskDomain domain) {
        TechRiskDomainVo vo = new TechRiskDomainVo();
        BeanUtils.copyProperties(domain, vo);
        return vo;
    }

}
