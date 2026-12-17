package com.bkggds.circlefloat;

import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.provider.Settings;
import android.view.accessibility.AccessibilityManager;
import android.widget.Toast;

import java.util.List;

/**
 * Shared helpers to launch Circlet and to start the "translate the screen" flow:
 * Circlet opens Circle to Search, then TranslateService taps the Translate chip
 * inside Circle to Search as soon as it appears.
 */
final class ScreenTranslator {
    static final String CIRCLET_PKG = "io.github.ankitchanki.circlet";
    static final String CIRCLET_MAIN =
            "io.github.ankitchanki.circlet.ui.activity.MainActivity";

    static final String PREFS = FloatingService.PREFS;
    static final String KEY_ARM_AT = "translate_arm_at";

    private ScreenTranslator() {
    }

    /** Opens Circlet's public MainActivity, which triggers Circle to Search. */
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
                Toast.makeText(c, "Mở Cài đặt → Trợ năng → Nút nổi Circlet",
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    /**
     * Translate the current screen right away: require the accessibility service,
     * open Circle to Search through Circlet, then let the service tap Translate.
     */
    static void translateNow(Context c) {
        if (!isAccessibilityEnabled(c)) {
            Toast.makeText(c,
                    "Hãy bật quyền Trợ năng cho \"Nút nổi Circlet\" để dịch màn hình ngay",
                    Toast.LENGTH_LONG).show();
            openAccessibilitySettings(c);
            return;
        }
        if (!launchCirclet(c)) {
            Toast.makeText(c, "Chưa tìm thấy Circlet trên máy. Hãy cài Circlet trước.",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        TranslateService svc = TranslateService.instance;
        if (svc != null) {
            svc.arm();
        } else {
            SharedPreferences sp = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            sp.edit().putLong(KEY_ARM_AT, System.currentTimeMillis()).apply();
        }
    }
}
