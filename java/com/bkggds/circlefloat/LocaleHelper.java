package com.bkggds.circlefloat;

import android.app.LocaleManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Build;
import android.os.LocaleList;

import java.util.Locale;

/**
 * In-app language: System default (follows the phone language and app name),
 * Tiếng Việt or English. Stored in SharedPreferences and, on Android 13+,
 * applied through the system LocaleManager so the launcher name follows too.
 */
final class LocaleHelper {
    static final String KEY_LANG = "app_language";
    static final String LANG_SYSTEM = "system";
    static final String LANG_VI = "vi";
    static final String LANG_EN = "en";

    private LocaleHelper() {
    }

    static String getLanguage(Context c) {
        try {
            return c.getSharedPreferences(FloatingService.PREFS, Context.MODE_PRIVATE)
                    .getString(KEY_LANG, LANG_SYSTEM);
        } catch (Exception e) {
            return LANG_SYSTEM;
        }
    }

    /** Wrap a context so resources (and app name in-app) use the chosen language. */
    static Context wrap(Context base) {
        String lang = getLanguage(base);
        if (LANG_SYSTEM.equals(lang)) return base;
        try {
            Locale locale = new Locale(lang);
            Configuration config = new Configuration(base.getResources().getConfiguration());
            config.setLocale(locale);
            config.setLocales(new LocaleList(locale));
            return base.createConfigurationContext(config);
        } catch (Exception e) {
            return base;
        }
    }

    /**
     * Save the language choice. On Android 13+ the locale is applied through
     * LocaleManager, which recreates the activity itself; returns true in that
     * case so callers do not trigger a second recreate (which caused a flash).
     */
    static boolean setLanguage(Context c, String lang) {
        SharedPreferences sp = c.getSharedPreferences(FloatingService.PREFS, Context.MODE_PRIVATE);
        sp.edit().putString(KEY_LANG, lang).apply();
        if (Build.VERSION.SDK_INT >= 33) {
            try {
                LocaleManager lm = c.getSystemService(LocaleManager.class);
                if (lm != null) {
                    LocaleList list = LANG_SYSTEM.equals(lang)
                            ? LocaleList.getEmptyLocaleList()
                            : LocaleList.forLanguageTags(lang);
                    lm.setApplicationLocales(list);
                    return true;
                }
            } catch (Exception ignored) {
            }
        }
        return false;
    }
}
