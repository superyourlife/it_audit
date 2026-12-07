/*
 * <p>文件名称: TechRiskMetricFormulaRules.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import org.springframework.util.Assert;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 科技风险指标运算公式业务规则。 */
public final class TechRiskMetricFormulaRules {

    private static final Pattern TOKEN_PATTERN = Pattern.compile(
        "[A-Za-z_][A-Za-z0-9_]*|\\d+(?:\\.\\d+)?");

    private static final Pattern DIRECT_ZERO_DIVISOR_PATTERN = Pattern.compile(
        "/\\s*[+-]?(0+(?:\\.0+)?)(?=\\s|$|[)+\\-*/])");

    private static final Pattern STRING_LITERAL_PATTERN = Pattern.compile(
        "'(?:[^'\\\\]|\\\\.)*'");

    private static final List<String> KEYWORDS = Collections.unmodifiableList(Arrays.asList(
        "IF",
        "ELSE",
        "AND",
        "OR",
        "NOT",
        "COALESCE",
        "IS_NULL",
        "CONTAINS",
        "STARTS_WITH",
        "ENDS_WITH",
        "IN",
        "ROUND",
        "TRUNC",
        "CEIL",
        "FLOOR",
        "ABS",
        "MIN",
        "MAX",
        "TRUE",
        "FALSE",
        "NULL"
    ));

    private TechRiskMetricFormulaRules() {
    }

    /**
     * 校验公式引用范围及循环依赖。
     *
     * @param formulaContent 运算公式
     * @param currentMetricCode 当前指标编码
     * @param availableMetrics 同领域可用指标
     */
    public static void validate(String formulaContent, String currentMetricCode,
        List<TechRiskMetric> availableMetrics) {
        Assert.hasText(formulaContent, "运算公式不能为空");
        assertBalancedParentheses(formulaContent);
        List<TechRiskMetric> metrics = availableMetrics == null
            ? Collections.emptyList() : availableMetrics;
        Set<String> candidateCodes = metrics.stream()
            .filter(Objects::nonNull).map(TechRiskMetric::getMetricCode)
            .filter(Objects::nonNull).map(code -> code.toUpperCase(Locale.ROOT))
            .collect(java.util.stream.Collectors.toSet());
        if (currentMetricCode != null) {
            candidateCodes.add(currentMetricCode.toUpperCase(Locale.ROOT));
        }
        Matcher zeroDivisor = DIRECT_ZERO_DIVISOR_PATTERN.matcher(formulaContent);
        while (zeroDivisor.find()) {
            Assert.isTrue(candidateCodes.contains(zeroDivisor.group(1).toUpperCase(Locale.ROOT)),
                "运算公式不能直接除以零");
        }

        List<String> references = extractReferences(formulaContent, candidateCodes);
        for (String reference : references) {
            Assert.isTrue(!reference.equalsIgnoreCase(currentMetricCode),
                "运算公式不能引用指标自身：" + reference);
            Assert.notNull(findActiveMetric(metrics, reference),
                "运算公式引用了不可用指标：" + reference);
        }
        Assert.isTrue(!containsCircularDependency(references, currentMetricCode, metrics,
            candidateCodes,
            new ArrayList<>()), "运算公式存在循环依赖：" + currentMetricCode);
    }

    private static void assertBalancedParentheses(String formulaContent) {
        int depth = 0;
        for (int index = 0; index < formulaContent.length(); index++) {
            char current = formulaContent.charAt(index);
            if (current == '(') {
                depth++;
            } else if (current == ')') {
                depth--;
                Assert.isTrue(depth >= 0, "运算公式括号不匹配");
            }
        }
        Assert.isTrue(depth == 0, "运算公式括号不匹配");
    }

