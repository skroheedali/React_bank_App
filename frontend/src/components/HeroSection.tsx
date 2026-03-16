function HeroSection() {
  return (
    <section className="section-wrap">
      <div className="overflow-hidden rounded-3xl bg-gradient-to-r from-bank-700 to-bank-500 text-white shadow-card">
        <div className="grid gap-8 px-6 py-12 md:grid-cols-2 md:px-10">
          <div>
            <p className="mb-3 inline-flex rounded-full bg-white/20 px-3 py-1 text-xs font-semibold">Digital First Banking</p>
            <h1 className="text-3xl font-bold leading-tight md:text-5xl">Bank smarter with secure, seamless and modern financial services.</h1>
            <p className="mt-4 max-w-xl text-bank-100">Open accounts, apply for loans, manage cards and transact confidently from anywhere.</p>
            <div className="mt-6 flex flex-wrap gap-3">
              <button className="rounded-lg bg-white px-5 py-2.5 text-sm font-semibold text-bank-700 transition hover:bg-bank-50">Open Account</button>
              <button className="rounded-lg border border-white px-5 py-2.5 text-sm font-semibold transition hover:bg-white/10">Apply Now</button>
              <button className="rounded-lg border border-white px-5 py-2.5 text-sm font-semibold transition hover:bg-white/10">Learn More</button>
            </div>
          </div>
          <div className="flex items-center justify-center">
            <div className="relative h-72 w-56 rounded-[2rem] border-8 border-white/60 bg-slate-900 p-4 shadow-2xl">
              <div className="mb-3 h-6 rounded bg-bank-600" />
              <div className="space-y-3">
                <div className="h-12 rounded-lg bg-bank-100/90" />
                <div className="h-12 rounded-lg bg-bank-100/80" />
                <div className="h-12 rounded-lg bg-bank-100/70" />
                <div className="h-12 rounded-lg bg-bank-100/60" />
              </div>
              <div className="absolute -right-8 -top-8 rounded-2xl bg-white/20 px-4 py-2 text-xs">24x7 Mobile Banking</div>
            </div>
          </div>
        </div>
      </div>
    </section>
  );
}

export default HeroSection;
