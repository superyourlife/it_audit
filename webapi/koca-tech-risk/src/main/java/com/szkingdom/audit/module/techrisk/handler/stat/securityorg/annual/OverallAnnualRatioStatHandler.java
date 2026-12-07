/*
 * <p>文件名称: OverallAnnualRatioStatHandler.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.metric.securityorg.SecurityOrgDomesticSupplyChainMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.metric.securityorg.SecurityOrgInstanceTree;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasure;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasureType;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.AbstractSecurityOrgTreeStatHandler;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 整体风险情况（行业关键指标）年报类比例：机构返回分子、分母，统计引擎按范围 ∑分子 ÷ ∑分母。
 *
 * <ul>
 *   <li>1 号 {@code OV_IT_STAFF_RATIO}：1020102 IT 人员总人数 ÷ 1020101 公司正式员工总人数；</li>
 *   <li>2 号 {@code OV_IT_INVEST_RATIO}：1030101 信息技术投入 ÷ 1030103 营业收入；</li>
 *   <li>3 号 {@code OV_IT_OUTSOURCE_RATIO}：1020106 IT 常驻外包 ÷（1020102 + 1020106）；</li>
 *   <li>4 号 {@code OV_CI_SEC_STAFF_RATIO}：关基机构 1020103 网络安全人员 ÷ 1020102，非关基机构不适用；</li>
 *   <li>5 号 {@code OV_CI_SEC_INVEST_RATIO}：关基机构 1030104 网络安全投入 ÷ 1030101，非关基机构不适用；</li>
 *   <li>7 号 {@code OV_SYS_OUTSOURCED_RATIO}：1060108 = 外购 的系统 ÷ 系统数；</li>
 *   <li>8 号 {@code OV_SYS_STRESS_TEST_RATIO}：1060603 本年压力测试次数 &gt; 0 的系统 ÷ 系统数（决策 B8）；</li>
 *   <li>9 号 {@code OV_SYS_DR_RATIO}：1060302 同城或 1060304 异地灾备 不为空、不为“无” 的系统 ÷ 系统数（决策 B9，按系统计，不按机房）；</li>
 *   <li>20–24 号 {@code OV_DB / OV_MW / OV_CPU / OV_SERVER / OV_CLOUD _GC_RATIO}：国产化率，机构内去重后相加（决策 B16）：
 *       数据库、中间件、CPU 按“名称 + 版本”，服务器按厂商（1060410），云平台按名称（1060409，排除“无”）；
 *       国产认定复用 {@link SecurityOrgDomesticSupplyChainMetricHandler#isDomesticProduct}（名单优先、“其他”读配对的是否国产、云平台只看 1060415）。
 *       同一产品在本机构有任一实例认定为国产即算国产。</li>
 * </ul>
 * <p>重要信息系统按实例 {@code 1060000NN} 且填了 1060101 系统名称计（不按名称去重）。没有系统或分母为 0 时为空值。
 * 名称填“其他”的产品实际名称存在 REMARK（当前查询未映射），同版本的多个“其他”产品会合并成一个，属于已知局限。</p>
 */
@Component("overallAnnualRatioStatHandler")
public class OverallAnnualRatioStatHandler extends AbstractSecurityOrgTreeStatHandler {

    public static final String IT_STAFF = "OV_IT_STAFF_RATIO";
    public static final String IT_INVEST = "OV_IT_INVEST_RATIO";
    public static final String IT_OUTSOURCE = "OV_IT_OUTSOURCE_RATIO";
    public static final String CI_SEC_STAFF = "OV_CI_SEC_STAFF_RATIO";
    public static final String CI_SEC_INVEST = "OV_CI_SEC_INVEST_RATIO";
    public static final String SYS_OUTSOURCED = "OV_SYS_OUTSOURCED_RATIO";
    public static final String SYS_STRESS_TEST = "OV_SYS_STRESS_TEST_RATIO";
    public static final String SYS_DR = "OV_SYS_DR_RATIO";
    public static final String DB_GC = "OV_DB_GC_RATIO";
    public static final String MW_GC = "OV_MW_GC_RATIO";
    public static final String CPU_GC = "OV_CPU_GC_RATIO";
    public static final String SERVER_GC = "OV_SERVER_GC_RATIO";
    public static final String CLOUD_GC = "OV_CLOUD_GC_RATIO";

    static final String STAFF_TOTAL = "1020101";
    static final String IT_STAFF_TOTAL = "1020102";
    static final String SEC_STAFF = "1020103";
    static final String OUTSOURCE_STAFF = "1020106";
    static final String IT_INVESTMENT = "1030101";
    static final String REVENUE = "1030103";
    static final String SEC_INVESTMENT = "1030104";
    static final String SYSTEM_GROUP = "1060000";
    static final String SYSTEM_NAME = "1060101";
    static final String DEVELOPMENT_MODE = "1060108";
    static final String LOCAL_DR = "1060302";
    static final String REMOTE_DR = "1060304";
    static final String STRESS_TEST_COUNT = "1060603";
    static final String CLOUD_NAME = "1060409";
    static final String CLOUD_DOMESTIC = "1060415";
    static final String OUTSOURCED = "外购";

