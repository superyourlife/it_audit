package com.szkingdom.module.ledger.vo.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "机构档案值指标元数据（普通三级字段及直接承载值的二级指标）")
public class InstitutionArchiveIndicatorVo {

    @Schema(description = "指标编码")
    private String indicatorCode;

    @Schema(description = "指标名称")
    private String indicatorName;

    @Schema(description = "指标层级")
    private String indicatorLevel;

    @Schema(description = "父级指标编码")
    private String parentCode;

    @Schema(description = "排序号")
    private Integer sortNo;
}
