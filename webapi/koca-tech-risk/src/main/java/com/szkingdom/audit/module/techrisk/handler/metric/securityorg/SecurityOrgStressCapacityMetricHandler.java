package com.szkingdom.audit.module.techrisk.handler.metric.securityorg;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.metric.TechRiskMetricHandlerUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 1126 指标表新增的 22 项“重要信息系统容量是否足够”（运行安全第 25–35 行、关基安全第 48–58 行）。
 *
 * <p>字段 1060607–1060628 是核心机构在重要信息系统“压力测试情况”（1060600）下填报的历史最大值和本次压力测试结果，
 * 证券交易所、证券登记结算公司、期货交易所、期货市场监控中心各填各自的一组。按“有填报即适用”处理，不判断机构类型。</p>
 *
 * <ul>
 *   <li>样本系统与 {@link SecurityOrgImportantSystemDetailMetricHandler} 一致：普通版取全部具名重要系统，
 *       关基版（编码前缀 {@code CI_}）只取 1060103＝是 的系统；</li>
 *   <li>每个系统同时有可解析的“历史最大值”和“压力测试结果”才是有效样本。字段可能直接挂在系统实例上，
 *       也可能挂在经关联行归属到该系统的 10606 开头子实例上，两处合并读取，系统实例上的值优先；</li>
 *   <li>判定：压力测试结果 ＞ 历史最大值 × 倍数（普通 2 倍，关基 3 倍，严格大于）为“是”，否则为“否”。
 *       期货交易所日结算处理容量的历史最大值 = 结算系统总成交笔数（1060623）+ 总持仓条数（1060625）；</li>
 *   <li>原始值按系统计数 {@code {"是":n,"否":m}}，结果类型 ENUM：单机构显示本机构“是/否”系统数及占比，
 *       多机构按字典值累加全部系统数（用户 2026-12-14 确认）。没有有效样本时为空值，不计入样本。</li>
 * </ul>
 */
@Component("securityOrgStressCapacityMetricHandler")
public class SecurityOrgStressCapacityMetricHandler extends AbstractSecurityOrgTreeMetricHandler {

    /** 字典项，按展示顺序。 */
    public static final List<String> OPTIONS = List.of("是", "否");

    public static final String SE_PEAK_ORDER_RATE = "SYS_CAP_SE_PEAK_ORDER_RATE";
    public static final String SE_TOTAL_ORDERS = "SYS_CAP_SE_TOTAL_ORDERS";
    public static final String SE_TOTAL_TRADES = "SYS_CAP_SE_TOTAL_TRADES";
    public static final String CSDC_DAILY_SETTLEMENT = "SYS_CAP_CSDC_DAILY_SETTLEMENT";
    public static final String CSDC_DAILY_ACCOUNT_OPEN = "SYS_CAP_CSDC_DAILY_ACCOUNT_OPEN";
    public static final String FE_PEAK_ORDER_RATE = "SYS_CAP_FE_PEAK_ORDER_RATE";
    public static final String FE_TOTAL_ORDERS = "SYS_CAP_FE_TOTAL_ORDERS";
    public static final String FE_TOTAL_TRADES = "SYS_CAP_FE_TOTAL_TRADES";
    public static final String FE_SETTLE_TOTAL_TRADES = "SYS_CAP_FE_SETTLE_TOTAL_TRADES";
    public static final String FE_DAILY_SETTLE_CAPACITY = "SYS_CAP_FE_DAILY_SETTLE_CAPACITY";
    public static final String CFMMC_DAILY_ACCOUNT_OPEN = "SYS_CAP_CFMMC_DAILY_ACCOUNT_OPEN";

    /** 关基版倍数与普通版倍数。 */
    static final BigDecimal NORMAL_MULTIPLE = BigDecimal.valueOf(2);
    static final BigDecimal CI_MULTIPLE = BigDecimal.valueOf(3);

    /** 压力测试子实例编号前缀（1060600 组下的子实例，如 10606020N）。 */
    static final String STRESS_CHILD_PREFIX = "10606";

    private static final Map<String, Spec> SPECS = new LinkedHashMap<>();

    static {
        spec(SE_PEAK_ORDER_RATE, "峰值订单速率", "1060608", "1060607");
        spec(SE_TOTAL_ORDERS, "总订单笔数", "1060610", "1060609");
        spec(SE_TOTAL_TRADES, "总成交笔数", "1060612", "1060611");
        spec(CSDC_DAILY_SETTLEMENT, "日结算量", "1060614", "1060613");
        spec(CSDC_DAILY_ACCOUNT_OPEN, "日开户处理量", "1060616", "1060615");
        spec(FE_PEAK_ORDER_RATE, "峰值订单速率", "1060618", "1060617");
        spec(FE_TOTAL_ORDERS, "总订单笔数", "1060620", "1060619");
        spec(FE_TOTAL_TRADES, "总成交笔数", "1060622", "1060621");
        spec(FE_SETTLE_TOTAL_TRADES, "结算系统总成交笔数", "1060624", "1060623");
        spec(FE_DAILY_SETTLE_CAPACITY, "日结算处理容量", "1060626", "1060623", "1060625");
        spec(CFMMC_DAILY_ACCOUNT_OPEN, "日开户处理量", "1060628", "1060627");
    }

