/*
 * <p>文件名称: TechRiskModelVersionDao.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.dao;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskModelChangeLog;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskModelMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskModelVersion;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskScoreRule;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSummaryStrategy;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskModelChangeLogVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricImpactVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskModelVersionVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskModelVersionQueryVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;
/** 模型版本快照数据访问接口。 */
public interface TechRiskModelVersionDao {
    /** 按租户和主键查询版本。 */ TechRiskModelVersion selectById(@Param("tenantId") String tenantId,@Param("id") String id);
    /** 查询模型当前草稿。 */ TechRiskModelVersion selectDraftByModelId(@Param("tenantId") String tenantId,
        @Param("modelId") String modelId);
    /** 查询模型当前激活版本。 */ TechRiskModelVersion selectActiveByModelId(@Param("tenantId") String tenantId,
        @Param("modelId") String modelId);
    /** 查询模型全量历史版本。 */ List<TechRiskModelVersionVo> selectVersions(@Param("tenantId") String tenantId,
        @Param("modelId") String modelId);
    /** 分页查询模型历史版本。 */ List<TechRiskModelVersionVo> selectVersionsPage(
        @Param("tenantId") String tenantId, @Param("query") TechRiskModelVersionQueryVo query);
    /** 查询草稿指标。 */ List<TechRiskModelMetric> selectMetrics(@Param("tenantId") String tenantId,@Param("versionId") String versionId);
    /** 查询指标规则。 */ List<TechRiskScoreRule> selectRules(@Param("tenantId") String tenantId,@Param("metricIds") List<String> metricIds);
    /** 新增版本。 */ int insertVersion(@Param("entity") TechRiskModelVersion entity);
    /** 更新版本。 */ int updateVersion(@Param("entity") TechRiskModelVersion entity);
    /** 删除旧指标规则。 */ int deleteRules(@Param("tenantId") String tenantId,@Param("versionId") String versionId);
    /** 删除旧指标。 */ int deleteMetrics(@Param("tenantId") String tenantId,@Param("versionId") String versionId);
    /** 查询版本有序汇总策略快照。 */ List<TechRiskSummaryStrategy> selectSummaryStrategies(
        @Param("tenantId") String tenantId, @Param("versionId") String versionId);
    /** 删除草稿旧汇总策略快照。 */ int deleteSummaryStrategies(
        @Param("tenantId") String tenantId, @Param("versionId") String versionId);
    /** 批量新增版本有序汇总策略快照。 */ int insertSummaryStrategies(
        @Param("tenantId") String tenantId, @Param("versionId") String versionId,
        @Param("list") List<TechRiskSummaryStrategy> list);
    /** 批量新增指标。 */ int insertMetrics(@Param("list") List<TechRiskModelMetric> list);
    /** 批量新增规则。 */ int insertRules(@Param("list") List<TechRiskScoreRule> list);
    /** 新增不可修改的变更日志。 */ int insertChangeLog(@Param("entity") TechRiskModelChangeLog entity);
    /** 查询模型变更日志。 */ List<TechRiskModelChangeLogVo> selectChangeLogs(@Param("tenantId") String tenantId,
        @Param("modelId") String modelId);
    /** 查询指标被激活模型版本引用的影响明细。 */ List<TechRiskMetricImpactVo> selectActiveMetricImpacts(
        @Param("metricIds") List<String> metricIds);
}
