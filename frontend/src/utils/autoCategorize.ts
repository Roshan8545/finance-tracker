import { Category } from '../types';

const KEYWORD_RULES: Array<{ keywords: string[]; categoryNames: string[] }> = [
  { keywords: ['swiggy', 'zomato', 'food', 'dinner', 'lunch', 'breakfast', 'coffee', 'cafe', 'starbucks', 'pizza', 'burger', 'restaurant', 'grocer', 'blinkit', 'zepto', 'instamart'], categoryNames: ['food & dining', 'groceries'] },
  { keywords: ['uber', 'ola', 'rapido', 'fuel', 'petrol', 'diesel', 'metro', 'bus', 'train', 'cab', 'auto', 'parking', 'toll'], categoryNames: ['transport', 'transportation'] },
  { keywords: ['flight', 'hotel', 'airbnb', 'trip', 'vacation', 'makemytrip', 'irctc', 'travel'], categoryNames: ['travel'] },
  { keywords: ['netflix', 'spotify', 'prime', 'hotstar', 'youtube', 'disney', 'subscription', 'icloud', 'chatgpt'], categoryNames: ['subscriptions', 'entertainment'] },
  { keywords: ['movie', 'cinema', 'pvr', 'inox', 'game', 'concert', 'party'], categoryNames: ['entertainment'] },
  { keywords: ['rent', 'house', 'pg', 'hostel', 'maintenance', 'landlord'], categoryNames: ['rent & housing', 'housing & rent'] },
  { keywords: ['electric', 'bill', 'wifi', 'broadband', 'fiber', 'jio', 'airtel', 'water', 'gas', 'recharge', 'mobile', 'utility'], categoryNames: ['bills & utilities', 'utilities & bills'] },
  { keywords: ['amazon', 'flipkart', 'myntra', 'ajio', 'zara', 'nike', 'mall', 'clothes', 'shirt', 'shoe', 'shop'], categoryNames: ['shopping'] },
  { keywords: ['doctor', 'hospital', 'pharmacy', 'medicine', 'apollo', '1mg', 'clinic', 'health', 'gym', 'dentist'], categoryNames: ['healthcare'] },
  { keywords: ['course', 'udemy', 'coursera', 'book', 'college', 'tuition', 'exam', 'fee', 'school', 'education'], categoryNames: ['education'] },
  { keywords: ['salary', 'payroll', 'stipend', 'paycheck', 'bonus'], categoryNames: ['salary'] },
  { keywords: ['freelance', 'client', 'upwork', 'fiverr', 'consulting', 'invoice'], categoryNames: ['freelancing', 'freelance'] },
  { keywords: ['dividend', 'interest', 'sip', 'mutual fund', 'stock', 'profit', 'investment', 'return'], categoryNames: ['investment', 'investment returns'] },
];

export function suggestCategoryId(
  description: string,
  txType: 'INCOME' | 'EXPENSE' | 'TRANSFER',
  categories: Category[]
): string | null {
  if (txType === 'TRANSFER' || !description || description.trim().length < 2) {
    return null;
  }
  const lower = description.toLowerCase();
  const eligible = categories.filter((c) => c.type === txType);

  for (const rule of KEYWORD_RULES) {
    if (rule.keywords.some((kw) => lower.includes(kw))) {
      const match = eligible.find((c) =>
        rule.categoryNames.includes(c.name.trim().toLowerCase())
      );
      if (match) return match.id;
    }
  }
  return null;
}
