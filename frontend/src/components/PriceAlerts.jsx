import React, { useState, useEffect } from "react";
import { useTranslation } from "react-i18next";
import authService from "../services/authService";

export const PriceAlerts = () => {
  const { t } = useTranslation();
  const [alerts, setAlerts] = useState([]);

  useEffect(() => {
    fetchAlerts();
  }, []);

  const fetchAlerts = async () => {
    const res = await fetch("/api/alerts");
    const data = await res.json();
    if (data.success) setAlerts(data.alerts);
  };

  return (
    <div className="p-5 bg-white rounded-2xl shadow-sm border border-emerald-50">
      <h2 className="text-xl font-bold mb-5 text-emerald-900">{t("alerts.title")}</h2>
      {alerts.length === 0 ? <p className="text-gray-500">{t("alerts.noAlerts")}</p> : (
        <div className="grid gap-3">
          {alerts.map(alert => (
            <div key={alert.id} className="p-4 border border-gray-100 rounded-xl bg-white hover:border-emerald-200 transition-colors">
              <p className="text-sm text-gray-600"><span className="font-semibold text-gray-900">{t("alerts.targetPrice")}:</span> ₹{alert.target_price}</p>
              <p className="text-sm text-gray-600"><span className="font-semibold text-gray-900">{t("alerts.condition")}:</span> {alert.condition}</p>
              <p className="text-sm mt-2">
                <span className={`inline-block px-2 py-0.5 rounded-full text-xs font-medium ${alert.is_active ? 'bg-emerald-100 text-emerald-800' : 'bg-gray-100 text-gray-700'}`}>
                  {alert.is_active ? t("alerts.active") : t("alerts.inactive")}
                </span>
              </p>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};
