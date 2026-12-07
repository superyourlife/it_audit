/*
 * <p>文件名称: TechRiskScoringResult.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/** 模型评分对象结果与按指标去重错误的强类型返回值。 */
@Data
public class TechRiskScoringResult {
    private List<TechRiskRunObject> objects = new ArrayList<>();
    private List<TechRiskMetricRunError> metricErrors = new ArrayList<>();

    /**
     * 创建一次完整评分结果。
     *
     * @param objects 机构评分结果
     * @param metricErrors 指标错误
     * @return 强类型评分结果
     */
    public static TechRiskScoringResult of(List<TechRiskRunObject> objects,
        List<TechRiskMetricRunError> metricErrors) {
        // 防御性复制评分结果，避免执行器持久化期间被外部修改。
        TechRiskScoringResult result = new TechRiskScoringResult();
        result.objects = objects == null ? new ArrayList<>() : new ArrayList<>(objects);
        result.metricErrors = metricErrors == null ? new ArrayList<>() : new ArrayList<>(metricErrors);
        return result;
    }
}
