import React, { useState } from 'react';
import { Pause, Play, Plus, RefreshCw, Trash2, X } from 'lucide-react';
import { api } from '../api/client';
import { Account, Category, RecurringTransaction } from '../types';

interface RecurringViewProps {
  recurring: RecurringTransaction[];
  accounts: Account[];
  categories: Category[];
  fmt: (n?: number) => string;
  onRefresh: () => Promise<void>;
}

export function RecurringView({ recurring, accounts, categories, fmt, onRefresh }: RecurringViewProps) {
  const [showModal, setShowModal] = useState(false);
  const [description, setDescription] = useState('');
  const [type, setType] = useState<'INCOME' | 'EXPENSE'>('EXPENSE');
  const [accountId, setAccountId] = useState(accounts[0]?.id || '');
  const [categoryId, setCategoryId] = useState('');
  const [amount, setAmount] = useState('');
  const [frequency, setFrequency] = useState<RecurringTransaction['frequency']>('MONTHLY');
  const [startDate, setStartDate] = useState(() => new Date().toISOString().split('T')[0]);
  const [processing, setProcessing] = useState(false);

  const handleCreate = async (e: React.FormEvent) => {
    e.preventDefault();
    const targetAcc = accountId || accounts[0]?.id;
    if (!targetAcc || !description || !amount) return;
    try {
      await api.post('/recurring', {
        accountId: targetAcc,
        categoryId: categoryId || undefined,
        type,
        amount: parseFloat(amount),
        description,
        frequency,
        startDate,
      });
      setShowModal(false);
      setDescription('');
      setAmount('');
      await onRefresh();
    } catch (err: any) {
      alert(err.response?.data?.message || 'Error creating recurring schedule');
    }
  };

  const handleToggle = async (item: RecurringTransaction) => {
    try {
      await api.patch(`/recurring/${item.id}/status?active=${!item.active}`);
      await onRefresh();
    } catch (err: any) {
      alert(err.response?.data?.message || 'Failed to update status');
    }
  };

  const handleDelete = async (id: string) => {
    if (!confirm('Delete this recurring schedule?')) return;
    try {
      await api.delete(`/recurring/${id}`);
      await onRefresh();
    } catch (err: any) {
      alert(err.response?.data?.message || 'Failed to delete schedule');
    }
  };

  const handleProcessNow = async () => {
    setProcessing(true);
    try {
      const res = await api.post('/recurring/process');
      const count = res.data?.data?.processedCount ?? 0;
      alert(`Processed ${count} due recurring transaction(s).`);
      await onRefresh();
    } catch (err: any) {
      alert(err.response?.data?.message || 'Failed to process due items');
    } finally {
      setProcessing(false);
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h2 className="text-xl font-bold text-white">Recurring Payments & Subscriptions</h2>
          <p className="text-xs text-slate-400">
            Automate rent, EMIs, SIPs, salary, and subscriptions with nightly scheduling.
          </p>
        </div>
        <div className="flex items-center gap-2">
          <button
            onClick={handleProcessNow}
            disabled={processing}
            className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-200 font-semibold text-xs disabled:opacity-50"
          >
            <RefreshCw className={`w-3.5 h-3.5 ${processing ? 'animate-spin' : ''}`} /> Run Due Now
          </button>
          <button
            onClick={() => {
              setAccountId(accounts[0]?.id || '');
              setShowModal(true);
            }}
            className="inline-flex items-center gap-1.5 px-4 py-2 rounded-xl bg-brand-600 hover:bg-brand-500 text-white font-semibold text-xs shadow"
          >
            <Plus className="w-4 h-4" /> New Schedule
          </button>
        </div>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
        {recurring.map((item) => (
          <div
            key={item.id}
            className={`p-5 rounded-2xl bg-slate-900 border space-y-3 ${
              item.active ? 'border-slate-800' : 'border-slate-800/40 opacity-65'
            }`}
          >
            <div className="flex items-start justify-between gap-2">
              <div>
                <h3 className="font-bold text-sm text-white">{item.description}</h3>
                <p className="text-[11px] text-slate-400">
                  {item.accountName || 'Account'} · {item.categoryName || item.type}
                </p>
              </div>
              <span
                className={`px-2 py-0.5 rounded-full text-[10px] font-bold ${
                  item.active
                    ? 'bg-emerald-500/10 text-emerald-400 border border-emerald-500/20'
                    : 'bg-slate-800 text-slate-400'
                }`}
              >
                {item.frequency}
              </span>
            </div>

            <div className="flex items-baseline justify-between">
              <span
                className={`text-xl font-black ${
                  item.type === 'INCOME' ? 'text-emerald-400' : 'text-red-400'
                }`}
              >
                {item.type === 'INCOME' ? '+' : '-'}
                {fmt(item.amount)}
              </span>
              <span className="text-[11px] text-slate-400">Next: {item.nextRunDate}</span>
            </div>

            <div className="flex items-center justify-end gap-2 pt-2 border-t border-slate-800/80">
              <button
                onClick={() => handleToggle(item)}
                className="inline-flex items-center gap-1 px-2.5 py-1.5 rounded-lg bg-slate-800 hover:bg-slate-700 text-[11px] text-slate-200 font-medium"
                title={item.active ? 'Pause' : 'Resume'}
              >
                {item.active ? <Pause className="w-3 h-3" /> : <Play className="w-3 h-3" />}
                {item.active ? 'Pause' : 'Resume'}
              </button>
              <button
                onClick={() => handleDelete(item.id)}
                className="p-1.5 rounded-lg bg-red-500/10 hover:bg-red-500/20 text-red-400"
                title="Delete"
              >
                <Trash2 className="w-3.5 h-3.5" />
              </button>
            </div>
          </div>
        ))}
        {recurring.length === 0 && (
          <div className="col-span-full p-10 text-center text-slate-500 text-xs bg-slate-900 rounded-2xl border border-slate-800">
            No recurring schedules yet. Add rent, Netflix, SIP, or monthly salary!
          </div>
        )}
      </div>

      {showModal && (
        <div className="fixed inset-0 z-50 bg-black/70 backdrop-blur-sm flex items-center justify-center p-4">
          <div className="bg-slate-900 border border-slate-800 rounded-3xl p-6 max-w-md w-full shadow-2xl">
            <div className="flex items-center justify-between mb-4">
              <h3 className="text-lg font-bold text-white">New Recurring Schedule</h3>
              <button onClick={() => setShowModal(false)} className="text-slate-400 hover:text-white">
                <X className="w-5 h-5" />
              </button>
            </div>
            <form onSubmit={handleCreate} className="space-y-3.5">
              <div className="flex bg-slate-950 p-1 rounded-xl border border-slate-800 text-xs font-semibold">
                {(['EXPENSE', 'INCOME'] as const).map((t) => (
                  <button
                    key={t}
                    type="button"
                    onClick={() => setType(t)}
                    className={`flex-1 py-1.5 rounded-lg ${
                      type === t ? 'bg-brand-600 text-white' : 'text-slate-400 hover:text-white'
                    }`}
                  >
                    {t}
                  </button>
                ))}
              </div>
              <input
                type="text"
                placeholder="e.g. Netflix, Room Rent, Monthly Salary"
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-xl text-xs text-white"
                required
              />
              <div className="grid grid-cols-2 gap-3">
                <input
                  type="number"
                  step="0.01"
                  min="0.01"
                  placeholder="Amount"
                  value={amount}
                  onChange={(e) => setAmount(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-xl text-xs text-white"
                  required
                />
                <select
                  value={frequency}
                  onChange={(e) => setFrequency(e.target.value as RecurringTransaction['frequency'])}
                  className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-xl text-xs text-white"
                >
                  <option value="DAILY">Daily</option>
                  <option value="WEEKLY">Weekly</option>
                  <option value="MONTHLY">Monthly</option>
                  <option value="YEARLY">Yearly</option>
                </select>
              </div>
              <select
                value={accountId}
                onChange={(e) => setAccountId(e.target.value)}
                className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-xl text-xs text-white"
                required
              >
                {accounts.map((a) => (
                  <option key={a.id} value={a.id}>{a.name}</option>
                ))}
              </select>
              <select
                value={categoryId}
                onChange={(e) => setCategoryId(e.target.value)}
                className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-xl text-xs text-white"
              >
                <option value="">Select category (optional)</option>
                {categories
                  .filter((c) => c.type === type)
                  .map((c) => (
                    <option key={c.id} value={c.id}>{c.name}</option>
                  ))}
              </select>
              <div>
                <label className="block text-[11px] text-slate-400 mb-1">Start Date</label>
                <input
                  type="date"
                  value={startDate}
                  onChange={(e) => setStartDate(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-xl text-xs text-white"
                  required
                />
              </div>
              <div className="flex justify-end gap-2 pt-2">
                <button
                  type="button"
                  onClick={() => setShowModal(false)}
                  className="px-4 py-2 bg-slate-800 text-slate-300 rounded-xl text-xs font-semibold"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-5 py-2 bg-brand-600 hover:bg-brand-500 text-white rounded-xl text-xs font-semibold"
                >
                  Save Schedule
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
