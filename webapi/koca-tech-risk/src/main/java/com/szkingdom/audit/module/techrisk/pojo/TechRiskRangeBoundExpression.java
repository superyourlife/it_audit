package com.szkingdom.audit.module.techrisk.pojo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

/** 评分范围上下限使用的受限数值表达式。 */
public final class TechRiskRangeBoundExpression {

    private static final int DIVISION_SCALE = 12;
    private static final Set<String> VARIABLES = Set.of("AVG", "MAX", "MIN", "MEDIAN");

    private final Node root;
    private final String normalizedExpression;
    private final Set<String> referencedVariables;

    private TechRiskRangeBoundExpression(Node root, String normalizedExpression,
            Set<String> referencedVariables) {
        this.root = root;
        this.normalizedExpression = normalizedExpression;
        this.referencedVariables = Collections.unmodifiableSet(referencedVariables);
    }

    public static TechRiskRangeBoundExpression parse(String expression) {
        if (expression == null || expression.trim().isEmpty()) {
            throw new IllegalArgumentException("范围边界表达式不能为空");
        }
        Parser parser = new Parser(expression);
        Node root = parser.parse();
        TechRiskRangeBoundExpression parsed = new TechRiskRangeBoundExpression(
                root, root.format(0), new LinkedHashSet<>(parser.referencedVariables));
        if (parsed.isConstant()) {
            parsed.getConstantValue();
        }
        return parsed;
    }

    public BigDecimal evaluate(TechRiskMetricAggregateContext context) {
        try {
            return normalize(root.evaluate(context));
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("范围边界表达式计算失败：" + normalizedExpression
                    + "（" + exception.getMessage() + "）", exception);
        }
    }

    public boolean isConstant() {
        return referencedVariables.isEmpty();
    }

    public BigDecimal getConstantValue() {
        if (!isConstant()) {
            return null;
        }
        return evaluate(null);
    }

    public String getNormalizedExpression() {
        return normalizedExpression;
    }

    public Set<String> getReferencedVariables() {
        return referencedVariables;
    }

    private interface Node {
        BigDecimal evaluate(TechRiskMetricAggregateContext context);
        String format(int parentPrecedence);
        int precedence();
        boolean isConstant();
    }

    private static final class NumberNode implements Node {
        private final BigDecimal value;

        private NumberNode(String value) {
            this.value = new BigDecimal(value);
        }

        @Override
        public BigDecimal evaluate(TechRiskMetricAggregateContext context) {
            return value;
        }

        @Override
        public String format(int parentPrecedence) {
            return display(value);
        }

        @Override
        public int precedence() {
            return 4;
        }

        @Override
        public boolean isConstant() {
            return true;
        }
    }

    private static final class VariableNode implements Node {
        private final String variable;

        private VariableNode(String variable) {
            this.variable = variable;
        }

        @Override
        public BigDecimal evaluate(TechRiskMetricAggregateContext context) {
            if (context == null) {
                throw new IllegalArgumentException("动态范围边界缺少聚合上下文：" + variable);
            }
            return context.valueOf(variable);
        }

        @Override
        public String format(int parentPrecedence) {
            return variable;
        }

        @Override
        public int precedence() {
            return 4;
        }

        @Override
        public boolean isConstant() {
            return false;
        }
    }

    private static final class UnaryNode implements Node {
        private final char operator;
        private final Node operand;

        private UnaryNode(char operator, Node operand) {
            this.operator = operator;
            this.operand = operand;
        }

        @Override
        public BigDecimal evaluate(TechRiskMetricAggregateContext context) {
            BigDecimal value = operand.evaluate(context);
            return operator == '-' ? value.negate() : value;
        }

        @Override
        public String format(int parentPrecedence) {
            String value = operator + " " + operand.format(precedence());
            return precedence() < parentPrecedence ? "(" + value + ")" : value;
        }

        @Override
        public int precedence() {
            return 3;
        }

        @Override
        public boolean isConstant() {
            return operand.isConstant();
        }
    }

    private static final class BinaryNode implements Node {
        private final char operator;
        private final Node left;
        private final Node right;

        private BinaryNode(char operator, Node left, Node right) {
            this.operator = operator;
            this.left = left;
            this.right = right;
            if (operator == '/' && right.isConstant()
                    && right.evaluate(null).compareTo(BigDecimal.ZERO) == 0) {
                throw new IllegalArgumentException("范围边界表达式无效：除数不能为零");
            }
        }

        @Override
        public BigDecimal evaluate(TechRiskMetricAggregateContext context) {
            BigDecimal leftValue = left.evaluate(context);
            BigDecimal rightValue = right.evaluate(context);
            switch (operator) {
                case '+':
                    return leftValue.add(rightValue);
                case '-':
                    return leftValue.subtract(rightValue);
                case '*':
                    return leftValue.multiply(rightValue);
                case '/':
                    if (rightValue.compareTo(BigDecimal.ZERO) == 0) {
                        throw new ArithmeticException("除数不能为零");
                    }
                    return leftValue.divide(rightValue, DIVISION_SCALE, RoundingMode.HALF_UP);
                default:
                    throw new IllegalStateException("未知运算符：" + operator);
            }
        }

