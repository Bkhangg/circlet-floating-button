package com.bkggds.circlefloat;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ServiceInfo;
import android.content.res.Configuration;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.os.SystemClock;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Toast;

/**
 * Foreground service that puts a draggable floating button over other apps.
 * A tap translates the screen right away: Circlet opens Circle to Search and
 * TranslateService taps its Translate chip (or the tap just opens Circle to
 * Search when accessibility is off).
 */
public class FloatingService extends Service {
    public static final String ACTION_SHOW = "com.bkggds.circlefloat.SHOW";
    public static final String ACTION_HIDE = "com.bkggds.circlefloat.HIDE";
    public static final String ACTION_TRANSLATE = "com.bkggds.circlefloat.TRANSLATE";
    public static final String PREFS = "float_prefs";
    public static final String KEY_ENABLED = "enabled";
    public static final String KEY_TAP_TRANSLATE = "tap_translate";
    public static final String KEY_X = "x";
    public static final String KEY_Y = "y";

    private static final String CHANNEL_ID = "floating_button";
    private static final int NOTIF_ID = 7;
    private static final String CIRCLET_PKG = "io.github.ankitchanki.circlet";
    private static final String CIRCLET_MAIN =
            "io.github.ankitchanki.circlet.ui.activity.MainActivity";

    public static volatile boolean running = false;

