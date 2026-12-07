package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import com.szkingdom.koca.core.protocol.page.PageParam;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/** 模型版本分页查询入参。 */
@Data
public class TechRiskModelVersionQueryVo extends PageParam {
    @NotBlank(message = "模型主键不能为空")
    private String modelId;
    private String versionNo;
    private String versionName;
}
