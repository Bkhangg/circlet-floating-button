package com.bkggds.circlefloat;

import android.Manifest;
import android.app.Activity;
import android.content.ComponentName;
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
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Control screen for the floating Circlet button: a polished dark card layout with
 * status pills, the on/off button, a quick launch button and a short how-to guide.
 */
public class MainActivity extends Activity {
    private static final String CIRCLET_PKG = "io.github.ankitchanki.circlet";
    private static final String CIRCLET_MAIN =
            "io.github.ankitchanki.circlet.ui.activity.MainActivity";
    private static final String CIRCLET_URL = "https://github.com/ankitchanki/CTS/releases/latest";

    private static final int BG_TOP = 0xFF081020;
    private static final int BG_MID = 0xFF0E1B33;
    private static final int BG_BOTTOM = 0xFF0A1226;
    private static final int TEXT = 0xFFF1F3F4;
    private static final int MUTED = 0xFF9AA0A6;
    private static final int BLUE = 0xFF4285F4;
    private static final int GREEN = 0xFF34A853;
    private static final int YELLOW = 0xFFFBBC05;
    private static final int RED = 0xFFEA4335;

    private SharedPreferences prefs;
    private TextView permPill, statePill, circletPill, transPill;
    private Button toggleBtn, transBtn;
    private LinearLayout circletActions;

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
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

