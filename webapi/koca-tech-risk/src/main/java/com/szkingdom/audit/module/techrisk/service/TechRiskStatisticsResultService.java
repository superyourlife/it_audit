package com.szkingdom.audit.module.techrisk.service;

import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskStatisticsResultVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskStatisticsStrategyVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskStatisticsGroupVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskStatisticsMetricVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskStatisticsGroupObjectVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskStatisticsGroupObjectOptionVo;
import java.util.List;
import com.szkingdom.koca.core.protocol.PageListResult;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskStatisticsGroupObjectPageQueryVo;

/** 批次统计结果可信权限查询服务。 */
public interface TechRiskStatisticsResultService {
    /**
     * 查询当前登录用户可见的汇总及机构下钻结果。
     *
     * @param batchId 批次主键
     * @return 权限裁剪后的统计结果
     */
    TechRiskStatisticsResultVo queryResult(String batchId);
    /** 只读取批次策略快照。 */ List<TechRiskStatisticsStrategyVo> queryStrategies(String batchId);
    /** 只读取指定策略的批次分组快照。 */ List<TechRiskStatisticsGroupVo> queryGroups(String batchId, String strategyId);
    /** 只读取指定策略和分组的已持久化汇总结果。 */ List<TechRiskStatisticsMetricVo> queryResults(String batchId, String strategyId, String groupId);
    /** 分页读取指定策略和分组的成员及运行统计明细。 */ PageListResult<TechRiskStatisticsGroupObjectVo> queryGroupObjects(TechRiskStatisticsGroupObjectPageQueryVo query);
    /** 读取指定分组去重后的对象选项。 */ List<TechRiskStatisticsGroupObjectOptionVo> queryGroupObjectOptions(String batchId, String strategyId, String groupId);
}
