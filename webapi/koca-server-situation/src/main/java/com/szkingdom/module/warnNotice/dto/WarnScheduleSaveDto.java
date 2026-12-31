package com.szkingdom.module.warnNotice.dto;

import lombok.Data;

/** 修改定时任务 */
@Data
public class WarnScheduleSaveDto {

    private String scheduleId;
    private WarnNoticeSendDto notice;
}
