import { LoanItem } from './LoanManagementTable';

export function approveLoan(loans: LoanItem[], loanId: string, customerBalance: number) {
  const target = loans.find((loan) => loan.id === loanId);
  if (!target || target.status !== 'Pending') {
    return { loans, updatedBalance: customerBalance, transaction: null };
  }

  const updatedLoans = loans.map((loan) =>
    loan.id === loanId ? { ...loan, status: 'Approved' as const } : loan
  );

  const updatedBalance = customerBalance + target.amount;

  const transaction = {
    transactionType: 'Loan Credit',
    amount: target.amount,
    customerId: target.customerId,
    status: 'Success'
  };

  return { loans: updatedLoans, updatedBalance, transaction };
}
