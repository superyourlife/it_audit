/*
 * <p>文件名称: TechRiskRunDao.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.dao;

import com.szkingdom.audit.module.techrisk.pojo.*;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskInstitutionRiskMatrixQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRunObjectPageQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRunQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskStatisticsGroupObjectPageQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.*;
import org.apache.ibatis.annotations.Param;

import java.util.List;
/** 科技风险模型运行数据访问接口。 */
public interface TechRiskRunDao {
    /** 查询模型可运行的已发布版本。 */
    List<TechRiskRunOptionVo> selectRunOptions(@Param("tenantId") String tenantId,
        @Param("modelId") String modelId);
    /** 查询模型当前未结束批次。 */
    TechRiskRunBatch selectRunningByModel(@Param("tenantId") String tenantId,
        @Param("modelId") String modelId);
    /** 插入运行批次；由运行中唯一约束保证并发互斥。 */
    int insertBatch(@Param("entity") TechRiskRunBatch entity);
    /** 批量固化运行对象队列。 */
    int insertRunObjects(@Param("list") List<TechRiskRunObject> list);
    /** 按租户查询批次。 */
    TechRiskRunBatch selectBatch(@Param("tenantId") String tenantId, @Param("batchId") String batchId);
    /** 按租户查询批次所属模型领域。 */
    String selectBatchDomainId(@Param("tenantId") String tenantId,
        @Param("batchId") String batchId);
    /** 按全局唯一批次主键加载异步执行上下文。 */
    TechRiskRunBatch selectBatchForExecution(@Param("batchId") String batchId);
    /** 一次加载批次全部待处理对象快照。 */
    List<TechRiskRunObject> selectPendingObjects(@Param("tenantId") String tenantId,
        @Param("batchId") String batchId);
    /** 一次加载版本指标快照。 */
    List<TechRiskModelMetric> selectExecutionMetrics(@Param("tenantId") String tenantId,
        @Param("versionId") String versionId);
    /** 一次加载版本指标对应的指标来源快照。 */
    List<TechRiskMetric> selectExecutionMetricSources(@Param("tenantId") String tenantId,
        @Param("versionId") String versionId);
    /** 一次加载评级标准分段。 */
    List<TechRiskRatingSegment> selectExecutionRatingSegments(@Param("standardId") String standardId);
    /** 将等待批次原子切换为运行中。 */
    int startBatch(@Param("entity") TechRiskRunBatch entity);
    /** 批量更新本分块对象结果。 */
    int updateRunObjects(@Param("list") List<TechRiskRunObject> list);
    /** 批量写入指标评分明细。 */
    int insertRunScores(@Param("list") List<TechRiskRunScore> list);
    /** 批量写入机构统计明细。 */
    int insertRunStats(@Param("list") List<TechRiskRunStat> list);
    /**
     * 批量写入本次执行使用的汇总策略快照。
     *
     * @param list 策略快照集合
     * @return 新增记录数
     */
    int insertRunSummaryStrategies(@Param("list") List<TechRiskRunSummaryStrategy> list);
    /**
     * 批量写入汇总策略发现的全部分组快照。
     *
     * @param list 分组快照集合
     * @return 新增记录数
     */
    int insertRunSummaryGroups(@Param("list") List<TechRiskRunSummaryGroup> list);
    /**
     * 批量写入分组对象与批次运行对象的交集快照。
     *
     * @param list 成员快照集合
     * @return 新增记录数
     */
    int insertRunSummaryMembers(@Param("list") List<TechRiskRunSummaryMember> list);
    /** 批量写入机构、辖区和行业统计结果。 */
    int insertRunStatResults(@Param("list") List<TechRiskRunStatResult> list);
    /**
     * 查询批次执行时固化的有序汇总策略。
     *
     * @param tenantId 当前租户
     * @param batchId 批次主键
     * @return 策略快照集合
     */
    List<TechRiskRunSummaryStrategy> selectRunSummaryStrategies(
        @Param("tenantId") String tenantId, @Param("batchId") String batchId);
    /**
     * 查询批次指定策略下固化的分组。
     *
     * @param tenantId 当前租户
     * @param batchId 批次主键
     * @param summaryStrategyId 策略快照主键
     * @return 分组快照集合
     */
    List<TechRiskRunSummaryGroup> selectRunSummaryGroups(@Param("tenantId") String tenantId,
        @Param("batchId") String batchId,
        @Param("summaryStrategyId") String summaryStrategyId);
    /**
     * 查询批次指定策略和分组下固化的对象成员。
     *
     * @param tenantId 当前租户
     * @param batchId 批次主键
     * @param summaryStrategyId 策略快照主键
     * @param summaryGroupId 分组快照主键
     * @return 成员快照集合
     */
    List<TechRiskRunSummaryMember> selectRunSummaryMembers(@Param("tenantId") String tenantId,
        @Param("batchId") String batchId,
        @Param("summaryStrategyId") String summaryStrategyId,
        @Param("summaryGroupId") String summaryGroupId);
    /** 查询策略快照展示对象。 */
    List<TechRiskStatisticsStrategyVo> selectSummaryStrategyVos(@Param("tenantId") String tenantId,
        @Param("batchId") String batchId);
    /** 查询分组快照展示对象。 */
    List<TechRiskStatisticsGroupVo> selectSummaryGroupVos(@Param("tenantId") String tenantId,
        @Param("batchId") String batchId, @Param("strategyId") String strategyId);
    /** 查询策略分组下已持久化的汇总结果。 */
    List<TechRiskStatisticsMetricVo> selectSummaryResultVos(@Param("tenantId") String tenantId,
        @Param("batchId") String batchId, @Param("strategyId") String strategyId,
        @Param("groupId") String groupId);
    /** 查询策略分组成员及其运行统计明细。 */
    List<TechRiskStatisticsGroupObjectVo> selectSummaryGroupObjectVos(@Param("tenantId") String tenantId,
        @Param("batchId") String batchId, @Param("strategyId") String strategyId,
        @Param("groupId") String groupId);
    List<TechRiskStatisticsGroupObjectVo> selectSummaryGroupObjectPageVos(TechRiskStatisticsGroupObjectPageQueryVo query);
    /**
     * 查询策略分组去重后的对象选项。
     *
     * @param scopeType 服务端范围类型（REGION/ORG），为空时不按范围过滤
     * @param scopeCode 服务端范围编码（辖区或机构组织编码），为空时不按范围过滤
     * @return 对象选项
     */
    List<TechRiskStatisticsGroupObjectOptionVo> selectSummaryGroupObjectOptions(@Param("tenantId") String tenantId, @Param("batchId") String batchId, @Param("strategyId") String strategyId, @Param("groupId") String groupId, @Param("scopeType") String scopeType, @Param("scopeCode") String scopeCode);
    /**
     * 查询指定策略下包含辖区外（或未标注辖区）成员的汇总分组。
     *
     * @param regionCode 当前登录证监局组织编码
     * @return 不可见分组主键集合
     */
    List<String> selectSummaryGroupIdsWithForeignRegions(@Param("tenantId") String tenantId,
        @Param("batchId") String batchId, @Param("strategyId") String strategyId,
        @Param("regionCode") String regionCode);
    /**
     * 查询指定策略下包含指定对象成员的汇总分组。
     *
     * @param objectCode 当前登录机构编码
     * @return 分组主键集合
     */
    List<String> selectSummaryGroupIdsContainingObject(@Param("tenantId") String tenantId,
        @Param("batchId") String batchId, @Param("strategyId") String strategyId,
        @Param("objectCode") String objectCode);
    List<TechRiskStatisticsGroupObjectVo> selectSummaryGroupObjectDetails(@Param("tenantId") String tenantId,
        @Param("batchId") String batchId, @Param("groupId") String groupId,
        @Param("runObjectIds") List<String> runObjectIds);
    /** 删除批次旧统计明细，为同一批次安全重跑做准备。 */
    int deleteRunStats(@Param("tenantId") String tenantId, @Param("batchId") String batchId);
    /** 删除批次旧三级统计结果，为同一批次安全重跑做准备。 */
    int deleteRunStatResults(@Param("tenantId") String tenantId, @Param("batchId") String batchId);
    /** 将执行时解析的证监局信息固化到批次机构快照。 */
    int updateRunObjectRegions(@Param("list") List<TechRiskRunObject> list);
    /** 按辖区名称查询证监局组织主档候选项，不在SQL中消除重名。 */
    List<TechRiskRegionOrganizationVo> selectRegionOrganizations(
        @Param("regionNames") List<String> regionNames);
    /** 按可信机构编码查询当前用户组织主档。 */
    TechRiskOrganizationInfoVo selectOrganization(@Param("orgCode") String orgCode);
    /** 查询当前权限范围的统计汇总。 */
    List<TechRiskStatisticsMetricVo> selectStatisticsResults(@Param("tenantId") String tenantId,
        @Param("batchId") String batchId, @Param("scopeType") String scopeType,
        @Param("scopeCode") String scopeCode);
    /** 查询当前权限范围内的机构统计结果。 */
    List<TechRiskStatisticsOrganizationResultVo> selectStatisticsOrganizations(
        @Param("tenantId") String tenantId, @Param("batchId") String batchId,
        @Param("scopeType") String scopeType, @Param("scopeCode") String scopeCode);
    /** 更新与评分状态相互独立的批次统计状态。 */
    int updateBatchStatisticsStatus(@Param("entity") TechRiskRunBatch entity);
    /** 累加分块进度并写入当前批次状态。 */
    int updateBatchProgress(@Param("entity") TechRiskRunBatch entity,
        @Param("completedDelta") int completedDelta, @Param("successDelta") int successDelta,
        @Param("failureDelta") int failureDelta);
    /** 完成、失败或终止批次。 */
    int finishBatch(@Param("entity") TechRiskRunBatch entity);
    /** 查询批次进度。 */
    TechRiskRunProgressVo selectProgress(@Param("tenantId") String tenantId, @Param("batchId") String batchId);
    /** 乐观锁登记终止请求。 */
    int requestTermination(@Param("entity") TechRiskRunBatch entity);
    /** 组合查询批次。 */ List<TechRiskRunBatchVo> selectBatches(@Param("tenantId") String tenantId,@Param("query") TechRiskRunQueryVo query);
    /**
     * 按条件分页查询运行批次。
     *
     * @param query 筛选、租户和分页条件
     * @return 当前页运行批次
     */
    List<TechRiskRunBatchVo> selectBatchPage(TechRiskRunQueryVo query);
    /** 按相同条件统计。 */ TechRiskRunStatsVo selectStats(@Param("tenantId") String tenantId,@Param("query") TechRiskRunQueryVo query);
    /** 查询批次概要详情。 */ TechRiskRunBatchDetailVo selectBatchDetail(@Param("tenantId") String tenantId,@Param("batchId") String batchId);
    /** 一次查询批次对象结果。 */ List<TechRiskRunObjectVo> selectRunObjectVos(@Param("tenantId") String tenantId,
        @Param("batchId") String batchId, @Param("keyword") String keyword,
        @Param("onlyVeto") Boolean onlyVeto);
    /** 一次分组查询批次评级分布。 */
    List<TechRiskRatingDistributionVo> selectRatingDistribution(@Param("tenantId") String tenantId,
        @Param("batchId") String batchId);
    /**
     * 查询批次使用的评级标准分段。
     *
     * @param tenantId 当前租户
     * @param batchId 批次主键
     * @return 评级标准分段
     */
    List<TechRiskRatingSegment> selectBatchRatingSegments(@Param("tenantId") String tenantId,@Param("batchId") String batchId);
    /**
     * 按条件分页查询批次机构结果。
     *
     * @param query 筛选和分页条件
     * @return 当前页机构结果
     */
    List<TechRiskRunObjectVo> selectRunObjectPage(TechRiskRunObjectPageQueryVo query);
    /** 查询单个对象结果。 */ TechRiskRunObjectDetailVo selectRunObjectVo(@Param("tenantId") String tenantId,@Param("batchId") String batchId,@Param("objectId") String objectId);
    /** 一次查询对象全量指标得分。 */ List<TechRiskRunScoreVo> selectRunScores(@Param("tenantId") String tenantId,@Param("runObjectId") String runObjectId);
    /**
     * 查询批次内指标大类。
     * @param tenantId 当前租户
     * @param batchId 批次主键
     * @return 按指标顺序排列的大类
     */
    List<TechRiskMatrixCategoryVo> selectMatrixCategories(@Param("tenantId") String tenantId,
        @Param("batchId") String batchId);
    /**
     * 查询批次内机构类型。
     * @param tenantId 当前租户
     * @param batchId 批次主键
     * @return 机构类型选择项
     */
    List<TechRiskInstitutionTypeVo> selectMatrixInstitutionTypes(@Param("tenantId") String tenantId,
        @Param("batchId") String batchId);
    /**
     * 查询所选大类的动态指标列。
     * @param tenantId 当前租户
     * @param batchId 批次主键
     * @param metricCategory 指标大类
     * @return 指标列
     */
    List<TechRiskMatrixMetricVo> selectMatrixMetrics(@Param("tenantId") String tenantId,
        @Param("batchId") String batchId, @Param("metricCategory") String metricCategory);
    /**
     * 按筛选条件查询机构矩阵行。
     * @param query 查询条件
     * @return 机构行
     */
    List<TechRiskMatrixRowVo> selectMatrixRows(TechRiskInstitutionRiskMatrixQueryVo query);
    /**
     * 批量查询机构行在所选大类下的得分。
     * @param tenantId 当前租户
     * @param runObjectIds 当前分页中的运行对象主键
     * @param metricCategory 指标大类
     * @return 指标得分
     */
    List<TechRiskMatrixScoreVo> selectMatrixScores(@Param("tenantId") String tenantId,
        @Param("runObjectIds") List<String> runObjectIds,
        @Param("metricCategory") String metricCategory);

