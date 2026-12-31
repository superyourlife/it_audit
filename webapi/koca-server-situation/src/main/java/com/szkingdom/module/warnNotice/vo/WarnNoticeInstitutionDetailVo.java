package com.szkingdom.module.warnNotice.vo;

import com.szkingdom.module.warnNotice.model.WarnNotice;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/** 接收方（机构、证监局）通报详情 */
@Data
public class WarnNoticeInstitutionDetailVo {

    private WarnNotice notice;
    private String publisherName;
    /** 抄送查阅时为空。 */
    private WarnNoticeReceiptVo receipt;
    private List<WarnNoticeAttachmentVo> noticeAttachments = new ArrayList<>();
    private List<WarnNoticeAttachmentVo> feedbackAttachments = new ArrayList<>();
    private List<WarnNoticeEventVo> events = new ArrayList<>();
    /** 证监局可以转发给本辖区机构。 */
    private boolean forwardable;
    /** 本单位已转发的通报。 */
    private List<WarnNoticeListVo> forwards = new ArrayList<>();
}
