const quickLinks = [
  'New Issuance',
  'List of third parties engaged by Bank',
  'Security',
  'US Patriot Act Certificate',
  'Important Messages',
  'RBI Kehta Hai',
  'RBI UDGAM – Unclaimed Deposit',
  'RBI Complaint Management System',
  'RBI Sachet Portal',
  '1+1 Credit Card Application',
  'Resources'
];

const services = [
  'Fees & Charges',
  'Customer Services',
  'Bank Holiday List',
  'Online Services',
  'Notice Board',
  'Interest Rates',
  'Forex Rates',
  'Ways To Bank',
  'Better Money Choices',
  'Auction Notices',
  'Forms Centre'
];

const contact = [
  'Contact Us & Need Help',
  'Lodge a Complaint/Query/Request',
  'FAQs',
  'Customer Care',
  'Active Channel Partners',
  'Consent to Call Registration',
  'Do-Not-Call Registration',
  'Locate Us',
  'WhatsApp Banking'
];

const others = ['Privacy Policy', 'Terms & Conditions', 'Regulatory Information', 'Accessibility', 'Sitemap'];

function FooterColumn({ title, items }: { title: string; items: string[] }) {
  return (
    <div>
      <h4 className="text-sm font-semibold uppercase tracking-wide text-white">{title}</h4>
      <ul className="mt-4 space-y-2 text-sm text-slate-300">
        {items.map((item) => (
          <li key={item}><a href="#" className="hover:text-white">{item}</a></li>
        ))}
      </ul>
    </div>
  );
}

function Footer() {
  return (
    <footer id="footer" className="bg-bank-900 py-12">
      <div className="section-wrap grid gap-8 md:grid-cols-2 lg:grid-cols-4">
        <FooterColumn title="Quick Links" items={quickLinks} />
        <FooterColumn title="Services" items={services} />
        <FooterColumn title="Contact" items={contact} />
        <FooterColumn title="Others" items={others} />
      </div>
      <div className="section-wrap mt-10 border-t border-slate-700 pt-6 text-xs text-slate-400">
        © {new Date().getFullYear()} Ali Bank. All rights reserved.
      </div>
    </footer>
  );
}

export default Footer;
