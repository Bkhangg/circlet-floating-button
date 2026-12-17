package com.bkggds.circlefloat;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Path;
import android.graphics.Rect;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import android.widget.Toast;

import java.util.List;
import java.util.Locale;

/**
 * Optional accessibility service used only for the "Dịch màn hình" option.
 * After Circlet opens Circle to Search, it waits for the Translate chip in
 * Google's overlay and taps it. Nothing is read, stored or sent anywhere.
 */
public class TranslateService extends AccessibilityService {
    private static final String TAG = "CircletTranslate";
    private static final String GOOGLE_PKG = "com.google.android.googlequicksearchbox";
    private static final String[] EXACT_LABELS = {
            "translate", "dịch", "dich", "translate screen", "dịch màn hình",
            "übersetzen", "traduire", "traducir", "tradueix", "oversæt",
            "traduci", "vertalen", "翻译", "翻訳", "번역", "переводчик",
            "ترجمه کردن", "الترجمة", "अनुवाद करें", "แปล", "terjemah"
    };

    public static volatile TranslateService instance;

    private Handler handler;
    private Runnable pollTask;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleHelper.wrap(newBase));
    }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
        handler = new Handler(Looper.getMainLooper());

        // If "Dịch màn hình" was pressed right before the service came up.
        try {
            SharedPreferences sp = getSharedPreferences(ScreenTranslator.PREFS, MODE_PRIVATE);
            long armedAt = sp.getLong(ScreenTranslator.KEY_ARM_AT, 0L);
            if (armedAt > 0 && System.currentTimeMillis() - armedAt < 15000L) {
                sp.edit().remove(ScreenTranslator.KEY_ARM_AT).apply();
                arm();
            }
        } catch (Exception ignored) {
        }
    }

    @Override
    public void onDestroy() {
        if (instance == this) instance = null;
        if (handler != null && pollTask != null) handler.removeCallbacks(pollTask);
        super.onDestroy();
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        // Not used: the service only looks for the Translate chip while armed.
    }

    @Override
    public void onInterrupt() {
    }

    /** Watch the Google overlay for a few seconds and tap the Translate chip. */
    void arm() {
        if (handler == null) handler = new Handler(Looper.getMainLooper());
        if (pollTask != null) handler.removeCallbacks(pollTask);
        final long deadline = SystemClock.uptimeMillis() + 9000L;
        pollTask = new Runnable() {
            int attempt = 0;
            boolean done = false;

            @Override
            public void run() {
                if (done) return;
                if (tryClickTranslate()) {
                    done = true;
                    vibrate();
                    toast(getString(R.string.toast_translating));
                    return;
                }
                if (SystemClock.uptimeMillis() < deadline) {
                    attempt++;
                    handler.postDelayed(this, attempt < 8 ? 250L : 400L);
                } else {
                    done = true;
                    toast(getString(R.string.toast_translate_not_found));
                }
            }
        };
        handler.postDelayed(pollTask, 650L);
    }

    private boolean tryClickTranslate() {
        List<AccessibilityWindowInfo> windows;
        try {
            windows = getWindows();
        } catch (Exception e) {
            return false;
        }
        if (windows == null) return false;
        for (AccessibilityWindowInfo w : windows) {
            if (w == null) continue;
            AccessibilityNodeInfo root;
            try {
                root = w.getRoot();
            } catch (Exception e) {
                continue;
            }
            if (root == null) continue;
            CharSequence pkg = root.getPackageName();
            if (pkg == null || !GOOGLE_PKG.contentEquals(pkg)) continue;
            AccessibilityNodeInfo hit = findTranslate(root, 0);
            if (hit != null && clickNode(hit)) return true;
        }
        return false;
    }

    private AccessibilityNodeInfo findTranslate(AccessibilityNodeInfo node, int depth) {
        if (node == null || depth > 40) return null;
        if (isTranslateLabel(node.getText())
                || isTranslateLabel(node.getContentDescription())) {
            return node;
        }
        int n;
        try {
            n = node.getChildCount();
        } catch (Exception e) {
            return null;
        }
        for (int i = 0; i < n; i++) {
            AccessibilityNodeInfo child;
            try {
                child = node.getChild(i);
            } catch (Exception e) {
                continue;
            }
            AccessibilityNodeInfo r = findTranslate(child, depth + 1);
            if (r != null) return r;
        }
        return null;
    }

    private static boolean isTranslateLabel(CharSequence cs) {
        if (cs == null) return false;
        String s = cs.toString().trim().toLowerCase(Locale.ROOT);
        if (s.isEmpty() || s.length() > 32) return false;
        for (String label : EXACT_LABELS) {
            if (s.equals(label)) return true;
        }
        return s.startsWith("translate ") || s.startsWith("dịch màn hình");
    }

    private boolean clickNode(AccessibilityNodeInfo node) {
        AccessibilityNodeInfo cur = node;
        for (int i = 0; i < 6 && cur != null; i++) {
            try {
                if (cur.isClickable()
                        && cur.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
                    return true;
                }
                cur = cur.getParent();
            } catch (Exception e) {
                break;
            }
        }
        Rect r = new Rect();
        try {
            node.getBoundsInScreen(r);
        } catch (Exception e) {
            return false;
        }
        if (r.width() <= 0 || r.height() <= 0) return false;
        return tap(r.centerX(), r.centerY());
    }

    private boolean tap(int x, int y) {
        if (Build.VERSION.SDK_INT < 24) return false;
        try {
            Path p = new Path();
            p.moveTo(x, y);
            GestureDescription gd = new GestureDescription.Builder()
                    .addStroke(new GestureDescription.StrokeDescription(p, 0, 60))
                    .build();
            return dispatchGesture(gd, null, null);
        } catch (Exception e) {
            Log.w(TAG, "tap failed", e);
            return false;
        }
    }

    private void toast(String msg) {
        try {
            Toast.makeText(getApplicationContext(), msg, Toast.LENGTH_SHORT).show();
        } catch (Exception ignored) {
        }
    }

    private void vibrate() {
        try {
            Vibrator v = (Vibrator) getSystemService(VIBRATOR_SERVICE);
            if (v != null && v.hasVibrator()) {
                v.vibrate(VibrationEffect.createOneShot(20, VibrationEffect.DEFAULT_AMPLITUDE));
            }
        } catch (Exception ignored) {
        }
    }
}
