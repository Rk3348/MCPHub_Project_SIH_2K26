import React, { useState, useEffect } from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AppLayout } from './components/Layout/AppLayout';
import { ProtectedRoute } from './components/ProtectedRoute';
import { MarketIntelligence } from './pages/MarketIntelligence';
import AiAssistant from './pages/AiAssistant';
import LandingPage from './pages/LandingPage';
import Dashboard from './pages/Dashboard';
import ReportsPage from './pages/ReportsPage';
import ProfilePage from './pages/ProfilePage';
import NotificationsPage from './pages/NotificationsPage';

// Placeholder components for routes not yet implemented
const Login = () => <div>Login Page</div>;
const Signup = () => <div>Signup Page</div>;

const OfflineBanner = () => {
  const [isOnline, setIsOnline] = useState(navigator.onLine);

  useEffect(() => {
    const handleOnline = () => setIsOnline(true);
    const handleOffline = () => setIsOnline(false);

    window.addEventListener('online', handleOnline);
    window.addEventListener('offline', handleOffline);

    return () => {
      window.removeEventListener('online', handleOnline);
      window.removeEventListener('offline', handleOffline);
    };
  }, []);

  if (isOnline) return null;

  return (
    <div className="bg-red-500 text-white text-center p-2 text-sm font-medium sticky top-0 z-50">
      You are currently offline. Some features may be unavailable.
    </div>
  );
};

const PWAInstallPrompt = () => {
  const [deferredPrompt, setDeferredPrompt] = useState(null);
  const [isInstallable, setIsInstallable] = useState(false);
  const [isDismissed, setIsDismissed] = useState(false);

  useEffect(() => {
    const handler = (e) => {
      e.preventDefault();
      setDeferredPrompt(e);
      setIsInstallable(true);
    };
    window.addEventListener('beforeinstallprompt', handler);
    return () => window.removeEventListener('beforeinstallprompt', handler);
  }, []);

  const handleInstallClick = async () => {
    if (!deferredPrompt) return;
    deferredPrompt.prompt();
    const { outcome } = await deferredPrompt.userChoice;
    if (outcome === 'accepted') {
      setIsInstallable(false);
    }
    setDeferredPrompt(null);
  };

  if (!isInstallable || isDismissed) return null;

  return (
    <div className="fixed bottom-4 left-4 right-4 md:left-auto md:right-4 md:w-80 bg-white p-4 rounded-xl shadow-lg border border-emerald-100 z-50 flex flex-col gap-3">
      <div>
        <h3 className="font-bold text-emerald-900">Install MCPHub</h3>
        <p className="text-sm text-gray-600">Get faster access to your crop and market intelligence.</p>
      </div>
      <div className="flex gap-2 justify-end">
        <button onClick={() => setIsDismissed(true)} className="px-4 py-2 text-sm text-gray-500 hover:bg-gray-100 rounded-lg">Not now</button>
        <button onClick={handleInstallClick} className="px-4 py-2 text-sm bg-emerald-900 text-white rounded-lg hover:bg-emerald-800">Install</button>
      </div>
    </div>
  );
};

const App = () => {
  return (
    <BrowserRouter>
      <OfflineBanner />
      <PWAInstallPrompt />
      <Routes>

        {/* Public Routes */}
        <Route path="/" element={<LandingPage />} />
        <Route path="/login" element={<Login />} />
        <Route path="/signup" element={<Signup />} />

        {/* Protected Routes */}
        <Route element={<ProtectedRoute><AppLayout /></ProtectedRoute>}>
          <Route path="/dashboard" element={<Dashboard />} />
          <Route path="/markets" element={<MarketIntelligence />} />
          <Route path="/ai-assistant" element={<AiAssistant />} />
          <Route path="/reports" element={<ReportsPage />} />
          <Route path="/profile" element={<ProfilePage />} />
          <Route path="/notifications" element={<NotificationsPage />} />
          {/* Add other routes here */}
        </Route>

        <Route path="*" element={<div>Page Not Found</div>} />
      </Routes>
    </BrowserRouter>
  );
};

export default App;
