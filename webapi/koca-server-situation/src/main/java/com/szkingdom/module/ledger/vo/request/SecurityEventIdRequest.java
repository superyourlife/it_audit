package com.szkingdom.module.ledger.vo.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "信息安全事件ID请求")
public class SecurityEventIdRequest {

    @Schema(description = "单条记录ID")
    private String id;

    @Schema(description = "批量记录ID")
    private List<String> ids;
}
