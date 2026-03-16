import { Briefcase, CreditCard, HandCoins, Landmark, PiggyBank, ShieldCheck } from 'lucide-react';

const products = [
  { title: 'Accounts', icon: Landmark, desc: 'Savings, current and salary accounts for every need.' },
  { title: 'Deposits', icon: PiggyBank, desc: 'Fixed and recurring deposits with strong returns.' },
  { title: 'Cards', icon: CreditCard, desc: 'Credit and debit cards with premium rewards.' },
  { title: 'Loans', icon: HandCoins, desc: 'Home, personal and business loans with quick approvals.' },
  { title: 'Investments', icon: Briefcase, desc: 'Mutual funds, bonds and wealth growth plans.' },
  { title: 'Insurance', icon: ShieldCheck, desc: 'Protect family, assets and future with confidence.' }
];

function ProductCards() {
  return (
    <section id="products" className="section-wrap mt-12">
      <div className="mb-5">
        <h2 className="text-2xl font-bold text-bank-900">Banking Products</h2>
        <p className="text-sm text-slate-600">Explore our complete banking and financial solutions.</p>
      </div>
      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
        {products.map(({ title, icon: Icon, desc }) => (
          <article key={title} className="group rounded-2xl border border-slate-200 bg-white p-5 shadow-card transition hover:-translate-y-1 hover:border-bank-200">
            <div className="mb-4 inline-flex rounded-xl bg-bank-50 p-3 text-bank-700"><Icon size={20} /></div>
            <h3 className="text-lg font-semibold text-slate-800">{title}</h3>
            <p className="mt-2 text-sm text-slate-600">{desc}</p>
            <button className="mt-4 rounded-lg border border-bank-100 px-3 py-2 text-sm font-semibold text-bank-700 transition group-hover:bg-bank-700 group-hover:text-white">Learn More</button>
          </article>
        ))}
      </div>
    </section>
  );
}

export default ProductCards;