    private LinearLayout.LayoutParams lp(int w, int h, int left, int top, int right, int bottom) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h);
        p.setMargins(left, top, right, bottom);
        return p;
    }

    private void styleButton(Button b, int fill, int strokeColor, int textColor, int rippleColor) {
        GradientDrawable bg = roundBg(fill, 28f, strokeColor == 0 ? 0f : 1.5f, strokeColor);
        b.setBackground(new RippleDrawable(ColorStateList.valueOf(rippleColor), bg, null));
        b.setTextColor(textColor);
    }

    private Button makeButton(String text, int fill, int strokeColor, int textColor, int rippleColor) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(16);
        b.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        b.setStateListAnimator(null);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setPadding(dp(20), 0, dp(20), 0);
        b.setGravity(Gravity.CENTER);
        styleButton(b, fill, strokeColor, textColor, rippleColor);
        return b;
    }

    private TextView label(String text, float sizeSp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(sizeSp);
        t.setTextColor(color);
        t.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        return t;
    }

    private TextView sectionTitle(String text) {
        TextView t = label(text, 12, MUTED, true);
        t.setLetterSpacing(0.1f);
        t.setPadding(dp(4), 0, 0, dp(10));
        return t;
    }

    private TextView pill(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(13);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        t.setPadding(dp(12), dp(5), dp(12), dp(5));
        t.setGravity(Gravity.CENTER);
        return t;
    }

    private void stylePill(TextView t, int fill, int fg) {
        t.setBackground(roundBg(fill, 20f, 0f, 0));
        t.setTextColor(fg);
    }

    private LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(18), dp(16), dp(18), dp(16));
        c.setBackground(roundBg(0x12FFFFFF, 24f, 1f, 0x1FFFFFFF));
        return c;
    }

    private View divider() {
        View v = new View(this);
        v.setBackgroundColor(0x1FFFFFFF);
        return v;
    }

    private LinearLayout statusRow(String name, TextView value) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView tv = label(name, 15, TEXT, false);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        row.addView(tv, tp);
        row.addView(value);
        return row;
    }

    private LinearLayout stepRow(String num, String title, String body) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dp(8), 0, dp(8));

        TextView badge = new TextView(this);
        badge.setText(num);
        badge.setTextSize(14);
        badge.setTextColor(Color.WHITE);
        badge.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        badge.setGravity(Gravity.CENTER);
        badge.setBackground(roundBg(0x334285F4, 16f, 0f, 0));
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(dp(30), dp(30));
        bp.topMargin = dp(1);
        row.addView(badge, bp);

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        cp.leftMargin = dp(12);
        TextView t = label(title, 15, TEXT, true);
        col.addView(t);
        TextView d = label(body, 13, MUTED, false);
        d.setLineSpacing(dp(2), 1f);
        d.setPadding(0, dp(2), 0, 0);
        col.addView(d);
        row.addView(col, cp);
        return row;
    }

    // ---------- activity ----------

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        prefs = getSharedPreferences(FloatingService.PREFS, MODE_PRIVATE);

        Window w = getWindow();
        w.setStatusBarColor(BG_TOP);
        w.setNavigationBarColor(BG_BOTTOM);
        // light icons on the dark background
        w.getDecorView().setSystemUiVisibility(0);

        final ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        GradientDrawable page = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{BG_TOP, BG_MID, BG_BOTTOM});
        page.setShape(GradientDrawable.RECTANGLE);
        scroll.setBackground(page);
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

        int hp = dp(20);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(hp, dp(24), hp, dp(24));
        scroll.addView(root, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));

        // --- header with logo ---
        BubbleView logo = new BubbleView(this);
        LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams(dp(86), dp(86));
        logoLp.gravity = Gravity.CENTER_HORIZONTAL;
        root.addView(logo, logoLp);

        TextView title = label("Nút nổi Circlet", 26, TEXT, true);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(14), 0, 0);
        root.addView(title);

        TextView sub = label("Chạm nút là dịch màn hình ngay qua Circle to Search", 14, MUTED, false);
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

        LinearLayout.LayoutParams dlp = lp(LinearLayout.LayoutParams.MATCH_PARENT, dp(1),
                0, dp(12), 0, dp(12));
        statusCard.addView(divider(), dlp);

        statePill = pill("Đang tắt");
        statusCard.addView(statusRow("Nút nổi trên màn hình", statePill));

        // --- primary toggle ---
        toggleBtn = makeButton("Bật nút nổi", BLUE, 0, Color.WHITE, 0x40FFFFFF);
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
                LinearLayout.LayoutParams.WRAP_CONTENT, 0, dp(16), 0, 0));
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
                + "Nếu chưa cài, tải bản chính thức từ GitHub của tác giả.", 13, MUTED, false);
        note.setLineSpacing(dp(2), 1f);
        note.setPadding(0, dp(12), 0, 0);
        circletCard.addView(note);

        // --- screen translate card ---
        LinearLayout transCard = card();
        root.addView(transCard, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, 0, dp(16), 0, 0));
        transCard.addView(sectionTitle("DỊCH MÀN HÌNH"));

        transPill = pill("Chưa bật");
        transCard.addView(statusRow("Quyền Trợ năng", transPill));

        transBtn = makeButton("Dịch màn hình ngay", 0x2634A853, 0, 0xFF81C995, 0x2634A853);
        transBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onTranslate();
            }
        });
        transCard.addView(transBtn, lp(LinearLayout.LayoutParams.MATCH_PARENT, dp(50),
                0, dp(14), 0, 0));

        TextView transNote = label("Chạm nút nổi hoặc bấm nút trên: app mở Circle to Search qua Circlet "
                + "rồi tự bấm nút \"Dịch\". Cần bật \"Dịch màn hình · Nút nổi Circlet\" trong "
                + "Cài đặt → Trợ năng; nếu chưa bật, chạm nút chỉ mở Circle to Search như bình thường.", 13, MUTED, false);
        transNote.setLineSpacing(dp(2), 1f);
        transNote.setPadding(0, dp(12), 0, 0);
        transCard.addView(transNote);

        // --- guide card ---
        LinearLayout guideCard = card();
        root.addView(guideCard, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, 0, dp(16), 0, 0));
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
                12, 0xFF7C8794, false);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(22), 0, dp(4));
        root.addView(footer);

        setContentView(scroll);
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

    private void refreshTranslate() {
        if (ScreenTranslator.isAccessibilityEnabled(this)) {
            transPill.setText("Đã bật");
            stylePill(transPill, 0x2634A853, 0xFF81C995);
            transBtn.setEnabled(true);
            transBtn.setAlpha(1f);
        } else {
            transPill.setText("Chưa bật");
            stylePill(transPill, 0x26FBBC05, 0xFFFDD663);
            transBtn.setEnabled(true);
            transBtn.setAlpha(1f);
        }
    }

    private void refreshCirclet() {
        String version = circletVersion();
        boolean installed = version != null;
        if (installed) {
            circletPill.setText("Đã cài · v" + version);
            stylePill(circletPill, 0x2634A853, 0xFF81C995);
        } else {
            circletPill.setText("Chưa cài");
            stylePill(circletPill, 0x26FBBC05, 0xFFFDD663);
        }
        circletActions.removeAllViews();
        if (installed) {
            Button open = makeButton("Mở Circle to Search ngay", 0x334285F4, 0, 0xFF8AB4F8, 0x334285F4);
            open.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    launchCirclet();
                }
            });
            circletActions.addView(open, lp(LinearLayout.LayoutParams.MATCH_PARENT, dp(50), 0, 0, 0, 0));

            Button dl = makeButton("Tải Circlet từ GitHub", 0, 0x33FFFFFF, TEXT, 0x22FFFFFF);
            dl.setTextSize(14);
            dl.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openCircletPage();
                }
            });
            circletActions.addView(dl, lp(LinearLayout.LayoutParams.MATCH_PARENT, dp(46),
                    0, dp(10), 0, 0));
        } else {
            Button dl = makeButton("Tải Circlet từ GitHub", BLUE, 0, Color.WHITE, 0x40FFFFFF);
            dl.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openCircletPage();
                }
            });
            circletActions.addView(dl, lp(LinearLayout.LayoutParams.MATCH_PARENT, dp(50), 0, 0, 0, 0));
        }
    }

    private void refresh() {
        boolean can = canOverlay();
        boolean on = prefs.getBoolean(FloatingService.KEY_ENABLED, false) && can;

        if (can) {
            permPill.setText("Đã cấp");
            stylePill(permPill, 0x2634A853, 0xFF81C995);
        } else {
            permPill.setText("Chưa cấp");
            stylePill(permPill, 0x26FBBC05, 0xFFFDD663);
        }

        if (on) {
            statePill.setText("Đang bật");
            stylePill(statePill, 0x2634A853, 0xFF81C995);
            toggleBtn.setText("Tắt nút nổi");
            styleButton(toggleBtn, 0x14FFFFFF, 0x40FFFFFF, TEXT, 0x26FFFFFF);
        } else {
            statePill.setText("Đang tắt");
            stylePill(statePill, 0x1FFFFFFF, 0xFFBDC1C6);
            toggleBtn.setText("Bật nút nổi");
            styleButton(toggleBtn, BLUE, 0, Color.WHITE, 0x40FFFFFF);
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
