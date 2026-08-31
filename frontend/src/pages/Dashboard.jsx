import React from 'react';
import { Link } from 'react-router-dom';

const Dashboard = () => {
  return (
    <div className="p-5 md:p-10 bg-gray-50 min-h-screen">
      <header className="flex justify-between items-center mb-8">
        <h1 className="text-2xl font-bold text-emerald-900">Welcome to MCPHub, Farmer</h1>
        <div className="flex items-center gap-4">
          <button className="text-gray-500">🔔</button>
          <div className="w-10 h-10 bg-emerald-100 rounded-full"></div>
        </div>
      </header>
      
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        {/* Main Price Card */}
        <div className="bg-white p-6 rounded-2xl shadow-sm border border-emerald-100">
          <h2 className="text-sm font-medium text-gray-500 mb-1">Current Market Price (Onion)</h2>
          <p className="text-3xl font-bold text-emerald-900">₹2,650 <span className="text-base font-normal text-gray-500">/quintal</span></p>
          <p className="text-sm text-emerald-600 mt-2 font-medium">Nashik Market • ↗ Increasing</p>
        </div>

        {/* Snapshot */}
        <div className="bg-white p-6 rounded-2xl shadow-sm border border-emerald-100">
          <h2 className="text-sm font-medium text-gray-500 mb-1">Indicative Forecast</h2>
          <p className="text-3xl font-bold text-emerald-900">₹2,700</p>
          <p className="text-sm text-gray-500 mt-2">Based on historical data.</p>
        </div>

        {/* Quick Action */}
        <div className="bg-white p-6 rounded-2xl shadow-sm border border-emerald-100 flex flex-col justify-between">
          <h2 className="text-lg font-semibold text-emerald-900">Ask MCPHub AI</h2>
          <p className="text-sm text-gray-600 mb-4">Get market insights using your crop data.</p>
          <Link to="/ai-assistant" className="bg-emerald-900 text-white py-2 rounded-lg text-center font-medium">Ask AI</Link>
        </div>
      </div>
    </div>
  );
};

export default Dashboard;
