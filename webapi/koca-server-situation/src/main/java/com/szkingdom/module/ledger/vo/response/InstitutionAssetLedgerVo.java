package com.szkingdom.module.ledger.vo.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "机构资产台账响应")
public class InstitutionAssetLedgerVo {

    @Schema(description = "指定查询年度或最新KV数据年度；未指定年度且无KV数据时为空")
    private String reportYear;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "最近更新时间，已同步机构资产指标的最近更新或创建时间")
    private LocalDateTime updateTime;

    @Schema(description = "机构代码")
    private String orgCode;

    @Schema(description = "机构基本信息表中的机构全称，全称为空时使用机构简称")
    private String orgName;

    @Schema(description = "机构基本信息表中的所属证监局")
    private String csrcRegionName;

    @Schema(description = "机构基本信息表org_type对应的ORG_TYPE字典名称，字典缺失时返回类型编码")
    private String orgType;

    @Schema(description = "科技子公司名称")
    private String subsidiaryName;

    @Schema(description = "信息技术治理委员会总人数")
    private String itGovernanceCommitteeTotal;

    @Schema(description = "分管信息技术的公司领导姓名")
    private String itLeaderName;

    @Schema(description = "分管信息技术的公司领导工作电话")
    private String itLeaderPhone;

    @Schema(description = "信息科技人员总数，1020102信息科技正式员工数量，单位人")
    private Integer itStaffTotal;

    @Schema(description = "年度信息技术投入，1030101，单位万元")
    private BigDecimal annualItInvestment;

    @Schema(description = "云平台数，按1120201非空云名称记录计数")
    private Integer cloudPlatformCount;

    @Schema(description = "信息科技部门数")
    private Integer itDepartmentCount;

    @Schema(description = "IT人员占比")
    private BigDecimal itStaffRatio;

    @Schema(description = "信息技术投入占比")
    private BigDecimal itInvestmentRatio;

    @Schema(description = "机房数")
    private Integer machineRoomCount;

    @Schema(description = "重要信息系统数")
    private Integer importantSystemCount;

    @Schema(description = "门户网站网址")
    private String websiteUrl;

    @Schema(description = "人工智能模型数")
    private Integer aiModelCount;

    @Schema(description = "重要及核心数据总量")
    private BigDecimal importantCoreDataTotal;
}
