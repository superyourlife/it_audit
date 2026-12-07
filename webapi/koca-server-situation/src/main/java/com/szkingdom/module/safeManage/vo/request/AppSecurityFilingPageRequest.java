package com.szkingdom.module.safeManage.vo.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.szkingdom.koca.core.protocol.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
public class AppSecurityFilingPageRequest extends PageParam {
    @Schema(description = "App 名称关键词")
    private String appName;

    @Schema(description = "机构名称关键词")
    private String org;

    @Schema(description = "统一社会信用代码关键词")
    private String unifiedSocialCreditCode;

    @Schema(description = "机构类型：证券、基金、期货、会管单位")
    private String orgType;

    @Schema(description = "所属证监局关键词")
    private String bureau;

    @Schema(description = "平台类型")
    private String platform;

    @Schema(description = "是否通过认证")
    private String certified;
}
