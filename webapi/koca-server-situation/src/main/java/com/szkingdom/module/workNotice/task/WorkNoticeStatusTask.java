package com.szkingdom.module.workNotice.task;

import com.szkingdom.module.workNotice.service.WorkNoticeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 数据填报通知状态定时任务。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkNoticeStatusTask {

    private final WorkNoticeService workNoticeService;

    /**
     * 每天检查已超过截止时间的通知，将已下发状态更新为已截止。
     */
    @Scheduled(cron = "${work-notice.close-expired-cron:0 0 1 * * ?}")
    public void closeExpiredNotices() {
        LocalDateTime now = LocalDateTime.now();
        int updateCount = workNoticeService.closeExpiredNotices(now);
        log.info("数据填报通知截止状态检查完成，executeTime={}, updateCount={}", now, updateCount);
        int updateAuditStatusCount = workNoticeService.updateAuditStatus(now);
        log.info("数据填报通知已延期的审批状态检查完成，executeTime={}, updateCount={}", now, updateAuditStatusCount);
    }
}
