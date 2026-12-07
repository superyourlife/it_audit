package com.szkingdom.module.dataReport.vo.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "监管端指标卡查询返回对象")
public class IndicatorCardVo {

    @Schema(description = "年度")
    private String year;

    @Schema(description = "本年度通知机构数")
    private Integer currentYearNotifiedOrgCount = 0;

    @Schema(description = "已提交机构数")
    private Integer submittedOrgCount = 0;

    @Schema(description = "待审核更新数")
    private Integer pendingReviewUpdateCount = 0;

    @Schema(description = "已延期机构数")
    private Integer overdueUnsubmittedOrgCount = 0;

    @Schema(description = "已通过数")
    private Integer passOrgCount = 0;

    @Schema(description = "待提交数")
    private Integer nonSubmittedCount = 0;
}