    private static boolean containsCircularDependency(List<String> references,
        String targetMetricCode, List<TechRiskMetric> metrics, Set<String> candidateCodes,
        List<String> visitedCodes) {
        for (String reference : references) {
            if (reference.equalsIgnoreCase(targetMetricCode)) {
                return true;
            }
            if (containsIgnoreCase(visitedCodes, reference)) {
                continue;
            }
            TechRiskMetric metric = findActiveMetric(metrics, reference);
            if (metric == null || !"FORMULA".equalsIgnoreCase(metric.getSourceType())
                || metric.getFormulaContent() == null) {
                continue;
            }
            List<String> nextVisitedCodes = new ArrayList<>(visitedCodes);
            nextVisitedCodes.add(reference);
            if (containsCircularDependency(extractReferences(metric.getFormulaContent(), candidateCodes),
                targetMetricCode, metrics, candidateCodes, nextVisitedCodes)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 提取公式引用的指标编码，忽略函数名、关键字和字符串字面量。
     *
     * @param formulaContent 运算公式
     * @return 去重且保持出现顺序的指标编码
     */
    public static List<String> extractReferences(String formulaContent) {
        return extractReferences(formulaContent, Collections.emptySet());
    }

    /**
     * 按候选指标编码提取公式引用；纯数字词法单元仅在精确命中候选集时视为指标。
     *
     * @param formulaContent 运算公式
     * @param candidateCodes 当前公式可引用的候选指标编码
     * @return 去重且保持出现顺序的指标编码
     */
    public static List<String> extractReferences(String formulaContent,
        Collection<String> candidateCodes) {
        List<String> references = new ArrayList<>();
        Set<String> normalizedCandidates = candidateCodes == null ? Collections.emptySet()
            : candidateCodes.stream().filter(Objects::nonNull)
                .map(code -> code.toUpperCase(Locale.ROOT)).collect(java.util.stream.Collectors.toSet());
        String expressionWithoutLiterals = STRING_LITERAL_PATTERN.matcher(formulaContent)
            .replaceAll("");
        List<String> orderedCandidates = new ArrayList<>(normalizedCandidates);
        orderedCandidates.sort(Comparator.comparingInt(String::length).reversed());
        Matcher matcher = TOKEN_PATTERN.matcher(expressionWithoutLiterals);
        int cursor = 0;
        while (cursor < expressionWithoutLiterals.length()) {
            matcher.region(cursor, expressionWithoutLiterals.length());
            if (!matcher.find()) {
                break;
            }
            String candidate = findCandidateAt(expressionWithoutLiterals, matcher.start(),
                orderedCandidates);
            if (candidate != null) {
                if (!references.contains(candidate)) {
                    references.add(candidate);
                }
                cursor = matcher.start() + candidate.length();
                continue;
            }
            String identifier = matcher.group().toUpperCase(Locale.ROOT);
            boolean numericToken = Character.isDigit(identifier.charAt(0));
            if ((numericToken && !normalizedCandidates.contains(identifier))
                || KEYWORDS.contains(identifier)
                || isFunctionCall(expressionWithoutLiterals, matcher.end())) {
                cursor = matcher.end();
                continue;
            }
            if (!references.contains(identifier)) {
                references.add(identifier);
            }
            cursor = matcher.end();
        }
        return references;
    }

    private static String findCandidateAt(String expression, int cursor,
        List<String> orderedCandidates) {
        for (String candidate : orderedCandidates) {
            int end = cursor + candidate.length();
            if (end > expression.length() || !expression.regionMatches(true, cursor, candidate, 0,
                candidate.length())) {
                continue;
            }
            boolean leftBoundary = cursor == 0
                || !isIdentifierCharacter(expression.charAt(cursor - 1));
            boolean rightBoundary = end == expression.length()
                || !isIdentifierCharacter(expression.charAt(end));
            if (leftBoundary && rightBoundary) {
                return candidate;
            }
        }
        return null;
    }

    private static boolean isIdentifierCharacter(char character) {
        return Character.isLetterOrDigit(character) || character == '_';
    }

    private static boolean isFunctionCall(String formulaContent, int identifierEnd) {
        int nextIndex = identifierEnd;
        while (nextIndex < formulaContent.length()
            && Character.isWhitespace(formulaContent.charAt(nextIndex))) {
            nextIndex++;
        }
        return nextIndex < formulaContent.length() && formulaContent.charAt(nextIndex) == '(';
    }

    private static TechRiskMetric findActiveMetric(List<TechRiskMetric> metrics,
        String metricCode) {
        for (TechRiskMetric metric : metrics) {
            if (metric != null && metric.isActive() && metric.getMetricCode() != null
                && metric.getMetricCode().equalsIgnoreCase(metricCode)) {
                return metric;
            }
        }
        return null;
    }

    private static boolean containsIgnoreCase(List<String> values, String target) {
        for (String value : values) {
            if (value.equalsIgnoreCase(target)) {
                return true;
            }
        }
        return false;
    }
}
