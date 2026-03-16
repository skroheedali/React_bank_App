function MobileAppSection() {
  return (
    <section className="section-wrap mt-12">
      <div className="grid items-center gap-6 rounded-2xl bg-white p-6 shadow-card md:grid-cols-2">
        <div className="mx-auto h-72 w-40 rounded-[2rem] border-8 border-slate-200 bg-bank-900 p-3">
          <div className="mb-3 h-4 rounded bg-bank-500" />
          <div className="space-y-2">
            <div className="h-10 rounded bg-bank-100" />
            <div className="h-10 rounded bg-bank-100" />
            <div className="h-10 rounded bg-bank-100" />
            <div className="h-10 rounded bg-bank-100" />
          </div>
        </div>
        <div>
          <h3 className="text-2xl font-bold text-bank-900">Secure and hassle-free banking on the go</h3>
          <p className="mt-2 text-sm text-slate-600">Download our mobile app for transfers, investments, bill payments and card controls.</p>
          <div className="mt-5 flex flex-wrap gap-3">
            <button className="rounded-lg bg-black px-4 py-2 text-sm font-semibold text-white">App Store</button>
            <button className="rounded-lg bg-emerald-600 px-4 py-2 text-sm font-semibold text-white">Google Play</button>
          </div>
        </div>
      </div>
    </section>
  );
}

export default MobileAppSection;
