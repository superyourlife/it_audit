package com.szkingdom.module.dataReport.vo.request;

import com.szkingdom.koca.core.protocol.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "监管端列表分页查询参数")
public class RegulatorReportListQuery extends PageParam {

    @Schema(description = "通知任务名称")
    private String noticeId;

    @Schema(description = "版本类型-检索实时更新用")
    private String versionType;

    @Schema(description = "报送年度")
    private String reportYear;

    @Schema(description = "机构名称或机构代码")
    private String orgNameOrCode;

    @Schema(description = "机构类型")
    private String orgType;

    @Schema(description = "所属证监局")
    private String csrcRegionName;

    @Schema(description = "报送状态：NON_SUBMITTED-未提交，SUBMITTED-已提交，REJECT-已退回，PASS-已通过，SEALED-已封版，OVERDUE-已延期")
    private String auditStatus;

    @Schema(description = "登录用户的辖区，后端处理")
    private String idIssAgcy;
}
