package com.szkingdom.module.ledger.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 台账查询访问范围。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LedgerAccessScope {

    private boolean regulatorBureau;

    /**
     * 证监局角色的标准辖区名称，例如：广州证监局。
     */
    private String regionName;
}
