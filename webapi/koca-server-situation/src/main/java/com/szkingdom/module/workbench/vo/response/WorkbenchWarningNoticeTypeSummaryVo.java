/*
 * <p>文件名称: WorkbenchWarningNoticeTypeSummaryVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台 1.0</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.module.workbench.vo.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 工作台通报预警类型统计响应。
 */
@Data
@Schema(description = "工作台通报预警类型统计")
public class WorkbenchWarningNoticeTypeSummaryVo {

    /**
     * 通报类型编码。
     */
    @Schema(description = "通报类型编码", example = "NETWORK_RISK")
    private String noticeType;

    /**
     * 通报类型名称。
     */
    @Schema(description = "通报类型名称", example = "网络安全风险")
    private String noticeTypeName;

    /**
     * 已发布通报数量。
     */
    @Schema(description = "已发布通报数量", example = "38")
    private Long noticeCount;
}
