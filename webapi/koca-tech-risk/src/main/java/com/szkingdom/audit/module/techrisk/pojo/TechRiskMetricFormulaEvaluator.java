/*
 * <p>文件名称: TechRiskMetricFormulaEvaluator.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/** 科技风险指标受限表达式执行器。 */
public final class TechRiskMetricFormulaEvaluator {

    private static final int MAX_FORMULA_LENGTH = 4000;
    private static final int MAX_VARIABLE_COUNT = 100;
    private static final int MAX_NESTING_DEPTH = 32;
    private static final int MAX_ARGUMENT_COUNT = 100;
    private static final int DIVISION_SCALE = 12;

    private TechRiskMetricFormulaEvaluator() {
    }

    /**
     * 使用手工变量执行受限指标公式。
     *
     * @param formulaContent 公式内容
     * @param variables 手工变量值
     * @return 强类型执行结果
     */
    public static EvaluationResult evaluate(String formulaContent, List<VariableValue> variables) {
        // 第一步：限制公式和变量规模，并建立大小写无关的变量索引。
        require(formulaContent != null && !formulaContent.trim().isEmpty(), "运算公式不能为空");
        require(formulaContent.length() <= MAX_FORMULA_LENGTH, "运算公式不能超过4000个字符");
        List<VariableValue> safeVariables = variables == null ? new ArrayList<>() : variables;
        require(safeVariables.size() <= MAX_VARIABLE_COUNT, "试算变量不能超过100个");
        Map<String, Value> context = buildContext(safeVariables);

        // 第二步：将表达式解析为受限语法树，拒绝未消费的字符和未知语法。
        Parser parser = new Parser(formulaContent, context.keySet());
        Node expression = parser.parseExpression();
        parser.expect(TokenType.END, "公式末尾存在无法识别的内容");

        // 第三步：执行语法树并转换为接口可使用的强类型结果。
        Value value = expression.evaluate(context);
        return EvaluationResult.from(value);
    }

    /**
     * 建立变量索引并拒绝重复编码。
     *
     * @param variables 变量列表
     * @return 变量索引
     */
    private static Map<String, Value> buildContext(List<VariableValue> variables) {
        Map<String, Value> context = new HashMap<>();
        for (VariableValue variable : variables) {
            require(variable != null && variable.metricCode != null
                && !variable.metricCode.trim().isEmpty(), "试算变量编码不能为空");
            String code = variable.metricCode.toUpperCase(Locale.ROOT);
            require(!context.containsKey(code), "试算变量编码重复：" + code);
            context.put(code, variable.value);
        }
        return context;
    }

