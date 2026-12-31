package com.szkingdom.module.warnNotice.service.impl;

import com.alibaba.fastjson.JSON;
import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.koca.idgenerator.IdGenerator;
import com.szkingdom.module.warnNotice.dao.WarnNoticeDao;
import com.szkingdom.module.warnNotice.dto.WarnNoticeSendDto;
import com.szkingdom.module.warnNotice.dto.WarnScheduleSaveDto;
import com.szkingdom.module.warnNotice.model.NoticeForm;
import com.szkingdom.module.warnNotice.model.WarnNotice;
import com.szkingdom.module.warnNotice.model.WarnSchedule;
import com.szkingdom.module.warnNotice.model.WarnScheduleSetting;
import com.szkingdom.module.warnNotice.util.WarnNoticeContext;
import com.szkingdom.module.warnNotice.vo.WarnNoticeSubmitResultVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Duration;
import java.time.LocalDateTime;

import static com.szkingdom.module.warnNotice.service.impl.WarnNoticeFlow.requireText;
import static com.szkingdom.module.warnNotice.util.WarnNoticeRules.DRAFT;
import static com.szkingdom.module.warnNotice.util.WarnNoticeRules.unitName;

/**
 * 定时任务：到点按保存的内容新建一条通报。只在证联网使用。
 *
 * <p>停机期间错过的时间点只补发最近一次，不会连续补发多条。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WarnNoticeScheduler {

    private static final String ACTIVE = "ACTIVE";

    private final WarnNoticeDao dao;
    private final WarnNoticeAccess access;
    private final WarnNoticeFlow flow;
    private final WarnNoticeFiles files;
    private final IdGenerator idGenerator;
    private final PlatformTransactionManager transactionManager;

    /** 带定时设置的通报点发送：转成定时任务，原草稿删除。 */
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public WarnNoticeSubmitResultVo create(WarnNoticeSendDto request) {
        access.requireMainSite("定时下发");
        LocalDateTime now = dao.databaseTime();
        WarnNotice draft = flow.lockDraft(request);
        WarnSchedule s = new WarnSchedule();
        s.setScheduleId(WarnNoticeFeedbackFlow.uuid());
        s.setCreatedUserId(WarnNoticeContext.currentUserId());
        s.setCreatedUserName(WarnNoticeContext.currentUserName());
        s.setCreatedAt(now);
        WarnNotice n = fill(s, request, draft, now);
        s.setTaskNo(n.getNoticeNo().replaceFirst("^TB-", "DS-"));
        dao.insertSchedule(s);
        files.save(s.getScheduleId(), WarnNoticeFiles.SCHEDULE, request.getAttachments(), now, true);
        if (draft != null) flow.deleteDraft(draft.getNoticeId());
        WarnNoticeSubmitResultVo vo = new WarnNoticeSubmitResultVo();
        vo.setScheduleId(s.getScheduleId());
        vo.setNoticeNo(s.getTaskNo());
        vo.setNextRunAt(s.getNextRunAt());
        vo.setTargetOrgCount(n.getTargetOrgCount());
        return vo;
    }

    /** 修改定时任务，只影响后面生成的通报。 */
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public void update(WarnScheduleSaveDto request) {
        access.requireMainSite("修改定时任务");
        if (request == null || request.getNotice() == null) throw NoticeForm.error("定时任务参数不能为空");
        WarnSchedule s = require(request.getScheduleId());
        if (!ACTIVE.equals(s.getStatus())) throw NoticeForm.error("定时任务已结束，不能修改");
        LocalDateTime now = dao.databaseTime();
        WarnNotice saved = JSON.parseObject(s.getContentJson(), WarnNotice.class);
        request.getNotice().setNoticeId(null);
        fill(s, request.getNotice(), saved, now);
        if (dao.updateSchedule(s) != 1) throw WarnNoticeFlow.changed();
        files.save(s.getScheduleId(), WarnNoticeFiles.SCHEDULE, request.getNotice().getAttachments(), now, false);
    }

    @Transactional(rollbackFor = Exception.class)
    public void terminate(String scheduleId) {
        access.requireMainSite("终止定时任务");
        WarnSchedule s = require(scheduleId);
        String by = StringUtils.left(unitName(s.getPublisherUnit()) + " " + WarnNoticeContext.currentUserName(), 200);
        if (dao.terminateSchedule(scheduleId, by, dao.databaseTime()) != 1) throw NoticeForm.error("定时任务已结束");
    }

    /** 当前单位的定时任务。 */
    public WarnSchedule require(String scheduleId) {
        WarnSchedule s = dao.selectSchedule(requireText(scheduleId, "定时任务ID不能为空"));
        if (s == null) throw NoticeForm.error("定时任务不存在");
        if (!access.requireUnits().contains(s.getPublisherUnit())) throw NoticeForm.error("只有创建单位可以操作此定时任务");
        return s;
    }

    private WarnNotice fill(WarnSchedule s, WarnNoticeSendDto request, WarnNotice base, LocalDateTime now) {
        WarnScheduleSetting setting = request.getSchedule();
        if (setting == null) throw NoticeForm.error("请填写定时设置");
        setting.validate();
        LocalDateTime first = setting.nextAfter(now);
        if (first == null) throw NoticeForm.error("在任务起止日期内没有可执行的时间，请调整定时设置");
        WarnNotice n = flow.build(request, base, true, first, now);
        // 页面填的是第一次下发的截止时间，后面每次按同样的时长计算
        if (n.getDeadlineTime() != null) n.setDeadlineMinutes((int) Duration.between(first, n.getDeadlineTime()).toMinutes());
        flow.checkSource(n, WarnNoticeFlow.targets(n.getTargetJson()));
        s.setTitle(n.getTitle());
        s.setNoticeType(n.getNoticeType());
        s.setPublisherUnit(n.getPublisherUnit());
        s.setContentJson(JSON.toJSONString(n));
        s.apply(setting);
        s.setNextRunAt(first);
        s.setUpdatedAt(now);
        return n;
    }

    // ------------------------------------------------------------------ 执行

    /** 执行到点的任务。单个任务失败不影响其他任务，失败原因记在任务上。 */
    public int runDue() {
        TransactionTemplate tx = new TransactionTemplate(transactionManager);
        tx.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        tx.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED);
        int count = 0;
        for (String id : dao.selectDueSchedules(dao.databaseTime())) {
            WarnSchedule s = dao.selectSchedule(id);
            LocalDateTime now = dao.databaseTime();
            // 抢占和生成分成两个事务：生成失败时这个时间点不再重试，避免每分钟反复失败
            Boolean claimed = tx.execute(t -> claim(s, now));
            if (!Boolean.TRUE.equals(claimed)) continue;
            try {
                tx.executeWithoutResult(t -> issue(s, now));
                count++;
            } catch (RuntimeException e) {
                log.error("预警通报定时任务执行失败，scheduleId={}, taskNo={}", id, s.getTaskNo(), e);
                String reason = now.withNano(0).toString().replace('T', ' ') + " 执行失败：" + (e instanceof BizException ? e.getMessage() : "系统错误，请查看后端日志");
                tx.executeWithoutResult(t -> dao.failSchedule(id, StringUtils.left(reason, 500), now));
            }
        }
        return count;
    }

    private boolean claim(WarnSchedule s, LocalDateTime now) {
        if (s == null || !ACTIVE.equals(s.getStatus()) || s.getNextRunAt() == null) return false;
        LocalDateTime next = s.setting().nextAfter(now);
        return dao.claimSchedule(s.getScheduleId(), s.getNextRunAt(), next, next == null ? "COMPLETED" : ACTIVE, now) == 1;
    }

    private void issue(WarnSchedule s, LocalDateTime now) {
        WarnNotice n = JSON.parseObject(s.getContentJson(), WarnNotice.class);
        n.setNoticeId(idGenerator.getId("TSGZ_WARN_NOTICE"));
        n.setNoticeNo(flow.nextNo(now));
        n.setNoticeStatus(DRAFT);
        n.setScheduleId(s.getScheduleId());
        n.setScheduleJson(null);
        n.setDataSource("SCHEDULE");
        if (n.getDeadlineMinutes() != null) n.setDeadlineTime(now.plusMinutes(n.getDeadlineMinutes()));
        n.setCreatedUserId(s.getCreatedUserId());
        n.setCreatedUserName(s.getCreatedUserName());
        n.setCreatedAt(now);
        n.setUpdatedAt(now);
        dao.insertNotice(n);
        files.share(s.getScheduleId(), WarnNoticeFiles.SCHEDULE, n.getNoticeId(), WarnNoticeFiles.NOTICE, now);
        flow.launch(n);
    }
}
