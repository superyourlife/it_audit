export const RANGE_AGGREGATE_VARIABLES = ['AVG', 'MAX', 'MIN', 'MEDIAN'] as const;

export interface RangeBoundValidation {
  valid: boolean;
  message?: string;
  constantValue?: number;
}

type Token = { type: 'number' | 'variable' | 'operator' | 'left' | 'right' | 'end'; text: string; value?: number };

class Parser {
  private index = 0;
  readonly normalized: string[] = [];
  hasVariable = false;

  constructor(private readonly tokens: Token[]) {}

  parse(): number {
    const value = this.additive();
    if (this.current().type !== 'end') throw new Error('范围边界表达式格式不正确');
    return value;
  }

  private additive(): number {
    let value = this.multiplicative();
    while (this.current().text === '+' || this.current().text === '-') {
      const operator = this.take().text; this.normalized.push(operator);
      const right = this.multiplicative(); value = operator === '+' ? value + right : value - right;
    }
    return value;
  }

  private multiplicative(): number {
    let value = this.unary();
    while (this.current().text === '*' || this.current().text === '/') {
      const operator = this.take().text; this.normalized.push(operator);
      const right = this.unary();
      if (operator === '/' && !this.hasVariable && right === 0) throw new Error('范围边界表达式除数不能为零');
      value = operator === '*' ? value * right : value / right;
    }
    return value;
  }

  private unary(): number {
    if (this.current().text === '+' || this.current().text === '-') {
      const operator = this.take().text; this.normalized.push(operator);
      const value = this.unary(); return operator === '-' ? -value : value;
    }
    return this.primary();
  }

  private primary(): number {
    const token = this.current();
    if (token.type === 'number') { this.take(); this.normalized.push(normalizeNumber(token.text)); return token.value!; }
    if (token.type === 'variable') { this.take(); this.normalized.push(token.text); this.hasVariable = true; return 0; }
    if (token.type === 'left') {
      this.take(); this.normalized.push('('); const value = this.additive();
      if (this.current().type !== 'right') throw new Error('范围边界表达式缺少右括号');
      this.take(); this.normalized.push(')'); return value;
    }
    throw new Error('范围边界表达式格式不正确');
  }

  private current(): Token { return this.tokens[this.index]; }
  private take(): Token { return this.tokens[this.index++]; }
}

function tokenize(source: string): Token[] {
  if (/\/\s*[+-]?\s*(?:0+(?:\.0*)?|\.0+)(?![\d.])/.test(source)) {
    throw new Error('范围边界表达式除数不能为零');
  }
  const tokens: Token[] = [];
  let index = 0;
  while (index < source.length) {
    const char = source[index];
    if (/\s/.test(char)) { index += 1; continue; }
    if (/[+\-*/]/.test(char)) { tokens.push({ type: 'operator', text: char }); index += 1; continue; }
    if (char === '(' || char === ')') { tokens.push({ type: char === '(' ? 'left' : 'right', text: char }); index += 1; continue; }
    if (/[\d.]/.test(char)) {
      const match = source.slice(index).match(/^(?:\d+(?:\.\d*)?|\.\d+)/);
      if (!match) throw new Error('范围边界数字格式不正确');
      const value = Number(match[0]); if (!Number.isFinite(value)) throw new Error('范围边界数字格式不正确');
      tokens.push({ type: 'number', text: match[0], value }); index += match[0].length; continue;
    }
    if (/[A-Za-z_]/.test(char)) {
      const identifier = source.slice(index).match(/^[A-Za-z_][A-Za-z_0-9]*/)?.[0] ?? '';
      const upper = identifier.toUpperCase();
      if (!(RANGE_AGGREGATE_VARIABLES as readonly string[]).includes(upper)) {
        throw new Error('范围边界只支持 AVG、MAX、MIN、MEDIAN 和数值运算');
      }
      tokens.push({ type: 'variable', text: upper }); index += identifier.length; continue;
    }
    throw new Error('范围边界只支持 AVG、MAX、MIN、MEDIAN 和数值运算');
  }
  tokens.push({ type: 'end', text: '' });
  return tokens;
}

function normalizeNumber(value: string): string { return String(Number(value)); }

function formatTokens(tokens: string[]): string {
  return tokens.join(' ').replace(/\(\s+/g, '(').replace(/\s+\)/g, ')').trim();
}

export function validateRangeBoundExpression(value: unknown): RangeBoundValidation {
  if (value === undefined || value === null || String(value).trim() === '') return { valid: true };
  try {
    const parser = new Parser(tokenize(String(value).trim()));
    const result = parser.parse();
    return parser.hasVariable ? { valid: true } : { valid: true, constantValue: result };
  } catch (error) {
    return { valid: false, message: error instanceof Error ? error.message : '范围边界表达式格式不正确' };
  }
}

export function normalizeRangeBoundExpression(value: unknown): string | undefined {
  if (value === undefined || value === null || String(value).trim() === '') return undefined;
  const parser = new Parser(tokenize(String(value).trim())); parser.parse();
  return formatTokens(parser.normalized);
}
