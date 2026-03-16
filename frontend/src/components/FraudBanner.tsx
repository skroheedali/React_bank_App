function FraudBanner() {
  return (
    <section className="section-wrap mt-12">
      <div className="rounded-2xl border border-red-200 bg-gradient-to-r from-red-50 to-orange-50 p-6 shadow-card">
        <h3 className="text-xl font-bold text-red-700">Fraud Patrol – Let’s Make India Fraud Free</h3>
        <p className="mt-2 text-sm text-red-900/80">Stay alert to suspicious calls, links and unauthorized payment requests.</p>
        <div className="mt-4 flex gap-3">
          <button className="rounded-lg bg-red-600 px-4 py-2 text-sm font-semibold text-white hover:bg-red-700">Learn More</button>
          <button className="rounded-lg border border-red-300 px-4 py-2 text-sm font-semibold text-red-700 hover:bg-red-100">Report Fraud</button>
        </div>
      </div>
    </section>
  );
}

export default FraudBanner;
