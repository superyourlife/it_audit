package com.szkingdom.module.ledger.vo.response;

import com.szkingdom.module.dataReport.dto.IndicatorDataDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "机构档案数据统计展示明细行")
public class InstitutionArchiveRowVo {

    @Schema(description = "页面编码")
    private String pageCode;

    @Schema(description = "机构代码")
    private String orgCode;

    @Schema(description = "机构名称")
    private String orgName;

    @Schema(description = "机构类型")
    private String orgType;

    @Schema(description = "所属证监局辖区名称")
    private String csrcRegionName;

    @Schema(description = "报送年度")
    private String reportYear;

    @Schema(description = "明细父级数据ID")
    private String parentId;

    @Schema(description = "指标数据")
    private List<IndicatorDataDTO> indicatorDataList;
}
