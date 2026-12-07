/*
 * <p>文件名称: SecurityOrgInstanceTreeTest.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.handler.metric.securityorg;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** 填报实例树测试，数据形态取自11-10第二版KV仿真数据（开发注意事项§6.3）。 */
class SecurityOrgInstanceTreeTest {

    /** 子实例必须通过关联行归属到系统，不能按编号推算（演练编号全机构连续）。 */
    @Test
    void attachesChildInstancesThroughLinkRowsNotNumbering() {
        List<TechRiskSecurityOrgDao.IndicatorValueRow> rows = new ArrayList<>();
        rows.add(row("ORG1", "106000001", "1060101", "交易平台"));
        rows.add(row("ORG1", "106000002", "1060101", "登记平台"));
        // 演练子实例字段先于关联行出现，验证与行顺序无关。
        rows.add(row("ORG1", "106080003", "1060801", "2026-06"));
        rows.add(row("ORG1", "106000002", "106080003", null));
        rows.add(row("ORG1", "106000001", "106080001", null));
        rows.add(row("ORG1", "106000001", "106080002", null));
        rows.add(row("ORG1", "106080001", "1060801", "2026-04"));
        rows.add(row("ORG1", "106080002", "1060801", "2026-09"));

        SecurityOrgInstanceTree tree = SecurityOrgInstanceTree.of("ORG1", rows);

        List<SecurityOrgInstanceTree.Instance> systems = tree.instances("1060000");
        assertEquals(List.of("106000001", "106000002"), ids(systems));
        assertEquals(List.of("106080001", "106080002"), ids(systems.get(0).children("1060800")));
        assertEquals(List.of("106080003"), ids(systems.get(1).children("1060800")));
        assertEquals("2026-06", systems.get(1).children("1060800").get(0).value("1060801"));
        assertSame(systems.get(1), tree.instance("106080003").getParent());
    }

    /** 产品名称和是否国产在同一个产品子实例里一一配对（决策F）。 */
    @Test
    void pairsProductNameWithDomesticFlagInsideSubInstance() {
        List<TechRiskSecurityOrgDao.IndicatorValueRow> rows = List.of(
            row("ORG1", "106000001", "106040301", null),
            row("ORG1", "106040301", "1060403", "达梦数据库管理系统"),
            row("ORG1", "106040301", "1060412", "是"),
            row("ORG1", "106000002", "106040302", null),
            row("ORG1", "106040302", "1060403", "Oracle Database"),
            row("ORG1", "106040302", "1060412", "否"));

        SecurityOrgInstanceTree tree = SecurityOrgInstanceTree.of("ORG1", rows);

        Map<String, String> domesticByProduct = tree.instances("1060000").stream()
            .flatMap(system -> system.children("1060403").stream())
            .collect(Collectors.toMap(db -> db.value("1060403"), db -> db.value("1060412")));
        assertEquals(Map.of("达梦数据库管理系统", "是", "Oracle Database", "否"), domesticByProduct);
    }

    /** 机构级字段挂在根实例；同一字段重复时保留先出现的行（DAO按ID倒序即最新值）。 */
    @Test
    void keepsOrgLevelFieldsOnRootAndFirstValueWins() {
        List<TechRiskSecurityOrgDao.IndicatorValueRow> rows = List.of(
            row("ORG1", null, "1030101", "12683.47"),
            row("ORG1", null, "1030101", "999"),
            row("ORG1", "2010100", "2010101", "是"));

        SecurityOrgInstanceTree tree = SecurityOrgInstanceTree.of("ORG1", rows);

        assertEquals("12683.47", tree.root().value("1030101"));
        assertEquals("是", tree.instance("2010100").value("2010101"));
        assertNull(tree.root().value("1030102"));
    }

    /** 不同机构互不干扰；没有数据的机构得到空树。 */
    @Test
    void separatesOrganizations() {
        List<TechRiskSecurityOrgDao.IndicatorValueRow> rows = List.of(
            row("ORG1", "106000001", "1060101", "A系统"),
            row("ORG2", "106000001", "1060101", "B系统"));

        Map<String, SecurityOrgInstanceTree> trees = SecurityOrgInstanceTree.build(rows);

        assertEquals("A系统", trees.get("ORG1").instance("106000001").value("1060101"));
        assertEquals("B系统", trees.get("ORG2").instance("106000001").value("1060101"));
        assertTrue(SecurityOrgInstanceTree.of("ORG3", rows).instances("1060000").isEmpty());
    }

    /** 只有“9位数字且值为空”才是关联行；带值的9位编码按历史明细字段处理。 */
    @Test
    void recognizesLinkRowsOnlyByNineDigitCodeWithEmptyValue() {
        assertTrue(SecurityOrgInstanceTree.isLinkRow("106080001", null));
        assertTrue(SecurityOrgInstanceTree.isLinkRow("106080001", " "));
        assertFalse(SecurityOrgInstanceTree.isLinkRow("106040101", "银河麒麟"));
        assertFalse(SecurityOrgInstanceTree.isLinkRow("1060801", null));
    }

    private List<String> ids(List<SecurityOrgInstanceTree.Instance> instances) {
        return instances.stream().map(SecurityOrgInstanceTree.Instance::getId).collect(Collectors.toList());
    }

    private TechRiskSecurityOrgDao.IndicatorValueRow row(String orgCode, String parentId, String code,
        String value) {
        TechRiskSecurityOrgDao.IndicatorValueRow row = new TechRiskSecurityOrgDao.IndicatorValueRow();
        row.setOrgCode(orgCode);
        row.setParentId(parentId);
        row.setMetricCode(code);
        row.setIndicatorValue(value);
        return row;
    }
}
