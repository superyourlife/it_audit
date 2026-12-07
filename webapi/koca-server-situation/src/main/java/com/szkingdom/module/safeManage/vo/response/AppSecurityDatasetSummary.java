package com.szkingdom.module.safeManage.vo.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AppSecurityDatasetSummary {
    private String dataset;
    private Long total;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastImportAt;
}
