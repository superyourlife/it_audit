package com.szkingdom.module.ledger.vo.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "机构档案可检索指标")
public class InstitutionArchiveFilterItemVo {

    @Schema(description = "筛选指标编码")
    private String indicatorCode;

    @Schema(description = "筛选指标名称")
    private String indicatorName;

    @Schema(description = "控件类型：INPUT关键词输入，SELECT下拉选择")
    private String controlType;

    @Schema(description = "匹配方式：LIKE模糊匹配，EQUAL精准匹配")
    private String matchType;
}
