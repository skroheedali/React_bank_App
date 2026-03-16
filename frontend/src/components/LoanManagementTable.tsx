export type LoanItem = {
  id: string;
  customerId: string;
  loanType: string;
  amount: number;
  status: 'Pending' | 'Approved' | 'Declined';
};

type Props = {
  loans: LoanItem[];
  onApprove: (id: string) => Promise<void>;
  onDecline: (id: string) => Promise<void>;
};

function LoanManagementTable({ loans, onApprove, onDecline }: Props) {
  return (
    <div className="rounded-2xl border border-slate-200 bg-white p-4 shadow-card">
      <h3 className="mb-3 text-lg font-semibold">Loan Management</h3>
      <div className="overflow-x-auto">
        <table className="min-w-full text-sm">
          <thead>
            <tr className="text-left text-slate-500">
              <th className="px-2 py-2">ID</th>
              <th className="px-2 py-2">Customer</th>
              <th className="px-2 py-2">Type</th>
              <th className="px-2 py-2">Amount</th>
              <th className="px-2 py-2">Status</th>
              <th className="px-2 py-2">Action</th>
            </tr>
          </thead>
          <tbody>
            {loans.map((loan) => (
              <tr key={loan.id} className="border-t border-slate-100">
                <td className="px-2 py-2">{loan.id}</td>
                <td className="px-2 py-2">{loan.customerId}</td>
                <td className="px-2 py-2">{loan.loanType}</td>
                <td className="px-2 py-2">₹{loan.amount}</td>
                <td className="px-2 py-2">{loan.status}</td>
                <td className="px-2 py-2">
                  {loan.status === 'Pending' ? (
                    <div className="flex gap-2">
                      <button className="rounded bg-emerald-600 px-2 py-1 text-white" onClick={() => void onApprove(loan.id)}>Approve</button>
                      <button className="rounded bg-rose-600 px-2 py-1 text-white" onClick={() => void onDecline(loan.id)}>Decline</button>
                    </div>
                  ) : (
                    '-'
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}

export default LoanManagementTable;
