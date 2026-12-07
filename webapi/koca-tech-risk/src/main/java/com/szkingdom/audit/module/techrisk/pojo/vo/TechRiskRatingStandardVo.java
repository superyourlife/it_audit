/*
 * <p>文件名称: TechRiskRatingStandardVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskRatingSegment;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRatingStandard;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("科技风险评级标准返回对象")
public class TechRiskRatingStandardVo extends TechRiskRatingStandard {

    @ApiModelProperty("所属领域名称")
    private String domainName;

    @ApiModelProperty("评级分段")
    private List<TechRiskRatingSegment> segments;

    @ApiModelProperty("评级分段数量")
    private Integer segmentCount;

}
