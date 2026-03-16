function CsrSection() {
  return (
    <section className="section-wrap mt-12">
      <div className="rounded-2xl bg-gradient-to-r from-emerald-700 to-teal-600 p-8 text-white shadow-card">
        <h3 className="text-2xl font-bold">Community & CSR Initiatives</h3>
        <p className="mt-2 text-emerald-100">Building stronger communities through education, skilling, and inclusion.</p>
        <div className="mt-6 grid gap-4 sm:grid-cols-3">
          <div className="rounded-xl bg-white/10 p-4"><p className="text-2xl font-bold">12+ lakh</p><p className="text-sm">beneficiaries</p></div>
          <div className="rounded-xl bg-white/10 p-4"><p className="text-2xl font-bold">10+ crore</p><p className="text-sm">contributions</p></div>
          <div className="rounded-xl bg-white/10 p-4"><p className="text-2xl font-bold">20+ lakh</p><p className="text-sm">trained youth</p></div>
        </div>
        <button className="mt-6 rounded-lg bg-white px-4 py-2 text-sm font-semibold text-emerald-700 hover:bg-emerald-50">Explore</button>
      </div>
    </section>
  );
}

export default CsrSection;
