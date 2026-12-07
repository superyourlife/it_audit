package com.szkingdom.module.warnNotice.task;

import com.szkingdom.module.warnNotice.service.WarnNoticeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class WarnNoticeStatusTask {

    private final WarnNoticeService warnNoticeService;

    @Scheduled(cron = "${warn-notice.refresh-overdue-cron:0 10 1 * * ?}")
    public void refreshOverdueReceipts() {
        int updateCount = warnNoticeService.refreshOverdue();
        log.info("新版预警通报逾期状态维护完成，updateCount={}", updateCount);
    }
}
