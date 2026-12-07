/*
 * <p>文件名称: TechRiskSceneVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskScene;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.beans.BeanUtils;

@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("科技风险场景返回对象")
public class TechRiskSceneVo extends TechRiskScene {

    @ApiModelProperty("关联对象数量")
    private Integer objectCount;

    public static TechRiskSceneVo from(TechRiskScene scene) {
        TechRiskSceneVo vo = new TechRiskSceneVo();
        BeanUtils.copyProperties(scene, vo);
        return vo;
    }

}
