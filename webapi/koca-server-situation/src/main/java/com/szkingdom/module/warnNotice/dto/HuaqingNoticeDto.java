package com.szkingdom.module.warnNotice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 华清推送的预警信息 */
@Data
public class HuaqingNoticeDto {

    @Schema(description = "通报标题，不超过 200 字")
    private String title;
    @Schema(description = "通报类型名称，如“日常网络安全风险”")
    private String noticeType;
    @Schema(description = "通报正文，末尾的“涉及机构：”后写机构全称，用中文逗号隔开")
    private String content;
}
