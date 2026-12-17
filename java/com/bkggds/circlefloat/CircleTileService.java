package com.bkggds.circlefloat;

import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.provider.Settings;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

/**
 * Quick Settings tile that turns the floating button on and off.
 */
public class CircleTileService extends TileService {
    public static final String ACTION_TOGGLE = "com.bkggds.circlefloat.TOGGLE";

    /** Ask the system to refresh the tile state (call after the bubble is shown or hidden). */
    public static void refresh(Context context) {
        try {
            if (Build.VERSION.SDK_INT >= 24) {
                TileService.requestListeningState(context,
                        new ComponentName(context, CircleTileService.class));
            }
        } catch (Exception ignored) {
        }
    }

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleHelper.wrap(newBase));
    }

    private boolean isOn(SharedPreferences sp) {
        return sp.getBoolean(FloatingService.KEY_ENABLED, false)
                && Settings.canDrawOverlays(this);
    }

    private void updateTile() {
        Tile tile = getQsTile();
        if (tile == null) return;
        SharedPreferences sp = getSharedPreferences(FloatingService.PREFS, MODE_PRIVATE);
        boolean on = isOn(sp);
        if (on || FloatingService.running) {
            tile.setState(Tile.STATE_ACTIVE);
        } else {
            tile.setState(Tile.STATE_INACTIVE);
        }
        if (Build.VERSION.SDK_INT >= 29) {
            tile.setSubtitle(getString(on ? R.string.tile_subtitle_on : R.string.tile_subtitle_off));
        }
        tile.updateTile();
    }

    @Override
    public void onStartListening() {
        super.onStartListening();
        updateTile();
    }

    @Override
    public void onTileAdded() {
        super.onTileAdded();
        updateTile();
    }

    @Override
    public void onClick() {
        super.onClick();
        SharedPreferences sp = getSharedPreferences(FloatingService.PREFS, MODE_PRIVATE);
        boolean currentlyOn = isOn(sp) || FloatingService.running;

        if (currentlyOn) {
            sp.edit().putBoolean(FloatingService.KEY_ENABLED, false).apply();
            // Turning the floating button off also stops reading mode (pages & manga).
            ScreenTranslator.setAutoPage(this, false);
            try {
                startService(new Intent(this, FloatingService.class)
                        .setAction(FloatingService.ACTION_HIDE));
            } catch (Exception ignored) {
            }
            updateTile();
            return;
        }

        // Turning ON: the overlay permission is required before the bubble can be drawn.
        if (!Settings.canDrawOverlays(this)) {
            sp.edit().putBoolean(FloatingService.KEY_ENABLED, false).apply();
            openApp();
            updateTile();
            return;
        }

        sp.edit().putBoolean(FloatingService.KEY_ENABLED, true).apply();
        boolean started = false;
        try {
            Intent i = new Intent(this, FloatingService.class)
                    .setAction(FloatingService.ACTION_SHOW);
            if (Build.VERSION.SDK_INT >= 26) {
                startForegroundService(i);
            } else {
                startService(i);
            }
            started = true;
        } catch (Exception ignored) {
            // Android 12+ may refuse a background foreground-service start: open the app instead.
        }
        if (!started) {
            sp.edit().putBoolean(FloatingService.KEY_ENABLED, false).apply();
            openApp();
        }
        updateTile();
    }

    private void openApp() {
        Intent open = new Intent(this, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            if (Build.VERSION.SDK_INT >= 34) {
                PendingIntent pi = PendingIntent.getActivity(this, 10, open,
                        PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
                startActivityAndCollapse(pi);
            } else {
                startActivityAndCollapse(open);
            }
        } catch (Exception ignored) {
            try {
                startActivity(open);
            } catch (Exception ignored2) {
            }
        }
    }
}
