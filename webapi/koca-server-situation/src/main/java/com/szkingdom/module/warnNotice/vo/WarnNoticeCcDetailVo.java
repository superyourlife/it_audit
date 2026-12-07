package com.szkingdom.module.warnNotice.vo;

import com.szkingdom.module.warnNotice.model.WarnNotice;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class WarnNoticeCcDetailVo {

    private WarnNotice notice;
    private WarnNoticeCcListVo cc;
    private List<WarnNoticeAttachmentVo> noticeAttachments = new ArrayList<>();
}
