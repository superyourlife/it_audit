package com.szkingdom.module.operationStatistics.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class OperationStatisticsVo {
    @Schema(description = "登录记录数，包含失败登录")
    private long loginCount;
    @Schema(description = "有审计记录的去重用户数")
    private long visitorCount;
    @Schema(description = "有效会话平均时长，单位分钟，保留两位小数")
    private BigDecimal averageVisitMinutes = new BigDecimal("0.00");
    @Schema(description = "接收的通报数量，按通知ID去重并按类型分类")
    private List<NoticeTypeCount> warningNoticeCounts;
    @Schema(description = "下载记录条数，重复下载重复计数")
    private long fileInteractionCount;
    @Schema(description = "查询时现存账号总数，包含停用和锁定账号，不限创建时间")
    private long accountCount;
    @Schema(description = "统计期内新增账号数")
    private long newAccountCount;

    @Data
    public static class NoticeTypeCount {
        private String noticeType;
        private String noticeTypeName;
        private long count;
    }
}
