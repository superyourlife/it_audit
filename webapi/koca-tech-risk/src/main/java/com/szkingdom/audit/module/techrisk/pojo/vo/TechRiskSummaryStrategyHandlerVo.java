/*
 * <p>文件名称: TechRiskSummaryStrategyHandlerVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/** 已注册汇总策略处理器的强类型展示对象。 */
@Data
@ApiModel("科技风险汇总策略处理类返回对象")
public class TechRiskSummaryStrategyHandlerVo {

    @ApiModelProperty("Spring IoC Bean名称")
    private String beanName;

    @ApiModelProperty("客户可见名称")
    private String displayName;

    @ApiModelProperty("Java实现类名称")
    private String className;

    @ApiModelProperty("排序号，数字越小越靠前")
    private Integer sortNo;

    /**
     * 从Spring注册信息构建处理器展示对象。
     *
     * @param beanName Bean名称
     * @param displayName 客户可见名称
     * @param className Java实现类名称
     * @param sortNo 排序号
     * @return 处理器展示对象
     */
    public static TechRiskSummaryStrategyHandlerVo from(String beanName, String displayName,
        String className, Integer sortNo) {
        // 将稳定处理器元数据转换为Controller可返回的强类型结构。
        TechRiskSummaryStrategyHandlerVo vo = new TechRiskSummaryStrategyHandlerVo();
        vo.beanName = beanName;
        vo.displayName = displayName;
        vo.className = className;
        vo.sortNo = sortNo;
        return vo;
    }
}
