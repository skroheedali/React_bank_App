import { FormEvent, useState } from 'react';

export type LoanApplyPayload = {
  loanType: 'Personal Loan' | 'Home Loan' | 'Car Loan';
  amount: number;
  loanDurationMonths: number;
  customerId: string;
  income: number;
  purpose: string;
};

type Props = {
  onSubmit: (payload: LoanApplyPayload) => Promise<void>;
};

function LoanApplicationForm({ onSubmit }: Props) {
  const [form, setForm] = useState<LoanApplyPayload>({
    loanType: 'Personal Loan',
    amount: 500000,
    loanDurationMonths: 24,
    customerId: '',
    income: 0,
    purpose: ''
  });

  const [message, setMessage] = useState('');

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    await onSubmit(form);
    setMessage('Loan request submitted with Pending status and routed to Loan Management.');
  }

  return (
    <form className="grid gap-3" onSubmit={handleSubmit}>
      <select className="rounded-lg border border-slate-200 px-3 py-2" value={form.loanType} onChange={(e) => setForm({ ...form, loanType: e.target.value as LoanApplyPayload['loanType'] })}>
        <option>Personal Loan</option>
        <option>Home Loan</option>
        <option>Car Loan</option>
      </select>
      <input className="rounded-lg border border-slate-200 px-3 py-2" type="number" value={form.amount} onChange={(e) => setForm({ ...form, amount: Number(e.target.value) })} placeholder="Loan Amount" />
      <input className="rounded-lg border border-slate-200 px-3 py-2" type="number" value={form.loanDurationMonths} onChange={(e) => setForm({ ...form, loanDurationMonths: Number(e.target.value) })} placeholder="Duration (Months)" />
      <input className="rounded-lg border border-slate-200 px-3 py-2" value={form.customerId} onChange={(e) => setForm({ ...form, customerId: e.target.value })} placeholder="Customer ID" />
      <input className="rounded-lg border border-slate-200 px-3 py-2" type="number" value={form.income} onChange={(e) => setForm({ ...form, income: Number(e.target.value) })} placeholder="Income" />
      <input className="rounded-lg border border-slate-200 px-3 py-2" value={form.purpose} onChange={(e) => setForm({ ...form, purpose: e.target.value })} placeholder="Purpose of Loan" />
      <button className="rounded-lg bg-bank-700 px-4 py-2 text-white">Apply Loan</button>
      {message && <p className="text-sm text-emerald-700">{message}</p>}
    </form>
  );
}

export default LoanApplicationForm;
