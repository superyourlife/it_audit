package com.szkingdom.module.dataReport.vo.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "机构提交审核的参数")
public class OrgSubmitVo {


    @Schema(description = "通知id")
    @NotBlank(message = "通知id参数不能为空")
    private String noticeId;


    @Schema(description = "版本号，有就传")
    private String version;
}