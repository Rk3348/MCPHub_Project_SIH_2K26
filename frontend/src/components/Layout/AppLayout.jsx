import React, { useState } from 'react';
import { NavLink, Outlet } from 'react-router-dom';

const navItems = [
  { path: '/dashboard', label: 'Dashboard' },
  { path: '/markets', label: 'Markets' },
  { path: '/crops', label: 'Crops' },
  { path: '/ai-assistant', label: 'AI Assistant' },
  { path: '/reports', label: 'Reports' },
  { path: '/notifications', label: 'Notifications' },
  { path: '/profile', label: 'Profile' },
  { path: '/settings', label: 'Settings' },
];

const Sidebar = ({ isOpen, setIsOpen }) => (
  <>
    {/* Desktop Sidebar */}
    <div className="w-64 bg-emerald-900 text-white min-h-screen p-5 hidden md:block">
      <h1 className="text-2xl font-bold mb-10">MCPHub</h1>
      <nav>
        {navItems.map(item => (
          <NavLink 
            key={item.path} 
            to={item.path}
            className={({isActive}) => `block py-2.5 px-4 rounded mb-1 ${isActive ? 'bg-emerald-700' : 'hover:bg-emerald-800'}`}
          >
            {item.label}
          </NavLink>
        ))}
      </nav>
    </div>

    {/* Mobile Sidebar */}
    {isOpen && (
      <div className="fixed inset-0 bg-emerald-900 text-white p-5 z-50 md:hidden">
        <button className="mb-5 text-white" onClick={() => setIsOpen(false)}>Close</button>
        <h1 className="text-2xl font-bold mb-10">MCPHub</h1>
        <nav>
          {navItems.map(item => (
            <NavLink 
              key={item.path} 
              to={item.path}
              onClick={() => setIsOpen(false)}
              className={({isActive}) => `block py-2.5 px-4 rounded mb-1 ${isActive ? 'bg-emerald-700' : 'hover:bg-emerald-800'}`}
            >
              {item.label}
            </NavLink>
          ))}
        </nav>
      </div>
    )}
  </>
);

export const AppLayout = () => {
  const [isOpen, setIsOpen] = useState(false);

  return (
    <div className="flex">
      <Sidebar isOpen={isOpen} setIsOpen={setIsOpen} />
      <div className="flex-1">
        {/* Mobile Header */}
        <div className="md:hidden p-4 bg-white border-b flex justify-between items-center">
          <h1 className="text-xl font-bold">MCPHub</h1>
          <button onClick={() => setIsOpen(true)}>Menu</button>
        </div>
        <div className="p-5 md:p-10">
          <Outlet />
        </div>
      </div>
    </div>
  );
};
