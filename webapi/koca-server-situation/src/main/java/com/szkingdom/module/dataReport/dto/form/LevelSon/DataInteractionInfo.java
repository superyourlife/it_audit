package com.szkingdom.module.dataReport.dto.form.LevelSon;

import com.szkingdom.module.dataReport.annotation.IndicatorCode;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 与其他数据处理者的交互明细。 */
@Data
@Schema(description = "与其他数据处理者的交互明细")
public class DataInteractionInfo {

    public static final String NO_INTERACTION = "无交互";

    @IndicatorCode("1100205")
    @Schema(description = "与其他数据处理者的交互情况")
    private String interaction;

    @IndicatorCode("1100206")
    @Schema(description = "其他数据处理者")
    private String otherDataProcessor;
}
