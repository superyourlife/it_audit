/*
 * <p>文件名称: TechRiskObjectCategoryVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskObjectCategory;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.beans.BeanUtils;

@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("科技风险对象分类返回对象")
public class TechRiskObjectCategoryVo extends TechRiskObjectCategory {

    @ApiModelProperty("直接关联的对象数量")
    private Integer objectCount;

    @ApiModelProperty("直接下级分类数量")
    private Integer childCount;

    public static TechRiskObjectCategoryVo from(TechRiskObjectCategory category) {
        TechRiskObjectCategoryVo vo = new TechRiskObjectCategoryVo();
        BeanUtils.copyProperties(category, vo);
        return vo;
    }

}
