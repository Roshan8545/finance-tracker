import React, { useState } from 'react';
import { Plus, Tag, Trash2 } from 'lucide-react';
import { api } from '../api/client';
import { Category } from '../types';

interface CategoriesViewProps {
  categories: Category[];
  onRefresh: () => Promise<void>;
}

const COLOR_PRESETS = ['#10B981', '#3B82F6', '#8B5CF6', '#EC4899', '#F59E0B', '#EF4444', '#06B6D4', '#14B8A6'];

export function CategoriesView({ categories, onRefresh }: CategoriesViewProps) {
  const [name, setName] = useState('');
  const [type, setType] = useState<'EXPENSE' | 'INCOME'>('EXPENSE');
  const [colorHex, setColorHex] = useState('#10B981');
  const [saving, setSaving] = useState(false);

  const handleCreate = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!name.trim()) return;
    setSaving(true);
    try {
      await api.post('/categories', { name: name.trim(), type, icon: 'Tag', colorHex });
      setName('');
      await onRefresh();
    } catch (err: any) {
      alert(err.response?.data?.message || 'Error creating category');
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async (id: string) => {
    if (!confirm('Delete this custom category?')) return;
    try {
      await api.delete(`/categories/${id}`);
      await onRefresh();
    } catch (err: any) {
      alert(err.response?.data?.message || 'Cannot delete this category');
    }
  };

  const expenseCats = categories.filter((c) => c.type === 'EXPENSE');
  const incomeCats = categories.filter((c) => c.type === 'INCOME');

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-xl font-bold text-white">Custom Categories Manager</h2>
        <p className="text-xs text-slate-400">
          Add custom income & expense categories with color tags. System defaults stay protected.
        </p>
      </div>

      <form
        onSubmit={handleCreate}
        className="p-5 rounded-2xl bg-slate-900 border border-slate-800 flex flex-wrap items-end gap-3"
      >
        <div className="flex-1 min-w-[180px]">
          <label className="block text-[11px] font-semibold text-slate-300 mb-1">Category Name</label>
          <input
            type="text"
            value={name}
            onChange={(e) => setName(e.target.value)}
            placeholder="e.g. Gym, Freelance Design, Pet Care"
            className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-xl text-xs text-white"
            required
          />
        </div>
        <div>
          <label className="block text-[11px] font-semibold text-slate-300 mb-1">Type</label>
          <select
            value={type}
            onChange={(e) => setType(e.target.value as 'EXPENSE' | 'INCOME')}
            className="px-3 py-2 bg-slate-950 border border-slate-800 rounded-xl text-xs text-white"
          >
            <option value="EXPENSE">Expense</option>
            <option value="INCOME">Income</option>
          </select>
        </div>
        <div>
          <label className="block text-[11px] font-semibold text-slate-300 mb-1">Color</label>
          <div className="flex items-center gap-1.5 py-1.5">
            {COLOR_PRESETS.map((hex) => (
              <button
                key={hex}
                type="button"
                onClick={() => setColorHex(hex)}
                className={`w-6 h-6 rounded-full border-2 transition-transform ${
                  colorHex === hex ? 'border-white scale-110' : 'border-transparent'
                }`}
                style={{ backgroundColor: hex }}
              />
            ))}
          </div>
        </div>
        <button
          type="submit"
          disabled={saving}
          className="inline-flex items-center gap-1.5 px-4 py-2 rounded-xl bg-brand-600 hover:bg-brand-500 text-white font-semibold text-xs shadow disabled:opacity-50"
        >
          <Plus className="w-4 h-4" /> Add Category
        </button>
      </form>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
        {[
          { title: 'Expense Categories', list: expenseCats },
          { title: 'Income Categories', list: incomeCats },
        ].map(({ title, list }) => (
          <div key={title} className="p-5 rounded-2xl bg-slate-900 border border-slate-800 space-y-3">
            <h3 className="font-bold text-sm text-white">{title} ({list.length})</h3>
            <div className="space-y-2 max-h-96 overflow-y-auto pr-1">
              {list.map((c) => (
                <div
                  key={c.id}
                  className="flex items-center justify-between px-3 py-2 rounded-xl bg-slate-950/70 border border-slate-800/80 text-xs"
                >
                  <div className="flex items-center gap-2.5">
                    <span
                      className="w-3 h-3 rounded-full"
                      style={{ backgroundColor: c.colorHex || '#64748B' }}
                    />
                    <Tag className="w-3.5 h-3.5 text-slate-500" />
                    <span className="font-medium text-white">{c.name}</span>
                  </div>
                  <div className="flex items-center gap-2">
                    {c.isSystemDefault ? (
                      <span className="text-[10px] px-2 py-0.5 rounded bg-slate-800 text-slate-400">
                        Default
                      </span>
                    ) : (
                      <button
                        onClick={() => handleDelete(c.id)}
                        className="p-1 rounded-lg bg-red-500/10 hover:bg-red-500/20 text-red-400"
                        title="Delete custom category"
                      >
                        <Trash2 className="w-3.5 h-3.5" />
                      </button>
                    )}
                  </div>
                </div>
              ))}
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
