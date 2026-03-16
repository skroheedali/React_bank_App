const announcements = [
  {
    title: 'RBI / Regulatory Announcement',
    description: 'Stay updated with the latest RBI notifications and policy changes affecting banking services.'
  },
  {
    title: 'Foreign Exchange Guidelines',
    description: 'Read updated forex remittance and currency conversion guidelines for customers and businesses.'
  }
];

function Announcements() {
  return (
    <section id="announcements" className="section-wrap mt-12">
      <h2 className="text-2xl font-bold text-bank-900">Announcements</h2>
      <div className="mt-5 grid gap-4 md:grid-cols-2">
        {announcements.map((item) => (
          <article key={item.title} className="overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-card">
            <div className="h-40 bg-gradient-to-r from-bank-700 to-bank-500" />
            <div className="p-5">
              <h3 className="text-lg font-semibold text-slate-800">{item.title}</h3>
              <p className="mt-2 text-sm text-slate-600">{item.description}</p>
              <a href="#" className="mt-4 inline-block text-sm font-semibold text-bank-700 hover:text-bank-800">Read More →</a>
            </div>
          </article>
        ))}
      </div>
    </section>
  );
}

export default Announcements;
