import React from 'react';
import { useTranslation } from 'react-i18next';
import { Notifications } from '../components/Notifications';

const NotificationsPage = () => {
  const { t } = useTranslation();
  return (
    <div className="p-5 md:p-10">
      <h1 className="text-2xl font-bold mb-6 text-emerald-900">{t("alerts.notifications")}</h1>
      <Notifications />
    </div>
  );
};

export default NotificationsPage;
