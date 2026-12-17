package com.bkggds.circlefloat;

import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.os.SystemClock;
import android.util.Log;

import org.lsposed.hiddenapibypass.HiddenApiBypass;

/**
 * Triggers Circle to Search directly (the same trick Circlet uses): asks the
 * system VoiceInteractionManagerService for an assistant session with
 * omni.entry_point = 1. Works without root/Shizuku when Google is the default
 * assistant; no external helper app needed.
 */
final class CircleSearchTrigger {
    private static final String TAG = "CircleSearchTrigger";
    private static final int ENTRY_POINT = 1; // Circle to Search
    private static volatile boolean exemptionsAdded = false;

    private CircleSearchTrigger() {
    }

    static boolean once() {
        try {
            if (!exemptionsAdded) {
                exemptionsAdded = true;
                try {
                    HiddenApiBypass.addHiddenApiExemptions("L");
                } catch (Throwable ignored) {
                }
            }
            Bundle bundle = new Bundle();
            bundle.putLong("invocation_time_ms", SystemClock.elapsedRealtime());
            bundle.putInt("omni.entry_point", ENTRY_POINT);

            Class<?> iVims = Class.forName("com.android.internal.app.IVoiceInteractionManagerService");
            IBinder vis = (IBinder) Class.forName("android.os.ServiceManager")
                    .getMethod("getService", String.class)
                    .invoke(null, "voiceinteraction");
            if (vis == null) return false;
            Object vims = Class.forName("com.android.internal.app.IVoiceInteractionManagerService$Stub")
                    .getMethod("asInterface", IBinder.class)
                    .invoke(null, vis);

            Object result;
            if (Build.VERSION.SDK_INT >= 34) {
                result = HiddenApiBypass.invoke(iVims, vims, "showSessionFromSession",
                        null, bundle, 7, "hyperOS_home");
            } else {
                result = HiddenApiBypass.invoke(iVims, vims, "showSessionFromSession",
                        null, bundle, 7);
            }
            return Boolean.TRUE.equals(result);
        } catch (Throwable t) {
            Log.w(TAG, "Circle to Search trigger failed", t);
            return false;
        }
    }
}
