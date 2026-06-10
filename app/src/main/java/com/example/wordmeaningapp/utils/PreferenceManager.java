package com.example.wordmeaningapp.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferenceManager {

    private static final String PREF_NAME   = "WordMeaningPrefs";
    private static final String KEY_NIGHT   = "night_mode";
    private static final String KEY_FONT    = "font_size";
    private static final String KEY_LANG    = "selected_language";

    private final SharedPreferences prefs;

    public PreferenceManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public boolean isNightMode() {
        return prefs.getBoolean(KEY_NIGHT, false);
    }

    public void setNightMode(boolean enabled) {
        prefs.edit().putBoolean(KEY_NIGHT, enabled).apply();
    }

    public float getFontSize() {
        return prefs.getFloat(KEY_FONT, 16f);
    }

    public void setFontSize(float size) {
        prefs.edit().putFloat(KEY_FONT, size).apply();
    }

    public boolean isGerman() {
        return prefs.getBoolean(KEY_LANG, false);
    }

    public void setGerman(boolean isGerman) {
        prefs.edit().putBoolean(KEY_LANG, isGerman).apply();
    }
}