    /**
     * 机构风险详情：批次全部成功机构（含机构类型、证监局快照）。
     *
     * @param tenantId 可信租户
     * @param batchId 批次主键
     * @return 按机构名称排序的机构
     */
    List<TechRiskInstitutionRiskDetailObjectVo> selectDetailObjects(@Param("tenantId") String tenantId,
        @Param("batchId") String batchId);

    /**
     * 机构风险详情：批次所用模型版本中需在详情页展示的评分页签指标及元数据快照。
     *
     * @param tenantId 可信租户
     * @param batchId 批次主键
     * @return 按一级分类、二级分类、指标排序号排列的指标
     */
    List<TechRiskInstitutionRiskDetailMetricVo> selectDetailMetrics(@Param("tenantId") String tenantId,
        @Param("batchId") String batchId);

    /**
     * 机构风险详情：批次全部成功机构在详情页指标上的原始值和取数状态。
     *
     * @param tenantId 可信租户
     * @param batchId 批次主键
     * @return 原始值明细
     */
    List<TechRiskInstitutionRiskDetailValueVo> selectDetailValues(@Param("tenantId") String tenantId,
        @Param("batchId") String batchId);

    /**
     * 整体风险情况：批次中有统计明细的全部机构（含机构类型、证监局快照）。
     *
     * @param tenantId 可信租户
     * @param batchId 批次主键
     * @return 按机构名称排序的机构
     */
    List<TechRiskInstitutionRiskDetailObjectVo> selectOverallObjects(@Param("tenantId") String tenantId,
        @Param("batchId") String batchId);

    /**
     * 整体风险情况：批次所用模型版本的全部统计指标快照（含公式依赖、元数据和详情页展示标记）。
     *
     * @param tenantId 可信租户
     * @param batchId 批次主键
     * @return 按统计大类、统计排序号排列的指标
     */
    List<TechRiskModelMetric> selectOverallMetrics(@Param("tenantId") String tenantId,
        @Param("batchId") String batchId);

    /**
     * 整体风险情况：批次全部机构的统计明细（含去重内容集合 JSON），供按任意范围重算。
     *
     * @param tenantId 可信租户
     * @param batchId 批次主键
     * @return 统计明细
     */
    List<TechRiskRunStat> selectOverallStats(@Param("tenantId") String tenantId,
        @Param("batchId") String batchId);
}
