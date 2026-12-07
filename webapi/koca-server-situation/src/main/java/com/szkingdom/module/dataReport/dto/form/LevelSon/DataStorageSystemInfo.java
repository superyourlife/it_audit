package com.szkingdom.module.dataReport.dto.form.LevelSon;

import com.szkingdom.module.dataReport.annotation.IndicatorCode;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 数据存储系统信息
 */
@Data
@Schema(description = "数据存储系统信息")
public class DataStorageSystemInfo {

    /** 数据主要存储的应用系统名称 */
    @IndicatorCode("1100201")
    @Schema(description = "数据主要存储的应用系统名称")
    private String systemName;

    /** 该系统的等保定级 */
    @IndicatorCode("1100202")
    @Schema(description = "该系统的等保定级")
    private String protectionLevel;
}
