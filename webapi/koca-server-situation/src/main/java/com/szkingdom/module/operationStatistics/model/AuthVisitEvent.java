package com.szkingdom.module.operationStatistics.model;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AuthVisitEvent {
    private String userNo;
    private String apiCode;
    private LocalDateTime operateDate;
}
