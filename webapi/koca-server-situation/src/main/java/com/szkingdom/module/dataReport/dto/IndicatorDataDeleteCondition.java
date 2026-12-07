package com.szkingdom.module.dataReport.dto;

import lombok.Data;

import java.util.List;

@Data
public class IndicatorDataDeleteCondition {

    /**
     * 机构编码
     */
    private String orgCode;

    /**
     * 报告年份
     */
    private String reportYear;

    /**
     * 指标编码前缀，例如：["101", "102", "106"]
     */
    private List<String> indicatorCodePrefixes;
}