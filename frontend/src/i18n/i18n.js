import i18n from "i18next";
import { initReactI18next } from "react-i18next";
import enTranslations from "./locales/en.json";
import hiTranslations from "./locales/hi.json";
import mrTranslations from "./locales/mr.json";

const resources = {
  en: { translation: enTranslations },
  hi: { translation: hiTranslations },
  mr: { translation: mrTranslations }
};

const SAVED_LANGUAGE_KEY = "mcphub_language";

// Get saved language or fallback to 'en'
const initialLanguage = (() => {
  try {
    if (typeof window !== "undefined" && window.localStorage) {
      const stored = localStorage.getItem(SAVED_LANGUAGE_KEY);
      if (stored && ["en", "hi", "mr"].includes(stored)) {
        return stored;
      }
    }
  } catch (_) {}
  return "en";
})();

i18n
  .use(initReactI18next)
  .init({
    resources,
    lng: initialLanguage,
    fallbackLng: "en",
    interpolation: {
      escapeValue: false // React already escapes values
    },
    react: {
      useSuspense: false
    }
  });

/**
 * Change application language and persist in localStorage + optionally sync to user profile in backend
 * @param {string} lang - 'en' | 'hi' | 'mr'
 * @param {number|string|null} userId - optional user ID to update in PostgreSQL
 */
export const setAppLanguage = async (lang, userId = null) => {
  if (!["en", "hi", "mr"].includes(lang)) {
    lang = "en";
  }

  await i18n.changeLanguage(lang);

  try {
    if (typeof window !== "undefined" && window.localStorage) {
      localStorage.setItem(SAVED_LANGUAGE_KEY, lang);
    }
  } catch (_) {}

  // If user is authenticated, sync to backend user preferences
  if (userId) {
    try {
      await fetch(`/api/users/${userId}/language`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ language: lang })
      });
    } catch (err) {
      console.warn("Failed to sync language to backend user profile", err);
    }
  }

  return lang;
};

export const getSupportedLanguages = () => [
  { code: "en", name: "English", nativeName: "English" },
  { code: "hi", name: "Hindi", nativeName: "हिंदी" },
  { code: "mr", name: "Marathi", nativeName: "मराठी" }
];

export default i18n;
