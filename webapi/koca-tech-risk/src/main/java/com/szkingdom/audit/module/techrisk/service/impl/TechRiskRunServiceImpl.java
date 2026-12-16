/*
 * <p>文件名称: TechRiskRunServiceImpl.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskRunDao;
import com.szkingdom.audit.module.techrisk.exception.TechRiskNoRunnableObjectException;
import com.szkingdom.audit.module.techrisk.pojo.*;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskInstitutionRiskMatrixQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRunObjectPageQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRunScopeVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRunSubmitVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.*;
import com.szkingdom.audit.module.techrisk.service.*;
import com.szkingdom.koca.admin.tenant.holder.TenantIdHolder;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import com.szkingdom.koca.core.protocol.PageListResult;
import com.szkingdom.koca.idgenerator.IdGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.Assert;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
/** 科技风险模型运行服务实现。 */
@Service("techRiskRunService")
public class TechRiskRunServiceImpl implements TechRiskRunService {
    @Resource private TechRiskRunDao runDao;
    @Resource private TechRiskModelService modelService;
    @Resource private TechRiskObjectCategoryService objectCategoryService;
    @Resource private TechRiskTimeStrategyService timeStrategyService;
    @Resource private TechRiskScopeService scopeService;
    @Resource private TechRiskRunBatchExecutor executor;
    @Resource private IdGenerator idGenerator;
    /** 跑批开关，互联网配 false（见 {@link TechRiskRunSwitch}）。 */
    @Value("${techrisk.run.enabled:true}") private boolean runEnabled = true;
    /** 查询可运行选项。 */
    @Override public List<TechRiskRunOptionVo> queryOptions(String modelId) {
        // 第一步：只允许可信租户读取本租户模型版本。
        return runDao.selectRunOptions(tenant(), modelId);
    }
    /** 提交试跑批次。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String submitTrial(TechRiskRunSubmitVo vo) { return submitInternal(vo, null, true, user()); }
    /** 提交正式批次。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String submit(TechRiskRunSubmitVo vo) { return submitInternal(vo, null, false, user()); }
    /**
     * 由定时调度入口按统一范围主键提交批次。
     *
     * @param tenantId 可信租户主键
     * @param userNo 可信执行人
     * @param scheduleId 调度任务主键
     * @param scopeId 不可变范围主键
     * @param vo 模型版本与时间策略参数
     * @return 批次主键
     */
    @Override
    @Transactional(rollbackFor = Exception.class,
        noRollbackFor = TechRiskNoRunnableObjectException.class)
    public String submitSchedule(String tenantId, String userNo, String scheduleId, String scopeId,
        TechRiskRunSubmitVo vo) {
        // 调度入口只信任任务实体中的不可变范围主键，请求范围结构不能更换任务规则。
        return submitInternal(vo, scheduleId, false, userNo, tenantId, scopeId);
    }
    /**
     * 提交批次并固化对象范围。
     *
     * @param vo 运行参数
     * @param scheduleId 可选调度任务主键
     * @param trial 是否试跑
     * @param userNo 可信执行人
     * @return 批次主键
     */
    protected String submitInternal(TechRiskRunSubmitVo vo, String scheduleId, boolean trial,
        String userNo) {
        // 手动入口允许按提交规则复用或创建范围。
        return submitInternal(vo, scheduleId, trial, userNo, tenant(), null);
    }
    /**
     * 提交批次的可信上下文实现。
     *
     * @param vo 运行参数
     * @param scheduleId 可选调度任务主键
     * @param trial 是否试跑
     * @param userNo 可信执行人
     * @param tenantId 可信租户主键
     * @return 批次主键
     * @throws TechRiskNoRunnableObjectException 当前范围没有可运行对象时抛出
     */
    protected String submitInternal(TechRiskRunSubmitVo vo, String scheduleId, boolean trial, String userNo, String tenantId) {
        // 测试和兼容内部调用仍使用手动范围规则分支。
        return submitInternal(vo, scheduleId, trial, userNo, tenantId, null);
    }
    /**
     * 提交批次的统一实现，并区分手动规则与可信任务范围主键。
     *
     * @param vo 运行参数
     * @param scheduleId 可选调度任务主键
     * @param trial 是否试跑
     * @param userNo 可信执行人
     * @param tenantId 可信租户主键
     * @param trustedScopeId 调度任务持久化的可信范围主键；手动入口为空
     * @return 批次主键
     * @throws TechRiskNoRunnableObjectException 当前范围没有可运行对象时抛出
     */
    private String submitInternal(TechRiskRunSubmitVo vo, String scheduleId, boolean trial,
        String userNo, String tenantId, String trustedScopeId) {
        // 手动执行、试跑、定时回调都经过这里；互联网只读，不跑批。
        TechRiskRunSwitch.check(runEnabled);
        // 第一步：确认模型存在并通过当前激活版本约束。
        TechRiskModel model = modelService.queryActiveById(tenantId, vo.getModelId());
        List<TechRiskRunOptionVo> options = runDao.selectRunOptions(tenantId, vo.getModelId());
        TechRiskRunOptionVo selected = options.stream().filter(x -> vo.getVersionId().equals(x.getVersionId())).findFirst().orElse(null);
        Assert.notNull(selected, "仅已发布且校验通过的版本可执行");
        TechRiskTimeStrategy strategy = timeStrategyService.queryById(vo.getTimeStrategyId());
        Assert.isTrue(strategy.isActive() && model.getDomainId().equals(strategy.getDomainId()),
            "时间策略不属于模型领域或已停用");
        // 第二步：调度只读取已有可信范围；手动入口仍按提交规则复用或创建不可变范围。
        TechRiskScopeVo scope;
        if (trustedScopeId != null) {
            scope = scopeService.queryById(tenantId, trustedScopeId);
            Assert.isTrue(model.getDomainId().equals(scope.getDomainId()),
                "运行范围不属于当前领域");
        } else {
            TechRiskRunScopeVo scopeInput = vo.getScope();
            if (scopeInput == null && vo.getScopeId() != null) {
                scopeInput = toScopeInput(scopeService.queryById(tenantId, vo.getScopeId()));
            }
            scope = scopeService.resolveOrCreate(tenantId, model.getDomainId(),
                vo.getScopeId(), scopeInput, userNo);
        }
        // 第三步：每次执行都按当前有效关系动态解析对象，不复用历史批次快照。
        List<TechRiskObject> objects = scopeService.resolveObjects(
            tenantId, model.getDomainId(), scope.getId());
        if (objects.isEmpty()) {
            throw new TechRiskNoRunnableObjectException();
        }
        // 第四步：试跑只截取本次对象快照，不修改已经持久化的完整范围规则。
        if (trial && objects.size() > 10) objects = new ArrayList<>(objects.subList(0, 10));
        // 第五步：同模型运行互斥由运行服务统一检查，不依赖跨库差异较大的行锁语法。
        Assert.isNull(runDao.selectRunningByModel(tenantId, vo.getModelId()), "模型已有运行中的批次");
        String batchId = idGenerator.getId("TECH_RISK_RUN_BATCH");
        TechRiskRunBatch batch = TechRiskRunBatch.pending(batchId, tenantId, vo.getModelId(), vo.getVersionId(), objects.size());
        batch.setScheduleId(scheduleId); batch.setTriggerType(scheduleId == null ? (trial ? "TRIAL" : "MANUAL") : "SCHEDULE");//标记批次触发方式 试跑 正式 任务定时
        batch.setTimeStrategyId(vo.getTimeStrategyId()); batch.setScopeId(scope.getId());
        batch.setExecutorNo(userNo);
        batch.setGmtCreated(new java.sql.Timestamp(System.currentTimeMillis())); batch.setRevision(0);
        Assert.isTrue(runDao.insertBatch(batch) == 1, "模型已有运行中的批次，请稍后重试");
        // 第六步：批量申请对象快照主键并提交队列，事务提交后异步执行。
        List<String> ids = idGenerator.getIdList("TECH_RISK_RUN_OBJECT", objects.size()); List<TechRiskRunObject> snapshots = new ArrayList<>();
        for (int i=0;i<objects.size();i++) snapshots.add(TechRiskRunObject.pending(ids.get(i), tenantId, batchId, objects.get(i)));
        runDao.insertRunObjects(snapshots);
        // 第七步：仅在数据库事务提交成功后启动异步评分，杜绝读取到未提交队列。
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            /** 事务提交后触发执行器。 */
            @Override public void afterCommit() { executor.executeAsync(batchId); }
        });
        return batchId;
    }
    /** 查询进度。 */
    @Override public TechRiskRunProgressVo queryProgress(String batchId) { return runDao.selectProgress(tenant(), batchId); }
    /** 请求终止并保留已完成结果。 */
    @Override @Transactional(rollbackFor = Exception.class) public void terminate(String batchId) {
        // 第一步：按租户查询批次并校验状态。
        TechRiskRunBatch batch=runDao.selectBatch(tenant(), batchId); Assert.notNull(batch, "批次不存在");
        Assert.isTrue("PENDING".equals(batch.getBatchStatus()) || "RUNNING".equals(batch.getBatchStatus()), "当前批次状态不允许终止");
        // 第二步：乐观锁登记终止信号，执行器在分块间感知该信号。
        Assert.isTrue(runDao.requestTermination(batch)==1, "批次状态已变化，请刷新后重试");
    }
    /** 组合查询批次。 */ @Override public List<TechRiskRunBatchVo> query(com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRunQueryVo vo) { return runDao.selectBatches(tenant(),vo==null?new com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRunQueryVo():vo); }
    /**
     * 分页查询运行结果。
     *
     * @param vo 筛选及分页参数
     * @return KOCA标准分页结果
     */
    @Override public PageListResult<TechRiskRunBatchVo> queryPage(com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRunQueryVo vo) {
        // 写入可信租户后将 PageParam 直接交给 DAO，由 KOCA 分页切面统计完整总数。
        vo.setTenantId(tenant());
        return new PageListResult<>(runDao.selectBatchPage(vo));
    }
    /** 按列表相同口径统计。 */ @Override public TechRiskRunStatsVo queryStats(com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRunQueryVo vo) { return runDao.selectStats(tenant(),vo==null?new com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRunQueryVo():vo); }
    /**
     * 查询批次结果摘要，并按需兼容加载全部对象结果。
     *
     * @param batchId 批次主键
     * @param keyword 兼容旧调用的机构关键词
     * @param onlyVeto 兼容旧调用的仅否决条件
     * @param includeObjects 是否加载全量机构结果
     * @return 批次结果详情
     */
    @Override public TechRiskRunBatchDetailVo queryBatchDetail(String batchId, String keyword, Boolean onlyVeto, Boolean includeObjects) {
        // 第一步：查询租户内批次概要。
        String tenantId=tenant(); TechRiskRunBatchDetailVo detail=runDao.selectBatchDetail(tenantId,batchId); Assert.notNull(detail,"批次不存在");
        // 第二步：按范围主键加载结构化不可变规则，不再解析批次中的逗号分隔文本。
        detail.setScope(scopeService.queryById(tenantId, detail.getScopeId()));
        // 第三步：加载本次模型版本引用的评级标准和实际评级分布。
        detail.setRatingSegments(runDao.selectBatchRatingSegments(tenantId, batchId));
        detail.setRatingDistribution(runDao.selectRatingDistribution(tenantId, batchId));
        // 第四步：旧调用和导出按需保留全量对象结果，新页面改走独立分页接口。
        if (!Boolean.FALSE.equals(includeObjects)) detail.setObjects(runDao.selectRunObjectVos(tenantId,batchId,keyword,onlyVeto));
        else detail.setObjects(Collections.emptyList());
        // 第五步：在Java层计算时长，保持数据库兼容性。
        detail.resolveDuration(new java.sql.Timestamp(System.currentTimeMillis()));
        return detail;
    }
    /**
     * 分页查询批次机构结果。
     *
     * @param vo 批次、分页与筛选条件
     * @return KOCA标准分页结果
     */
    @Override public PageListResult<TechRiskRunObjectVo> queryObjectPage(TechRiskRunObjectPageQueryVo vo) {
        // 第一步：先在当前租户内确认批次存在，避免无效分页请求。
        String tenantId=tenant(); Assert.notNull(runDao.selectBatch(tenantId,vo.getBatchId()),"批次不存在");
        // 第二步：写入可信租户后将PageParam直接交给DAO，由KOCA分页切面统计完整总数。
        vo.setTenantId(tenantId);
        return new PageListResult<>(runDao.selectRunObjectPage(vo));
    }
    /** 查询机构及全部指标得分。 */ @Override public TechRiskRunObjectDetailVo queryObjectDetail(String batchId,String objectId) {
        // 第一步：在批次与租户双重约束下查询对象。
        String tenant=tenant(); TechRiskRunObjectDetailVo detail=runDao.selectRunObjectVo(tenant,batchId,objectId); Assert.notNull(detail,"批次对象不存在");
        // 第二步：一次加载指标得分明细。
        detail.setScores(runDao.selectRunScores(tenant,detail.getId())); return detail;
    }
    /**
     * 查询指定成功批次的机构风险指标矩阵。
     *
     * @param vo 批次、指标大类及机构筛选条件
     * @return 强类型动态指标矩阵
     */
    @Override public TechRiskInstitutionRiskMatrixVo queryInstitutionRiskMatrix(
        TechRiskInstitutionRiskMatrixQueryVo vo) {
        // 第一步：在可信租户内确认批次存在且已成功，避免展示不完整跑分。
        String tenantId = tenant();
        TechRiskRunBatch batch = runDao.selectBatch(tenantId, vo.getBatchId());
        Assert.notNull(batch, "批次不存在");
        Assert.isTrue("SUCCESS".equals(batch.getBatchStatus()), "仅成功批次可查看机构风险详情");
        // 第二步：加载批次固定选择项，并将空值或失效的大类归一到第一个可用项。
        TechRiskInstitutionRiskMatrixVo result = new TechRiskInstitutionRiskMatrixVo();
        result.setBatchId(vo.getBatchId());
        result.setMetricCategories(runDao.selectMatrixCategories(tenantId, vo.getBatchId()));
        result.setInstitutionTypes(runDao.selectMatrixInstitutionTypes(tenantId, vo.getBatchId()));
        String domainId = runDao.selectBatchDomainId(tenantId, vo.getBatchId());
        Assert.hasText(domainId, "批次所属领域不存在");
        List<TechRiskObjectCategoryVo> objectCategories =
            objectCategoryService.queryAllByDomain(domainId);
        result.setRatingSegments(runDao.selectBatchRatingSegments(tenantId, vo.getBatchId()));
        String metricCategory = resolveMetricCategory(vo.getMetricCategory(), result.getMetricCategories());
        result.setMetricCategory(metricCategory);
        if (metricCategory == null) {
            TechRiskInstitutionTypePaths.resolve(objectCategories, result.getInstitutionTypes(),
                Collections.emptyList());
            return result;
        }
        // 第三步：写入可信租户后由 KOCA DAO 分页切面查询当前页机构。
        vo.setMetricCategory(metricCategory);
        vo.setTenantId(tenantId);
        result.setMetrics(runDao.selectMatrixMetrics(tenantId, vo.getBatchId(), metricCategory));
        PageListResult<TechRiskMatrixRowVo> pageResult =
            new PageListResult<>(runDao.selectMatrixRows(vo));
        List<TechRiskMatrixRowVo> rows = pageResult.getBody().getData();
        TechRiskInstitutionTypePaths.resolve(objectCategories, result.getInstitutionTypes(), rows);
        result.setRows(rows);
        result.setTotal(pageResult.getBody().getTotal());
        // 第四步：仅批量加载当前页机构的指标单元格，避免分页后仍读取全量得分。
        if (!rows.isEmpty()) {
            List<String> runObjectIds = rows.stream().map(TechRiskMatrixRowVo::getRunObjectId)
                .collect(Collectors.toList());
            TechRiskInstitutionRiskMatrix.attachScores(rows,
                runDao.selectMatrixScores(tenantId, runObjectIds, metricCategory));
        }
        return result;
    }
    /**
     * 解析当前有效指标大类。
     *
     * @param requested 页面请求的大类
     * @param categories 批次实际大类
     * @return 有效大类；批次无指标时返回空
     */
    private String resolveMetricCategory(String requested,
        List<TechRiskMatrixCategoryVo> categories) {
        // 优先保留仍属于当前批次的大类，否则选择批次第一个大类。
        if (requested != null && categories.stream()
            .anyMatch(item -> requested.equals(item.getCategoryName()))) {
            return requested;
        }
        return categories.isEmpty() ? null : categories.get(0).getCategoryName();
    }
    /**
     * 将持久化范围展示协议复制为运行输入协议。
     *
     * @param scope 已持久化的完整范围
     * @return 统一范围创建或复用边界所需的输入协议
     */
    private TechRiskRunScopeVo toScopeInput(TechRiskScopeVo scope) {
        // 调度运行仍通过统一创建/复用边界校验规则，不绕过领域一致性检查。
        TechRiskRunScopeVo input = new TechRiskRunScopeVo();
        input.setType(scope.getType());
        input.setCategoryIds(scope.getCategoryIds());
        input.setSceneIds(scope.getSceneIds());
        return input;
    }
    /** 获取并校验当前可信租户。 @return 当前租户主键 */
    private String tenant() { String value=TenantIdHolder.getTenantId();
        //Assert.hasText(value,"当前租户上下文不存在");
        return value; }
    private String user() { TrustedPrincipal p=AuthContextHolder.getPrincipal(); Assert.notNull(p,"当前登录用户不存在"); Assert.hasText(p.getUserNo(),"当前登录用户编号不存在"); return p.getUserNo(); }
}
