import React, { useState, useEffect, useRef, useCallback } from "react";
import { useTranslation } from "react-i18next";

/**
 * Reusable Voice Interaction Button for MCPHub AI Assistant
 * Supports Speech-to-Text (STT) and Text-to-Speech (TTS) in en-IN, hi-IN, mr-IN.
 * 
 * Props:
 * - onTranscript: (transcript: string) => void - called when speech is recognized
 * - onSendQuery: (text: string) => void - called when user confirms/sends voice query
 * - activeLanguage: "en" | "hi" | "mr" - current UI language code
 * - isAiThinking: boolean - indicates if AI backend is generating a response
 * - lastAiResponse: string - latest response text to speak aloud if requested
 * - autoSpeakResponse: boolean - whether to automatically read AI answers
 * - disabled: boolean - disabled state
 */
export const VoiceButton = ({
  onTranscript,
  onSendQuery,
  activeLanguage = "en",
  isAiThinking = false,
  lastAiResponse = "",
  autoSpeakResponse = false,
  disabled = false,
  className = ""
}) => {
  const { t } = useTranslation();

  // Voice States: 'idle' | 'listening' | 'processing' | 'speaking' | 'error'
  const [voiceState, setVoiceState] = useState("idle");
  const [interimText, setInterimText] = useState("");
  const [finalTranscript, setFinalTranscript] = useState("");
  const [errorMessage, setErrorMessage] = useState("");
  const [isSupported, setIsSupported] = useState(true);
  const [hasTts, setHasTts] = useState(true);
  const [showPreviewModal, setShowPreviewModal] = useState(false);

  const recognitionRef = useRef(null);
  const synthRef = useRef(null);
  const utteranceRef = useRef(null);

  // Map language to regional BCP-47 speech tags
  const getLanguageTag = useCallback((lang) => {
    const clean = String(lang || "en").toLowerCase().trim();
    if (clean === "hi" || clean === "hindi") return "hi-IN";
    if (clean === "mr" || clean === "marathi") return "mr-IN";
    return "en-IN";
  }, []);

  // Initialize Speech Recognition & TTS capability check
  useEffect(() => {
    if (typeof window !== "undefined") {
      const SpeechRecognition =
        window.SpeechRecognition || window.webkitSpeechRecognition;

      if (!SpeechRecognition) {
        setIsSupported(false);
      }

      if (!window.speechSynthesis) {
        setHasTts(false);
      } else {
        synthRef.current = window.speechSynthesis;
      }
    }

    return () => {
      // Cleanup on unmount
      if (recognitionRef.current) {
        try {
          recognitionRef.current.abort();
        } catch (_) {}
      }
      if (typeof window !== "undefined" && window.speechSynthesis) {
        window.speechSynthesis.cancel();
      }
    };
  }, []);

  // Update TTS voice when speaking new response
  useEffect(() => {
    if (autoSpeakResponse && lastAiResponse && voiceState !== "speaking" && hasTts) {
      speakText(lastAiResponse);
    }
  }, [lastAiResponse, autoSpeakResponse]);

  // Sync processing state with AI thinking
  useEffect(() => {
    if (isAiThinking) {
      setVoiceState("processing");
    } else if (voiceState === "processing") {
      setVoiceState("idle");
    }
  }, [isAiThinking]);

  // Text-To-Speech (TTS) Execution
  const speakText = useCallback((textToSpeak) => {
    if (!textToSpeak || !synthRef.current) return;

    try {
      synthRef.current.cancel(); // Stop any ongoing speech

      const langTag = getLanguageTag(activeLanguage);
      const cleanText = textToSpeak
        .replace(/[*#_`]/g, "") // Strip markdown formatting
        .replace(/₹/g, " Rupees ")
        .replace(/(\d+)\/q/gi, "$1 rupees per quintal");

      const utterance = new SpeechSynthesisUtterance(cleanText);
      utterance.lang = langTag;
      utterance.rate = 0.95; // Slightly slower for clarity
      utterance.pitch = 1.0;

      // Match best voice if available in browser
      const voices = synthRef.current.getVoices() || [];
      const matchingVoice = voices.find((v) => v.lang === langTag || v.lang.startsWith(langTag.split("-")[0]));
      if (matchingVoice) {
        utterance.voice = matchingVoice;
      }

      utterance.onstart = () => {
        setVoiceState("speaking");
      };

      utterance.onend = () => {
        setVoiceState("idle");
      };

      utterance.onerror = (e) => {
        console.warn("[TTS] Speech synthesis error:", e);
        setVoiceState("idle");
      };

      utteranceRef.current = utterance;
      synthRef.current.speak(utterance);
    } catch (err) {
      console.warn("[TTS] Failed to execute text-to-speech:", err);
      setVoiceState("idle");
    }
  }, [activeLanguage, getLanguageTag]);

  const stopSpeaking = useCallback(() => {
    if (synthRef.current) {
      synthRef.current.cancel();
      setVoiceState("idle");
    }
  }, []);

  // Speech Recognition Execution
  const startListening = () => {
    if (!isSupported) {
      setErrorMessage(t("voice.speechNotSupported", "Speech recognition is not supported in this browser."));
      setVoiceState("error");
      return;
    }

    // Cancel ongoing speech if any
    if (synthRef.current) {
      synthRef.current.cancel();
    }

    const SpeechRecognition =
      window.SpeechRecognition || window.webkitSpeechRecognition;

    try {
      const recognition = new SpeechRecognition();
      recognitionRef.current = recognition;

      recognition.continuous = false;
      recognition.interimResults = true;
      recognition.maxAlternatives = 1;
      recognition.lang = getLanguageTag(activeLanguage);

      setInterimText("");
      setFinalTranscript("");
      setErrorMessage("");
      setVoiceState("listening");
      setShowPreviewModal(true);

      recognition.onstart = () => {
        setVoiceState("listening");
      };

      recognition.onresult = (event) => {
        let interim = "";
        let final = "";

        for (let i = event.resultIndex; i < event.results.length; ++i) {
          const transcriptPiece = event.results[i][0].transcript;
          if (event.results[i].isFinal) {
            final += transcriptPiece;
          } else {
            interim += transcriptPiece;
          }
        }

        if (interim) {
          setInterimText(interim);
        }

        if (final) {
          setFinalTranscript(final);
          setInterimText("");
          if (onTranscript) {
            onTranscript(final);
          }
        }
      };

      recognition.onerror = (event) => {
        console.warn("[SpeechRecognition] Error:", event.error);
        let errorKey = "voice.tryAgain";
        let defaultMsg = "Speech error. Please try again.";

        switch (event.error) {
          case "not-allowed":
          case "permission-denied":
            errorKey = "voice.micPermissionRequired";
            defaultMsg = "Microphone permission is required.";
            break;
          case "no-speech":
            errorKey = "voice.noSpeechDetected";
            defaultMsg = "No speech detected. Please try again.";
            break;
          case "network":
            errorKey = "voice.networkError";
            defaultMsg = "Network error during voice recognition.";
            break;
          default:
            errorKey = "voice.tryAgain";
            defaultMsg = "Speech recognition error. Please try again.";
        }

        setErrorMessage(t(errorKey, defaultMsg));
        setVoiceState("error");
      };

      recognition.onend = () => {
        if (voiceState === "listening") {
          // If we captured final text, transition to idle or send
          if (finalTranscript || interimText) {
            const resolvedText = finalTranscript || interimText;
            setVoiceState("idle");
            if (onTranscript) onTranscript(resolvedText);
          } else {
            setVoiceState("idle");
          }
        }
      };

      recognition.start();
    } catch (err) {
      console.warn("[SpeechRecognition] Start exception:", err);
      setErrorMessage(t("voice.tryAgain", "Could not start voice recognition. Please retry."));
      setVoiceState("error");
    }
  };

  const stopListening = () => {
    if (recognitionRef.current) {
      try {
        recognitionRef.current.stop();
      } catch (_) {}
    }
    setVoiceState("idle");
  };

  const handleMainButtonClick = () => {
    if (voiceState === "listening") {
      stopListening();
    } else if (voiceState === "speaking") {
      stopSpeaking();
    } else if (voiceState === "error") {
      setErrorMessage("");
      setVoiceState("idle");
      startListening();
    } else {
      startListening();
    }
  };

  const handleConfirmAndSend = () => {
    const textToSend = finalTranscript || interimText;
    if (textToSend.trim()) {
      if (onSendQuery) {
        onSendQuery(textToSend.trim());
      }
      setShowPreviewModal(false);
      setInterimText("");
      setFinalTranscript("");
      setVoiceState("processing");
    }
  };

  const currentLangCode = getLanguageTag(activeLanguage);

  return (
    <div className={`mcphub-voice-container relative inline-flex items-center ${className}`}>
      {/* Primary Voice Interaction Button */}
      <button
        type="button"
        onClick={handleMainButtonClick}
        disabled={disabled || voiceState === "processing"}
        aria-label={
          voiceState === "listening"
            ? t("voice.stop", "Stop listening")
            : voiceState === "speaking"
            ? t("voice.stopSpeaking", "Stop speaking")
            : t("voice.voiceInput", "Start voice input")
        }
        className={`voice-action-btn relative flex items-center justify-center gap-2 px-4 py-2.5 rounded-full font-semibold transition-all duration-200 shadow-sm min-w-[48px] min-h-[48px] focus:outline-none focus:ring-2 focus:ring-offset-2 ${
          voiceState === "listening"
            ? "bg-red-600 hover:bg-red-700 text-white animate-pulse focus:ring-red-500"
            : voiceState === "speaking"
            ? "bg-amber-600 hover:bg-amber-700 text-white focus:ring-amber-500"
            : voiceState === "processing"
            ? "bg-emerald-800 text-white cursor-wait opacity-90"
            : voiceState === "error"
            ? "bg-red-100 hover:bg-red-200 text-red-700 border border-red-300 focus:ring-red-400"
            : "bg-emerald-700 hover:bg-emerald-800 text-white focus:ring-emerald-600"
        }`}
      >
        {/* Dynamic State Icons */}
        {voiceState === "idle" && (
          <>
            <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M19 11a7 7 0 01-7 7m0 0a7 7 0 01-7-7m7 7v4m0 0H8m4 0h4m-4-8a3 3 0 01-3-3V5a3 3 0 116 0v6a3 3 0 01-3 3z" />
            </svg>
            <span className="text-sm font-medium hidden sm:inline">{t("voice.speak", "Speak")}</span>
          </>
        )}

        {voiceState === "listening" && (
          <>
            <span className="relative flex h-3 w-3">
              <span className="animate-ping absolute inline-flex h-full w-full rounded-full bg-white opacity-75"></span>
              <span className="relative inline-flex rounded-full h-3 w-3 bg-white"></span>
            </span>
            <span className="text-sm font-medium">{t("voice.listening", "Listening...")}</span>
            <svg className="w-4 h-4 ml-1" fill="currentColor" viewBox="0 0 24 24" aria-hidden="true">
              <rect x="6" y="6" width="12" height="12" rx="2" />
            </svg>
          </>
        )}

        {voiceState === "processing" && (
          <>
            <svg className="animate-spin w-4 h-4 text-white" fill="none" viewBox="0 0 24 24">
              <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4"></circle>
              <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8v8H4z"></path>
            </svg>
            <span className="text-sm font-medium">{t("voice.processing", "Processing...")}</span>
          </>
        )}

        {voiceState === "speaking" && (
          <>
            <svg className="w-5 h-5 animate-pulse" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M15.536 8.464a5 5 0 010 7.072M18.364 5.636a9 9 0 010 12.728M11 5L6 9H2v6h4l5 4V5z" />
            </svg>
            <span className="text-sm font-medium">{t("voice.speaking", "Speaking...")}</span>
          </>
        )}

        {voiceState === "error" && (
          <>
            <svg className="w-5 h-5 text-red-600" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
            </svg>
            <span className="text-sm font-medium">{t("voice.tryAgain", "Try again")}</span>
          </>
        )}
      </button>

      {/* Standalone Read Aloud Speaker Button for Latest AI Answer */}
      {lastAiResponse && voiceState !== "speaking" && hasTts && (
        <button
          type="button"
          onClick={() => speakText(lastAiResponse)}
          title={t("voice.readAloud", "Read answer aloud")}
          aria-label={t("voice.readAloud", "Read answer aloud")}
          className="ml-2 p-2 rounded-full text-emerald-800 hover:bg-emerald-50 bg-white border border-emerald-200 transition-colors shadow-sm focus:outline-none focus:ring-2 focus:ring-emerald-500"
        >
          <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M15.536 8.464a5 5 0 010 7.072M11 5L6 9H2v6h4l5 4V5z" />
          </svg>
        </button>
      )}

      {/* Floating Active Voice Modal / Transcription HUD */}
      {showPreviewModal && (voiceState === "listening" || voiceState === "error" || finalTranscript) && (
        <div className="fixed inset-x-4 bottom-24 sm:inset-auto sm:right-8 sm:bottom-28 z-50 max-w-md w-full bg-white rounded-2xl shadow-2xl border border-emerald-100 p-4 animate-fade-in">
          <div className="flex items-center justify-between pb-3 border-b border-gray-100">
            <div className="flex items-center gap-2">
              <span className={`w-3 h-3 rounded-full ${voiceState === "listening" ? "bg-red-500 animate-ping" : "bg-emerald-600"}`}></span>
              <span className="text-xs font-bold uppercase tracking-wider text-gray-700">
                {voiceState === "listening" ? t("voice.listening", "Listening") : t("voice.voiceInput", "Voice Input")} ({currentLangCode})
              </span>
            </div>
            <button
              onClick={() => {
                stopListening();
                setShowPreviewModal(false);
              }}
              className="text-gray-400 hover:text-gray-600 p-1"
              aria-label={t("common.close", "Close")}
            >
              <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M6 18L18 6M6 6l12 12" />
              </svg>
            </button>
          </div>

          <div className="my-3 min-h-[60px] bg-emerald-50/50 rounded-xl p-3 flex flex-col justify-center">
            {voiceState === "error" ? (
              <p className="text-xs text-red-600 font-medium">{errorMessage}</p>
            ) : finalTranscript || interimText ? (
              <p className="text-sm font-medium text-gray-800 leading-relaxed">
                {finalTranscript}
                <span className="text-emerald-600 italic font-normal">{interimText}</span>
              </p>
            ) : (
              <p className="text-xs text-gray-500 italic">
                {t("voice.listeningHint", "Speak clearly into your microphone...")}
              </p>
            )}
          </div>

          {/* Action Bar */}
          <div className="flex items-center justify-between gap-2 pt-1">
            {voiceState === "listening" ? (
              <button
                type="button"
                onClick={stopListening}
                className="w-full py-2 px-3 bg-red-50 hover:bg-red-100 text-red-700 text-xs font-semibold rounded-lg transition-colors flex items-center justify-center gap-1.5"
              >
                <svg className="w-3.5 h-3.5" fill="currentColor" viewBox="0 0 24 24"><rect x="6" y="6" width="12" height="12" rx="2"/></svg>
                {t("voice.stop", "Stop Recording")}
              </button>
            ) : (
              <>
                <button
                  type="button"
                  onClick={startListening}
                  className="py-1.5 px-3 bg-gray-100 hover:bg-gray-200 text-gray-700 text-xs font-medium rounded-lg"
                >
                  {t("voice.tryAgain", "Try again")}
                </button>
                {(finalTranscript || interimText) && (
                  <button
                    type="button"
                    onClick={handleConfirmAndSend}
                    className="py-1.5 px-4 bg-emerald-700 hover:bg-emerald-800 text-white text-xs font-semibold rounded-lg shadow-sm"
                  >
                    {t("ai.send", "Send")} →
                  </button>
                )}
              </>
            )}
          </div>
        </div>
      )}
    </div>
  );
};

export default VoiceButton;
