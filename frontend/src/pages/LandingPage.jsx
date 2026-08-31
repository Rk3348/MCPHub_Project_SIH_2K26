import React from 'react';
import { Link } from 'react-router-dom';

const LandingPage = () => {
  return (
    <div className="min-h-screen bg-cream">
      <nav className="p-5 flex justify-between items-center">
        <h1 className="text-2xl font-bold text-emerald-900">MCPHub</h1>
        <div className="space-x-4">
          <Link to="/login" className="text-emerald-900 font-medium">Login</Link>
          <Link to="/signup" className="bg-emerald-900 text-white px-4 py-2 rounded-lg">Signup</Link>
        </div>
      </nav>
      
      <header className="py-20 text-center px-5">
        <h1 className="text-5xl font-extrabold text-emerald-900 mb-5">MCPHub</h1>
        <p className="text-2xl text-emerald-800 mb-10">AI-Powered Crop Price & Market Intelligence Platform</p>
        <p className="text-lg text-gray-700 mb-10 max-w-2xl mx-auto">
          Make smarter crop-selling decisions with market prices, historical trends, AI insights and market intelligence.
        </p>
        <div className="space-x-4">
          <Link to="/markets" className="bg-emerald-900 text-white px-8 py-3 rounded-xl font-semibold hover:bg-emerald-800">Explore Markets</Link>
          <Link to="/ai-assistant" className="bg-lime text-emerald-900 px-8 py-3 rounded-xl font-semibold hover:bg-lime-600">Ask AI Assistant</Link>
        </div>
      </header>
    </div>
  );
};

export default LandingPage;
