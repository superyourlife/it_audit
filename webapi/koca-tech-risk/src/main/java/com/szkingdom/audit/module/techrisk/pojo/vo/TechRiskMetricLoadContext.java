/*
 * <p>文件名称: TechRiskMetricLoadContext.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/** 指标取数处理器的批量上下文。 */
@Data
@AllArgsConstructor
public class TechRiskMetricLoadContext {
    private String handlerCode;
    private List<TechRiskObject> objects;
    private List<TechRiskMetric> metrics;
    private TechRiskTimeRangeVo timeRange;
}
