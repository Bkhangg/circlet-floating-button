package com.bkggds.circlefloat;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;

/**
 * In-app appearance: Auto (follows the phone's day/night mode), Day or Night.
 * The choice is stored in the same preferences as the floating button and is
 * applied by MainActivity when it builds its Material palette.
 */
final class ThemeHelper {
    static final String KEY_THEME = "app_theme";
    static final String THEME_SYSTEM = "system";
    static final String THEME_LIGHT = "light";
    static final String THEME_DARK = "dark";

    private ThemeHelper() {
    }

    static String getTheme(Context c) {
        try {
            return c.getSharedPreferences(FloatingService.PREFS, Context.MODE_PRIVATE)
                    .getString(KEY_THEME, THEME_SYSTEM);
        } catch (Exception e) {
            return THEME_SYSTEM;
        }
    }

    static void setTheme(Context c, String theme) {
        SharedPreferences sp = c.getSharedPreferences(FloatingService.PREFS, Context.MODE_PRIVATE);
        sp.edit().putString(KEY_THEME, theme).apply();
    }

    /** True when the dark palette should be used. */
    static boolean isDark(Context c) {
        String theme = getTheme(c);
        if (THEME_LIGHT.equals(theme)) return false;
        if (THEME_DARK.equals(theme)) return true;
        int mode = c.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }
}
