package com.szkingdom.module.warningnotice.vo.request;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class UrgeRequest {

    private String noticeId;
    private List<String> receiptIds = new ArrayList<>();
    private String urgeContent;
}
