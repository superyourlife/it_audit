package com.szkingdom.module.warnNotice.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class NoticeFormAction {
    private String receiptId, decision, opinion;
    private Integer revision;
    private List<Map<String,Object>> rows;
}
