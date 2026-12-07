/*
 * <p>文件名称: TechRiskMetricHandlerVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import com.szkingdom.audit.module.techrisk.handler.metric.TechRiskMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasureType;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMetricHandler;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/** 固定指标处理 Bean 的下拉展示对象。 */
@Data
@ApiModel("科技风险指标处理类返回对象")
public class TechRiskMetricHandlerVo {

    @ApiModelProperty("Spring IoC Bean 名称")
    private String beanName;

    @ApiModelProperty("客户可见的处理类名称")
    private String displayName;

    @ApiModelProperty("Java 实现类名称")
    private String className;

    @ApiModelProperty("排序号，数字越小越靠前")
    private Integer sortNo;

    @ApiModelProperty("统计度量类型：NUMBER、MATCH、RATIO、AVERAGE")
    private TechRiskStatMeasureType measureType;

    /**
     * 根据已注册的处理 Bean 构建展示对象。
     *
     * @param beanName Bean Code
     * @param handler 处理 Bean
     * @return 下拉展示对象
     */
    public static TechRiskMetricHandlerVo from(String beanName, TechRiskMetricHandler handler) {
        TechRiskMetricHandlerVo vo = new TechRiskMetricHandlerVo();
        vo.setBeanName(beanName);
        vo.setDisplayName(handler.getDisplayName());
        vo.setClassName(handler.getClass().getName());
        vo.setSortNo(handler.getSortNo());
        return vo;
    }

    /**
     * 根据已注册的统计处理器构建展示对象。
     *
     * @param beanName Bean Code
     * @param handler 统计处理器
     * @return 统计处理器下拉展示对象
     */
    public static TechRiskMetricHandlerVo from(String beanName,
        TechRiskStatMetricHandler handler) {
        TechRiskMetricHandlerVo vo = new TechRiskMetricHandlerVo();
        vo.setBeanName(beanName);
        vo.setDisplayName(handler.getDisplayName());
        vo.setClassName(handler.getClass().getName());
        vo.setSortNo(handler.getSortNo());
        vo.setMeasureType(handler.getMeasureType());
        return vo;
    }

}
