import { useMemo, useState } from 'react';

function Calculator() {
  const [amount, setAmount] = useState(1000000);
  const [rate, setRate] = useState(10.5);
  const [tenure, setTenure] = useState(60);

  const emi = useMemo(() => {
    const monthlyRate = rate / 12 / 100;
    const numerator = amount * monthlyRate * Math.pow(1 + monthlyRate, tenure);
    const denominator = Math.pow(1 + monthlyRate, tenure) - 1;
    if (!Number.isFinite(numerator / denominator)) {
      return 0;
    }
    return numerator / denominator;
  }, [amount, rate, tenure]);

  return (
    <section id="calculator" className="section-wrap mt-12">
      <div className="grid gap-6 rounded-2xl bg-white p-6 shadow-card md:grid-cols-2">
        <div>
          <h2 className="text-2xl font-bold text-bank-900">Financial Planning Tool</h2>
          <p className="mt-1 text-sm text-slate-600">Plan your EMI with adjustable inputs.</p>

          <label className="mt-6 block text-sm font-medium">Loan Amount: ₹{amount.toLocaleString('en-IN')}</label>
          <input type="range" min={100000} max={20000000} step={50000} value={amount} onChange={(e) => setAmount(Number(e.target.value))} className="mt-2 w-full" />

          <label className="mt-4 block text-sm font-medium">Interest Rate (%)</label>
          <input type="number" value={rate} min={5} max={24} step={0.1} onChange={(e) => setRate(Number(e.target.value))} className="mt-2 w-full rounded-lg border border-slate-200 px-3 py-2" />

          <label className="mt-4 block text-sm font-medium">Loan Tenure (months)</label>
          <input type="number" value={tenure} min={6} max={360} onChange={(e) => setTenure(Number(e.target.value))} className="mt-2 w-full rounded-lg border border-slate-200 px-3 py-2" />
        </div>

        <div className="rounded-xl border border-bank-100 bg-bank-50 p-6">
          <p className="text-sm text-bank-700">Estimated EMI</p>
          <p className="mt-2 text-4xl font-bold text-bank-900">₹{emi.toLocaleString('en-IN', { maximumFractionDigits: 0 })}</p>
          <p className="mt-2 text-sm text-slate-600">Per month for {tenure} months</p>
          <button className="mt-6 rounded-lg bg-bank-700 px-4 py-2 text-sm font-semibold text-white hover:bg-bank-800">Apply Now</button>
        </div>
      </div>
    </section>
  );
}

export default Calculator;
