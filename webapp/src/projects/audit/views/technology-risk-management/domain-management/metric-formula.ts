export interface FormulaValidationResult {
  valid: boolean;
  message: string;
}

export interface FormulaFunction {
  name: string;
  category: "条件" | "逻辑" | "空值" | "字符串" | "数值";
  description: string;
  template: string;
  example: string;
}

export const FORMULA_FUNCTIONS: FormulaFunction[] = [
  {
    name: "IF",
    category: "条件",
    description: "条件成立时返回真值，否则返回假值。",
    template: "IF ( 条件, 真值, 假值 )",
    example: "IF ( NET_CAP > 10, NET_CAP, 0 )",
  },
  {
    name: "AND",
    category: "逻辑",
    description: "所有条件均成立时返回真。",
    template: "AND ( 条件1, 条件2 )",
    example: "AND ( NET_CAP > 10, LIQ_RAT > 20 )",
  },
  {
    name: "OR",
    category: "逻辑",
    description: "任一条件成立时返回真。",
    template: "OR ( 条件1, 条件2 )",
    example: "OR ( NET_CAP < 10, LIQ_RAT < 20 )",
  },
  {
    name: "NOT",
    category: "逻辑",
    description: "对逻辑值取反。",
    template: "NOT ( 条件 )",
    example: "NOT ( IS_NULL ( NET_CAP ) )",
  },
  {
    name: "COALESCE",
    category: "空值",
    description: "依次返回第一个非空值。",
    template: "COALESCE ( 值1, 默认值 )",
    example: "COALESCE ( NET_CAP, 0 )",
  },
  {
    name: "IS_NULL",
    category: "空值",
    description: "判断值是否为空。",
    template: "IS_NULL ( 值 )",
    example: "IS_NULL ( NET_CAP )",
  },
  {
    name: "CONTAINS",
    category: "字符串",
    description: "判断文本是否包含关键字。",
    template: "CONTAINS ( 文本, 关键字 )",
    example: "CONTAINS ( SYSTEM_NAME, '核心' )",
  },
  {
    name: "STARTS_WITH",
    category: "字符串",
    description: "判断文本是否以指定前缀开始。",
    template: "STARTS_WITH ( 文本, 前缀 )",
    example: "STARTS_WITH ( SYSTEM_CODE, 'CORE_' )",
  },
  {
    name: "ENDS_WITH",
    category: "字符串",
    description: "判断文本是否以指定后缀结束。",
    template: "ENDS_WITH ( 文本, 后缀 )",
    example: "ENDS_WITH ( SYSTEM_NAME, '系统' )",
  },
  {
    name: "IN",
    category: "字符串",
    description: "判断值是否属于给定集合。",
    template: "IN ( 值, 值1, 值2 )",
    example: "IN ( SYSTEM_LEVEL, '一级', '二级' )",
  },
  {
    name: "ROUND",
    category: "数值",
    description: "按小数位数四舍五入。",
    template: "ROUND ( 数值, 小数位数 )",
    example: "ROUND ( NET_CAP / LIQ_RAT, 2 )",
  },
  {
    name: "TRUNC",
    category: "数值",
    description: "按小数位数直接截断，不进行四舍五入。",
    template: "TRUNC ( 数值, 小数位数 )",
    example: "TRUNC ( NET_CAP / LIQ_RAT, 2 )",
  },
  {
    name: "CEIL",
    category: "数值",
    description: "向上取整为最接近的整数。",
    template: "CEIL ( 数值 )",
    example: "CEIL ( NET_CAP / LIQ_RAT )",
  },
  {
    name: "FLOOR",
    category: "数值",
    description: "向下取整为最接近的整数。",
    template: "FLOOR ( 数值 )",
    example: "FLOOR ( NET_CAP / LIQ_RAT )",
  },
  {
    name: "ABS",
    category: "数值",
    description: "返回数值的绝对值。",
    template: "ABS ( 数值 )",
    example: "ABS ( NET_CAP - LIQ_RAT )",
  },
  {
    name: "MIN",
    category: "数值",
    description: "返回多个数值中的最小值。",
    template: "MIN ( 数值1, 数值2 )",
    example: "MIN ( NET_CAP, LIQ_RAT )",
  },
  {
    name: "MAX",
    category: "数值",
    description: "返回多个数值中的最大值。",
    template: "MAX ( 数值1, 数值2 )",
    example: "MAX ( NET_CAP, LIQ_RAT )",
  },
];

const FORMULA_KEYWORDS = [
  ...FORMULA_FUNCTIONS.map((item) => item.name),
  "ELSE",
  "TRUE",
  "FALSE",
  "NULL",
];

