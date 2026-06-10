package com.example.wordmeaningapp.utils;

import android.content.Context;
import android.util.Log;

import com.google.mlkit.common.model.DownloadConditions;
import com.google.mlkit.nl.languageid.LanguageIdentification;
import com.google.mlkit.nl.languageid.LanguageIdentifier;
import com.google.mlkit.nl.translate.TranslateLanguage;
import com.google.mlkit.nl.translate.Translation;
import com.google.mlkit.nl.translate.Translator;
import com.google.mlkit.nl.translate.TranslatorOptions;

public class MLKitTranslationManager {

    private static final String TAG = "MLKitTranslation";

    // Translator instances (reused across calls)
    private static Translator deToEnTranslator;
    private static boolean isDeModelReady = false;
    private static boolean isDeModelDownloading = false;

    public interface TranslationCallback {
        void onSuccess(String translatedText);
        void onFailure(String error);
    }

    public interface ModelReadyCallback {
        void onReady();
        void onFailure(String error);
    }

    /**
     * Call this once at app start (e.g. in MainActivity or Application class)
     * to pre-download the German model in the background.
     */
    public static void preDownloadGermanModel(ModelReadyCallback callback) {
        if (isDeModelReady) {
            callback.onReady();
            return;
        }

        if (isDeModelDownloading) {
            return; // already in progress
        }

        isDeModelDownloading = true;

        TranslatorOptions options = new TranslatorOptions.Builder()
                .setSourceLanguage(TranslateLanguage.GERMAN)
                .setTargetLanguage(TranslateLanguage.ENGLISH)
                .build();

        deToEnTranslator = Translation.getClient(options);

        // Download model — allows both WiFi and mobile data
        DownloadConditions conditions = new DownloadConditions.Builder().build();

        deToEnTranslator.downloadModelIfNeeded(conditions)
                .addOnSuccessListener(unused -> {
                    Log.d(TAG, "German ML model downloaded and ready");
                    isDeModelReady = true;
                    isDeModelDownloading = false;
                    callback.onReady();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "German ML model download failed: " + e.getMessage());
                    isDeModelDownloading = false;
                    callback.onFailure(e.getMessage());
                });
    }

    /**
     * Translate German text → English using on-device ML Kit model.
     * Automatically downloads the model if not already available.
     */
    public static void translateGermanToEnglish(String germanText,
                                                TranslationCallback callback) {
        if (deToEnTranslator == null || !isDeModelReady) {
            // Download model first, then translate
            preDownloadGermanModel(new ModelReadyCallback() {
                @Override
                public void onReady() {
                    performTranslation(germanText, callback);
                }

                @Override
                public void onFailure(String error) {
                    callback.onFailure("ML model not available: " + error);
                }
            });
        } else {
            performTranslation(germanText, callback);
        }
    }

    /**
     * Identify whether a word is German or English using ML Kit Language ID.
     */
    public static void identifyLanguage(String text, LanguageCallback callback) {
        LanguageIdentifier identifier = LanguageIdentification.getClient();
        identifier.identifyLanguage(text)
                .addOnSuccessListener(languageCode -> {
                    if (languageCode.equals("und")) {
                        // undetermined — default to the user's selected language
                        callback.onResult("und");
                    } else {
                        callback.onResult(languageCode);
                    }
                })
                .addOnFailureListener(e -> callback.onResult("und"));
    }

    private static void performTranslation(String text, TranslationCallback callback) {
        if (deToEnTranslator == null) {
            callback.onFailure("Translator not initialized");
            return;
        }

        deToEnTranslator.translate(text)
                .addOnSuccessListener(translatedText -> {
                    Log.d(TAG, "Translated: " + text + " → " + translatedText);
                    callback.onSuccess(translatedText);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Translation failed: " + e.getMessage());
                    callback.onFailure(e.getMessage());
                });
    }

    /**
     * Release resources when no longer needed.
     */
    public static void close() {
        if (deToEnTranslator != null) {
            deToEnTranslator.close();
            deToEnTranslator = null;
            isDeModelReady = false;
        }
    }

    public interface LanguageCallback {
        void onResult(String languageCode);
    }
}