import React, { useState } from 'react';
import { PiggyBank, X } from 'lucide-react';
import { api } from '../api/client';
import { Account, SavingsGoal } from '../types';

interface GoalContributeModalProps {
  goal: SavingsGoal;
  accounts: Account[];
  fmt: (n?: number) => string;
  onClose: () => void;
  onContributed: () => Promise<void>;
}

export function GoalContributeModal({
  goal,
  accounts,
  fmt,
  onClose,
  onContributed,
}: GoalContributeModalProps) {
  const [amount, setAmount] = useState('100.00');
  const [accountId, setAccountId] = useState(accounts[0]?.id || '');
  const [notes, setNotes] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!amount) return;
    setLoading(true);
    try {
      await api.post(`/goals/${goal.id}/contributions`, {
        amount: parseFloat(amount),
        accountId: accountId || undefined,
        notes: notes || `Contribution to ${goal.name}`,
      });
      await onContributed();
      onClose();
    } catch (err: any) {
      alert(err.response?.data?.message || 'Error adding contribution');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 bg-black/70 backdrop-blur-sm flex items-center justify-center p-4">
      <div className="bg-slate-900 border border-slate-800 rounded-3xl p-6 max-w-md w-full shadow-2xl">
        <div className="flex items-center justify-between mb-3">
          <h3 className="text-lg font-bold text-white flex items-center gap-2">
            <PiggyBank className="w-5 h-5 text-purple-400" /> Add Money to Goal
          </h3>
          <button onClick={onClose} className="text-slate-400 hover:text-white">
            <X className="w-5 h-5" />
          </button>
        </div>

        <p className="text-xs text-slate-400 mb-4">
          <strong className="text-white">{goal.name}</strong> · Saved {fmt(goal.currentAmount)} of{' '}
          {fmt(goal.targetAmount)}
        </p>

        <form onSubmit={handleSubmit} className="space-y-3.5">
          <div>
            <label className="block text-xs font-semibold text-slate-300 mb-1">Amount</label>
            <input
              type="number"
              step="0.01"
              min="0.01"
              value={amount}
              onChange={(e) => setAmount(e.target.value)}
              className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-xl text-xs text-white"
              required
            />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-300 mb-1">
              From Account (optional — deducts balance)
            </label>
            <select
              value={accountId}
              onChange={(e) => setAccountId(e.target.value)}
              className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-xl text-xs text-white"
            >
              <option value="">Track only (no account deduction)</option>
              {accounts.map((a) => (
                <option key={a.id} value={a.id}>
                  {a.name} ({fmt(a.currentBalance)})
                </option>
              ))}
            </select>
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-300 mb-1">Notes</label>
            <input
              type="text"
              value={notes}
              onChange={(e) => setNotes(e.target.value)}
              placeholder="e.g. Monthly bonus deposit"
              className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-xl text-xs text-white"
            />
          </div>
          <div className="flex justify-end gap-2 pt-2">
            <button
              type="button"
              onClick={onClose}
              className="px-4 py-2 bg-slate-800 text-slate-300 rounded-xl text-xs font-semibold"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={loading}
              className="px-5 py-2 bg-purple-600 hover:bg-purple-500 text-white rounded-xl text-xs font-semibold disabled:opacity-50"
            >
              {loading ? 'Adding...' : 'Contribute'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
