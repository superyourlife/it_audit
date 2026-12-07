/*
 * <p>文件名称: TechRiskRunService.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskInstitutionRiskMatrixQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRunObjectPageQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRunQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRunSubmitVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.*;
import com.szkingdom.koca.core.protocol.PageListResult;

import java.util.List;
/** 科技风险模型运行服务。 */
public interface TechRiskRunService {
    /** 查询可运行版本。 @param modelId 模型主键 @return 可运行选项 */
    List<TechRiskRunOptionVo> queryOptions(String modelId);
    /** 提交最多十个对象的试跑。 @param vo 执行参数 @return 批次主键 */
    String submitTrial(TechRiskRunSubmitVo vo);
    /** 提交正式运行。 @param vo 执行参数 @return 批次主键 */
    String submit(TechRiskRunSubmitVo vo);
    /**
     * 供调度器使用指定可信范围提交。
     *
     * @param tenantId 租户
     * @param userNo 执行人
     * @param scheduleId 任务
     * @param scopeId 不可变范围主键
     * @param vo 模型版本与时间策略参数
     * @return 批次主键
     */
    String submitSchedule(String tenantId, String userNo, String scheduleId, String scopeId,
        TechRiskRunSubmitVo vo);
    /** 查询批次进度。 @param batchId 批次主键 @return 进度 */
    TechRiskRunProgressVo queryProgress(String batchId);
    /** 请求终止批次。 @param batchId 批次主键 */
    void terminate(String batchId);
    /** 查询批次。 */ List<TechRiskRunBatchVo> query(TechRiskRunQueryVo vo);
    /** 分页查询运行结果。 @param vo 筛选及分页参数 @return KOCA标准分页结果 */
    PageListResult<TechRiskRunBatchVo> queryPage(TechRiskRunQueryVo vo);
    /** 查询批次统计。 */ TechRiskRunStatsVo queryStats(TechRiskRunQueryVo vo);
    /**
     * 查询批次结果摘要，并按需加载全量机构结果。
     *
     * @param batchId 批次主键
     * @param keyword 兼容旧调用的机构关键词
     * @param onlyVeto 兼容旧调用的仅否决条件
     * @param includeObjects 是否加载全量机构结果
     * @return 批次结果详情
     */
    TechRiskRunBatchDetailVo queryBatchDetail(String batchId, String keyword,
        Boolean onlyVeto, Boolean includeObjects);
    /**
     * 分页查询批次机构结果。
     *
     * @param vo 批次、分页与筛选条件
     * @return KOCA标准分页结果
     */
    PageListResult<TechRiskRunObjectVo> queryObjectPage(TechRiskRunObjectPageQueryVo vo);
    /** 查询机构得分。 */ TechRiskRunObjectDetailVo queryObjectDetail(String batchId,String objectId);
    /**
     * 查询批次机构风险指标矩阵。
     *
     * @param vo 批次、指标大类及机构筛选条件
     * @return 动态指标矩阵
     */
    TechRiskInstitutionRiskMatrixVo queryInstitutionRiskMatrix(TechRiskInstitutionRiskMatrixQueryVo vo);
}
