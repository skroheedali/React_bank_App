import { Globe, Menu, Search, X } from 'lucide-react';
import { useState } from 'react';

const aboutItems = [
  'Overview',
  'Investor Relations',
  'Careers',
  "Other Stakeholders' Information",
  'News Room',
  'Corporate Governance',
  'ESG',
  'CSR',
  'Online Dispute Resolution Portal',
  'Regulatory Disclosures',
  'Our Corporate Commitment',
  'Erstwhile HDFC Limited T&C',
  'Useful Links'
];

function Header() {
  const [open, setOpen] = useState(false);
  const [aboutOpen, setAboutOpen] = useState(false);

  return (
    <header className="fixed inset-x-0 top-0 z-50 border-b border-slate-200 bg-white/95 backdrop-blur">
      <div className="bg-bank-700 text-white">
        <div className="section-wrap flex h-10 items-center justify-between text-sm">
          <div className="hidden items-center gap-6 md:flex">
            <a href="#" className="hover:text-bank-100">Call</a>
            <a href="#" className="hover:text-bank-100">Chat</a>
            <a href="#" className="hover:text-bank-100">Locate</a>
            <button onClick={() => setAboutOpen((s) => !s)} className="relative hover:text-bank-100">
              About Us
            </button>
          </div>
          <div className="ml-auto flex items-center gap-3">
            <button className="rounded-md bg-white px-4 py-1.5 text-bank-700 transition hover:bg-bank-50">Login</button>
            <button className="inline-flex items-center gap-1 hover:text-bank-100"><Globe size={16} /> EN</button>
            <button className="hover:text-bank-100" aria-label="Search"><Search size={16} /></button>
            <button className="md:hidden" onClick={() => setOpen((s) => !s)}>{open ? <X size={18} /> : <Menu size={18} />}</button>
          </div>
        </div>
      </div>

      {aboutOpen && (
        <div className="section-wrap">
          <div className="my-2 grid grid-cols-1 gap-1 rounded-xl border border-slate-200 bg-white p-3 shadow-card sm:grid-cols-2 lg:grid-cols-3">
            {aboutItems.map((item) => (
              <a key={item} href="#" className="rounded-md px-2 py-1 text-sm text-slate-600 hover:bg-bank-50 hover:text-bank-700">{item}</a>
            ))}
          </div>
        </div>
      )}

      <div className="section-wrap flex h-16 items-center justify-between">
        <div className="flex items-center gap-3">
          <div className="rounded-lg bg-bank-700 px-2 py-1 text-sm font-bold text-white">AB</div>
          <div>
            <p className="text-lg font-bold text-bank-900">Ali Bank</p>
            <p className="-mt-1 text-xs text-slate-500">Your Trusted Banking Partner</p>
          </div>
        </div>
        <nav className="hidden items-center gap-6 text-sm font-medium text-slate-600 md:flex">
          <a href="#products" className="hover:text-bank-700">Products</a>
          <a href="#help" className="hover:text-bank-700">Help</a>
          <a href="#calculator" className="hover:text-bank-700">Calculator</a>
          <a href="#announcements" className="hover:text-bank-700">Announcements</a>
          <a href="#footer" className="hover:text-bank-700">Contact</a>
        </nav>
      </div>

      {open && (
        <div className="section-wrap pb-4 md:hidden">
          <div className="rounded-xl border border-slate-200 bg-white p-3 shadow-card">
            {['Call', 'Chat', 'Locate', 'About Us', 'Products', 'Help', 'Calculator'].map((item) => (
              <a key={item} href="#" className="block rounded-md px-2 py-2 text-sm text-slate-600 hover:bg-bank-50 hover:text-bank-700">{item}</a>
            ))}
          </div>
        </div>
      )}
    </header>
  );
}

export default Header;