export function extractMetricReferences(
  expression: string,
  candidateCodes: string[] = [],
): string[] {
  const expressionWithoutLiterals = expression.replace(/'(?:[^'\\]|\\.)*'|"(?:[^"\\]|\\.)*"/g, "");
  const references: string[] = [];
  const normalizedCandidates = new Set(candidateCodes.map((code) => code.toUpperCase()));
  const orderedCandidates = [...normalizedCandidates].sort(
    (left, right) => right.length - left.length,
  );
  const identifierPattern = /[A-Za-z_][A-Za-z0-9_]*|\d+(?:\.\d+)?/g;
  let match: RegExpExecArray | null;
  let cursor = 0;
  while (cursor < expressionWithoutLiterals.length) {
    identifierPattern.lastIndex = cursor;
    match = identifierPattern.exec(expressionWithoutLiterals);
    if (!match) break;
    const candidate = orderedCandidates.find(
      (code) =>
        expressionWithoutLiterals.slice(match!.index, match!.index + code.length).toUpperCase() ===
          code &&
        (match!.index === 0 || !/[A-Za-z0-9_]/.test(expressionWithoutLiterals[match!.index - 1])) &&
        (match!.index + code.length === expressionWithoutLiterals.length ||
          !/[A-Za-z0-9_]/.test(expressionWithoutLiterals[match!.index + code.length])),
    );
    if (candidate) {
      if (!references.includes(candidate)) references.push(candidate);
      cursor = match.index + candidate.length;
      continue;
    }
    const identifier = match[0];
    const normalized = identifier.toUpperCase();
    const isNumericToken = /^\d/.test(identifier);
    const suffix = expressionWithoutLiterals.slice(match.index + identifier.length);
    const isFunctionCall = /^\s*\(/.test(suffix);
    const isReference = normalizedCandidates.has(normalized) || !isNumericToken;
    if (
      isReference &&
      !FORMULA_KEYWORDS.includes(normalized) &&
      !isFunctionCall &&
      !references.includes(normalized)
    ) {
      references.push(normalized);
    }
    cursor = match.index + identifier.length;
  }
  return references;
}

export function appendFormulaToken(expression: string, token: string): string {
  return [expression.trim(), token.trim()].filter(Boolean).join(" ");
}

export function translateMetricCodes(
  expression: string,
  metrics: Array<{ metricCode: string; metricName: string }>,
): string {
  const metricNames = new Map(
    metrics.map((metric) => [metric.metricCode.toUpperCase(), metric.metricName]),
  );
  const orderedCodes = [...metricNames.keys()].sort((left, right) => right.length - left.length);
  return expression
    .split(/('(?:[^'\\]|\\.)*'|"(?:[^"\\]|\\.)*")/g)
    .map((segment, index) =>
      index % 2 === 1 ? segment : replaceMetricCodes(segment, orderedCodes, metricNames),
    )
    .join("");
}

function replaceMetricCodes(
  expression: string,
  orderedCodes: string[],
  metricNames: Map<string, string>,
): string {
  let result = "";
  let cursor = 0;
  while (cursor < expression.length) {
    const code = orderedCodes.find(
      (candidate) =>
        expression.slice(cursor, cursor + candidate.length).toUpperCase() === candidate &&
        (cursor === 0 || !/[A-Za-z0-9_]/.test(expression[cursor - 1])) &&
        (cursor + candidate.length === expression.length ||
          !/[A-Za-z0-9_]/.test(expression[cursor + candidate.length])),
    );
    if (code) {
      result += metricNames.get(code) || code;
      cursor += code.length;
    } else {
      result += expression[cursor];
      cursor++;
    }
  }
  return result;
}

export function validateMetricFormula(
  expression: string,
  availableMetricCodes: string[],
  currentMetricCode?: string,
): FormulaValidationResult {
  const normalized = expression.trim();
  if (!normalized) return { valid: false, message: "运算公式不能为空" };

  let balance = 0;
  for (const character of normalized) {
    if (character === "(") balance++;
    if (character === ")") balance--;
    if (balance < 0) return { valid: false, message: "运算公式括号不匹配" };
  }
  if (balance !== 0) return { valid: false, message: "运算公式括号不匹配" };
  const normalizedAvailableCodes = availableMetricCodes.map((item) => item.toUpperCase());
  const referenceCandidateCodes = currentMetricCode
    ? [...availableMetricCodes, currentMetricCode]
    : availableMetricCodes;
  const directZeroDivisorPattern = /\/\s*[+-]?(0+(?:\.0+)?)(?=\s|$|[)+\-*/])/g;
  let directZeroDivisor: RegExpExecArray | null;
  while ((directZeroDivisor = directZeroDivisorPattern.exec(normalized)) !== null) {
    if (!normalizedAvailableCodes.includes(directZeroDivisor[1].toUpperCase())) {
      return { valid: false, message: "运算公式存在除零风险" };
    }
  }

  const metricCodes = extractMetricReferences(normalized, referenceCandidateCodes);
  const selfReference = metricCodes.find((item) => item === currentMetricCode?.toUpperCase());
  if (selfReference) {
    return {
      valid: false,
      message: `运算公式不能引用指标自身：${selfReference}`,
    };
  }
  const unavailableCode = metricCodes.find((item) => !normalizedAvailableCodes.includes(item));
  if (unavailableCode) {
    return {
      valid: false,
      message: `运算公式引用了不可用指标：${unavailableCode}`,
    };
  }
  return { valid: true, message: "公式校验通过" };
}
