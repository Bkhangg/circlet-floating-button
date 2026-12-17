package com.bkggds.circlefloat;

import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.accessibility.AccessibilityManager;
import android.widget.Toast;

import java.util.List;

/**
 * Opens Circle to Search directly (no Circlet needed) and drives the
 * "translate the screen right away" flow by arming TranslateService, which taps
 * the Translate chip inside Circle to Search as soon as it appears.
 */
final class ScreenTranslator {
    static final String CIRCLET_PKG = "io.github.ankitchanki.circlet";
    static final String CIRCLET_MAIN =
            "io.github.ankitchanki.circlet.ui.activity.MainActivity";
    static final String GOOGLE_PKG = "com.google.android.googlequicksearchbox";

    static final String PREFS = FloatingService.PREFS;
    static final String KEY_ARM_AT = "translate_arm_at";
    static final String KEY_AUTO_PAGE = "auto_page_translate";

    private ScreenTranslator() {
    }

    /** True when Google is set as the system's default assistant. */
    static boolean isGoogleAssistant(Context c) {
        try {
            String a = Settings.Secure.getString(c.getContentResolver(), "assistant");
            if (a != null && a.contains(GOOGLE_PKG)) return true;
            String voice = Settings.Secure.getString(c.getContentResolver(), "voice_interaction_service");
            return voice != null && voice.contains(GOOGLE_PKG);
        } catch (Exception e) {
            return false;
        }
    }

    static void openAssistantSettings(Context c) {
        try {
            Intent i = new Intent(Settings.ACTION_VOICE_INPUT_SETTINGS);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            c.startActivity(i);
        } catch (Exception e) {
            try {
                Intent i = new Intent(Settings.ACTION_SETTINGS);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                c.startActivity(i);
            } catch (Exception ignored) {
            }
        }
    }

    /** Optional fallback: open Circlet if it happens to be installed. */
    static boolean launchCirclet(Context c) {
        try {
            Intent explicit = new Intent(Intent.ACTION_MAIN);
            explicit.setComponent(new ComponentName(CIRCLET_PKG, CIRCLET_MAIN));
            explicit.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION);
            c.startActivity(explicit);
            return true;
        } catch (Exception ignored) {
        }
        try {
            Intent launch = c.getPackageManager().getLaunchIntentForPackage(CIRCLET_PKG);
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION);
                c.startActivity(launch);
                return true;
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    static boolean isAccessibilityEnabled(Context c) {
        try {
            AccessibilityManager am = (AccessibilityManager)
                    c.getSystemService(Context.ACCESSIBILITY_SERVICE);
            if (am == null) return false;
            List<AccessibilityServiceInfo> list =
                    am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK);
            if (list == null) return false;
            String full = c.getPackageName() + "/" + TranslateService.class.getName();
            for (AccessibilityServiceInfo info : list) {
                ResolveInfo ri = info.getResolveInfo();
                if (ri == null || ri.serviceInfo == null) continue;
                String flat = ri.serviceInfo.packageName + "/" + ri.serviceInfo.name;
                if (flat.equals(full)) return true;
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    static void openAccessibilitySettings(Context c) {
        try {
            Intent i = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            c.startActivity(i);
        } catch (Exception e) {
            try {
                Intent i = new Intent("android.settings.ACCESSIBILITY_DETAILS_SETTINGS",
                        Uri.parse("package:" + c.getPackageName()));
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                c.startActivity(i);
            } catch (Exception ignored) {
                Toast.makeText(c, c.getString(R.string.toast_open_acc_manual),
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    /** Save reading mode and, when the accessibility service is running, start/stop watching for scrolls. */
    static void setAutoPage(Context c, boolean enabled) {
        SharedPreferences sp = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        sp.edit().putBoolean(KEY_AUTO_PAGE, enabled).apply();
        TranslateService svc = TranslateService.instance;
        if (svc != null) svc.onAutoPageChanged(enabled);
    }

    /** Open Circle to Search directly (no translation). */
    static void openCircleSearch(Context c) {
        triggerWithRetry(c.getApplicationContext(), 0, false);
    }

    /**
     * Translate the current screen right away: arm the accessibility service,
     * open Circle to Search directly, and let the service tap Translate.
     */
    static void translateNow(Context c) {
        if (!isAccessibilityEnabled(c)) {
            Toast.makeText(c, c.getString(R.string.toast_enable_acc_translate),
                    Toast.LENGTH_LONG).show();
            openAccessibilitySettings(c);
            return;
        }
        armTranslator(c.getApplicationContext());
        triggerWithRetry(c.getApplicationContext(), 0, true);
    }

    private static void armTranslator(Context app) {
        TranslateService svc = TranslateService.instance;
        if (svc != null) {
            svc.arm();
        } else {
            SharedPreferences sp = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            sp.edit().putLong(KEY_ARM_AT, System.currentTimeMillis()).apply();
        }
    }

    private static void triggerWithRetry(final Context app, final int attempt,
                                         final boolean translate) {
        if (CircleSearchTrigger.once()) return;
        if (attempt < 3) {
            long delay = 300L * (attempt + 1);
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                @Override
                public void run() {
                    triggerWithRetry(app, attempt + 1, translate);
                }
            }, delay);
            return;
        }
        // Last resort: if Circlet is installed, let it try; otherwise tell the user.
        if (launchCirclet(app)) return;
        Toast.makeText(app, app.getString(R.string.toast_cant_open_cts),
                Toast.LENGTH_LONG).show();
    }
}
