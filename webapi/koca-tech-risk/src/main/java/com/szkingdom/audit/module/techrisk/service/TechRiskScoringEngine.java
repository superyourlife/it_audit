/*
 * <p>文件名称: TechRiskScoringEngine.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskModelVersionSnapshot;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetricAcquisition;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskScoringResult;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeRangeVo;

import java.util.List;

/** 科技风险模型批量评分引擎。 */
public interface TechRiskScoringEngine {
    /**
     * 按模型版本只读快照批量计算对象得分。
     *
     * @param snapshot 模型版本执行快照
     * @param objects 待评分对象
     * @param timeRange 取数时间范围
     * @return 对象评分结果
     */
    TechRiskScoringResult score(TechRiskModelVersionSnapshot snapshot,
        List<TechRiskObject> objects, TechRiskTimeRangeVo timeRange);

    /** 使用已统一准备的指标值完成评分，不再访问取数处理器。 */
    TechRiskScoringResult score(TechRiskModelVersionSnapshot snapshot,
        List<TechRiskObject> objects, TechRiskMetricAcquisition acquisition);
}
