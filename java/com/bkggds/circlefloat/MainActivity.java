package com.bkggds.circlefloat;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

/**
 * Control screen for the floating Circlet button, styled with Material 3
 * (Material You) tonal surfaces, dynamic colour on Android 12+ and a switch
 * that turns "translate on tap" on or off.
 */
public class MainActivity extends Activity {
    private static final String CIRCLET_PKG = "io.github.ankitchanki.circlet";
    private static final String CIRCLET_URL = "https://github.com/ankitchanki/CTS/releases/latest";

    // --- Material 3 colour roles (dark tonal scheme, dynamic when available) ---
    private int cSurface, cSurfaceLow, cSurfaceContainer, cSurfaceHigh, cSurfaceHighest;
    private int cOnSurface, cOnSurfaceVariant, cOutline, cOutlineVariant;
    private int cPrimary, cOnPrimary, cPrimaryContainer, cOnPrimaryContainer;
    private int cSecondaryContainer, cOnSecondaryContainer;
    private int cTertiaryContainer, cOnTertiaryContainer;

    private static final int BTN_FILLED = 0;
    private static final int BTN_TONAL = 1;
    private static final int BTN_OUTLINED = 2;

    private SharedPreferences prefs;
    private TextView permPill, statePill, circletPill, transPill, tapModePill;
    private Button toggleBtn, transBtn;
    private LinearLayout circletActions;
    private Switch tapTranslateSwitch;

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    // ---------- Material 3 palette ----------

    private int getSystemColor(String name, int fallback) {
        try {
            int id = getResources().getIdentifier(name, "color", "android");
            if (id == 0) return fallback;
            return 0xFF000000 | (getResources().getColor(id, getTheme()) & 0x00FFFFFF);
        } catch (Exception e) {
            return fallback;
        }
    }

    private List<int[]> tones(String prefix) {
        int[] keys = {10, 50, 100, 200, 300, 400, 500, 600, 700, 800, 900, 1000};
        List<int[]> out = new ArrayList<int[]>();
        for (int k : keys) {
            String name = prefix + k;
            try {
                int id = getResources().getIdentifier(name, "color", "android");
                if (id == 0) continue;
                int color = 0xFF000000 | (getResources().getColor(id, getTheme()) & 0x00FFFFFF);
                out.add(new int[]{k, color});
            } catch (Exception ignored) {
            }
        }
        return out;
    }

    private int pick(List<int[]> list, float targetLum) {
        int best = list.get(0)[1];
        float bestDiff = 100f;
        for (int[] e : list) {
            float lum;
            try {
                lum = Color.luminance(e[1]);
            } catch (Exception ex) {
                continue;
            }
            float d = Math.abs(lum - targetLum);
            if (d < bestDiff) {
                bestDiff = d;
                best = e[1];
            }
        }
        return best;
    }

    private void resolvePalette() {
        List<int[]> a1 = null, a2 = null, a3 = null, n1 = null;
        if (Build.VERSION.SDK_INT >= 31) {
            a1 = tones("system_accent1_");
            a2 = tones("system_accent2_");
            a3 = tones("system_accent3_");
            n1 = tones("system_neutral1_");
        }
        boolean dynamic = a1 != null && a1.size() >= 6 && a2 != null && a2.size() >= 6
                && a3 != null && a3.size() >= 6 && n1 != null && n1.size() >= 6;

        if (dynamic) {
            cSurface = pick(n1, 0.004f);
            cSurfaceLow = pick(n1, 0.010f);
            cSurfaceContainer = pick(n1, 0.018f);
            cSurfaceHigh = pick(n1, 0.028f);
            cSurfaceHighest = pick(n1, 0.045f);
            cOnSurface = pick(n1, 0.82f);
            cOnSurfaceVariant = pick(n1, 0.58f);
            cOutline = pick(n1, 0.40f);
            cOutlineVariant = pick(n1, 0.17f);

            cPrimary = pick(a1, 0.58f);
            cOnPrimary = pick(a1, 0.02f);
            cPrimaryContainer = pick(a1, 0.12f);
            cOnPrimaryContainer = pick(a1, 0.80f);

            cSecondaryContainer = pick(a2, 0.11f);
            cOnSecondaryContainer = pick(a2, 0.78f);

            cTertiaryContainer = pick(a3, 0.12f);
            cOnTertiaryContainer = pick(a3, 0.80f);
        } else {
            // Material 3 baseline dark scheme (blue)
            cSurface = 0xFF111318;
            cSurfaceLow = 0xFF171A1F;
            cSurfaceContainer = 0xFF1D2024;
            cSurfaceHigh = 0xFF282A2F;
            cSurfaceHighest = 0xFF33353A;
            cOnSurface = 0xFFE2E2E9;
            cOnSurfaceVariant = 0xFFC4C6D0;
            cOutline = 0xFF8E9099;
            cOutlineVariant = 0xFF44474E;

            cPrimary = 0xFFA8C7FA;
            cOnPrimary = 0xFF062E6F;
            cPrimaryContainer = 0xFF0842A0;
            cOnPrimaryContainer = 0xFFD3E3FD;

            cSecondaryContainer = 0xFF2B3A4D;
            cOnSecondaryContainer = 0xFFD3E3FD;

            cTertiaryContainer = 0xFF004F4F;
            cOnTertiaryContainer = 0xFF9CEFEA;
        }
    }

