package com.szkingdom.module.dataReport.vo.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(name = "ReportFormVo", description = "表单信息")
public class ReportFormVo {

    @Schema(description = "表单代码")
    private String categoryCode;


    @Schema(description = "表单名称")
    private String categoryName;


    /**
     * Y-只读，N-可编辑
     */
    @Schema(description = "是否只读，Y-只读，N-可编辑")
    private String onlyRead = "Y";


    /**
     * Y-展示，N-隐藏
     */
    @Schema(description = "是否展示，Y-展示，N-隐藏")
    private String isShow = "N";


}
