import React from 'react';
import { useTranslation } from 'react-i18next';

const ReportsPage = () => {
  const { t } = useTranslation();
  
  return (
    <div className="p-5 md:p-10">
      <h1 className="text-2xl font-bold mb-6 text-emerald-900">{t("reports.title", "Reports")}</h1>
      
      <div className="bg-white p-6 rounded-2xl shadow-sm border border-emerald-50 mb-8">
        <h2 className="text-lg font-semibold mb-4">{t("reports.generate", "Generate New Report")}</h2>
        <button className="bg-emerald-900 text-white px-6 py-2 rounded-xl font-medium hover:bg-emerald-800 transition-colors">
          {t("reports.generateBtn", "Generate Report")}
        </button>
      </div>

      <div className="bg-white p-6 rounded-2xl shadow-sm border border-emerald-50">
        <h2 className="text-lg font-semibold mb-4">{t("reports.history", "Report History")}</h2>
        <p className="text-gray-500">{t("reports.noReports", "No reports generated yet.")}</p>
      </div>
    </div>
  );
};

export default ReportsPage;
