/*
 * <p>文件名称: TechRiskTimeStrategyHandlerVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/** 时间策略处理 Bean 的下拉展示对象。 */
@Data
@ApiModel("科技风险时间策略处理类返回对象")
public class TechRiskTimeStrategyHandlerVo {

    @ApiModelProperty("Spring IoC Bean 名称")
    private String beanName;

    @ApiModelProperty("客户可见的处理类名称")
    private String displayName;

    @ApiModelProperty("Java 实现类名称")
    private String className;

    @ApiModelProperty("排序号，数字越小越靠前")
    private Integer sortNo;

    /**
     * 根据已注册的 Spring Bean 构建下拉展示对象。
     *
     * @param beanName Bean 名称
     * @param displayName 客户可见名称
     * @param className Java 实现类名称
     * @param sortNo 排序号
     * @return 时间策略处理类展示对象
     */
    public static TechRiskTimeStrategyHandlerVo from(String beanName, String displayName,
        String className, Integer sortNo) {
        TechRiskTimeStrategyHandlerVo vo = new TechRiskTimeStrategyHandlerVo();
        vo.setBeanName(beanName);
        vo.setDisplayName(displayName);
        vo.setClassName(className);
        vo.setSortNo(sortNo);
        return vo;
    }

}