        @Override
        public String format(int parentPrecedence) {
            int precedence = precedence();
            String leftText = left.format(precedence);
            String rightText = right.format((operator == '-' || operator == '/') ? precedence + 1 : precedence);
            String value = leftText + " " + operator + " " + rightText;
            return precedence < parentPrecedence ? "(" + value + ")" : value;
        }

        @Override
        public int precedence() {
            return operator == '+' || operator == '-' ? 1 : 2;
        }

        @Override
        public boolean isConstant() {
            return left.isConstant() && right.isConstant();
        }
    }

    private static final class Parser {
        private final String source;
        private final LinkedHashSet<String> referencedVariables = new LinkedHashSet<>();
        private int position;

        private Parser(String source) {
            this.source = source;
        }

        private Node parse() {
            Node result = parseAdditive();
            skipWhitespace();
            if (position != source.length()) {
                throw invalid("存在不支持的内容");
            }
            return result;
        }

        private Node parseAdditive() {
            Node result = parseMultiplicative();
            while (true) {
                skipWhitespace();
                if (match('+')) {
                    result = new BinaryNode('+', result, parseMultiplicative());
                } else if (match('-')) {
                    result = new BinaryNode('-', result, parseMultiplicative());
                } else {
                    return result;
                }
            }
        }

        private Node parseMultiplicative() {
            Node result = parseUnary();
            while (true) {
                skipWhitespace();
                if (match('*')) {
                    result = new BinaryNode('*', result, parseUnary());
                } else if (match('/')) {
                    result = new BinaryNode('/', result, parseUnary());
                } else {
                    return result;
                }
            }
        }

        private Node parseUnary() {
            skipWhitespace();
            if (match('+')) {
                return new UnaryNode('+', parseUnary());
            }
            if (match('-')) {
                return new UnaryNode('-', parseUnary());
            }
            return parsePrimary();
        }

        private Node parsePrimary() {
            skipWhitespace();
            if (match('(')) {
                Node value = parseAdditive();
                skipWhitespace();
                if (!match(')')) {
                    throw invalid("缺少右括号");
                }
                return new ParenthesizedNode(value);
            }
            if (position >= source.length()) {
                throw invalid("表达式不完整");
            }
            char current = source.charAt(position);
            if (Character.isDigit(current) || current == '.') {
                return parseNumber();
            }
            if (Character.isLetter(current) || current == '_') {
                return parseVariable();
            }
            throw invalid("不支持字符“" + current + "”");
        }

        private Node parseNumber() {
            int start = position;
            boolean hasDigit = false;
            boolean hasDot = false;
            while (position < source.length()) {
                char current = source.charAt(position);
                if (Character.isDigit(current)) {
                    hasDigit = true;
                    position++;
                } else if (current == '.' && !hasDot) {
                    hasDot = true;
                    position++;
                } else {
                    break;
                }
            }
            if (!hasDigit) {
                throw invalid("数字格式不正确");
            }
            try {
                return new NumberNode(source.substring(start, position));
            } catch (NumberFormatException exception) {
                throw invalid("数字格式不正确");
            }
        }

        private Node parseVariable() {
            int start = position;
            while (position < source.length()) {
                char current = source.charAt(position);
                if (!Character.isLetterOrDigit(current) && current != '_') {
                    break;
                }
                position++;
            }
            String variable = source.substring(start, position).toUpperCase(Locale.ROOT);
            if (!VARIABLES.contains(variable)) {
                throw invalid("仅支持 AVG、MAX、MIN、MEDIAN 聚合变量");
            }
            referencedVariables.add(variable);
            return new VariableNode(variable);
        }

        private void skipWhitespace() {
            while (position < source.length() && Character.isWhitespace(source.charAt(position))) {
                position++;
            }
        }

        private boolean match(char expected) {
            if (position < source.length() && source.charAt(position) == expected) {
                position++;
                return true;
            }
            return false;
        }

        private IllegalArgumentException invalid(String reason) {
            return new IllegalArgumentException("范围边界表达式无效：" + reason + "，位置 " + (position + 1));
        }
    }

    private static final class ParenthesizedNode implements Node {
        private final Node value;

        private ParenthesizedNode(Node value) {
            this.value = value;
        }

        @Override
        public BigDecimal evaluate(TechRiskMetricAggregateContext context) {
            return value.evaluate(context);
        }

        @Override
        public String format(int parentPrecedence) {
            return "(" + value.format(0) + ")";
        }

        @Override
        public int precedence() {
            return 4;
        }

        @Override
        public boolean isConstant() {
            return value.isConstant();
        }
    }

    private static BigDecimal normalize(BigDecimal value) {
        BigDecimal stripped = value.stripTrailingZeros();
        return stripped.scale() < 0 ? stripped.setScale(0) : stripped;
    }

    private static String display(BigDecimal value) {
        return normalize(value).toPlainString();
    }
}
