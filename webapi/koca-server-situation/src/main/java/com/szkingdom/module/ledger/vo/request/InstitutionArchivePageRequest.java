package com.szkingdom.module.ledger.vo.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.szkingdom.koca.core.protocol.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "机构档案数据统计展示查询参数")
public class InstitutionArchivePageRequest extends PageParam {

    @Schema(description = "沿用旧版展示页面编码，例如1010000、1040000；服务端映射到新版指标")
    private String pageCode;

    @Schema(description = "页签编码，不传中文名称；重大变更支持PLAN/RECORD，供应链支持约定页签编码")
    private String tabCode;

    @Schema(description = "新版指标前缀，例如20201%；仅允许当前旧版展示页面对应的白名单范围")
    private String indicatorPrefix;

    @Schema(description = "筛选条件")
    private List<InstitutionArchiveFilterCondition> filterConditions;

    @Schema(description = "筛选下拉值查询的指标编码，仅用于filter-options接口")
    private String filterIndicatorCode;

    @JsonIgnore
    private List<String> indicatorPrefixes;

    @JsonIgnore
    private List<String> excludedIndicatorPrefixes;

    @JsonIgnore
    private List<String> includedIndicatorCodes;

    /**
     * 后台根据页面指标元数据解析出的最终三级指标编码。
     * 不接受前端传入，避免分页分组范围和动态列范围不一致。
     */
    @JsonIgnore
    private List<String> indicatorCodes;

    /**
     * 当前请求固定使用的最新报送年度。
     * 不接受前端传入，保证分组分页和明细回查使用同一年度。
     */
    @JsonIgnore
    private String reportYear;

    @JsonIgnore
    private String accessRegionName;
}
