package com.pinkverse.ai;

import android.content.Context;
import android.content.SharedPreferences;

public final class KeyStore {
    private static final String PREFS = "pinkverse_settings";
    private KeyStore() {}
    public static void saveGeminiKey(Context c, String key) {
        prefs(c).edit().putString("gemini_key", key.trim()).apply();
    }
    public static String getGeminiKey(Context c) {
        return prefs(c).getString("gemini_key", "");
    }
    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
