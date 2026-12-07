package com.szkingdom.module.ledger.vo.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "机构档案筛选条件")
public class InstitutionArchiveFilterCondition {

    @Schema(description = "筛选指标编码")
    private String indicatorCode;

    @Schema(description = "筛选值，文本条件按关键词匹配，下拉条件按精确值匹配")
    private String indicatorValue;

    @JsonIgnore
    private String matchType;

    @JsonIgnore
    private boolean orgLevel;
}
