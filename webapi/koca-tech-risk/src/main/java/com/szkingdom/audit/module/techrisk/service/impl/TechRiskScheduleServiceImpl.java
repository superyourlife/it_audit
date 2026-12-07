/*
 * <p>文件名称: TechRiskScheduleServiceImpl.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskModelDao;
import com.szkingdom.audit.module.techrisk.dao.TechRiskModelVersionDao;
import com.szkingdom.audit.module.techrisk.dao.TechRiskScheduleDao;
import com.szkingdom.audit.module.techrisk.exception.TechRiskNoRunnableObjectException;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskModel;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskModelVersion;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSchedule;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.*;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskScheduleVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskScopeVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskRunService;
import com.szkingdom.audit.module.techrisk.service.TechRiskScheduleService;
import com.szkingdom.audit.module.techrisk.service.TechRiskScopeService;
import com.szkingdom.koca.admin.tenant.holder.TenantIdHolder;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import com.szkingdom.koca.idgenerator.IdGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

import jakarta.annotation.Resource;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 科技风险定时任务服务实现。
 *
 * <p>触发时机交给 KOCA 任务调度管理：新增、修改、启停任务时同步维护 KOCA 中对应的远程调用任务；
 * KOCA 到点后回调 {@link #fire(TechRiskScheduleFireVo)}，由本模块读取最新配置并提交跑分批次。</p>
 */
