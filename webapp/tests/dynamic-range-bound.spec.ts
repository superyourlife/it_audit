import {
  normalizeRangeBoundExpression,
  validateRangeBoundExpression,
} from '../src/projects/audit/views/technology-risk-management/model-management/range-bound-expression';

describe('dynamic range bound expression', () => {
  it('accepts aggregate arithmetic and normalizes keywords and operators', () => {
    expect(validateRangeBoundExpression('MEDIAN * 0.5').valid).toBe(true);
    expect(validateRangeBoundExpression('-(AVG + MAX) / 2').valid).toBe(true);
    expect(normalizeRangeBoundExpression(' median*0.5 ')).toBe('MEDIAN * 0.5');
  });

  it('rejects identifiers outside the whitelist, functions and zero division', () => {
    expect(validateRangeBoundExpression('OTHER_METRIC * 2')).toEqual({
      valid: false,
      message: '范围边界只支持 AVG、MAX、MIN、MEDIAN 和数值运算',
    });
    expect(validateRangeBoundExpression('ROUND(AVG, 2)').valid).toBe(false);
    expect(validateRangeBoundExpression('AVG / 0').valid).toBe(false);
  });

  it('returns constant values for static compatibility checks', () => {
    expect(validateRangeBoundExpression('10 / 4').constantValue).toBe(2.5);
    expect(validateRangeBoundExpression('AVG * 0.5').constantValue).toBeUndefined();
  });
});
