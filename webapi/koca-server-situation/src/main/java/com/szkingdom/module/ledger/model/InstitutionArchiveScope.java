package com.szkingdom.module.ledger.model;

import lombok.Data;

import java.util.List;

@Data
public class InstitutionArchiveScope {

    private String pageCode;
    private List<String> indicatorPrefixes;
    private List<String> excludedIndicatorPrefixes;
    private List<String> includedIndicatorCodes;
    private List<String> indicatorCodes;
    private String regionName;
}
