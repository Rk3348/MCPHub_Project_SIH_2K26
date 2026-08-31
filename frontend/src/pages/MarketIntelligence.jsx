import React, { useState, useEffect } from "react";
import { useParams } from "react-router-dom";
import { useTranslation } from "react-i18next";

export const MarketIntelligence = () => {
  const { cropId, marketId } = useParams();
  const { t, i18n } = useTranslation();
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    fetchData();
  }, [cropId, marketId]);

  const fetchData = async () => {
    setLoading(true);
    try {
      const response = await fetch(`/api/prediction/analytics/${cropId}/${marketId || ""}`);
      const result = await response.json();
      if (result.success) {
        setData(result);
      } else {
        setError(result.error);
      }
    } catch (err) {
      setError(t("errors.somethingWentWrong"));
    } finally {
      setLoading(false);
    }
  };

  if (loading) return <div>{t("common.loading")}</div>;
  if (error) return <div>{error}</div>;

  return (
    <div className="p-4 bg-white rounded-lg shadow">
      <h1 className="text-2xl font-bold mb-4">{t("marketIntelligence.title")}</h1>
      
      <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
        <div className="p-4 bg-gray-100 rounded">
          <p className="text-sm text-gray-600">{t("marketIntelligence.currentPrice")}</p>
          <p className="text-xl font-semibold">₹{data.currentPrice}</p>
        </div>
        <div className="p-4 bg-gray-100 rounded">
          <p className="text-sm text-gray-600">{t("marketIntelligence.priceChange")}</p>
          <p className={`text-xl font-semibold ${data.change >= 0 ? 'text-green-600' : 'text-red-600'}`}>
            {data.change >= 0 ? '+' : ''}{data.change} ({data.changePercent}%)
          </p>
        </div>
        <div className="p-4 bg-gray-100 rounded">
          <p className="text-sm text-gray-600">{t("marketIntelligence.averagePrice7D")}</p>
          <p className="text-xl font-semibold">₹{data.average7Day}</p>
        </div>
        <div className="p-4 bg-gray-100 rounded">
          <p className="text-sm text-gray-600">{t("marketIntelligence.averagePrice30D")}</p>
          <p className="text-xl font-semibold">₹{data.average30Day}</p>
        </div>
      </div>

      {data.isForecast && (
        <div className="mt-6 p-4 bg-emerald-50 border border-emerald-200 rounded">
          <h2 className="text-lg font-semibold text-emerald-800">{t("marketIntelligence.forecast")}</h2>
          <p className="text-xl font-bold">₹{data.value}</p>
          <p className="text-sm text-emerald-700">{t("marketIntelligence.explanationDisclaimer")}</p>
        </div>
      )}
    </div>
  );
};
