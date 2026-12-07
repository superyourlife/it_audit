package com.szkingdom.module.dataReport.vo.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class IndicatorQueryVo {

    @Schema(description = "指标代码")
    private String indicatorCode;

    @Schema(description = "指标名称")
    private String indicatorName;

    @Schema(description = "父级编码，按目录关系分组，不按编码前缀推断")
    private String parentCode;

    @Schema(description = "指标层级")
    private String indicatorLevel;

    @Schema(description = "更新频率（定期、变更、混合）")
    private String updateFrequency;

    @Schema(description = "目录排序号")
    private Integer sortNo;

    // 按完整目录判断，不能将频率筛选后没有孩子的分组当成独立表单。
    @Schema(description = "是否存在二级子节点；供一级节点判断是否是无二级独立表单，不受频率筛选影响")
    private Boolean hasChildren;
}
