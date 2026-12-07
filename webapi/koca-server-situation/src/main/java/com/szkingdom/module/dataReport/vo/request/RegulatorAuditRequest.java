package com.szkingdom.module.dataReport.vo.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

@Data
@Schema(description = "监管端审核参数")
public class RegulatorAuditRequest {

    @Valid
    @NotEmpty(message = "审核对象不能为空")
    @Schema(
            description = "审核对象",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private List<RegulatorAuditOrgRequest> auditList;

    @NotBlank(message = "审核状态不能为空")
    @Pattern(regexp = "REJECT|PASS", message = "审核状态只能为REJECT或PASS")
    @Schema(
            description = "审核状态：REJECT-已退回，PASS-已通过",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String auditStatus;

    @Size(max = 500, message = "审批意见不能超过500个字符")
    @Schema(description = "审批意见")
    private String opinion;

    @Schema(description = "当前登录用户的ID，后端处理")
    private String userId;

    @JsonIgnore
    @Schema(hidden = true)
    @AssertTrue(message = "退回时审批意见不能为空")
    public boolean isOpinionRequiredWhenReject() {
        return !"REJECT".equals(auditStatus) || StringUtils.isNotBlank(opinion);
    }
}
