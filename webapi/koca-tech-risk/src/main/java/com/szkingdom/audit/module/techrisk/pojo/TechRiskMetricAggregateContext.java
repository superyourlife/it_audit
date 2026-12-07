package com.szkingdom.audit.module.techrisk.pojo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;

/** 当前一次模型运行中，某个指标在全部所选对象上的聚合值。 */
public final class TechRiskMetricAggregateContext {

    private static final int DIVISION_SCALE = 12;
    private final Map<String, BigDecimal> values;

    private TechRiskMetricAggregateContext(Map<String, BigDecimal> values) {
        this.values = Collections.unmodifiableMap(values);
    }

    public static TechRiskMetricAggregateContext from(Collection<String> rawValues) {
        ArrayList<BigDecimal> samples = new ArrayList<>();
        if (rawValues != null) {
            for (String rawValue : rawValues) {
                if (rawValue == null || rawValue.trim().isEmpty()) {
                    continue;
                }
                try {
                    samples.add(new BigDecimal(rawValue.trim()));
                } catch (NumberFormatException exception) {
                    throw new IllegalArgumentException("指标聚合样本不是有效数值：" + rawValue, exception);
                }
            }
        }
        Collections.sort(samples);

        LinkedHashMap<String, BigDecimal> aggregates = new LinkedHashMap<>();
        if (!samples.isEmpty()) {
            BigDecimal sum = BigDecimal.ZERO;
            for (BigDecimal sample : samples) {
                sum = sum.add(sample);
            }
            aggregates.put("AVG", normalize(sum.divide(BigDecimal.valueOf(samples.size()),
                    DIVISION_SCALE, RoundingMode.HALF_UP)));
            aggregates.put("MIN", normalize(samples.get(0)));
            aggregates.put("MAX", normalize(samples.get(samples.size() - 1)));

            // 中位数与 quantile(0.5) 的线性插值结果一致；另提供下、上四分位数供机构风险详情使用。
            aggregates.put("Q1", quantile(samples, new BigDecimal("0.25")));
            aggregates.put("MEDIAN", quantile(samples, new BigDecimal("0.5")));
            aggregates.put("Q3", quantile(samples, new BigDecimal("0.75")));
        }
        return new TechRiskMetricAggregateContext(aggregates);
    }

    /**
     * 线性插值分位数（与 Excel PERCENTILE.INC 一致）：位置 h=(n-1)×p，在相邻两个样本间按比例插值。
     *
     * @param sortedSamples 已升序排列的非空样本
     * @param probability 分位概率，0～1
     * @return 规范化后的分位数
     */
    public static BigDecimal quantile(List<BigDecimal> sortedSamples, BigDecimal probability) {
        if (sortedSamples == null || sortedSamples.isEmpty()) {
            throw new IllegalArgumentException("分位数计算没有有效样本");
        }
        BigDecimal position = probability.multiply(BigDecimal.valueOf(sortedSamples.size() - 1L));
        int lower = position.setScale(0, RoundingMode.FLOOR).intValueExact();
        BigDecimal fraction = position.subtract(BigDecimal.valueOf(lower));
        BigDecimal base = sortedSamples.get(lower);
        if (fraction.signum() == 0 || lower + 1 >= sortedSamples.size()) {
            return normalize(base);
        }
        BigDecimal next = sortedSamples.get(lower + 1);
        return normalize(base.add(next.subtract(base).multiply(fraction))
            .setScale(DIVISION_SCALE, RoundingMode.HALF_UP));
    }

    /**
     * 百分位（0～100）：(低于该值的样本数 + 等于该值的样本数 ÷ 2) ÷ 有效样本数 × 100，按升序计算。
     *
     * @param samples 有效样本（无需排序）
     * @param value 待定位的值
     * @return 百分位；样本为空时返回null
     */
    public static BigDecimal percentileRank(Collection<BigDecimal> samples, BigDecimal value) {
        if (samples == null || samples.isEmpty() || value == null) {
            return null;
        }
        long below = 0;
        long equal = 0;
        for (BigDecimal sample : samples) {
            int compared = sample.compareTo(value);
            if (compared < 0) { below++; } else if (compared == 0) { equal++; }
        }
        BigDecimal rank = BigDecimal.valueOf(below).add(BigDecimal.valueOf(equal)
            .divide(BigDecimal.valueOf(2), 1, RoundingMode.UNNECESSARY));
        return normalize(rank.multiply(BigDecimal.valueOf(100))
            .divide(BigDecimal.valueOf(samples.size()), DIVISION_SCALE, RoundingMode.HALF_UP));
    }

    public BigDecimal valueOf(String variable) {
        String normalizedVariable = variable == null ? "" : variable.trim().toUpperCase(Locale.ROOT);
        BigDecimal value = values.get(normalizedVariable);
        if (value == null) {
            throw new IllegalArgumentException("聚合变量没有有效样本：" + normalizedVariable);
        }
        return value;
    }

    public String describeReferenced(Set<String> variables) {
        StringJoiner joiner = new StringJoiner("，");
        if (variables != null) {
            variables.stream().sorted().forEach(variable ->
                    joiner.add(variable + "=" + display(valueOf(variable))));
        }
        return joiner.toString();
    }

    /** 使用同一聚合上下文求值一个已规范化的动态边界表达式。 */
    public BigDecimal evaluateExpression(String expression) {
        // 统一复用受限范围表达式解析器，确保规则说明和实际边界使用同一算法。
        return TechRiskRangeBoundExpression.parse(expression).evaluate(this);
    }

    public boolean isEmpty() {
        return values.isEmpty();
    }

    static BigDecimal normalize(BigDecimal value) {
        BigDecimal stripped = value.stripTrailingZeros();
        return stripped.scale() < 0 ? stripped.setScale(0) : stripped;
    }

    private static String display(BigDecimal value) {
        return normalize(value).toPlainString();
    }
}
