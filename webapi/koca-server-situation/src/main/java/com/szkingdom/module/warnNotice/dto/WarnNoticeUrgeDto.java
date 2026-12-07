package com.szkingdom.module.warnNotice.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class WarnNoticeUrgeDto {

    private String noticeId;
    private List<String> receiptIds = new ArrayList<>();
}
