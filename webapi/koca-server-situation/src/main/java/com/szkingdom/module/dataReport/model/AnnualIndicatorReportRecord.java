package com.szkingdom.module.dataReport.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author wenyiwu
 * @description: 年度指标报送记录表
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class AnnualIndicatorReportRecord {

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

    /** 机构基本信息，表单代码：1010000 */
    @Schema(description = "机构基本信息")
    private String orgInfo;

    /** 人员投入，表单代码：1020100 */
    @Schema(description = "人员投入")
    private String staffInput;

    /**
     * 信息技术治理委员会或类似机构，表单代码：1020200
     */
    @Schema(description = "信息技术治理委员会或类似机构")
    private String itGovCommittee;

    /** 资金投入，表单代码：1030000 */
    @Schema(description = "资金投入")
    private String fundInvest;

    /** 机房，表单代码：1120100 */
    @Schema(description = "机房")
    private String machineRoom;

    /** 云平台，表单代码：1120200 */
    @Schema(description = "云平台")
    private String cloudPlatform;

    /** 网络设备，表单代码：1120400 */
    @Schema(description = "网络设备")
    private String networkDevice;

    /** 网络安全防护，表单代码：1120500 */
    @Schema(description = "网络安全防护")
    private String networkSecurity;

    /** 网络安全等级保护，表单代码：2010100 */
    @Schema(description = "网络安全等级保护")
    private String levelProtect;

    /** 商用密码应用安全评估，表单代码：2010200 */
    @Schema(description = "商用密码应用安全评估")
    private String cryptoAssess;

    /** 关基保护评估情况，表单代码：2010300 */
    @Schema(description = "关基保护评估情况")
    private String ciiProtect;

    /** 攻防演习情况，表单代码：2010400 */
    @Schema(description = "攻防演习情况")
    private String attackDefense;

    /** 信息技术审计，表单代码：2010500 */
    @Schema(description = "信息技术审计")
    private String riskAudit;

    /** 重要信息系统，表单代码：1060000 */
    @Schema(description = "重要信息系统")
    private String importantSystem;

    /** 生成式人工智能（大语言模型），表单代码：1090000 */
    @Schema(description = "人工智能模型")
    private String aiModel;

    /** 重要及核心数据，表单代码：1100000 */
    @Schema(description = "重要及核心数据")
    private String importantData;

    /** 核心机构的重要信息系统的重大变更计划，表单代码：2020100 */
    @Schema(description = "核心机构的重要信息系统的重大变更计划")
    private String systemChangePlan;

    /** 其他，表单代码：3010000 */
    @Schema(description = "其他")
    private String other;

    /**
     * 审批状态：NON_SUBMITTED-未提交，SUBMITTED-已提交（待审核），
     * REJECT-已驳回，PASS-已通过，SEALED-已封版，OVERDUE-已延期
     */
    @Schema(description = "审批状态")
    private String auditStatus;

    @Schema(description = "审批意见")
    private String auditOption;

    @Schema(description = "实时更新表单的版本号")
    private String realTimeVersion;


    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}
