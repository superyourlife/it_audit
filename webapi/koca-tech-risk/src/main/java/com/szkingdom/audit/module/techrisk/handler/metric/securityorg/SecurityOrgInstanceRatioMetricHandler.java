package com.szkingdom.audit.module.techrisk.handler.metric.securityorg;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 机构风险详情 46、57 号指标：按实例计数的“是”占比（两个都是变更类表单，读实时报送）。
 *
 * <ul>
 *   <li>{@code CRYPTO_ASSESSED_RATIO}（46）：等保三级及以上系统里开展商用密码应用安全评估的比例。
 *       分母是填了 2010201（等保三级及以上系统名称）的密评实例数，分子是其中已完成密评的数量。第 5 版 2010202
 *       改为进度字典，只有“完成系统商用密码评估…出具…评估报告”和“将评估报告报密码局备案”两个进度算已完成；
 *       旧数据的“是”继续算已完成；</li>
 *   <li>{@code SEC_PRODUCT_GC_RATIO}（57）：网络安全产品国产化率。网络安全产品分 8 类，每类是独立的实例组：
 *       类型字段 1120501、1120504 … 1120522（步长 3），对应的“是否国产”字段 1120525 … 1120532。
 *       分母是 8 类里填了产品类型的实例数合计。第 5 版“是否国产”只在供应商选“其他”时填写，
 *       12-14 用户确认改为：供应商（类型字段 + 1，即 1120502、1120505 … 1120523）命中国产供应商名单即为国产，
 *       选“其他”时读“是否国产”（推翻决策 K 的“只读是否国产”）。</li>
 * </ul>
 * <p>分母为 0 时返回空值（决策 I）。</p>
 */
@Component("securityOrgInstanceRatioMetricHandler")
public class SecurityOrgInstanceRatioMetricHandler extends AbstractSecurityOrgTreeMetricHandler {

    /** 46 号：商用密码应用安全评估比例。 */
    public static final String CRYPTO_TARGET = "CRYPTO_ASSESSED_RATIO";
    /** 57 号：网络安全产品国产化率。 */
    public static final String SEC_PRODUCT_TARGET = "SEC_PRODUCT_GC_RATIO";
    static final String CRYPTO_GROUP = "2010200";
    static final String CRYPTO_SYSTEM_CODE = "2010201";
    static final String CRYPTO_ASSESSED_CODE = "2010202";
    /** 2010202 进度字典中算“已完成密评”的取值（第 5 版填报数据，CRYPTO_ASSESSMENT 字典）。 */
    static final Set<String> CRYPTO_DONE_PROGRESS = Set.of(
        "完成系统商用密码评估，测评机构出具针对系统的商用密码应用安全性评估报告",
        "将评估报告报密码局备案");
    /** 8 类网络安全产品的“产品类型字段 → 是否国产字段”。类型字段同时是该类实例 ID 的前缀。 */
    static final java.util.Map<String, String> SEC_PRODUCT_GROUPS = securityProductGroups();

    /** 创建实例占比处理器。 */
    public SecurityOrgInstanceRatioMetricHandler(TechRiskSecurityOrgDao securityOrgDao) {
        super(securityOrgDao, true);
    }

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return "（运算）商用密码评估比例 / 网络安全产品国产化率";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        return 230;
    }

    /** {@inheritDoc} */
    @Override
    protected Set<String> targetCodes() {
        return Set.of(CRYPTO_TARGET, SEC_PRODUCT_TARGET);
    }

    /** {@inheritDoc} */
    @Override
    protected List<String> sourceCodes() {
        List<String> codes = new java.util.ArrayList<>(List.of(CRYPTO_SYSTEM_CODE, CRYPTO_ASSESSED_CODE));
        SEC_PRODUCT_GROUPS.forEach((type, domestic) -> {
            codes.add(type);
            codes.add(String.valueOf(Integer.parseInt(type) + 1));
            codes.add(domestic);
        });
        return codes;
    }

    /** {@inheritDoc} */
    @Override
    protected Outcome evaluate(String targetCode, SecurityOrgInstanceTree tree) {
        if (CRYPTO_TARGET.equals(targetCode)) {
            List<SecurityOrgInstanceTree.Instance> systems = tree.instances(CRYPTO_GROUP).stream()
                .filter(item -> item.hasValue(CRYPTO_SYSTEM_CODE)).collect(Collectors.toList());
            long assessed = systems.stream()
                .filter(item -> isCryptoAssessed(item.value(CRYPTO_ASSESSED_CODE))).count();
            return ratio(assessed, systems.size(), "等保三级及以上系统");
        }
        long total = 0;
        long domestic = 0;
        for (java.util.Map.Entry<String, String> group : SEC_PRODUCT_GROUPS.entrySet()) {
            List<SecurityOrgInstanceTree.Instance> products = tree.instances(group.getKey()).stream()
                .filter(item -> item.hasValue(group.getKey())).collect(Collectors.toList());
            total += products.size();
            String vendorCode = String.valueOf(Integer.parseInt(group.getKey()) + 1);
            domestic += products.stream().filter(item -> SecurityOrgDomesticSupplyChainMetricHandler
                .isDomesticSecurityVendor(item.value(vendorCode), item.value(group.getValue()))).count();
        }
        return ratio(domestic, total, "网络安全产品");
    }

    /**
     * 2010202 是否算已完成密评：两个完成进度之一，或旧版的“是”。
     *
     * @param progress 2010202 填报值
     * @return 是否已完成
     */
    public static boolean isCryptoAssessed(String progress) {
        String value = progress == null ? null : progress.trim();
        return isYes(value) || (value != null && CRYPTO_DONE_PROGRESS.contains(value));
    }

    /** 1120501/1120525、1120504/1120526 … 1120522/1120532。 */
    private static java.util.Map<String, String> securityProductGroups() {
        java.util.Map<String, String> groups = new java.util.LinkedHashMap<>();
        for (int i = 0; i < 8; i++) {
            groups.put(String.valueOf(1120501 + 3 * i), String.valueOf(1120525 + i));
        }
        return java.util.Collections.unmodifiableMap(groups);
    }
}
