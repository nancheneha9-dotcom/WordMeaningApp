package com.example.wordmeaningapp.utils;

import android.content.Context;
import android.speech.tts.TextToSpeech;
import android.util.Log;

import java.util.Locale;

public class TTSManager {

    private static final String TAG = "TTSManager";
    private TextToSpeech tts;
    private boolean isReady = false;

    public TTSManager(Context context) {
        tts = new TextToSpeech(context, status -> {
            if (status == TextToSpeech.SUCCESS) {
                isReady = true;
                Log.d(TAG, "TTS initialized successfully");
            } else {
                Log.e(TAG, "TTS initialization failed");
            }
        });
    }

    public void speak(String text, boolean isGerman) {
        if (!isReady || text == null || text.isEmpty()) return;

        Locale locale = isGerman ? Locale.GERMAN : Locale.ENGLISH;
        int result = tts.setLanguage(locale);

        if (result == TextToSpeech.LANG_MISSING_DATA
                || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            // Fallback to English
            tts.setLanguage(Locale.ENGLISH);
        }

        tts.setSpeechRate(0.85f); // slightly slower for clarity
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "tts_" + text.hashCode());
    }

    public void stop() {
        if (tts != null && tts.isSpeaking()) {
            tts.stop();
        }
    }

    public void shutdown() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
            tts = null;
            isReady = false;
        }
    }

    public boolean isReady() {
        return isReady;
    }
}