/*
 * <p>文件名称: TechRiskInstitutionRiskMatrix.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMatrixRowVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMatrixScoreVo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 机构风险指标矩阵的归组规则。 */
public final class TechRiskInstitutionRiskMatrix {
    /** 工具类禁止实例化。 */
    private TechRiskInstitutionRiskMatrix() {
        // 机构风险矩阵只暴露静态领域行为。
    }

    /**
     * 将批量查询出的指标得分按运行机构归组。
     *
     * @param rows 机构结果行
     * @param scores 指标得分明细
     */
    public static void attachScores(List<TechRiskMatrixRowVo> rows,
        List<TechRiskMatrixScoreVo> scores) {
        // 第一步：为每家机构创建保持数据库排序的得分容器。
        Map<String, List<TechRiskMatrixScoreVo>> scoreGroups = new LinkedHashMap<>();
        for (TechRiskMatrixRowVo row : rows) {
            scoreGroups.put(row.getRunObjectId(), new ArrayList<>());
        }
        // 第二步：只归入本次机构集合中的得分，防止跨筛选结果串行。
        for (TechRiskMatrixScoreVo score : scores) {
            List<TechRiskMatrixScoreVo> group = scoreGroups.get(score.getRunObjectId());
            if (group != null) {
                group.add(score);
            }
        }
        // 第三步：将归组结果放回强类型机构行。
        for (TechRiskMatrixRowVo row : rows) {
            row.setScores(scoreGroups.get(row.getRunObjectId()));
        }
    }
}
