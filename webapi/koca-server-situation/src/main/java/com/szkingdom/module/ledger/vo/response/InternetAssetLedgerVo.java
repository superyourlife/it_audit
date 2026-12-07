package com.szkingdom.module.ledger.vo.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "机构互联网资产台账响应")
public class InternetAssetLedgerVo {

    @Schema(description = "当前KV资源记录标识，字符串避免大整数精度丢失；无资源的机构行为空")
    private String recordId;

    @Schema(description = "当前年度内互联网资源的KV父记录ID，不作为跨版本稳定标识")
    private String parentId;

    @Schema(description = "机构代码")
    private String orgCode;

    @Schema(description = "报送年度")
    private String reportYear;

    @Schema(description = "机构基本信息表中的机构全称，全称为空时使用机构简称")
    private String orgName;

    @Schema(description = "机构基本信息表中的所属证监局")
    private String csrcRegionName;

    @Schema(description = "机构基本信息表org_type对应的ORG_TYPE字典名称，字典缺失时返回编码")
    private String orgType;

    @Schema(description = "本条互联网资源的出口地址")
    private String internetAddressSegment;

    @Schema(description = "互联网主域名")
    private String internetDomain;
}
