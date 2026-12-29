import { describe, expect, it } from 'vitest';
import { formatCurrency, getCurrentYearMonth, getMonthLabel } from './format';

describe('format utils', () => {
  it('formats USD currency values accurately', () => {
    expect(formatCurrency(1234.5, 'USD')).toBe('$1,234.50');
    expect(formatCurrency(undefined, 'USD')).toBe('$0.00');
  });

  it('returns 1-indexed month and year from a Date', () => {
    const sample = new Date(2026, 11, 29); // December 29, 2026
    expect(getCurrentYearMonth(sample)).toEqual({ year: 2026, month: 12 });
  });

  it('returns readable month label', () => {
    expect(getMonthLabel(2026, 9)).toBe('September 2026');
  });
});
