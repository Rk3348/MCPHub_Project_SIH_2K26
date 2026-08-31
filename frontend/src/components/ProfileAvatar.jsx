import React from 'react';
export const ProfileAvatar = ({ user }) => (
  <div className="w-12 h-12 rounded-full bg-blue-500 flex items-center justify-center text-white font-bold">
    {user?.name?.[0] || 'U'}
  </div>
);
