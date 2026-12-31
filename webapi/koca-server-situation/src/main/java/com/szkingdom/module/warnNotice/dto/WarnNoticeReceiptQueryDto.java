package com.szkingdom.module.warnNotice.dto;

import com.szkingdom.koca.core.protocol.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 机构反馈记录查询 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WarnNoticeReceiptQueryDto extends PageParam {

    private String noticeId;
    private String orgName;
    private String readStatus;
    private String feedbackStatus;
    @Schema(description = "证监局、会管单位、证券公司、基金公司、期货公司")
    private String orgType;
}
