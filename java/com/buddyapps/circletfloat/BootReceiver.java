package com.buddyapps.circletfloat;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.provider.Settings;

/** Brings the floating button back after the phone restarts, if the user had it on. */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || !Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) return;
        SharedPreferences sp = context.getSharedPreferences(FloatingService.PREFS, Context.MODE_PRIVATE);
        if (!sp.getBoolean(FloatingService.KEY_ENABLED, false)) return;
        if (!Settings.canDrawOverlays(context)) return;
        try {
            Intent i = new Intent(context, FloatingService.class)
                    .setAction(FloatingService.ACTION_SHOW);
            context.startForegroundService(i);
        } catch (Exception ignored) {
        }
    }
}
