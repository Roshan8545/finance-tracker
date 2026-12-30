import { describe, expect, it } from 'vitest';
import { suggestCategoryId } from './autoCategorize';
import { Category } from '../types';

const sampleCategories: Category[] = [
  { id: 'c-food', name: 'Food & Dining', type: 'EXPENSE', icon: 'Utensils', colorHex: '#EF4444', isSystemDefault: true },
  { id: 'c-sub', name: 'Subscriptions', type: 'EXPENSE', icon: 'CreditCard', colorHex: '#7C3AED', isSystemDefault: true },
  { id: 'c-sal', name: 'Salary', type: 'INCOME', icon: 'Briefcase', colorHex: '#10B981', isSystemDefault: true },
];

describe('autoCategorize', () => {
  it('matches Swiggy to Food & Dining for expenses', () => {
    expect(suggestCategoryId('Swiggy dinner order', 'EXPENSE', sampleCategories)).toBe('c-food');
  });

  it('matches Netflix to Subscriptions', () => {
    expect(suggestCategoryId('Monthly Netflix plan', 'EXPENSE', sampleCategories)).toBe('c-sub');
  });

  it('matches Salary for income type only', () => {
    expect(suggestCategoryId('December salary credit', 'INCOME', sampleCategories)).toBe('c-sal');
    expect(suggestCategoryId('December salary credit', 'EXPENSE', sampleCategories)).toBeNull();
  });

  it('returns null for transfers', () => {
    expect(suggestCategoryId('Swiggy', 'TRANSFER', sampleCategories)).toBeNull();
  });
});
