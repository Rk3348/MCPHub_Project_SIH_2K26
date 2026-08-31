import React, { useState, useEffect } from "react";
import { useTranslation } from "react-i18next";

export const Notifications = () => {
  const { t } = useTranslation();
  const [notifications, setNotifications] = useState([]);

  useEffect(() => {
    fetchNotifications();
  }, []);

  const fetchNotifications = async () => {
    const res = await fetch("/api/alerts/notifications");
    const data = await res.json();
    if (data.success) setNotifications(data.notifications);
  };

  const markRead = async (id) => {
    await fetch(`/api/alerts/notifications/${id}/read`, { method: "PUT" });
    fetchNotifications();
  };

  return (
    <div className="p-5 bg-white rounded-2xl shadow-sm border border-emerald-50">
      <h2 className="text-xl font-bold mb-5 text-emerald-900">{t("alerts.notifications")}</h2>
      {notifications.length === 0 ? <p className="text-gray-500">{t("alerts.noNotifications")}</p> : (
        <div className="grid gap-3">
          {notifications.map(n => (
            <div key={n.id} className={`p-4 rounded-xl border ${n.is_read ? 'bg-gray-50 border-gray-100' : 'bg-emerald-50 border-emerald-100'}`}>
              <h3 className="font-semibold text-emerald-900 mb-1">{n.title}</h3>
              <p className="text-sm text-gray-700 mb-3">{n.message}</p>
              {!n.is_read && (
                <button 
                  onClick={() => markRead(n.id)} 
                  aria-label={t("alerts.markRead")}
                  className="text-xs font-medium bg-white px-3 py-1.5 rounded-full border border-emerald-200 text-emerald-800 hover:bg-emerald-100 transition-colors"
                >
                  {t("alerts.markRead")}
                </button>
              )}
            </div>
          ))}
        </div>
      )}
    </div>
  );
};
