import { Download, FileText, Upload } from 'lucide-react';
import { Account } from '../types';
import { getCurrentYearMonth, getMonthLabel } from '../utils/format';

interface ReportsViewProps {
  accounts: Account[];
  onDownloadReport: (endpoint: string, filename: string) => void;
  onOpenCsvImport: () => void;
}

export function ReportsView({ accounts, onDownloadReport, onOpenCsvImport }: ReportsViewProps) {
  const { year, month } = getCurrentYearMonth();
  const monthLabel = getMonthLabel(year, month);
  const paddedMonth = String(month).padStart(2, '0');

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h2 className="text-xl font-bold text-white">Financial Reports & Exports</h2>
          <p className="text-xs text-slate-400">
            Generate official CSV data, OpenPDF statements, or bulk-import transactions.
          </p>
        </div>
        <button
          onClick={onOpenCsvImport}
          className="py-2.5 px-4 rounded-xl bg-brand-600 hover:bg-brand-500 text-white font-semibold text-xs flex items-center gap-2 transition-all shadow"
        >
          <Upload className="w-4 h-4" /> Import CSV
        </button>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        {/* CSV Export Card */}
        <div className="p-6 rounded-2xl bg-slate-900 border border-slate-800 flex flex-col justify-between space-y-4">
          <div>
            <div className="p-3 bg-emerald-500/10 text-emerald-400 rounded-xl w-fit mb-3">
              <FileText className="w-6 h-6" />
            </div>
            <h3 className="font-bold text-base text-white">Transactions CSV Export</h3>
            <p className="text-xs text-slate-400 mt-1 leading-relaxed">
              Stream your full transactional ledger formatted with ISO timestamps, debit/credit categorizations, and accounts.
            </p>
          </div>
          <button
            onClick={() => onDownloadReport('/reports/transactions/csv', 'transactions_export.csv')}
            className="w-full py-2.5 px-4 rounded-xl bg-emerald-600 hover:bg-emerald-500 text-white font-semibold text-xs flex items-center justify-center gap-2 transition-all shadow"
          >
            <Download className="w-4 h-4" /> Download CSV
          </button>
        </div>

        {/* PDF Account Statement */}
        <div className="p-6 rounded-2xl bg-slate-900 border border-slate-800 flex flex-col justify-between space-y-4">
          <div>
            <div className="p-3 bg-blue-500/10 text-blue-400 rounded-xl w-fit mb-3">
              <FileText className="w-6 h-6" />
            </div>
            <h3 className="font-bold text-base text-white">Bank Account Statement</h3>
            <p className="text-xs text-slate-400 mt-1 leading-relaxed">
              Official OpenPDF document with account summary KPI cards, deposit/withdrawal totals, and ledger table.
            </p>
          </div>
          <button
            onClick={() => {
              if (accounts.length > 0) {
                onDownloadReport(
                  `/reports/statement/pdf?accountId=${accounts[0].id}`,
                  'account_statement.pdf'
                );
              } else {
                alert('Please create an account first.');
              }
            }}
            className="w-full py-2.5 px-4 rounded-xl bg-blue-600 hover:bg-blue-500 text-white font-semibold text-xs flex items-center justify-center gap-2 transition-all shadow"
          >
            <Download className="w-4 h-4" /> Download PDF Statement
          </button>
        </div>

        {/* PDF Monthly Summary */}
        <div className="p-6 rounded-2xl bg-slate-900 border border-slate-800 flex flex-col justify-between space-y-4">
          <div>
            <div className="p-3 bg-purple-500/10 text-purple-400 rounded-xl w-fit mb-3">
              <FileText className="w-6 h-6" />
            </div>
            <h3 className="font-bold text-base text-white">Monthly Summary PDF ({monthLabel})</h3>
            <p className="text-xs text-slate-400 mt-1 leading-relaxed">
              Executive monthly performance report summarizing cash flows, category budget adherence, and net savings.
            </p>
          </div>
          <button
            onClick={() =>
              onDownloadReport(
                `/reports/monthly-summary/pdf?year=${year}&month=${month}`,
                `monthly_summary_${year}_${paddedMonth}.pdf`
              )
            }
            className="w-full py-2.5 px-4 rounded-xl bg-purple-600 hover:bg-purple-500 text-white font-semibold text-xs flex items-center justify-center gap-2 transition-all shadow"
          >
            <Download className="w-4 h-4" /> Download Summary PDF
          </button>
        </div>
      </div>
    </div>
  );
}
