const helpData = [
  { title: 'Accounts', actions: ['Open Account', 'Track Application', 'Update KYC'] },
  { title: 'Deposits', actions: ['Book FD', 'Interest Rates', 'Premature Withdrawal'] },
  { title: 'Cards', actions: ['Apply Card', 'Card Controls', 'Reward Points'] },
  { title: 'Loans', actions: ['Loan Eligibility', 'EMI Payment', 'Foreclosure Request'] }
];

function HelpSection() {
  return (
    <section id="help" className="section-wrap mt-12">
      <div className="rounded-2xl bg-white p-6 shadow-card">
        <h2 className="text-2xl font-bold text-bank-900">How can we help you?</h2>
        <div className="mt-5 grid gap-4 md:grid-cols-2 lg:grid-cols-4">
          {helpData.map((item) => (
            <article key={item.title} className="rounded-xl border border-slate-200 p-4">
              <h3 className="font-semibold text-slate-800">{item.title}</h3>
              <ul className="mt-3 space-y-2 text-sm text-slate-600">
                {item.actions.map((action) => (
                  <li key={action} className="rounded-md bg-slate-50 px-2 py-1">{action}</li>
                ))}
              </ul>
            </article>
          ))}
        </div>
      </div>
    </section>
  );
}

export default HelpSection;
