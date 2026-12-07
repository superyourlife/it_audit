package com.szkingdom.module.dataReport.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;


/**
 * @description: 实时指标报送记录表
 * @author wenyiwu
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class RealtimeIndicatorReportRecord {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "报送年度")
    private String reportYear;

    @Schema(description = "机构代码")
    private String orgCode;

    @Schema(description = "版本号")
    private String reportVersion;

    @Schema(description = "通知id")
    private String noticeId;

    @Schema(description = "标题")
    private String title;

    /** 机构基本信息，表单代码：1010000 */
    @Schema(description = "机构基本信息")
    private String orgInfo;

    /** 分管信息技术的公司领导，表单代码：1020300 */
    @Schema(description = "分管信息技术的公司领导")
    private String itExecutive;

    /** 信息科技部门信息，表单代码：1020400 */
    @Schema(description = "信息科技部门信息")
    private String itDeptInfo;


    /** 互联网资源信息，表单代码：1120300 */
    @Schema(description = "互联网资源信息")
    private String internetRes;

    /** 门户网站，表单代码：1080000 */
    @Schema(description = "门户网站")
    private String website;

    /** 重大变更记录，表单代码：2020200 */
    @Schema(description = "重大变更记录")
    private String systemChange;

    /**
     * 审批状态：NON_SUBMITTED-未提交，SUBMITTED-已提交（待审核），
     * REJECT-已驳回，PASS-已通过，SEALED-已封版，OVERDUE-已延期
     */
    @Schema(description = "审批状态")
    private String auditStatus;

    @Schema(description = "审批意见")
    private String auditOption;

    /**
     * 年度更新表单的版本号：
     * 表单代码，版本号
     *  List<AnnualReportVersion> annualReportVersionList
     */
    @Schema(description = "年度更新表单的版本号")
    private String annualVersion;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}
