package com.szkingdom.module.ledger.vo.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "台账公共检索下拉选项")
public class LedgerFilterOptionsVo {

    @Schema(description = "填报年度")
    private List<String> reportYears;

    @Schema(description = "所属证监局")
    private List<String> csrcRegionNames;

    @Schema(description = "机构类型")
    private List<String> orgTypes;
}
