package com.szkingdom.module.ledger.model;

import lombok.Data;

@Data
public class InstitutionArchiveGroupKey {

    private String orgCode;
    private String reportYear;
    private String parentId;
    private Long minId;
}
