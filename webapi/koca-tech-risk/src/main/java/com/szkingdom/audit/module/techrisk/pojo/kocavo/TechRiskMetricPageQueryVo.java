package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import com.szkingdom.koca.core.protocol.page.PageParam;
import java.util.List;

/** 分页查询科技风险指标入参。 */
@ApiModel("科技风险指标分页查询入参")
@Data
public class TechRiskMetricPageQueryVo extends PageParam implements TechRiskMetricQuery {
    private String domainId;
    private String typeId;
    private List<String> typeIds;
    private String keyword;
    @Pattern(regexp = "[01]", message = "状态只能是0或1") private String state;
    @Pattern(regexp = "PENDING|NORMAL", message = "验证状态不合法") private String verifyStatus;
    @Min(value = 1, message = "指标用途查询条件不合法")
    @Max(value = 2, message = "指标用途查询条件不合法")
    @ApiModelProperty("用途能力位：1参与评分、2参与统计")
    private Integer usageMask;
}