    /**
     * 统一抛出不暴露执行器内部细节的业务参数异常。
     *
     * @param condition 是否满足规则
     * @param message 错误提示
     */
    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }

    /** 公式变量值。 */
    public static final class VariableValue {
        private final String metricCode;
        private final Value value;

        private VariableValue(String metricCode, Value value) {
            this.metricCode = metricCode;
            this.value = value;
        }

        /** @return 数值变量。 */
        public static VariableValue number(String metricCode, BigDecimal value) {
            return new VariableValue(metricCode, value == null ? Value.nullValue() : Value.number(value));
        }

        /** @return 字符串变量。 */
        public static VariableValue string(String metricCode, String value) {
            return new VariableValue(metricCode, value == null ? Value.nullValue() : Value.string(value));
        }

        /** @return 布尔变量。 */
        public static VariableValue bool(String metricCode, Boolean value) {
            return new VariableValue(metricCode, value == null ? Value.nullValue() : Value.bool(value));
        }

        /** @return 指标编码。 */
        public String getMetricCode() {
            return metricCode;
        }
    }

    /** 公式执行结果。 */
    public static final class EvaluationResult {
        private String resultType;
        private BigDecimal numberValue;
        private String stringValue;
        private Boolean booleanValue;

        /** @return 将内部值转换为执行结果。 */
        private static EvaluationResult from(Value value) {
            EvaluationResult result = new EvaluationResult();
            result.resultType = value.type.name();
            result.numberValue = value.numberValue;
            result.stringValue = value.stringValue;
            result.booleanValue = value.booleanValue;
            return result;
        }

        /** @return 结果类型。 */
        public String getResultType() { return resultType; }
        /** @return 数值结果。 */
        public BigDecimal getNumberValue() { return numberValue; }
        /** @return 字符串结果。 */
        public String getStringValue() { return stringValue; }
        /** @return 布尔结果。 */
        public Boolean getBooleanValue() { return booleanValue; }
    }

    private enum ValueType { NUMBER, STRING, BOOLEAN, NULL }

    /** 执行器内部强类型值。 */
    private static final class Value {
        private final ValueType type;
        private final BigDecimal numberValue;
        private final String stringValue;
        private final Boolean booleanValue;

        private Value(ValueType type, BigDecimal numberValue, String stringValue,
            Boolean booleanValue) {
            this.type = type;
            this.numberValue = numberValue;
            this.stringValue = stringValue;
            this.booleanValue = booleanValue;
        }

        /** @return 数值内部值。 */
        private static Value number(BigDecimal value) {
            return new Value(ValueType.NUMBER, value, null, null);
        }

        /** @return 字符串内部值。 */
        private static Value string(String value) {
            return new Value(ValueType.STRING, null, value, null);
        }

        /** @return 布尔内部值。 */
        private static Value bool(Boolean value) {
            return new Value(ValueType.BOOLEAN, null, null, value);
        }

        /** @return 空内部值。 */
        private static Value nullValue() {
            return new Value(ValueType.NULL, null, null, null);
        }

        /** @return 校验并取得数值。 */
        private BigDecimal requireNumber(String operation) {
            require(type == ValueType.NUMBER, operation + "仅支持数值");
            return numberValue;
        }

        /** @return 校验并取得字符串。 */
        private String requireString(String operation) {
            require(type == ValueType.STRING, operation + "仅支持字符串");
            return stringValue;
        }

        /** @return 校验并取得布尔值。 */
        private boolean requireBoolean(String operation) {
            require(type == ValueType.BOOLEAN, operation + "仅支持布尔值");
            return Boolean.TRUE.equals(booleanValue);
        }
    }

    private interface Node {
        /** @param context 变量索引 @return 节点值。 */
        Value evaluate(Map<String, Value> context);
    }

    /** 常量节点。 */
    private static final class LiteralNode implements Node {
        private final Value value;
        private LiteralNode(Value value) { this.value = value; }
        /** {@inheritDoc} */
        @Override public Value evaluate(Map<String, Value> context) { return value; }
    }

    /** 变量节点。 */
    private static final class VariableNode implements Node {
        private final String code;
        private VariableNode(String code) { this.code = code.toUpperCase(Locale.ROOT); }
        /** {@inheritDoc} */
        @Override public Value evaluate(Map<String, Value> context) {
            require(context.containsKey(code), "缺少试算变量：" + code);
            return context.get(code);
        }
    }

    /** 一元运算节点。 */
    private static final class UnaryNode implements Node {
        private final String operator;
        private final Node operand;
        private UnaryNode(String operator, Node operand) {
            this.operator = operator;
            this.operand = operand;
        }
        /** {@inheritDoc} */
        @Override public Value evaluate(Map<String, Value> context) {
            BigDecimal value = operand.evaluate(context).requireNumber("一元" + operator);
            return Value.number("-".equals(operator) ? value.negate() : value);
        }
    }

    /** 二元运算节点。 */
    private static final class BinaryNode implements Node {
        private final String operator;
        private final Node left;
        private final Node right;
        private BinaryNode(String operator, Node left, Node right) {
            this.operator = operator;
            this.left = left;
            this.right = right;
        }
        /** {@inheritDoc} */
        @Override public Value evaluate(Map<String, Value> context) {
            Value leftValue = left.evaluate(context);
            Value rightValue = right.evaluate(context);
            if ("+".equals(operator) || "-".equals(operator)
                || "*".equals(operator) || "/".equals(operator)) {
                return arithmetic(leftValue, rightValue);
            }
            return Value.bool(compare(leftValue, rightValue));
        }

        /** @return 执行数值运算。 */
        private Value arithmetic(Value leftValue, Value rightValue) {
            BigDecimal first = leftValue.requireNumber("运算符" + operator);
            BigDecimal second = rightValue.requireNumber("运算符" + operator);
            if ("+".equals(operator)) return Value.number(first.add(second));
            if ("-".equals(operator)) return Value.number(first.subtract(second));
            if ("*".equals(operator)) return Value.number(first.multiply(second));
            require(second.compareTo(BigDecimal.ZERO) != 0, "除数不能为零");
            // 去掉多余尾零；整百等结果去零后标度为负（如 1E+2），统一恢复为 0 位小数，避免科学计数法。
            BigDecimal quotient = first.divide(second, DIVISION_SCALE, RoundingMode.HALF_UP)
                .stripTrailingZeros();
            return Value.number(quotient.scale() < 0 ? quotient.setScale(0) : quotient);
        }

        /** @return 执行同类型比较。 */
        private boolean compare(Value first, Value second) {
            if ("=".equals(operator) || "!=".equals(operator)) {
                boolean equal = valuesEqual(first, second);
                return "=".equals(operator) ? equal : !equal;
            }
            require(first.type == second.type && first.type != ValueType.NULL,
                "比较运算两侧类型必须一致且不能为空");
            int compared;
            if (first.type == ValueType.NUMBER) {
                compared = first.numberValue.compareTo(second.numberValue);
            } else if (first.type == ValueType.STRING) {
                compared = first.stringValue.compareTo(second.stringValue);
            } else {
                throw new IllegalArgumentException("布尔值仅支持等于或不等于比较");
            }
            if (">".equals(operator)) return compared > 0;
            if (">=".equals(operator)) return compared >= 0;
            if ("<".equals(operator)) return compared < 0;
            return compared <= 0;
        }

        /** @return 判断两个值是否相等。 */
        private boolean valuesEqual(Value first, Value second) {
            if (first.type == ValueType.NULL || second.type == ValueType.NULL) {
                return first.type == second.type;
            }
            require(first.type == second.type, "等值比较两侧类型必须一致");
            if (first.type == ValueType.NUMBER) {
                return first.numberValue.compareTo(second.numberValue) == 0;
            }
            if (first.type == ValueType.STRING) return first.stringValue.equals(second.stringValue);
            return first.booleanValue.equals(second.booleanValue);
        }
    }

    /** 白名单函数节点。 */
    private static final class FunctionNode implements Node {
        private final String name;
        private final List<Node> arguments;
        private FunctionNode(String name, List<Node> arguments) {
            this.name = name.toUpperCase(Locale.ROOT);
            this.arguments = arguments;
        }

        /** {@inheritDoc} */
        @Override public Value evaluate(Map<String, Value> context) {
            if ("IF".equals(name)) return evaluateIf(context);
            if ("AND".equals(name)) return evaluateAnd(context);
            if ("OR".equals(name)) return evaluateOr(context);
            if ("NOT".equals(name)) return evaluateNot(context);
            List<Value> values = evaluateAll(context);
            if ("COALESCE".equals(name)) return coalesce(values);
            if ("IS_NULL".equals(name)) return isNull(values);
            if ("CONTAINS".equals(name)) return stringMatch(values, "CONTAINS");
            if ("STARTS_WITH".equals(name)) return stringMatch(values, "STARTS_WITH");
            if ("ENDS_WITH".equals(name)) return stringMatch(values, "ENDS_WITH");
            if ("IN".equals(name)) return in(values);
            if ("ROUND".equals(name)) return round(values);
            if ("TRUNC".equals(name)) return trunc(values);
            if ("CEIL".equals(name)) return integerRound(values, "CEIL", RoundingMode.CEILING);
            if ("FLOOR".equals(name)) return integerRound(values, "FLOOR", RoundingMode.FLOOR);
            if ("ABS".equals(name)) return abs(values);
            if ("MIN".equals(name)) return minMax(values, true);
            if ("MAX".equals(name)) return minMax(values, false);
            throw new IllegalArgumentException("不支持的函数：" + name);
        }

        /** @return 按需执行 IF 分支。 */
        private Value evaluateIf(Map<String, Value> context) {
            require(arguments.size() == 3, "IF需要3个参数");
            boolean condition = arguments.get(0).evaluate(context).requireBoolean("IF条件");
            return arguments.get(condition ? 1 : 2).evaluate(context);
        }

        /** @return 短路执行 AND。 */
        private Value evaluateAnd(Map<String, Value> context) {
            require(arguments.size() >= 2, "AND至少需要2个参数");
            for (Node argument : arguments) {
                if (!argument.evaluate(context).requireBoolean("AND")) return Value.bool(false);
            }
            return Value.bool(true);
        }

        /** @return 短路执行 OR。 */
        private Value evaluateOr(Map<String, Value> context) {
            require(arguments.size() >= 2, "OR至少需要2个参数");
            for (Node argument : arguments) {
                if (argument.evaluate(context).requireBoolean("OR")) return Value.bool(true);
            }
            return Value.bool(false);
        }

        /** @return 执行 NOT。 */
        private Value evaluateNot(Map<String, Value> context) {
            require(arguments.size() == 1, "NOT需要1个参数");
            return Value.bool(!arguments.get(0).evaluate(context).requireBoolean("NOT"));
        }

        /** @return 执行全部普通函数参数。 */
        private List<Value> evaluateAll(Map<String, Value> context) {
            List<Value> values = new ArrayList<>();
            for (Node argument : arguments) values.add(argument.evaluate(context));
            return values;
        }

        /** @return 第一个非空值。 */
        private Value coalesce(List<Value> values) {
            require(!values.isEmpty(), "COALESCE至少需要1个参数");
            for (Value value : values) if (value.type != ValueType.NULL) return value;
            return Value.nullValue();
        }

        /** @return 是否为空。 */
        private Value isNull(List<Value> values) {
            require(values.size() == 1, "IS_NULL需要1个参数");
            return Value.bool(values.get(0).type == ValueType.NULL);
        }

        /** @return 字符串匹配结果。 */
        private Value stringMatch(List<Value> values, String function) {
            require(values.size() == 2, function + "需要2个参数");
            String text = values.get(0).requireString(function);
            String target = values.get(1).requireString(function);
            if ("CONTAINS".equals(function)) return Value.bool(text.contains(target));
            if ("STARTS_WITH".equals(function)) return Value.bool(text.startsWith(target));
            return Value.bool(text.endsWith(target));
        }

        /** @return 集合包含结果。 */
        private Value in(List<Value> values) {
            require(values.size() >= 2, "IN至少需要2个参数");
            Value target = values.get(0);
            for (int index = 1; index < values.size(); index++) {
                if (new BinaryNode("=", new LiteralNode(target),
                    new LiteralNode(values.get(index))).valuesEqual(target, values.get(index))) {
                    return Value.bool(true);
                }
            }
            return Value.bool(false);
        }

        /** @return 四舍五入结果。 */
        private Value round(List<Value> values) {
            require(values.size() == 2, "ROUND需要2个参数");
            BigDecimal number = values.get(0).requireNumber("ROUND");
            int scale = decimalScale(values.get(1), "ROUND");
            return Value.number(number.setScale(scale, RoundingMode.HALF_UP));
        }

        /** @return 按指定位数向零截断小数的结果。 */
        private Value trunc(List<Value> values) {
            require(values.size() == 2, "TRUNC需要2个参数");
            BigDecimal number = values.get(0).requireNumber("TRUNC");
            int scale = decimalScale(values.get(1), "TRUNC");
            return Value.number(number.setScale(scale, RoundingMode.DOWN));
        }

        /**
         * 解析并校验小数处理函数的小数位数。
         *
         * @param value 小数位数参数
         * @param function 函数名称
         * @return 0到20之间的小数位数
         */
        private int decimalScale(Value value, String function) {
            int scale;
            try {
                scale = value.requireNumber(function).intValueExact();
            } catch (ArithmeticException exception) {
                throw new IllegalArgumentException(function + "小数位数必须为整数");
            }
            require(scale >= 0 && scale <= 20, function + "小数位数必须在0到20之间");
            return scale;
        }

        /**
         * 按指定数学方向将数值取整。
         *
         * @param values 函数参数
         * @param function 函数名称
         * @param roundingMode 取整方向
         * @return 取整后的数值
         */
        private Value integerRound(List<Value> values, String function,
            RoundingMode roundingMode) {
            require(values.size() == 1, function + "需要1个参数");
            return Value.number(values.get(0).requireNumber(function).setScale(0, roundingMode));
        }

        /** @return 绝对值结果。 */
        private Value abs(List<Value> values) {
            require(values.size() == 1, "ABS需要1个参数");
            return Value.number(values.get(0).requireNumber("ABS").abs());
        }

        /** @return 最小值或最大值。 */
        private Value minMax(List<Value> values, boolean minimum) {
            require(values.size() >= 2, (minimum ? "MIN" : "MAX") + "至少需要2个参数");
            BigDecimal selected = values.get(0).requireNumber(minimum ? "MIN" : "MAX");
            for (int index = 1; index < values.size(); index++) {
                BigDecimal candidate = values.get(index).requireNumber(minimum ? "MIN" : "MAX");
                if ((minimum && candidate.compareTo(selected) < 0)
                    || (!minimum && candidate.compareTo(selected) > 0)) selected = candidate;
            }
            return Value.number(selected);
        }
    }

    private enum TokenType { NUMBER, STRING, IDENTIFIER, OPERATOR, LEFT_PAREN, RIGHT_PAREN, COMMA, END }

    /** 词法单元。 */
    private static final class Token {
        private final TokenType type;
        private final String text;
        private Token(TokenType type, String text) { this.type = type; this.text = text; }
    }

    /** 受限公式词法器。 */
    private static final class Lexer {
        private final String source;
        private final Set<String> variableCodes;
        private int position;
        private Lexer(String source, Set<String> variableCodes) {
            this.source = source;
            this.variableCodes = variableCodes;
        }

        /** @return 读取下一个词法单元。 */
        private Token next() {
            skipWhitespace();
            if (position >= source.length()) return new Token(TokenType.END, "");
            Token candidate = candidateVariable();
            if (candidate != null) return candidate;
            char current = source.charAt(position);
            if (Character.isDigit(current) || current == '.') return number();
            if (current == '\'') return string();
            if (Character.isLetter(current) || current == '_') return identifier();
            position++;
            if (current == '(') return new Token(TokenType.LEFT_PAREN, "(");
            if (current == ')') return new Token(TokenType.RIGHT_PAREN, ")");
            if (current == ',') return new Token(TokenType.COMMA, ",");
            if ("+-*/><=!".indexOf(current) >= 0) {
                String operator = String.valueOf(current);
                if (position < source.length() && source.charAt(position) == '='
                    && "><=!".indexOf(current) >= 0) operator += source.charAt(position++);
                require(!"!".equals(operator), "无法识别的运算符：!");
                return new Token(TokenType.OPERATOR, operator);
            }
            throw new IllegalArgumentException("无法识别的字符：" + current);
        }

        /** 优先按变量候选代码匹配完整指标编码，避免数字开头编码被拆分。 */
        private Token candidateVariable() {
            String matched = null;
            for (String code : variableCodes) {
                if (position + code.length() > source.length()
                    || !source.regionMatches(true, position, code, 0, code.length())) {
                    continue;
                }
                int end = position + code.length();
                boolean rightBoundary = end == source.length()
                    || !isIdentifierCharacter(source.charAt(end));
                if (rightBoundary && (matched == null || code.length() > matched.length())) {
                    matched = code;
                }
            }
            if (matched == null) return null;
            position += matched.length();
            return new Token(TokenType.IDENTIFIER, matched);
        }

        private boolean isIdentifierCharacter(char character) {
            return Character.isLetterOrDigit(character) || character == '_';
        }

        /** 跳过空白。 */
        private void skipWhitespace() {
            while (position < source.length() && Character.isWhitespace(source.charAt(position))) position++;
        }

        /** @return 读取数字。 */
        private Token number() {
            int start = position;
            boolean decimal = false;
            while (position < source.length()) {
                char current = source.charAt(position);
                if (current == '.') {
                    if (decimal) break;
                    decimal = true;
                } else if (!Character.isDigit(current)) break;
                position++;
            }
            String text = source.substring(start, position);
            require(!".".equals(text), "数值格式不合法");
            if (variableCodes.contains(text.toUpperCase(Locale.ROOT))) {
                return new Token(TokenType.IDENTIFIER, text);
            }
            return new Token(TokenType.NUMBER, text);
        }

        /** @return 读取单引号字符串并处理转义。 */
        private Token string() {
            position++;
            StringBuilder value = new StringBuilder();
            while (position < source.length()) {
                char current = source.charAt(position++);
                if (current == '\'') return new Token(TokenType.STRING, value.toString());
                if (current == '\\') {
                    require(position < source.length(), "字符串转义不完整");
                    char escaped = source.charAt(position++);
                    require(escaped == '\'' || escaped == '\\', "仅支持转义单引号和反斜杠");
                    value.append(escaped);
                } else value.append(current);
            }
            throw new IllegalArgumentException("字符串缺少结束单引号");
        }

        /** @return 读取标识符。 */
        private Token identifier() {
            int start = position++;
            while (position < source.length()) {
                char current = source.charAt(position);
                if (!Character.isLetterOrDigit(current) && current != '_') break;
                position++;
            }
            return new Token(TokenType.IDENTIFIER, source.substring(start, position));
        }
    }

    /** 受限公式递归下降解析器。 */
    private static final class Parser {
        private final Lexer lexer;
        private Token current;
        private int depth;
        private Parser(String source, Set<String> variableCodes) {
            lexer = new Lexer(source, variableCodes);
            current = lexer.next();
        }

        /** @return 解析完整表达式。 */
        private Node parseExpression() { return parseComparison(); }

        /** @return 解析比较表达式。 */
        private Node parseComparison() {
            Node node = parseAdditive();
            while (current.type == TokenType.OPERATOR
                && (">".equals(current.text) || ">=".equals(current.text)
                || "<".equals(current.text) || "<=".equals(current.text)
                || "=".equals(current.text) || "!=".equals(current.text))) {
                String operator = current.text;
                advance();
                node = new BinaryNode(operator, node, parseAdditive());
            }
            return node;
        }

        /** @return 解析加减表达式。 */
        private Node parseAdditive() {
            Node node = parseMultiplicative();
            while (isOperator("+") || isOperator("-")) {
                String operator = current.text;
                advance();
                node = new BinaryNode(operator, node, parseMultiplicative());
            }
            return node;
        }

        /** @return 解析乘除表达式。 */
        private Node parseMultiplicative() {
            Node node = parseUnary();
            while (isOperator("*") || isOperator("/")) {
                String operator = current.text;
                advance();
                node = new BinaryNode(operator, node, parseUnary());
            }
            return node;
        }

        /** @return 解析一元正负。 */
        private Node parseUnary() {
            if (isOperator("+") || isOperator("-")) {
                String operator = current.text;
                advance();
                return new UnaryNode(operator, parseUnary());
            }
            return parsePrimary();
        }

        /** @return 解析字面量、变量、函数和括号。 */
        private Node parsePrimary() {
            if (current.type == TokenType.NUMBER) {
                Node node = new LiteralNode(Value.number(new BigDecimal(current.text)));
                advance();
                return node;
            }
            if (current.type == TokenType.STRING) {
                Node node = new LiteralNode(Value.string(current.text));
                advance();
                return node;
            }
            if (current.type == TokenType.IDENTIFIER) return parseIdentifier();
            if (current.type == TokenType.LEFT_PAREN) {
                enterDepth();
                advance();
                Node node = parseExpression();
                expect(TokenType.RIGHT_PAREN, "括号不匹配");
                advance();
                depth--;
                return node;
            }
            throw new IllegalArgumentException("表达式缺少值：" + current.text);
        }

        /** @return 解析标识符关键字、变量或函数。 */
        private Node parseIdentifier() {
            String identifier = current.text;
            advance();
            String upper = identifier.toUpperCase(Locale.ROOT);
            if ("TRUE".equals(upper)) return new LiteralNode(Value.bool(true));
            if ("FALSE".equals(upper)) return new LiteralNode(Value.bool(false));
            if ("NULL".equals(upper)) return new LiteralNode(Value.nullValue());
            if (current.type != TokenType.LEFT_PAREN) return new VariableNode(identifier);
            enterDepth();
            advance();
            List<Node> arguments = new ArrayList<>();
            if (current.type != TokenType.RIGHT_PAREN) {
                arguments.add(parseExpression());
                while (current.type == TokenType.COMMA) {
                    require(arguments.size() < MAX_ARGUMENT_COUNT, "函数参数不能超过100个");
                    advance();
                    arguments.add(parseExpression());
                }
            }
            expect(TokenType.RIGHT_PAREN, "函数" + identifier + "缺少右括号");
            advance();
            depth--;
            return new FunctionNode(identifier, arguments);
        }

        /** 增加嵌套深度并执行上限校验。 */
        private void enterDepth() {
            depth++;
            require(depth <= MAX_NESTING_DEPTH, "公式嵌套不能超过32层");
        }

        /** @return 当前是否为指定运算符。 */
        private boolean isOperator(String operator) {
            return current.type == TokenType.OPERATOR && operator.equals(current.text);
        }

        /** 前进一个词法单元。 */
        private void advance() { current = lexer.next(); }

        /** 校验当前词法单元类型。 */
        private void expect(TokenType type, String message) { require(current.type == type, message); }
    }
}
