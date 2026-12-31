package com.szkingdom.module.warnNotice.vo;

import com.szkingdom.module.warnNotice.model.WarnNotice;
import com.szkingdom.module.warnNotice.model.WarnSchedule;
import lombok.Data;

import java.util.List;

/** 定时任务详情。 */
@Data
public class WarnScheduleDetailVo {

    private WarnSchedule schedule;
    private String publisherName;
    /** 每次下发的通报内容。 */
    private WarnNotice notice;
    private List<WarnNoticeAttachmentVo> attachments;
    /** 已生成的通报。 */
    private List<WarnNoticeListVo> runs;
}