@Service("techRiskScheduleService")
public class TechRiskScheduleServiceImpl implements TechRiskScheduleService {
    private static final Logger LOGGER = LoggerFactory.getLogger(TechRiskScheduleServiceImpl.class);
    @Resource private TechRiskScheduleDao scheduleDao;
    @Resource private TechRiskModelDao modelDao;
    @Resource private TechRiskModelVersionDao versionDao;
    @Resource private TechRiskRunService runService;
    @Resource private TechRiskScopeService scopeService;
    @Resource private IdGenerator idGenerator;
    @Resource private TechRiskKocaJobSynchronizer kocaJobSynchronizer;
    /** 查询任务。 */
    @Override public List<TechRiskScheduleVo> query(TechRiskScheduleQueryVo vo) {
        // 第一步：任务数据统一按可信租户隔离，并一次收集全部范围主键。
        String tenant = tenant();
        List<TechRiskScheduleVo> schedules = scheduleDao.selectByQuery(
            tenant, vo == null ? new TechRiskScheduleQueryVo() : vo);
        List<String> scopeIds = schedules.stream().map(TechRiskScheduleVo::getScopeId)
            .filter(StringUtils::hasText).distinct().toList();
        // 第二步：批量查询范围并在内存中装配强类型协议，禁止循环查询。
        List<TechRiskScopeVo> scopes = scopeService.queryByIds(tenant, scopeIds);
        Map<String, TechRiskScopeVo> scopesById = new LinkedHashMap<>();
        for (TechRiskScopeVo scope : scopes) {
            if (scope != null && StringUtils.hasText(scope.getId())) {
                scopesById.putIfAbsent(scope.getId(), scope);
            }
        }
        // 第三步：下次执行时间按与 KOCA 相同的 Cron 在内存中计算，仅供展示，实际触发以 KOCA 为准。
        Timestamp now = new Timestamp(System.currentTimeMillis());
        for (TechRiskScheduleVo schedule : schedules) {
            TechRiskScopeVo scope = scopesById.get(schedule.getScopeId());
            Assert.notNull(scope, "定时任务运行范围不存在或不属于当前租户");
            schedule.setScope(scope);
            schedule.setNextRunTime(displayNextRunTime(schedule, now));
        }
        return schedules;
    }
    /** 新增立即启用的任务，并在同一事务内登记 KOCA 定时任务。 */
    @Override @Transactional(rollbackFor=Exception.class) public String add(TechRiskScheduleSaveVo vo) {
        // 第一步：从可信上下文读取边界并验证模型归属。
        String tenant=tenant(); String userNo=user(); TechRiskModel model=validateModel(tenant, vo);
        // 第二步：在同一事务内创建统一范围，并只在任务中保存不可变范围主键。
        TechRiskScopeVo scope=scopeService.resolveOrCreate(
            tenant,model.getDomainId(),null,vo.getScope(),userNo);
        TechRiskSchedule entity=TechRiskSchedule.create(idGenerator.getId("TECH_RISK_SCHEDULE"),
            tenant,vo,scope.getId(),userNo);
        Assert.isTrue(scheduleDao.insert(entity)==1,"定时任务新增失败");
        // 第三步：登记 KOCA 任务；登记失败抛出异常回滚本地任务，避免出现不会触发的任务。
        kocaJobSynchronizer.create(entity);
        return entity.getId();
    }
    /** 修改任务，并同步更新 KOCA 定时任务的 Cron 与开始时间。 */
    @Override @Transactional(rollbackFor=Exception.class) public void modify(TechRiskScheduleModifyVo vo) {
        // 第一步：查询租户内任务并校验并发版本及模型归属。
        String tenant=tenant(); TechRiskSchedule entity=scheduleDao.selectById(tenant,vo.getId()); Assert.notNull(entity,"定时任务不存在");
        Assert.isTrue(entity.getRevision().equals(vo.getRevision()),"任务已被其他用户修改");
        String userNo=user(); TechRiskModel model=validateModel(tenant,vo);
        // 第二步：以旧范围主键解析规则；同规则复用，变化规则获得新的不可变主键。
        TechRiskScopeVo scope=scopeService.resolveOrCreate(
            tenant,model.getDomainId(),entity.getScopeId(),vo.getScope(),userNo);
        // 第三步：领域对象应用编辑并乐观锁保存。
        entity.update(vo,scope.getId(),userNo);
        Assert.isTrue(scheduleDao.update(entity)==1,"任务已被其他用户修改，请刷新后重试");
        // 第四步：同步 KOCA 任务；不存在时自动补登记，失败时回滚本地修改。
        kocaJobSynchronizer.upsert(entity);
    }
    /** 启停任务，并同步暂停或恢复 KOCA 定时任务。 */
    @Override @Transactional(rollbackFor=Exception.class) public void toggle(TechRiskScheduleToggleVo vo) {
        // 第一步：校验任务存在与客户端乐观锁版本。
        TechRiskSchedule entity=scheduleDao.selectById(tenant(),vo.getId()); Assert.notNull(entity,"定时任务不存在");
        if(vo.getRevision()!=null) Assert.isTrue(entity.getRevision().equals(vo.getRevision()),"任务已被其他用户修改");
        // 第二步：切换状态并持久化。
        entity.toggle(vo.getEnabled(),user()); Assert.isTrue(scheduleDao.update(entity)==1,"任务已被其他用户修改，请刷新后重试");
        // 第三步：以本地状态为准对齐 KOCA；历史任务尚未登记时一并补登记。
        kocaJobSynchronizer.upsert(entity);
    }
    /**
     * KOCA 定时任务到点回调：读取最新任务配置并提交跑分批次。
     *
     * <p>返回值写入 KOCA 调度流水；抛出异常时 KOCA 记为执行失败，可在 KOCA 页面手动重新触发。
     * 停用任务和空运行范围属于预期情况，按成功返回并说明原因，避免产生无意义的失败记录。</p>
     */
    @Override public String fire(TechRiskScheduleFireVo vo) {
        // 第一步：回调不带登录态，以回调参数中的租户和主键为准，并校验签名。
        Assert.notNull(vo, "定时任务回调参数不能为空");
        Assert.hasText(vo.getScheduleId(), "定时任务主键不能为空");
        String tenantId = StringUtils.hasText(vo.getTenantId()) ? vo.getTenantId() : null;
        Assert.isTrue(kocaJobSynchronizer.verify(tenantId, vo.getScheduleId(), vo.getSign()),
            "定时任务回调签名无效");
        TechRiskSchedule task = scheduleDao.selectById(tenantId, vo.getScheduleId());
        Assert.notNull(task, "定时任务不存在，请在KOCA任务调度中删除任务："
            + kocaJobSynchronizer.jobName(vo.getScheduleId()));
        if (!"1".equals(task.getEnabledFlag())) {
            return skip(task, "定时任务已停用");
        }
        // 第二步：执行瞬间动态读取模型当前生效版本，切换版本不要求修改任务。
        TechRiskModel model = modelDao.selectById(tenantId, task.getModelId());
        Assert.isTrue(model != null && model.isActive(), "模型不存在或已停用");
        TechRiskModelVersion version = versionDao.selectActiveByModelId(tenantId, task.getModelId());
        Assert.notNull(version, "模型没有生效版本");
        // 第三步：只传持久化范围主键，并以任务创建者作为系统触发执行人；批次在事务提交后异步执行。
        TechRiskRunSubmitVo submitVo = new TechRiskRunSubmitVo();
        submitVo.setModelId(task.getModelId());
        submitVo.setVersionId(version.getId());
        submitVo.setTimeStrategyId(task.getTimeStrategyId());
        try {
            String batchId = runService.submitSchedule(task.getTenantId(), task.getCreatedUserNo(),
                task.getId(), task.getScopeId(), submitVo);
            LOGGER.info("科技风险定时任务已提交批次，scheduleId={} batchId={}", task.getId(), batchId);
            return "已提交跑分批次：" + batchId;
        } catch (TechRiskNoRunnableObjectException error) {
            // 空动态范围是可预期结果，不作为调度失败。
            return skip(task, "运行范围内没有可运行对象");
        }
    }
    /** 将当前租户全部定时任务补登记到 KOCA，用于上线迁移或对账。 */
    @Override public String syncJobs() {
        // 第一步：逐个任务独立同步，单个失败不影响其他任务。
        List<TechRiskSchedule> schedules = scheduleDao.selectByTenant(tenant());
        List<String> failures = new ArrayList<>();
        for (TechRiskSchedule schedule : schedules) {
            try {
                kocaJobSynchronizer.upsert(schedule);
            } catch (RuntimeException exception) {
                LOGGER.error("科技风险定时任务同步KOCA失败，scheduleId={}", schedule.getId(), exception);
                failures.add(schedule.getScheduleName() + "：" + exception.getMessage());
            }
        }
        // 第二步：返回汇总结果，失败明细供页面或接口调用方排查。
        String summary = "共" + schedules.size() + "个定时任务，同步成功"
            + (schedules.size() - failures.size()) + "个，失败" + failures.size() + "个";
        return failures.isEmpty() ? summary : summary + "；" + String.join("；", failures);
    }
    /** 记录并返回跳过原因。 */
    private String skip(TechRiskSchedule task, String reason) {
        LOGGER.warn("科技风险定时任务本次跳过，scheduleId={} scopeId={} reason={}",
            task.getId(), task.getScopeId(), reason);
        return "已跳过：" + reason;
    }
    /** 计算展示用下次执行时间，配置异常时不影响列表查询。 */
    private Timestamp displayNextRunTime(TechRiskScheduleVo schedule, Timestamp now) {
        try {
            return kocaJobSynchronizer.nextFireTime(schedule.getPeriodType(), schedule.getFirstRunTime(),
                schedule.getEnabledFlag(), now);
        } catch (RuntimeException exception) {
            LOGGER.warn("定时任务下次执行时间计算失败，scheduleId={} reason={}",
                schedule.getId(), exception.getMessage());
            return null;
        }
    }
    /** 校验模型归属并返回统一范围所需的领域。 */
    private TechRiskModel validateModel(String tenant, TechRiskScheduleSaveVo vo) {
        // 第一步：模型必须存在于当前租户且启用，范围必须使用嵌套强类型协议。
        Assert.notNull(vo,"定时任务保存参数不能为空");
        TechRiskModel model=modelDao.selectById(tenant,vo.getModelId());
        Assert.notNull(model,"模型不存在"); Assert.isTrue(model.isActive(),"模型已停用");
        Assert.hasText(model.getDomainId(),"模型所属领域不能为空"); Assert.notNull(vo.getScope(),"对象范围不能为空");
        return model;
    }
    /** 获取可信租户。 */ private String tenant(){String value=TenantIdHolder.getTenantId();
//        Assert.hasText(value,"当前租户上下文不存在");
        return value;}
    /** 获取可信用户。 */ private String user(){TrustedPrincipal p=AuthContextHolder.getPrincipal();Assert.notNull(p,"当前登录用户不存在");Assert.hasText(p.getUserNo(),"当前登录用户编号不存在");return p.getUserNo();}
}
