package com.szkingdom.module.dataReport.vo.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "字典项信息")
public class DictItemInfo {

    @Schema(description = "字典编码")
    private String dictCode;

    @Schema(description = "字典名称")
    private String dictName;

    @Schema(description = "条目代码")
    private String itemCode;

    @Schema(description = "条目名称")
    private String itemName;

    @Schema(description = "条目排序")
    private Integer ord;

    @Schema(description = "父级条目代码")
    private String parentItemCode;

    @Schema(description = "父级条目名称")
    private String parentItemName;
}