    /** 国产化率产品：目标编码 → 名称字段、版本字段（可空）、是否国产字段。 */
    private static final Map<String, Product> PRODUCTS = products();

    /** 创建整体风险情况年报类比例处理器。 */
    public OverallAnnualRatioStatHandler(TechRiskSecurityOrgDao securityOrgDao) {
        super(securityOrgDao, false);
    }

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return "整体风险情况：年报类比例（人员、投入、重要信息系统、国产化率）";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        return 300;
    }

    /** {@inheritDoc} */
    @Override
    public TechRiskStatMeasureType getMeasureType() {
        return TechRiskStatMeasureType.RATIO;
    }

    /** {@inheritDoc} */
    @Override
    protected Set<String> targetCodes() {
        return Set.of(IT_STAFF, IT_INVEST, IT_OUTSOURCE, CI_SEC_STAFF, CI_SEC_INVEST, SYS_OUTSOURCED,
            SYS_STRESS_TEST, SYS_DR, DB_GC, MW_GC, CPU_GC, SERVER_GC, CLOUD_GC);
    }

    /** {@inheritDoc} */
    @Override
    protected List<String> sourceCodes() {
        List<String> codes = new ArrayList<>(List.of(STAFF_TOTAL, IT_STAFF_TOTAL, SEC_STAFF, OUTSOURCE_STAFF,
            IT_INVESTMENT, REVENUE, SEC_INVESTMENT, SYSTEM_NAME, DEVELOPMENT_MODE, LOCAL_DR, REMOTE_DR,
            STRESS_TEST_COUNT, CLOUD_NAME, CLOUD_DOMESTIC));
        for (Product product : PRODUCTS.values()) {
            codes.add(product.nameCode);
            if (product.versionCode != null) {
                codes.add(product.versionCode);
            }
            codes.add(product.flagCode);
        }
        return codes.stream().distinct().collect(Collectors.toList());
    }

    /** 4、5 号只对关基机构计算。 */
    @Override
    protected boolean needsCiUnitFlag() {
        return true;
    }

    /** {@inheritDoc} */
    @Override
    protected TechRiskStatMeasure evaluate(Target target, SecurityOrgInstanceTree tree, OrgContext org) {
        switch (target.getCode()) {
            case IT_STAFF:
                return fieldRatio(target, tree, IT_STAFF_TOTAL, STAFF_TOTAL, "公司正式员工");
            case IT_INVEST:
                return fieldRatio(target, tree, IT_INVESTMENT, REVENUE, "营业收入");
            case IT_OUTSOURCE:
                return outsourceRatio(target, tree);
            case CI_SEC_STAFF:
                return Boolean.TRUE.equals(org.getCiUnit())
                    ? fieldRatio(target, tree, SEC_STAFF, IT_STAFF_TOTAL, "IT人员")
                    : empty(target, "非关基机构，不适用");
            case CI_SEC_INVEST:
                return Boolean.TRUE.equals(org.getCiUnit())
                    ? fieldRatio(target, tree, SEC_INVESTMENT, IT_INVESTMENT, "信息技术投入")
                    : empty(target, "非关基机构，不适用");
            case SYS_OUTSOURCED:
                return systemRatio(target, tree, system -> OUTSOURCED.equals(system.value(DEVELOPMENT_MODE)));
            case SYS_STRESS_TEST:
                return systemRatio(target, tree, system -> {
                    BigDecimal count = decimal(system.value(STRESS_TEST_COUNT));
                    return count != null && count.compareTo(BigDecimal.ZERO) > 0;
                });
            case SYS_DR:
                return systemRatio(target, tree,
                    system -> isPresent(system.value(LOCAL_DR)) || isPresent(system.value(REMOTE_DR)));
            case CLOUD_GC:
                return cloudRatio(target, tree);
            default:
                Product product = PRODUCTS.get(target.getCode());
                if (product == null) {
                    throw new IllegalArgumentException("不支持的整体风险情况指标：" + target.getMetricCode());
                }
                return productRatio(target, tree, product);
        }
    }

    /** 机构级字段比例；任一字段未填报时为空值。 */
    private TechRiskStatMeasure fieldRatio(Target target, SecurityOrgInstanceTree tree, String numeratorCode,
        String denominatorCode, String what) {
        BigDecimal numerator = decimal(orgValue(tree, numeratorCode));
        BigDecimal denominator = decimal(orgValue(tree, denominatorCode));
        if (numerator == null || denominator == null) {
            return empty(target, "未填报" + (numerator == null ? numeratorCode : denominatorCode));
        }
        return ratio(target, numerator, denominator, what);
    }

    /** 3 号：外包 ÷（IT 人员 + 外包），两项都要填报。 */
    private TechRiskStatMeasure outsourceRatio(Target target, SecurityOrgInstanceTree tree) {
        BigDecimal outsource = decimal(orgValue(tree, OUTSOURCE_STAFF));
        BigDecimal itStaff = decimal(orgValue(tree, IT_STAFF_TOTAL));
        if (outsource == null || itStaff == null) {
            return empty(target, "未填报" + (outsource == null ? OUTSOURCE_STAFF : IT_STAFF_TOTAL));
        }
        return ratio(target, outsource, itStaff.add(outsource), "IT人员和外包人员");
    }

    /** 系统级比例：分母为填了系统名称的重要信息系统实例数。 */
    private TechRiskStatMeasure systemRatio(Target target, SecurityOrgInstanceTree tree,
        java.util.function.Predicate<SecurityOrgInstanceTree.Instance> condition) {
        List<SecurityOrgInstanceTree.Instance> systems = systems(tree);
        long matched = systems.stream().filter(condition).count();
        return ratio(target, matched, systems.size(), "重要信息系统");
    }

    /** 数据库、中间件、CPU、服务器：本机构按“名称 + 版本”（服务器只按厂商）去重。 */
    private TechRiskStatMeasure productRatio(Target target, SecurityOrgInstanceTree tree, Product product) {
        Map<String, Boolean> products = new LinkedHashMap<>();
        for (SecurityOrgInstanceTree.Instance instance : tree.instances(product.nameCode)) {
            String name = instance.value(product.nameCode);
            if (!isPresent(name)) {
                continue;
            }
            String version = product.versionCode == null ? null : instance.value(product.versionCode);
            String key = version == null || version.isEmpty() ? name : name + " " + version;
            boolean domestic = SecurityOrgDomesticSupplyChainMetricHandler.isDomesticProduct(product.nameCode,
                name, instance.value(product.flagCode));
            products.merge(key, domestic, Boolean::logicalOr);
        }
        long domesticCount = products.values().stream().filter(Boolean::booleanValue).count();
        return ratio(target, domesticCount, products.size(), product.description);
    }

    /** 云平台：系统上的 1060409 按名称去重（排除“无”），国产只看同一系统的 1060415。 */
    private TechRiskStatMeasure cloudRatio(Target target, SecurityOrgInstanceTree tree) {
        Map<String, Boolean> clouds = new LinkedHashMap<>();
        for (SecurityOrgInstanceTree.Instance system : tree.instances(SYSTEM_GROUP)) {
            String name = system.value(CLOUD_NAME);
            if (!isPresent(name)) {
                continue;
            }
            boolean domestic = SecurityOrgDomesticSupplyChainMetricHandler.isDomesticProduct(CLOUD_NAME, name,
                system.value(CLOUD_DOMESTIC));
            clouds.merge(name, domestic, Boolean::logicalOr);
        }
        long domesticCount = clouds.values().stream().filter(Boolean::booleanValue).count();
        return ratio(target, domesticCount, clouds.size(), "云平台");
    }

    /** 填了系统名称的重要信息系统实例。 */
    static List<SecurityOrgInstanceTree.Instance> systems(SecurityOrgInstanceTree tree) {
        return tree.instances(SYSTEM_GROUP).stream().filter(system -> system.hasValue(SYSTEM_NAME))
            .collect(Collectors.toList());
    }

    /** 机构级字段：优先根实例（PARENT_ID 为空），兼容挂在字段组编码下的写法（例如 2010101 挂在 2010100）。 */
    static String orgValue(SecurityOrgInstanceTree tree, String code) {
        String value = tree.root().value(code);
        if (value != null && !value.isEmpty()) {
            return value;
        }
        for (SecurityOrgInstanceTree.Instance instance : tree.instances("")) {
            String candidate = instance.value(code);
            if (candidate != null && !candidate.isEmpty()) {
                return candidate;
            }
        }
        return null;
    }

    private static Map<String, Product> products() {
        Map<String, Product> result = new LinkedHashMap<>();
        result.put(DB_GC, new Product("1060403", "1060404", "1060412", "数据库产品"));
        result.put(MW_GC, new Product("1060405", "1060406", "1060413", "中间件产品"));
        result.put(CPU_GC, new Product("1060407", "1060408", "1060414", "中央处理器"));
        result.put(SERVER_GC, new Product("1060410", null, "1060416", "服务器厂商"));
        return result;
    }

    /** 国产化率产品的字段配置。 */
    private static final class Product {
        private final String nameCode;
        private final String versionCode;
        private final String flagCode;
        private final String description;

        private Product(String nameCode, String versionCode, String flagCode, String description) {
            this.nameCode = nameCode;
            this.versionCode = versionCode;
            this.flagCode = flagCode;
            this.description = description;
        }
    }
}
