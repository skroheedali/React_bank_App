import { LoanItem } from './LoanManagementTable';

type Props = {
  loans: LoanItem[];
};

function CustomerLoanHistory({ loans }: Props) {
  return (
    <div className="rounded-2xl border border-slate-200 bg-white p-4 shadow-card">
      <h3 className="mb-3 text-lg font-semibold">My Loans</h3>
      <div className="overflow-x-auto">
        <table className="min-w-full text-sm">
          <thead>
            <tr className="text-left text-slate-500">
              <th className="px-2 py-2">Loan ID</th>
              <th className="px-2 py-2">Type</th>
              <th className="px-2 py-2">Amount</th>
              <th className="px-2 py-2">Status</th>
            </tr>
          </thead>
          <tbody>
            {loans.map((loan) => (
              <tr key={loan.id} className="border-t border-slate-100">
                <td className="px-2 py-2">{loan.id}</td>
                <td className="px-2 py-2">{loan.loanType}</td>
                <td className="px-2 py-2">₹{loan.amount}</td>
                <td className="px-2 py-2">{loan.status}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}

export default CustomerLoanHistory;
