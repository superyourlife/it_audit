package com.szkingdom.module.dataReport.vo.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "审批意见Vo对象")
public class AuditVo {

    @Schema(description = "审批状态状态：REJECT-已退回")
    private String auditStatus;

    @Schema(description = "审批意见")
    private String opinion;


}