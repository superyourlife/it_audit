package com.szkingdom.module.dataReport.vo.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "填报方式查询参数")
public class ReportModelQuery {


    @Schema(description = "机构代码集合，没有就不传")
    private List<String> orgCodeList;


    @Schema(description = "报送版本号")
    private String reportVersion;

    @Schema(description = "机构代码，没有就不传")
    private String orgCode;
}
