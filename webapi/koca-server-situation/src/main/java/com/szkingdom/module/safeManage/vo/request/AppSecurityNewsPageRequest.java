package com.szkingdom.module.safeManage.vo.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.szkingdom.koca.core.protocol.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
public class AppSecurityNewsPageRequest extends PageParam {
    @Schema(description = "标题关键词")
    private String title;

    @Schema(description = "资讯类型")
    private String type;

    @Schema(description = "发布日期开始（含当天）")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateFrom;

    @Schema(description = "发布日期结束（含当天）")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateTo;
}
