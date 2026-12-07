package com.szkingdom.module.ledger.vo.request;

import com.szkingdom.koca.core.protocol.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "机构互联网资产台账分页查询")
public class InternetAssetLedgerPageRequest extends PageParam {

    @Schema(description = "报送年度")
    private String reportYear;

    @Schema(description = "报送期间")
    private String reportPeriod;

    @Schema(description = "机构代码")
    private String orgCode;

    @Schema(description = "机构名称或机构代码")
    private String orgNameOrCode;

    @Schema(description = "所属证监局")
    private String csrcRegionName;

    @Schema(description = "机构基本信息表的机构类型，支持编码或ORG_TYPE字典名称")
    private String orgType;

    @Schema(description = "关键词，匹配互联网出口地址或互联网主域名")
    private String keyword;
}
