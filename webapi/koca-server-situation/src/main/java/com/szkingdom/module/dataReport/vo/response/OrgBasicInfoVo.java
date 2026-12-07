package com.szkingdom.module.dataReport.vo.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Schema(description = "机构基本信息Vo对象")
public class OrgBasicInfoVo {

    @Schema(description = "机构代码")
    private String orgCode;

    @Schema(description = "机构名称")
    private String orgFullName;

    @Schema(description = "机构简称")
    private String orgShortName;


}