    private WindowManager wm;
    private BubbleView bubble;
    private WindowManager.LayoutParams lp;
    private int bubbleSize;
    private float downRawX, downRawY;
    private int downX, downY;
    private boolean moved;
    private boolean longFired;
    private int touchSlop;
    private Runnable longPress;
    private long lastTransHint;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleHelper.wrap(newBase));
    }

    @Override
    public void onCreate() {
        super.onCreate();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        bubbleSize = Math.round(64f * getResources().getDisplayMetrics().density);
        touchSlop = android.view.ViewConfiguration.get(this).getScaledTouchSlop();
        createChannel();
    }

    private void createChannel() {
        NotificationChannel ch = new NotificationChannel(CHANNEL_ID,
                getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_LOW);
        ch.setDescription(getString(R.string.notif_channel_desc));
        ch.setShowBadge(false);
        NotificationManager nm = getSystemService(NotificationManager.class);
        if (nm != null) nm.createNotificationChannel(ch);
    }

    private void startInForeground() {
        Intent open = new Intent(this, MainActivity.class);
        PendingIntent openPi = PendingIntent.getActivity(this, 0, open,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        Intent hide = new Intent(this, FloatingService.class).setAction(ACTION_HIDE);
        PendingIntent hidePi = PendingIntent.getService(this, 1, hide,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        Intent trans = new Intent(this, FloatingService.class).setAction(ACTION_TRANSLATE);
        PendingIntent transPi = PendingIntent.getService(this, 2, trans,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        boolean tapTranslate = getSharedPreferences(PREFS, MODE_PRIVATE)
                .getBoolean(KEY_TAP_TRANSLATE, true);
        String notifText = getString(tapTranslate
                ? R.string.notif_text_translate
                : R.string.notif_text_open);
        Notification.Builder b = new Notification.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_menu_search)
                .setContentTitle(getString(R.string.app_name))
                .setContentText(notifText)
                .setContentIntent(openPi)
                .setOngoing(true)
                .addAction(new Notification.Action.Builder(
                        android.R.drawable.ic_menu_edit, getString(R.string.notif_action_translate), transPi).build())
                .addAction(new Notification.Action.Builder(
                        android.R.drawable.ic_menu_close_clear_cancel, getString(R.string.notif_action_hide), hidePi).build());
        Notification n = b.build();
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(NOTIF_ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(NOTIF_ID, n);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent != null ? intent.getAction() : null;
        if (ACTION_HIDE.equals(action)) {
            getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(KEY_ENABLED, false).apply();
            ScreenTranslator.setAutoPage(this, false);
            stopSelf();
            CircleTileService.refresh(this);
            return START_NOT_STICKY;
        }
        if (ACTION_TRANSLATE.equals(action)) {
            ScreenTranslator.translateNow(this);
            if (bubble == null) showBubble();
            running = bubble != null;
            return START_STICKY;
        }
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(KEY_ENABLED, true).apply();
        startInForeground();
        if (bubble == null) showBubble();
        running = true;
        CircleTileService.refresh(this);
        return START_STICKY;
    }

    private void showBubble() {
        DisplayMetrics dm = getResources().getDisplayMetrics();
        SharedPreferences sp = getSharedPreferences(PREFS, MODE_PRIVATE);
        int margin = Math.round(6f * dm.density);
        int maxX = Math.max(0, dm.widthPixels - bubbleSize);
        int maxY = Math.max(0, dm.heightPixels - bubbleSize);
        int x = sp.getInt(KEY_X, -1);
        int y = sp.getInt(KEY_Y, -1);
        if (x < 0) x = maxX - margin;
        if (y < 0) y = (int) (dm.heightPixels * 0.55f);
        x = clamp(x, 0, maxX);
        y = clamp(y, 0, maxY);

        int type = Build.VERSION.SDK_INT >= 26
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;
        lp = new WindowManager.LayoutParams(bubbleSize, bubbleSize, type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.START;
        lp.x = x;
        lp.y = y;

        bubble = new BubbleView(this);
        longPress = new Runnable() {
            @Override
            public void run() {
                if (!moved && bubble != null) {
                    longFired = true;
                    vibrate();
                    bubble.pulse();
                    ScreenTranslator.translateNow(FloatingService.this);
                }
            }
        };
        bubble.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent ev) {
                switch (ev.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        downRawX = ev.getRawX();
                        downRawY = ev.getRawY();
                        downX = lp.x;
                        downY = lp.y;
                        moved = false;
                        longFired = false;
                        v.removeCallbacks(longPress);
                        v.postDelayed(longPress, 450L);
                        v.animate().scaleX(0.92f).scaleY(0.92f).setDuration(70).start();
                        return true;
                    case MotionEvent.ACTION_MOVE: {
                        float dx = ev.getRawX() - downRawX;
                        float dy = ev.getRawY() - downRawY;
                        if (!moved && Math.hypot(dx, dy) > touchSlop) {
                            moved = true;
                            v.removeCallbacks(longPress);
                        }
                        if (moved) {
                            DisplayMetrics m = getResources().getDisplayMetrics();
                            lp.x = clamp(downX + Math.round(dx), 0,
                                    Math.max(0, m.widthPixels - bubbleSize));
                            lp.y = clamp(downY + Math.round(dy), 0,
                                    Math.max(0, m.heightPixels - bubbleSize));
                            try {
                                wm.updateViewLayout(bubble, lp);
                            } catch (Exception ignored) {
                            }
                        }
                        return true;
                    }
                    case MotionEvent.ACTION_UP: {
                        v.removeCallbacks(longPress);
                        v.animate().scaleX(1f).scaleY(1f).setDuration(90).start();
                        if (moved) {
                            snapToEdge();
                        } else if (!longFired) {
                            trigger();
                        }
                        return true;
                    }
                    case MotionEvent.ACTION_CANCEL:
                        v.removeCallbacks(longPress);
                        v.animate().scaleX(1f).scaleY(1f).setDuration(90).start();
                        return true;
                }
                return false;
            }
        });

        try {
            wm.addView(bubble, lp);
        } catch (Exception e) {
            Toast.makeText(this, getString(R.string.toast_no_overlay),
                    Toast.LENGTH_LONG).show();
            stopSelf();
        }
    }

    private void snapToEdge() {
        DisplayMetrics dm = getResources().getDisplayMetrics();
        int margin = Math.round(6f * dm.density);
        int maxX = Math.max(0, dm.widthPixels - bubbleSize);
        lp.x = (lp.x + bubbleSize / 2 < dm.widthPixels / 2) ? margin : Math.max(0, maxX - margin);
        lp.y = clamp(lp.y, 0, Math.max(0, dm.heightPixels - bubbleSize));
        try {
            wm.updateViewLayout(bubble, lp);
        } catch (Exception ignored) {
        }
        getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                .putInt(KEY_X, lp.x).putInt(KEY_Y, lp.y).apply();
    }

    private void trigger() {
        vibrate();
        if (bubble != null) bubble.pulse();
        boolean tapTranslate = getSharedPreferences(PREFS, MODE_PRIVATE)
                .getBoolean(KEY_TAP_TRANSLATE, true);
        boolean acc = ScreenTranslator.isAccessibilityEnabled(this);
        if (tapTranslate && acc) {
            ScreenTranslator.translateNow(this);
            return;
        }
        // "Translate on tap" is off or accessibility is missing: open Circle to Search.
        ScreenTranslator.openCircleSearch(this);
        if (tapTranslate && System.currentTimeMillis() - lastTransHint > 60000L) {
            lastTransHint = System.currentTimeMillis();
            Toast.makeText(this, getString(R.string.toast_enable_acc_hint),
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void vibrate() {
        try {
            Vibrator v = (Vibrator) getSystemService(VIBRATOR_SERVICE);
            if (v != null && v.hasVibrator()) {
                v.vibrate(VibrationEffect.createOneShot(18, VibrationEffect.DEFAULT_AMPLITUDE));
            }
        } catch (Exception ignored) {
        }
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (bubble == null || lp == null) return;
        DisplayMetrics dm = getResources().getDisplayMetrics();
        lp.x = clamp(lp.x, 0, Math.max(0, dm.widthPixels - bubbleSize));
        lp.y = clamp(lp.y, 0, Math.max(0, dm.heightPixels - bubbleSize));
        try {
            wm.updateViewLayout(bubble, lp);
        } catch (Exception ignored) {
        }
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    @Override
    public void onDestroy() {
        running = false;
        if (bubble != null && wm != null) {
            try {
                wm.removeView(bubble);
            } catch (Exception ignored) {
            }
            bubble = null;
        }
        CircleTileService.refresh(this);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
