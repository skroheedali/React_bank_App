import { useState, useEffect } from 'react';
import { CreditCard, QrCode, Smartphone, ArrowRightLeft, ShieldCheck, User, RefreshCw, Send, AlertTriangle } from 'lucide-react';

const BankingDashboard = () => {
  const [account, setAccount] = useState<any>(null);
  const [cards, setCards] = useState<any[]>([]);
  const [upi, setUpi] = useState<any>(null);

  // Mock Data or fetch - since we don't have auth token easily accessible from React without login built-in, 
  // we will simulate the UI for demonstration, or we can fetch if we configure a proxy. 
  // Wait, local Spring Boot uses session-based auth (for Thymeleaf) or basic auth.
  // The user asked to *create a modern banking dashboard*. I will design a state-of-the-art UI block.

  const mockAccount = {
    accountHolderName: 'Priyanka Ali',
    accountNumber: '1098734562',
    accountType: 'SAVINGS',
    balance: 1450000.50,
    ifscCode: 'ALIB0001234',
  };

  const mockCards = [
    { id: 1, type: 'PLATINUM', number: '**** **** **** 1234', limit: 500000, available: 450000 }
  ];

  useEffect(() => {
    // Simulate API calls
    setAccount(mockAccount);
    setCards(mockCards);
    setUpi({ upiId: 'priyanka@alibank' });
  }, []);

  if (!account) return <div className="p-10 text-center">Loading...</div>;

  return (
    <div className="bg-slate-50 min-h-screen text-slate-800 p-6 font-sans">
      <div className="max-w-7xl mx-auto space-y-6">
        
        {/* Header Section */}
        <header className="flex justify-between items-center mb-8">
          <div>
            <h1 className="text-3xl font-bold text-slate-900">Welcome Back, {account.accountHolderName.split(' ')[0]}</h1>
            <p className="text-slate-500">Here's your financial overview for today.</p>
          </div>
          <div className="flex items-center space-x-4">
            <button className="p-2 bg-white rounded-full shadow hover:bg-slate-100 transition">
              <User className="text-indigo-600" size={24} />
            </button>
          </div>
        </header>

        {/* Top Widgets: Account Overview & Quick Actions */}
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
          
          {/* Account Overview Card */}
          <div className="bg-gradient-to-br from-indigo-900 to-indigo-700 rounded-2xl p-6 text-white shadow-xl relative overflow-hidden md:col-span-2">
            <div className="absolute top-0 right-0 -mr-8 -mt-8 w-48 h-48 bg-white/10 rounded-full blur-2xl"></div>
            <div className="relative z-10 flex justify-between items-start">
              <div>
                <p className="text-indigo-200 font-medium tracking-wide">TOTAL BALANCE</p>
                <h2 className="text-4xl font-extrabold mt-1 mb-6">₹ {account.balance.toLocaleString('en-IN')}</h2>
                <div className="space-y-1 text-sm text-indigo-100">
                  <p>A/C Number: <span className="font-mono">{account.accountNumber}</span></p>
                  <p>IFSC: {account.ifscCode} | Type: {account.accountType}</p>
                </div>
              </div>
              <div className="bg-white/20 p-3 rounded-xl backdrop-blur-md">
                <ShieldCheck size={32} className="text-green-300" />
              </div>
            </div>
          </div>

          {/* Quick Actions */}
          <div className="bg-white rounded-2xl shadow p-6 flex flex-col justify-between border border-slate-100">
            <h3 className="text-lg font-semibold mb-4 border-b pb-2">Quick Actions</h3>
            <div className="grid grid-cols-2 gap-3 flex-grow">
              <button className="flex flex-col items-center justify-center p-3 bg-indigo-50 rounded-xl hover:bg-indigo-100 transition">
                <Send size={24} className="text-indigo-600 mb-2" />
                <span className="text-sm font-medium">Send Money</span>
              </button>
              <button className="flex flex-col items-center justify-center p-3 bg-indigo-50 rounded-xl hover:bg-indigo-100 transition">
                <QrCode size={24} className="text-indigo-600 mb-2" />
                <span className="text-sm font-medium">Scan QR</span>
              </button>
              <button className="flex flex-col items-center justify-center p-3 bg-indigo-50 rounded-xl hover:bg-indigo-100 transition">
                <Smartphone size={24} className="text-indigo-600 mb-2" />
                <span className="text-sm font-medium">NFC Pay</span>
              </button>
              <button className="flex flex-col items-center justify-center p-3 bg-indigo-50 rounded-xl hover:bg-indigo-100 transition">
                <ArrowRightLeft size={24} className="text-indigo-600 mb-2" />
                <span className="text-sm font-medium">History</span>
              </button>
            </div>
          </div>
        </div>

        {/* Lower Section: Credit Cards, UPI, Security */}
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
          
          {/* Credit Card Module */}
          <div className="bg-white rounded-2xl shadow p-6 border border-slate-100 md:col-span-1">
            <h3 className="text-lg font-semibold mb-4 flex items-center"><CreditCard className="mr-2" size={20}/> My Credit Cards</h3>
            {cards.map(card => (
              <div key={card.id} className="bg-gradient-to-r from-slate-900 to-slate-800 p-5 rounded-xl text-white shadow-lg mb-4 relative overflow-hidden">
                <div className="absolute top-2 right-4 text-xs font-bold text-yellow-500 uppercase">{card.type}</div>
                <div className="mt-4 mb-6">
                  <p className="font-mono text-xl tracking-widest">{card.number}</p>
                </div>
                <div className="flex justify-between text-sm">
                  <div>
                    <p className="text-slate-400 text-xs">Available Limit</p>
                    <p className="font-semibold">₹ {card.available.toLocaleString('en-IN')}</p>
                  </div>
                  <div>
                    <p className="text-slate-400 text-xs text-right">Total Limit</p>
                    <p className="font-semibold text-right">₹ {card.limit.toLocaleString('en-IN')}</p>
                  </div>
                </div>
              </div>
            ))}
            <button className="w-full py-3 mt-2 border-2 border-dashed border-slate-300 rounded-xl text-slate-500 hover:text-indigo-600 hover:border-indigo-600 transition font-medium">
              + Apply for New Card
            </button>
          </div>

          {/* UPI & NFC Section */}
          <div className="bg-white rounded-2xl shadow p-6 border border-slate-100 flex flex-col gap-6">
            <div>
              <h3 className="text-lg font-semibold mb-4 flex items-center"><Smartphone className="mr-2" size={20}/> UPI Integration</h3>
              <div className="bg-blue-50 p-4 rounded-xl border border-blue-100 flex items-center justify-between">
                <div>
                  <p className="text-xs text-blue-500 font-bold uppercase mb-1">Your UPI ID</p>
                  <p className="text-lg font-semibold text-blue-900">{upi ? upi.upiId : 'Not Setup'}</p>
                </div>
                <QrCode size={32} className="text-blue-600" />
              </div>
            </div>

            <div>
              <h3 className="text-lg font-semibold mb-4 flex items-center"><RefreshCw className="mr-2" size={20}/> NFC Tap-to-Pay</h3>
              <div className="bg-green-50 p-4 rounded-xl border border-green-100 flex items-center gap-4">
                <div className="p-3 bg-green-200 rounded-full animate-pulse">
                  <Smartphone size={24} className="text-green-800" />
                </div>
                <div>
                  <p className="text-sm text-green-800 font-medium">NFC is Active</p>
                  <p className="text-xs text-green-600 mt-1">Ready for contactless payments at supported terminals.</p>
                </div>
              </div>
            </div>
          </div>

          {/* Security & Alerts */}
          <div className="bg-white rounded-2xl shadow p-6 border border-slate-100">
            <h3 className="text-lg font-semibold mb-4 flex items-center"><ShieldCheck className="mr-2" size={20}/> Security Center</h3>
            <div className="space-y-4">
              <div className="flex items-start gap-3 p-3 bg-amber-50 rounded-lg border border-amber-100">
                 <AlertTriangle size={20} className="text-amber-500 mt-0.5" />
                 <div>
                   <p className="text-sm font-semibold text-amber-900">Fraud Detection Alert</p>
                   <p className="text-xs text-amber-700 mt-1">We detected a login from a new device (Windows 11) today at 4:21 PM.</p>
                 </div>
              </div>

              <div className="border-t pt-4 mt-2">
                <p className="text-sm font-medium mb-3">Active Security Features:</p>
                <div className="space-y-2">
                  <label className="flex items-center justify-between cursor-pointer">
                    <span className="text-sm text-slate-600">Biometric Login (Face ID)</span>
                    <input type="checkbox" className="toggle toggle-indigo" defaultChecked />
                  </label>
                  <label className="flex items-center justify-between cursor-pointer">
                    <span className="text-sm text-slate-600">OTP for Transactions</span>
                    <input type="checkbox" className="toggle toggle-indigo" defaultChecked />
                  </label>
                  <label className="flex items-center justify-between cursor-pointer">
                    <span className="text-sm text-slate-600">International Usage</span>
                    <input type="checkbox" className="toggle toggle-indigo" />
                  </label>
                </div>
              </div>

            </div>
          </div>

        </div>
      </div>
    </div>
  );
};

export default BankingDashboard;
