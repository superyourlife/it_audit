package com.szkingdom.module.ledger.vo.request;

import com.szkingdom.koca.core.protocol.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "机构资产台账分页查询")
public class InstitutionAssetLedgerPageRequest extends PageParam {

    @Schema(description = "报送年度，可选；不传时每家机构取最新已同步年度")
    private String reportYear;

    @Schema(description = "机构代码")
    private String orgCode;

    @Schema(description = "机构名称或机构代码")
    private String orgNameOrCode;

    @Schema(description = "所属证监局")
    private String csrcRegionName;

    @Schema(description = "机构基本信息表的机构类型，支持编码或ORG_TYPE字典名称")
    private String orgType;

    @Schema(description = "机构名称或科技子公司名称，按字面内容模糊匹配")
    private String keyword;

    @Schema(description = "最近更新时间起始日期（含），格式yyyy-MM-dd")
    private LocalDate updatedStart;

    @Schema(description = "最近更新时间结束日期（含当天），格式yyyy-MM-dd")
    private LocalDate updatedEnd;
}
