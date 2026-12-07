package com.szkingdom.module.dataReport.dto.orgAsset;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "字典层级")
public class DictionaryLevel {

    @Schema(description = "条目名称")
    private String itemName;

    @Schema(description = "父级条目名称")
    private String parentItemName;
}
