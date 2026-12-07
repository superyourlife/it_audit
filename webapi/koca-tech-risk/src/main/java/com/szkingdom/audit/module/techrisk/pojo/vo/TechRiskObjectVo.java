/*
 * <p>文件名称: TechRiskObjectVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.beans.BeanUtils;

@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("科技风险对象返回对象")
public class TechRiskObjectVo extends TechRiskObject {

    @ApiModelProperty("对象分类名称")
    private String categoryName;

    public static TechRiskObjectVo from(TechRiskObject object) {
        TechRiskObjectVo vo = new TechRiskObjectVo();
        BeanUtils.copyProperties(object, vo);
        return vo;
    }

}
