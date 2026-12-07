package com.szkingdom.module.ledger.vo.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "机构档案三级指标及筛选项")
public class InstitutionArchiveIndicatorResultVo {

    @Schema(description = "当前页面的三级指标，包含三个机构公共字段")
    private List<InstitutionArchiveIndicatorVo> indicators;

    @Schema(description = "当前页面可用的筛选项，包含三个机构公共字段和页面专属筛选项")
    private List<InstitutionArchiveFilterItemVo> filterItems;
}
