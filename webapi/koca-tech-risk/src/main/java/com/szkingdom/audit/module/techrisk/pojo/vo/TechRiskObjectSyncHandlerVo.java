/*
 * <p>文件名称: TechRiskObjectSyncHandlerVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("科技风险对象同步处理类返回对象")
public class TechRiskObjectSyncHandlerVo {

    @ApiModelProperty("Spring IoC Bean 名称")
    private String beanName;

    @ApiModelProperty("处理类名称")
    private String displayName;

    @ApiModelProperty("Java 实现类名称")
    private String className;

    @ApiModelProperty("排序号，数字越小越靠前")
    private Integer sortNo;

    public static TechRiskObjectSyncHandlerVo from(String beanName, String displayName,
        String className, Integer sortNo) {
        TechRiskObjectSyncHandlerVo vo = new TechRiskObjectSyncHandlerVo();
        vo.setBeanName(beanName);
        vo.setDisplayName(displayName);
        vo.setClassName(className);
        vo.setSortNo(sortNo);
        return vo;
    }

}
