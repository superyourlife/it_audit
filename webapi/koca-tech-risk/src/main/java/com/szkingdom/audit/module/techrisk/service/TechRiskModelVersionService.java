/*
 * <p>文件名称: TechRiskModelVersionService.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskModelMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskModelVersion;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskModelActivateVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskModelDraftCloneVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskModelDraftSaveVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskModelPublishVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskModelVersionQueryVo;
import com.szkingdom.koca.core.protocol.PageListResult;
import com.szkingdom.audit.module.techrisk.pojo.vo.*;

import java.util.List;

/** 模型草稿与版本生命周期服务。 */
public interface TechRiskModelVersionService {
    /** 查询模型当前草稿。 */
    TechRiskModelDraftVo queryDraft(String modelId);
    /** 保存模型当前草稿。 */
    void saveDraft(TechRiskModelDraftSaveVo saveVo);
    /** 使用服务端快照校验草稿。 */
    TechRiskValidationResultVo validateDraft(String modelId, String versionId);
    /** 发布已通过服务端校验的草稿。 */
    void publish(TechRiskModelPublishVo publishVo);
    /** 查询模型全量历史版本。 */
    List<TechRiskModelVersionVo> queryVersions(String modelId);
    /** 分页查询模型历史版本并支持版本号、版本名称筛选。 */
    PageListResult<TechRiskModelVersionVo> queryVersionsPage(TechRiskModelVersionQueryVo queryVo);
    /** 查询指定历史版本的完整不可变配置。 */
    TechRiskModelVersionDetailVo queryVersionDetail(String modelId, String versionId);
    /** 查询执行态使用的版本快照。 */
    TechRiskModelVersion queryExecutionVersion(String tenantId, String versionId);
    /** 查询执行态使用的指标快照。 */
    List<TechRiskModelMetric> queryExecutionMetrics(String tenantId, String versionId);
    /** 基于历史不可变版本复制新草稿。 */
    String cloneDraft(TechRiskModelDraftCloneVo cloneVo);
    /** 激活指定已发布或归档版本。 */
    void activate(TechRiskModelActivateVo activateVo);
    /** 查询模型变更日志。 */
    List<TechRiskModelChangeLogVo> queryChangeLogs(String modelId);
}
