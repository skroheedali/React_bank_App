import { Search } from 'lucide-react';
import { useMemo, useState } from 'react';

const suggestions = ['Open Savings Account', 'Apply Credit Card', 'Apply Loan', 'Locate ATM'];

function QuickServiceBar() {
  const [query, setQuery] = useState('');

  const filtered = useMemo(
    () => suggestions.filter((item) => item.toLowerCase().includes(query.toLowerCase())),
    [query]
  );

  return (
    <section className="section-wrap mt-8">
      <div className="rounded-2xl border border-slate-200 bg-white p-5 shadow-card">
        <label className="mb-3 block text-sm font-semibold text-slate-700">What are you looking for today?</label>
        <div className="relative">
          <Search size={18} className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" />
          <input
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            className="w-full rounded-xl border border-slate-200 py-3 pl-10 pr-4 text-sm outline-none ring-bank-500 transition focus:ring-2"
            placeholder="Search banking services"
          />
        </div>
        <div className="mt-4 flex flex-wrap gap-2">
          {filtered.map((item) => (
            <button key={item} className="rounded-full border border-bank-100 bg-bank-50 px-3 py-1 text-xs font-medium text-bank-700 hover:bg-bank-100">
              {item}
            </button>
          ))}
        </div>
      </div>
    </section>
  );
}

export default QuickServiceBar;
