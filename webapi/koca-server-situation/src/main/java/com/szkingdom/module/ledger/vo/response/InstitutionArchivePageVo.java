package com.szkingdom.module.ledger.vo.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "机构档案可展示页面指标")
public class InstitutionArchivePageVo {

    @Schema(description = "页面编码")
    private String pageCode;

    @Schema(description = "页面名称")
    private String pageName;

    @Schema(description = "指标层级")
    private String indicatorLevel;

    @Schema(description = "父级指标编码")
    private String parentCode;

    @Schema(description = "排序号")
    private Integer sortNo;
}
