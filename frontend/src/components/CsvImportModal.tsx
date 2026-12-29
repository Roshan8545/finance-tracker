import React, { useState } from 'react';
import { Upload, X } from 'lucide-react';
import { api } from '../api/client';
import { Account } from '../types';

interface CsvImportResult {
  importedCount: number;
  skippedDuplicates: number;
  errors: string[];
}

interface CsvImportModalProps {
  accounts: Account[];
  onClose: () => void;
  onImported: () => Promise<void>;
}

export function CsvImportModal({ accounts, onClose, onImported }: CsvImportModalProps) {
  const [accountId, setAccountId] = useState(accounts[0]?.id || '');
  const [file, setFile] = useState<File | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [result, setResult] = useState<CsvImportResult | null>(null);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!accountId || !file) return;

    setLoading(true);
    setError('');
    setResult(null);

    try {
      const formData = new FormData();
      formData.append('file', file);
      const res = await api.post(`/transactions/import/csv?accountId=${accountId}`, formData, {
        headers: { 'Content-Type': 'multipart/form-data' },
      });
      setResult(res.data?.data);
      await onImported();
    } catch (err: any) {
      setError(err.response?.data?.message || 'CSV import failed. Please verify the file format.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 bg-black/70 backdrop-blur-sm flex items-center justify-center p-4">
      <div className="bg-slate-900 border border-slate-800 rounded-3xl p-6 max-w-md w-full shadow-2xl">
        <div className="flex items-center justify-between mb-4">
          <h3 className="text-lg font-bold text-white flex items-center gap-2">
            <Upload className="w-5 h-5 text-brand-400" /> Import Transactions CSV
          </h3>
          <button onClick={onClose} className="text-slate-400 hover:text-white">
            <X className="w-5 h-5" />
          </button>
        </div>

        <p className="text-xs text-slate-400 mb-4 leading-relaxed">
          Upload a CSV containing <code className="text-slate-200">Date</code>,{' '}
          <code className="text-slate-200">Amount</code>, and{' '}
          <code className="text-slate-200">Description</code> columns (optional:{' '}
          <code className="text-slate-200">Type</code>,{' '}
          <code className="text-slate-200">Category</code>,{' '}
          <code className="text-slate-200">Notes</code>). Duplicate rows are skipped automatically.
        </p>

        {error && (
          <div className="p-3 rounded-xl bg-red-500/10 border border-red-500/20 text-red-400 text-xs mb-4">
            {error}
          </div>
        )}

        {result && (
          <div className="p-3 rounded-xl bg-emerald-500/10 border border-emerald-500/20 text-emerald-300 text-xs mb-4 space-y-1">
            <div>Imported: <strong>{result.importedCount}</strong> transaction(s)</div>
            <div>Skipped duplicates: <strong>{result.skippedDuplicates}</strong></div>
            {result.errors.length > 0 && (
              <div className="text-amber-300 pt-1">
                {result.errors.length} row error(s): {result.errors[0]}
              </div>
            )}
          </div>
        )}

        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label className="block text-xs font-semibold text-slate-300 mb-1.5">Target Account</label>
            <select
              value={accountId}
              onChange={(e) => setAccountId(e.target.value)}
              className="w-full px-3 py-2.5 rounded-xl bg-slate-950 border border-slate-800 text-sm text-white"
              required
            >
              {accounts.map((acc) => (
                <option key={acc.id} value={acc.id}>
                  {acc.name} ({acc.accountType})
                </option>
              ))}
            </select>
          </div>

          <div>
            <label className="block text-xs font-semibold text-slate-300 mb-1.5">CSV File</label>
            <input
              type="file"
              accept=".csv,text/csv"
              onChange={(e) => setFile(e.target.files?.[0] || null)}
              className="w-full text-xs text-slate-300 file:mr-3 file:py-2 file:px-4 file:rounded-xl file:border-0 file:bg-brand-600 file:text-white file:font-semibold hover:file:bg-brand-500"
              required
            />
          </div>

          <div className="flex gap-3 pt-2">
            <button
              type="button"
              onClick={onClose}
              className="flex-1 py-2.5 rounded-xl bg-slate-800 hover:bg-slate-700 text-xs font-semibold text-slate-200"
            >
              Close
            </button>
            <button
              type="submit"
              disabled={loading || !file || accounts.length === 0}
              className="flex-1 py-2.5 rounded-xl bg-brand-600 hover:bg-brand-500 text-xs font-semibold text-white disabled:opacity-50"
            >
              {loading ? 'Importing...' : 'Start Import'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