    // ---------- small view builders ----------

    private GradientDrawable roundBg(int fill, float radiusDp, float strokeDp, int strokeColor) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setColor(fill);
        g.setCornerRadius(dp(radiusDp));
        if (strokeDp > 0) g.setStroke(Math.max(1, dp(strokeDp)), strokeColor);
        return g;
    }

    private static int alpha(int color, float a) {
        int al = Math.max(0, Math.min(255, Math.round(a * 255f)));
        return (al << 24) | (color & 0x00FFFFFF);
    }

    private LinearLayout.LayoutParams lp(int w, int h, int left, int top, int right, int bottom) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h);
        p.setMargins(left, top, right, bottom);
        return p;
    }

    private Button makeButton(String text, int style) {
        int fill, stroke = 0, textColor, ripple;
        if (style == BTN_FILLED) {
            fill = cPrimary;
            textColor = cOnPrimary;
            ripple = alpha(cOnPrimary, 0.20f);
        } else if (style == BTN_TONAL) {
            fill = cSecondaryContainer;
            textColor = cOnSecondaryContainer;
            ripple = alpha(cOnSecondaryContainer, 0.20f);
        } else {
            fill = Color.TRANSPARENT;
            stroke = cOutline;
            textColor = cPrimary;
            ripple = alpha(cPrimary, 0.18f);
        }
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(15);
        b.setLetterSpacing(0.02f);
        b.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        b.setStateListAnimator(null);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setPadding(dp(22), 0, dp(22), 0);
        b.setGravity(Gravity.CENTER);
        GradientDrawable bg = roundBg(fill, 26f, stroke == 0 ? 0f : 1.2f, stroke);
        b.setBackground(new RippleDrawable(ColorStateList.valueOf(ripple), bg, null));
        b.setTextColor(textColor);
        return b;
    }

    private void setButtonStyle(Button b, int style) {
        int fill, stroke = 0, textColor, ripple;
        if (style == BTN_FILLED) {
            fill = cPrimary;
            textColor = cOnPrimary;
            ripple = alpha(cOnPrimary, 0.20f);
        } else if (style == BTN_TONAL) {
            fill = cSecondaryContainer;
            textColor = cOnSecondaryContainer;
            ripple = alpha(cOnSecondaryContainer, 0.20f);
        } else {
            fill = Color.TRANSPARENT;
            stroke = cOutline;
            textColor = cPrimary;
            ripple = alpha(cPrimary, 0.18f);
        }
        GradientDrawable bg = roundBg(fill, 26f, stroke == 0 ? 0f : 1.2f, stroke);
        b.setBackground(new RippleDrawable(ColorStateList.valueOf(ripple), bg, null));
        b.setTextColor(textColor);
    }

    private TextView label(String text, float sizeSp, int color, boolean medium) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(sizeSp);
        t.setTextColor(color);
        t.setTypeface(Typeface.create("sans-serif", medium ? Typeface.BOLD : Typeface.NORMAL));
        return t;
    }

    private TextView sectionTitle(String text) {
        TextView t = label(text, 12, cPrimary, true);
        t.setLetterSpacing(0.12f);
        t.setPadding(dp(2), 0, 0, dp(12));
        return t;
    }

    private TextView pill(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(12.5f);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        t.setLetterSpacing(0.02f);
        t.setPadding(dp(13), dp(6), dp(13), dp(6));
        t.setGravity(Gravity.CENTER);
        return t;
    }

    private void stylePill(TextView t, int fill, int fg) {
        t.setBackground(roundBg(fill, 100f, 0f, 0));
        t.setTextColor(fg);
    }

    private void stylePillPositive(TextView t) {
        stylePill(t, cPrimaryContainer, cOnPrimaryContainer);
    }

    private void stylePillWarn(TextView t) {
        stylePill(t, cTertiaryContainer, cOnTertiaryContainer);
    }

    private void stylePillNeutral(TextView t) {
        stylePill(t, cSurfaceHighest, cOnSurfaceVariant);
    }

    private LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(20), dp(18), dp(20), dp(18));
        c.setBackground(roundBg(cSurfaceContainer, 28f, 0f, 0));
        return c;
    }

    private View divider() {
        View v = new View(this);
        v.setBackgroundColor(alpha(cOutlineVariant, 0.55f));
        return v;
    }

    private LinearLayout statusRow(String name, TextView value) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView tv = label(name, 15, cOnSurface, false);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        row.addView(tv, tp);
        row.addView(value);
        return row;
    }

    private LinearLayout stepRow(String num, String title, String body) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dp(9), 0, dp(9));

        TextView badge = new TextView(this);
        badge.setText(num);
        badge.setTextSize(13);
        badge.setTextColor(cOnPrimaryContainer);
        badge.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        badge.setGravity(Gravity.CENTER);
        badge.setBackground(roundBg(cPrimaryContainer, 50f, 0f, 0));
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(dp(30), dp(30));
        bp.topMargin = dp(1);
        row.addView(badge, bp);

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        cp.leftMargin = dp(14);
        TextView t = label(title, 15, cOnSurface, true);
        col.addView(t);
        TextView d = label(body, 13, cOnSurfaceVariant, false);
        d.setLineSpacing(dp(2), 1f);
        d.setPadding(0, dp(3), 0, 0);
        col.addView(d);
        row.addView(col, cp);
        return row;
    }

    private Switch m3Switch() {
        Switch sw = new Switch(this);
        sw.setShowText(false);
        sw.setButtonTintList(null);
        int[][] states = new int[][]{
                new int[]{android.R.attr.state_checked},
                new int[]{}
        };
        sw.setThumbTintList(new ColorStateList(states, new int[]{cOnPrimary, cOutline}));
        sw.setTrackTintList(new ColorStateList(states, new int[]{cPrimary, cSurfaceHighest}));
        return sw;
    }

    // ---------- activity ----------

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        resolvePalette();
        prefs = getSharedPreferences(FloatingService.PREFS, MODE_PRIVATE);

        Window w = getWindow();
        w.setStatusBarColor(cSurface);
        w.setNavigationBarColor(cSurface);
        w.getDecorView().setSystemUiVisibility(0);

        final ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(cSurface);
        scroll.setClipToPadding(false);
        scroll.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets in) {
                int top, bottom;
                if (Build.VERSION.SDK_INT >= 30) {
                    Insets bars = in.getInsets(WindowInsets.Type.systemBars());
                    top = bars.top;
                    bottom = bars.bottom;
                } else {
                    top = in.getSystemWindowInsetTop();
                    bottom = in.getSystemWindowInsetBottom();
                }
                v.setPadding(0, top, 0, bottom);
                return in;
            }
        });

        int hp = dp(16);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(hp, dp(24), hp, dp(28));
        scroll.addView(root, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));

        // --- header ---
        BubbleView logo = new BubbleView(this);
        LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams(dp(76), dp(76));
        logoLp.gravity = Gravity.CENTER_HORIZONTAL;
        root.addView(logo, logoLp);

        TextView title = label("Nút nổi Circlet", 26, cOnSurface, true);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(14), 0, 0);
        root.addView(title);

        TextView sub = label("Chạm nút là dịch màn hình ngay qua Circle to Search", 14, cOnSurfaceVariant, false);
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, dp(6), 0, 0);
        root.addView(sub);

        // --- status card ---
        LinearLayout statusCard = card();
        root.addView(statusCard, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, 0, dp(22), 0, 0));
        statusCard.addView(sectionTitle("TRẠNG THÁI"));

        permPill = pill("Chưa cấp");
        statusCard.addView(statusRow("Hiển thị trên ứng dụng khác", permPill));

        statusCard.addView(divider(), lp(LinearLayout.LayoutParams.MATCH_PARENT, dp(1),
                0, dp(12), 0, dp(12)));

        statePill = pill("Đang tắt");
        statusCard.addView(statusRow("Nút nổi trên màn hình", statePill));

        statusCard.addView(divider(), lp(LinearLayout.LayoutParams.MATCH_PARENT, dp(1),
                0, dp(12), 0, dp(12)));

        tapModePill = pill("Dịch ngay");
        statusCard.addView(statusRow("Chạm nút nổi", tapModePill));

        // --- primary toggle ---
        toggleBtn = makeButton("Bật nút nổi", BTN_FILLED);
        toggleBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onToggle();
            }
        });
        root.addView(toggleBtn, lp(LinearLayout.LayoutParams.MATCH_PARENT, dp(54),
                0, dp(18), 0, 0));

        // --- Circlet card ---
        LinearLayout circletCard = card();
        root.addView(circletCard, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, 0, dp(14), 0, 0));
        circletCard.addView(sectionTitle("CIRCLET"));

        circletPill = pill("Chưa cài");
        circletCard.addView(statusRow("Ứng dụng Circlet", circletPill));

        circletActions = new LinearLayout(this);
        circletActions.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams calp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        calp.topMargin = dp(14);
        circletCard.addView(circletActions, calp);

        TextView note = label("Nút nổi gọi Circlet để mở Circle to Search. "
                + "Nếu chưa cài, tải bản chính thức từ GitHub của tác giả.", 13, cOnSurfaceVariant, false);
        note.setLineSpacing(dp(2), 1f);
        note.setPadding(0, dp(12), 0, 0);
        circletCard.addView(note);

        // --- screen translate card ---
        LinearLayout transCard = card();
        root.addView(transCard, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, 0, dp(14), 0, 0));
        transCard.addView(sectionTitle("DỊCH MÀN HÌNH"));

        transPill = pill("Chưa bật");
        transCard.addView(statusRow("Quyền Trợ năng", transPill));

        transCard.addView(divider(), lp(LinearLayout.LayoutParams.MATCH_PARENT, dp(1),
                0, dp(12), 0, dp(6)));

        tapTranslateSwitch = m3Switch();
        tapTranslateSwitch.setChecked(prefs.getBoolean(FloatingService.KEY_TAP_TRANSLATE, true));
        attachSwitchListener();

        LinearLayout switchContainer = new LinearLayout(this);
        switchContainer.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams tsw = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        switchContainer.addView(switchRow("Dịch ngay khi chạm nút nổi",
                "Tắt: chạm nút nổi chỉ mở Circle to Search", tapTranslateSwitch), tsw);
        transCard.addView(switchContainer);

        transBtn = makeButton("Dịch màn hình ngay", BTN_TONAL);
        transBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onTranslate();
            }
        });
        transCard.addView(transBtn, lp(LinearLayout.LayoutParams.MATCH_PARENT, dp(50),
                0, dp(14), 0, 0));

        TextView transNote = label("App mở Circle to Search qua Circlet rồi tự bấm nút \"Dịch\". "
                + "Cần bật \"Dịch màn hình · Nút nổi Circlet\" trong Cài đặt → Trợ năng.", 13, cOnSurfaceVariant, false);
        transNote.setLineSpacing(dp(2), 1f);
        transNote.setPadding(0, dp(12), 0, 0);
        transCard.addView(transNote);

        // --- guide card ---
        LinearLayout guideCard = card();
        root.addView(guideCard, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, 0, dp(14), 0, 0));
        guideCard.addView(sectionTitle("CÁCH DÙNG"));
        guideCard.addView(stepRow("1", "Bật nút nổi",
                "Bấm \"Bật nút nổi\" và cấp quyền \"Hiển thị trên ứng dụng khác\" khi được hỏi."));
        guideCard.addView(stepRow("2", "Kéo đến vị trí bạn thích",
                "Giữ và kéo nút tròn 4 màu đến chỗ muốn đặt; thả gần mép trái hoặc phải để bám cạnh. Vị trí được ghi nhớ."));
        guideCard.addView(stepRow("3", "Chạm để dịch màn hình ngay",
                "Khi đã bật quyền Trợ năng: chạm nút nổi là Circle to Search mở ra và tự bấm nút \"Dịch\". "
                        + "Nút tự bật lại sau khi khởi động lại máy; tắt bằng nút ở thông báo hoặc nút phía trên."));
        guideCard.addView(stepRow("4", "Chưa bật quyền Trợ năng?",
                "Chạm nút nổi vẫn mở Circle to Search như bình thường. Bấm \"Dịch màn hình ngay\" để xem "
                        + "hướng dẫn bật quyền Trợ năng và dùng nút \"Dịch\" trên màn hình."));

        // --- footer ---
        TextView footer = label("Không cần root · Không quyền Internet · Không thu thập dữ liệu",
                12, cOnSurfaceVariant, false);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(22), 0, dp(4));
        root.addView(footer);

        setContentView(scroll);
    }

    private LinearLayout switchRow(String title, String subtitle, Switch sw) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(12), 0, dp(8));

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        TextView t = label(title, 16, cOnSurface, true);
        col.addView(t);
        TextView d = label(subtitle, 13, cOnSurfaceVariant, false);
        d.setPadding(0, dp(3), dp(10), 0);
        col.addView(d);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        row.addView(col, cp);
        row.addView(sw);
        return row;
    }

    private boolean canOverlay() {
        return Settings.canDrawOverlays(this);
    }

    private void onToggle() {
        boolean can = canOverlay();
        if ((prefs.getBoolean(FloatingService.KEY_ENABLED, false) && can)
                || FloatingService.running) {
            prefs.edit().putBoolean(FloatingService.KEY_ENABLED, false).apply();
            try {
                startService(new Intent(this, FloatingService.class)
                        .setAction(FloatingService.ACTION_HIDE));
            } catch (Exception ignored) {
            }
            refresh();
            return;
        }
        prefs.edit().putBoolean(FloatingService.KEY_ENABLED, true).apply();
        if (!can) {
            Toast.makeText(this,
                    "Hãy bật \"Hiển thị trên ứng dụng khác\" cho Nút nổi Circlet",
                    Toast.LENGTH_LONG).show();
            openOverlaySettings();
            return;
        }
        requestNotificationPermission();
        startBubble();
        refresh();
    }

    private void startBubble() {
        try {
            Intent i = new Intent(this, FloatingService.class)
                    .setAction(FloatingService.ACTION_SHOW);
            startForegroundService(i);
        } catch (Exception e) {
            Toast.makeText(this, "Không bật được nút nổi: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            try {
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
            } catch (Exception ignored) {
            }
        }
    }

    private void openOverlaySettings() {
        Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName()));
        try {
            startActivity(i);
        } catch (Exception e) {
            try {
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION));
            } catch (Exception ignored) {
            }
        }
    }

    private void openCircletPage() {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(CIRCLET_URL))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Exception e) {
            Toast.makeText(this, CIRCLET_URL, Toast.LENGTH_LONG).show();
        }
    }

    private String circletVersion() {
        try {
            PackageInfo pi = getPackageManager().getPackageInfo(CIRCLET_PKG, 0);
            return pi.versionName;
        } catch (Exception e) {
            return null;
        }
    }

    private void launchCirclet() {
        if (!ScreenTranslator.launchCirclet(this)) {
            Toast.makeText(this, "Chưa tìm thấy Circlet trên máy", Toast.LENGTH_SHORT).show();
        }
    }

    private void onTranslate() {
        if (ScreenTranslator.isAccessibilityEnabled(this)) {
            ScreenTranslator.translateNow(this);
            return;
        }
        new android.app.AlertDialog.Builder(this)
                .setTitle("Bật quyền Trợ năng")
                .setMessage("1. Bấm \"Cài đặt ứng dụng\" → chọn ⋮ (3 chấm) → "
                        + "\"Cho phép cài đặt bị hạn chế\" (nếu có).\n"
                        + "2. Bấm \"Trợ năng\" → Ứng dụng đã tải xuống → bật "
                        + "\"Dịch màn hình · Nút nổi Circlet\".")
                .setPositiveButton("Cài đặt ứng dụng", new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface d, int w) {
                        openAppDetails();
                    }
                })
                .setNeutralButton("Trợ năng", new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface d, int w) {
                        ScreenTranslator.openAccessibilitySettings(MainActivity.this);
                    }
                })
                .setNegativeButton("Đóng", null)
                .show();
    }

    private void openAppDetails() {
        try {
            startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:" + getPackageName())));
        } catch (Exception e) {
            Toast.makeText(this, "Mở Cài đặt → Ứng dụng → Nút nổi Circlet",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void refreshCirclet() {
        String version = circletVersion();
        boolean installed = version != null;
        if (installed) {
            circletPill.setText("Đã cài · v" + version);
            stylePillPositive(circletPill);
        } else {
            circletPill.setText("Chưa cài");
            stylePillWarn(circletPill);
        }
        circletActions.removeAllViews();
        if (installed) {
            Button open = makeButton("Mở Circle to Search ngay", BTN_TONAL);
            open.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    launchCirclet();
                }
            });
            circletActions.addView(open, lp(LinearLayout.LayoutParams.MATCH_PARENT, dp(50), 0, 0, 0, 0));

            Button dl = makeButton("Tải Circlet từ GitHub", BTN_OUTLINED);
            dl.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openCircletPage();
                }
            });
            circletActions.addView(dl, lp(LinearLayout.LayoutParams.MATCH_PARENT, dp(46),
                    0, dp(10), 0, 0));
        } else {
            Button dl = makeButton("Tải Circlet từ GitHub", BTN_FILLED);
            dl.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openCircletPage();
                }
            });
            circletActions.addView(dl, lp(LinearLayout.LayoutParams.MATCH_PARENT, dp(50), 0, 0, 0, 0));
        }
    }

    private void attachSwitchListener() {
        if (tapTranslateSwitch == null) return;
        tapTranslateSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                prefs.edit().putBoolean(FloatingService.KEY_TAP_TRANSLATE, isChecked).apply();
                if (FloatingService.running) {
                    try {
                        startService(new Intent(MainActivity.this, FloatingService.class)
                                .setAction(FloatingService.ACTION_SHOW));
                    } catch (Exception ignored) {
                    }
                }
                refresh();
                Toast.makeText(MainActivity.this,
                        isChecked ? "Chạm nút nổi: dịch màn hình ngay"
                                : "Chạm nút nổi: chỉ mở Circle to Search",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void refreshTranslate() {
        if (ScreenTranslator.isAccessibilityEnabled(this)) {
            transPill.setText("Đã bật");
            stylePillPositive(transPill);
        } else {
            transPill.setText("Chưa bật");
            stylePillWarn(transPill);
        }
        boolean tapTranslate = prefs.getBoolean(FloatingService.KEY_TAP_TRANSLATE, true);
        if (tapTranslateSwitch != null && tapTranslateSwitch.isChecked() != tapTranslate) {
            tapTranslateSwitch.setOnCheckedChangeListener(null);
            tapTranslateSwitch.setChecked(tapTranslate);
            attachSwitchListener();
        }
    }

    private void refresh() {
        boolean can = canOverlay();
        boolean on = prefs.getBoolean(FloatingService.KEY_ENABLED, false) && can;

        if (can) {
            permPill.setText("Đã cấp");
            stylePillPositive(permPill);
        } else {
            permPill.setText("Chưa cấp");
            stylePillWarn(permPill);
        }

        if (on) {
            statePill.setText("Đang bật");
            stylePillPositive(statePill);
            toggleBtn.setText("Tắt nút nổi");
            setButtonStyle(toggleBtn, BTN_TONAL);
        } else {
            statePill.setText("Đang tắt");
            stylePillNeutral(statePill);
            toggleBtn.setText("Bật nút nổi");
            setButtonStyle(toggleBtn, BTN_FILLED);
        }

        boolean tapTranslate = prefs.getBoolean(FloatingService.KEY_TAP_TRANSLATE, true);
        boolean acc = ScreenTranslator.isAccessibilityEnabled(this);
        if (tapTranslate && acc) {
            tapModePill.setText("Dịch ngay");
            stylePillPositive(tapModePill);
        } else if (tapTranslate) {
            tapModePill.setText("Dịch ngay · cần Trợ năng");
            stylePillWarn(tapModePill);
        } else {
            tapModePill.setText("Mở Circle to Search");
            stylePillNeutral(tapModePill);
        }

        refreshCirclet();
        refreshTranslate();
    }

    @Override
    protected void onResume() {
        super.onResume();
        boolean can = canOverlay();
        if (can && prefs.getBoolean(FloatingService.KEY_ENABLED, false)
                && !FloatingService.running) {
            startBubble();
        }
        if (!can && FloatingService.running) {
            prefs.edit().putBoolean(FloatingService.KEY_ENABLED, false).apply();
            try {
                startService(new Intent(this, FloatingService.class)
                        .setAction(FloatingService.ACTION_HIDE));
            } catch (Exception ignored) {
            }
        }
        refresh();
    }
}
