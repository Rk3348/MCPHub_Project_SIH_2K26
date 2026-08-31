import React from 'react';
import { useTranslation } from 'react-i18next';
import { ProfileAvatar } from '../components/ProfileAvatar';

const ProfilePage = () => {
  const { t } = useTranslation();
  
  // Mock data for demo structure, as actual auth user data is retrieved from AuthContext
  const user = { name: "Rahul Kadam", email: "rahulkadam3348@gmail.com" };

  return (
    <div className="p-5 md:p-10">
      <h1 className="text-2xl font-bold mb-6 text-emerald-900">{t("profile.title", "Profile")}</h1>
      
      <div className="bg-white p-6 rounded-2xl shadow-sm border border-emerald-50 max-w-2xl">
        <div className="flex items-center gap-6 mb-8">
          <ProfileAvatar />
          <div>
            <h2 className="text-xl font-bold">{user.name}</h2>
            <p className="text-gray-600">{user.email}</p>
          </div>
        </div>
        
        <div className="space-y-4">
          <button className="w-full bg-emerald-900 text-white py-3 rounded-xl font-medium hover:bg-emerald-800 transition-colors">
            {t("profile.edit", "Edit Profile")}
          </button>
        </div>
      </div>
    </div>
  );
};

export default ProfilePage;
