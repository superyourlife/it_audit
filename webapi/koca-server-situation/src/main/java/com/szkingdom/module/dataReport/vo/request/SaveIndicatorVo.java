package com.szkingdom.module.dataReport.vo.request;

import com.fasterxml.jackson.databind.JsonNode;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(name = "SaveIndicatorVo", description = "一级分类VO对象")
public class SaveIndicatorVo {

    @Schema(description = """
            一级分类代码，字典值：
            1010000 - 机构基本信息
            1020000 - 组织和人员
            1110000 - 分管领导和部门信息
            1030000 - 资金投入
            1040000 - 机房
            1050000 - 互联网资源信息
            1060000 - 重要信息系统
            1080000 - 网站
            1090000 - 人工智能模型
            1100000 - 重要及核心数据
            2010000 - 网络安全等级保护
            2020000 - 商用密码应用安全评估
            2030000 - 关基保护评估情况
            2040000 - 攻防演习情况
            2050000 - 风险与审计
            2060000 - 核心机构的重要信息系统的重大变更计划
            2090000 - 核心机构的重要信息系统的重大变更记录
            2080000 - 供应链安全
            3010000 - 其他
            """, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "请选择一级分类名称")
    private String categoryCode;

    @Schema(description = "一级分类名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String categoryName;

    @Schema(description = "当前一级分类下的指标数据，结构根据 categoryCode 不同而不同")
    private JsonNode data;

    @Schema(description = "报送年度，格式yyyy", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "请选择报送年度")
    private String reportYear;


}
