package com.szkingdom.module.warnNotice.vo;

import com.szkingdom.module.warnNotice.model.WarnNotice;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/** 监管端通报详情 */
@Data
public class WarnNoticeDetailVo {

    private WarnNotice notice;
    /** 当前账号是否属于下发单位。 */
    private boolean manageable;
    /** 当前账号能否执行科技司审核。 */
    private boolean auditable;
    private boolean reissuable;
    private String publisherName;
    private WarnNoticeListVo progress;
    private List<WarnNoticeAttachmentVo> noticeAttachments = new ArrayList<>();
    private List<WarnNoticeAuditVo> audits = new ArrayList<>();
    private List<WarnNoticeCcVo> ccs = new ArrayList<>();
    /** 首次下发的通报；再次下发、转发的后续通报。 */
    private WarnNoticeListVo source;
    private List<WarnNoticeListVo> children = new ArrayList<>();
}
