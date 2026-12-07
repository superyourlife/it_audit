package com.szkingdom.module.ledger.vo.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "机构档案筛选下拉值")
public class InstitutionArchiveFilterOptionVo {

    @Schema(description = "筛选指标编码")
    private String indicatorCode;

    @Schema(description = "指标值")
    private String indicatorValue;

    @Schema(description = "备注，后台原样返回，不参与去重")
    private String remark;
}