    /** 创建压力测试容量处理器。 */
    public SecurityOrgStressCapacityMetricHandler(TechRiskSecurityOrgDao securityOrgDao) {
        super(securityOrgDao, false);
    }

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return "（运算）重要信息系统压力测试容量是否足够（运行安全 / 关基安全）";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        return 251;
    }

    /** {@inheritDoc} */
    @Override
    protected Set<String> targetCodes() {
        Set<String> codes = new LinkedHashSet<>(SPECS.keySet());
        SPECS.keySet().forEach(code -> codes.add(SecurityOrgImportantSystemDetailMetricHandler.CI_PREFIX + code));
        return codes;
    }

    /** {@inheritDoc} */
    @Override
    protected List<String> sourceCodes() {
        Set<String> codes = new LinkedHashSet<>(List.of(SecurityOrgImportantSystemDetailMetricHandler.SYSTEM_NAME,
            "1060103"));
        SPECS.values().forEach(spec -> {
            codes.add(spec.resultCode);
            codes.addAll(spec.baselineCodes);
        });
        // 7 位组前缀同时取回 9 位关联行（系统 → 压力测试子实例）。
        codes.add("1060600");
        codes.add("1060602");
        return new ArrayList<>(codes);
    }

    /** {@inheritDoc} */
    @Override
    protected Outcome evaluate(String targetCode, SecurityOrgInstanceTree tree) {
        boolean ci = targetCode.startsWith(SecurityOrgImportantSystemDetailMetricHandler.CI_PREFIX);
        String base = ci ? targetCode.substring(SecurityOrgImportantSystemDetailMetricHandler.CI_PREFIX.length())
            : targetCode;
        Spec spec = SPECS.get(base);
        if (spec == null) {
            throw new IllegalArgumentException("不支持的压力测试容量指标：" + targetCode);
        }
        BigDecimal multiple = ci ? CI_MULTIPLE : NORMAL_MULTIPLE;
        List<SecurityOrgInstanceTree.Instance> systems =
            SecurityOrgImportantSystemDetailMetricHandler.sampleSystems(tree, ci);
        int yes = 0;
        int no = 0;
        List<String> details = new ArrayList<>();
        for (SecurityOrgInstanceTree.Instance system : systems) {
            BigDecimal result = number(lookup(system, spec.resultCode));
            BigDecimal baseline = BigDecimal.ZERO;
            for (String code : spec.baselineCodes) {
                BigDecimal part = number(lookup(system, code));
                if (part == null) {
                    baseline = null;
                    break;
                }
                baseline = baseline.add(part);
            }
            if (result == null || baseline == null) {
                continue;
            }
            BigDecimal threshold = baseline.multiply(multiple);
            boolean enough = result.compareTo(threshold) > 0;
            if (enough) {
                yes++;
            } else {
                no++;
            }
            details.add(name(system) + "：压力测试结果 " + plain(result) + (enough ? " ＞ " : " ≤ ")
                + "历史最大值 " + plain(baseline) + " × " + plain(multiple) + "，" + (enough ? "是" : "否"));
        }
        if (yes + no == 0) {
            return Outcome.empty(systems.isEmpty()
                ? (ci ? "没有关基重要信息系统" : "没有重要信息系统")
                : "没有填报" + spec.label + "的历史最大值和压力测试结果，不适用");
        }
        return Outcome.of("{\"是\":" + yes + ",\"否\":" + no + "}",
            (yes + no) + "个系统参与判断，容量足够" + yes + "个", details);
    }

    /** 先读系统实例，再读经关联行挂在系统下的压力测试子实例。 */
    private static String lookup(SecurityOrgInstanceTree.Instance system, String code) {
        if (system.hasValue(code)) {
            return system.value(code);
        }
        for (SecurityOrgInstanceTree.Instance child : system.children(STRESS_CHILD_PREFIX)) {
            if (child.hasValue(code)) {
                return child.value(code);
            }
        }
        return null;
    }

    /** 只接受数字，去掉千分位逗号和空白；“无”、带单位或其他文字返回 null，按无效样本处理。 */
    static BigDecimal number(String value) {
        String text = TechRiskMetricHandlerUtils.trimToNull(value);
        if (text == null) {
            return null;
        }
        text = text.replace(",", "").replace("，", "").replaceAll("\\s+", "");
        try {
            return new BigDecimal(text);
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private static String name(SecurityOrgInstanceTree.Instance system) {
        String name = TechRiskMetricHandlerUtils.trimToNull(
            system.value(SecurityOrgImportantSystemDetailMetricHandler.SYSTEM_NAME));
        return name == null ? system.getId() : name;
    }

    private static String plain(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }

    private static void spec(String code, String label, String resultCode, String... baselineCodes) {
        SPECS.put(code, new Spec(label, resultCode, List.of(baselineCodes)));
    }

    /** 供测试和元数据脚本使用：全部目标编码，普通版在前。 */
    static List<String> allTargets() {
        List<String> codes = new ArrayList<>(SPECS.keySet());
        SPECS.keySet().forEach(code -> codes.add(SecurityOrgImportantSystemDetailMetricHandler.CI_PREFIX + code));
        return Collections.unmodifiableList(codes);
    }

    /** 一项容量指标：压力测试结果字段与历史最大值字段（多个时相加）。 */
    private static final class Spec {
        private final String label;
        private final String resultCode;
        private final List<String> baselineCodes;

        private Spec(String label, String resultCode, List<String> baselineCodes) {
            this.label = label;
            this.resultCode = resultCode;
            this.baselineCodes = baselineCodes;
        }
    }
}
