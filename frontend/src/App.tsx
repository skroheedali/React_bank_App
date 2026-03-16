import { useState } from 'react';
import Announcements from './components/Announcements';
import Calculator from './components/Calculator';
import Footer from './components/Footer';
import FraudBanner from './components/FraudBanner';
import Header from './components/Header';
import HelpSection from './components/HelpSection';
import HeroSection from './components/HeroSection';
import MobileAppSection from './components/MobileAppSection';
import ProductCards from './components/ProductCards';
import QuickServiceBar from './components/QuickServiceBar';
import CsrSection from './components/CsrSection';
import StatsSection from './components/StatsSection';
import BankingDashboard from './components/BankingDashboard';

function App() {
  const [showDashboard, setShowDashboard] = useState(false);

  return (
    <div className="min-h-screen bg-slate-50">
      <Header />
      <div className="pt-24 pb-4 flex justify-center bg-white shadow-sm font-sans z-50 relative">
        <button 
          onClick={() => setShowDashboard(!showDashboard)}
          className="px-6 py-2 bg-indigo-600 text-white font-semibold rounded-full hover:bg-indigo-700 transition"
        >
          {showDashboard ? "Log Out (Return to Home)" : "Demo Login to Banking Dashboard"}
        </button>
      </div>

      <main className="">
        {showDashboard ? (
          <BankingDashboard />
        ) : (
          <>
            <HeroSection />
            <QuickServiceBar />
            <ProductCards />
            <HelpSection />
            <FraudBanner />
            <Calculator />
            <CsrSection />
            <MobileAppSection />
            <Announcements />
            <StatsSection />
          </>
        )}
      </main>
      <Footer />
    </div>
  );
}

export default App;
