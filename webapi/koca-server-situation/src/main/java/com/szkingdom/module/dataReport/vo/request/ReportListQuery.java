package com.szkingdom.module.dataReport.vo.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.szkingdom.koca.core.protocol.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "历史更新记录分页查询参数")
public class ReportListQuery extends PageParam {

    @Schema(description = "报送年度")
    private String reportYear;

    @Schema(description = "任务类型：REALTIME-主动报送，NOTICE-年度报送；不传或空值查询全部")
    private String versionType;

    @Schema(description = "报送年度集合")
    private List<Integer> reportYearList;

    @Schema(description = "审核状态：NON_SUBMITTED-未提交，SUBMITTED-已提交，REJECT-已退回，PASS-已通过，SEALED -已封版")
    private String auditStatus;

    @Schema(description = "开始时间，格式：yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @Schema(description = "结束时间，格式：yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    @Schema(description = "登录用户的机构代码，后端处理")
    private String orgCode;

    @Schema(description = "version name")
    private String versionName;

    @Schema(description = "update content keyword")
    private String keyword;


}
