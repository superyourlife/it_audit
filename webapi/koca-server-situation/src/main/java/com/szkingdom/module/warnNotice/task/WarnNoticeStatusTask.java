package com.szkingdom.module.warnNotice.task;

import com.szkingdom.module.warnNotice.service.impl.WarnNoticeAccess;
import com.szkingdom.module.warnNotice.service.impl.WarnNoticeFlow;
import com.szkingdom.module.warnNotice.service.impl.WarnNoticeReminder;
import com.szkingdom.module.warnNotice.service.impl.WarnNoticeScheduler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.function.IntSupplier;

/** 每分钟维护一次通报。开双网同步时只在证联网执行，由同步把结果带到互联网。各步都可以重复执行，多节点不会重复处理。 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WarnNoticeStatusTask {

    private final WarnNoticeAccess access;
    private final WarnNoticeFlow flow;
    private final WarnNoticeScheduler scheduler;
    private final WarnNoticeReminder reminder;

    @Scheduled(cron = "${warn-notice.maintain-cron:20 * * * * ?}")
    public void maintain() {
        if (!access.mainSite()) return;
        run("清理撤回后残留的回执", flow::purgeStaleReceipts);
        run("更新已完成", () -> flow.complete(null));
        run("自动归档", flow::archiveExpired);
        run("定时下发", scheduler::runDue);
        run("到期提醒", reminder::remindDue);
    }

    private void run(String name, IntSupplier step) {
        try {
            int count = step.getAsInt();
            if (count > 0) log.info("预警通报{}：{} 条", name, count);
        } catch (RuntimeException e) {
            log.error("预警通报{}失败", name, e);
        }
    }
}
