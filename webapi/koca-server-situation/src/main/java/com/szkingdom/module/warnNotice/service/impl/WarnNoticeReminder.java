package com.szkingdom.module.warnNotice.service.impl;

import com.szkingdom.module.warnNotice.dao.WarnNoticeDao;
import com.szkingdom.module.warnNotice.dto.WarnNoticeUrgeDto;
import com.szkingdom.module.warnNotice.model.NoticeForm;
import com.szkingdom.module.warnNotice.model.WarnNotice;
import com.szkingdom.module.warnNotice.vo.WarnNoticeReceiptVo;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

import static com.szkingdom.module.warnNotice.util.WarnNoticeRules.*;

/** 系统内提醒和人工催办。提醒按 (回执, 类型, 去重键) 唯一，多节点同时执行也不会重复。 */
@Service
@RequiredArgsConstructor
public class WarnNoticeReminder {

    private static final String ONCE = "ONCE";

    private final WarnNoticeDao dao;
    private final WarnNoticeAccess access;
    private final WarnNoticeFlow flow;

    /** 到时间的自动提醒，由证联网的定时任务调用。 */
    public int remindDue() {
        LocalDateTime now = dao.databaseTime();
        return remind(UNREAD_24H, now.minusHours(24), now) + remind(BEFORE_24H, now.plusHours(24), now) + remind(BEFORE_1H, now.plusHours(1), now);
    }

    private int remind(String type, LocalDateTime threshold, LocalDateTime now) {
        int count = 0;
        for (WarnNoticeReceiptVo r : dao.selectDueReminds(type, threshold, now)) if (insert(r, type, ONCE, now)) count++;
        return count;
    }

    /** 催办没有反馈的机构，不传机构表示全部。同一机构每天只生成一次，返回本次催办的机构数。 */
    public int urge(WarnNoticeUrgeDto request) {
        WarnNotice n = flow.require(request == null ? null : request.getNoticeId());
        access.requireManage(n);
        if (!PUBLISHED.equals(n.getNoticeStatus()) || !REQUIRED.equals(n.getFeedbackRequired())) throw NoticeForm.error("只能催办已发布且要求反馈的通报");
        List<WarnNoticeReceiptVo> receipts = dao.selectUrgeable(n.getNoticeId(), request.getReceiptIds());
        if (receipts.isEmpty()) throw NoticeForm.error("没有需要催办的机构");
        LocalDateTime now = dao.databaseTime();
        int count = 0;
        for (WarnNoticeReceiptVo r : receipts) {
            if (!insert(r, URGE, now.toLocalDate().toString(), now)) continue;
            dao.markUrged(r.getReceiptId(), now);
            count++;
        }
        if (count == 0) throw NoticeForm.error("所选机构今天已经催办过，每家机构每天最多催办一次");
        return count;
    }

    private boolean insert(WarnNoticeReceiptVo r, String type, String key, LocalDateTime now) {
        if (dao.countRemind(r.getReceiptId(), type, key) > 0) return false;
        try {
            return dao.insertRemind(WarnNoticeFeedbackFlow.uuid(), r.getNoticeId(), r.getReceiptId(), r.getOrgCode(), type, key, now) == 1;
        } catch (DuplicateKeyException e) {
            return false;
        }
    }
}
