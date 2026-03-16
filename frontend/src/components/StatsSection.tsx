const stats = [
  { label: 'Branches', value: '9K+' },
  { label: 'ATMs', value: '21K+' },
  { label: 'Customers', value: '9Cr+' },
  { label: 'Mobile Banking Users', value: '50M+' }
];

function StatsSection() {
  return (
    <section className="section-wrap my-12">
      <div className="grid gap-4 rounded-2xl border border-slate-200 bg-white p-6 shadow-card sm:grid-cols-2 lg:grid-cols-4">
        {stats.map((stat) => (
          <div key={stat.label} className="rounded-xl bg-slate-50 p-4 text-center">
            <p className="text-3xl font-bold text-bank-700">{stat.value}</p>
            <p className="mt-1 text-sm text-slate-600">{stat.label}</p>
          </div>
        ))}
      </div>
    </section>
  );
}

export default StatsSection;
