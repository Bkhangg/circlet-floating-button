package com.bkggds.circlefloat;

import android.Manifest;
import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.animation.AccelerateInterpolator;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

/**
 * Control screen styled with Material 3 (Material You): tonal surfaces,
 * dynamic colour on Android 12+, a navigation sidebar that holds settings,
 * the guide, privacy and about pages, plus the "translate on tap" switch.
 * Supports English and Vietnamese with an in-app language selector.
 */
public class MainActivity extends Activity {
    private static final String PROJECT_URL = "https://github.com/Bkhangg/circlet-floating-button";
    private static final String RELEASES_URL = PROJECT_URL + "/releases/latest";
    private static final String STATE_PAGE = "current_page";
    private static final String STATE_HISTORY = "page_history";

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
    private TextView permPill, statePill, assistantPill, transPill;
    private TextView stateSubtitle, tapModeSubtitle, readingSubtitle;
    private Button transBtn;
    private LinearLayout circletActions;
    private IosSwitch tapTranslateSwitch, iosToggle, readingSwitch;

    private FrameLayout rootFrame;
    private View scrim;
    private LinearLayout drawer;
    private LinearLayout pageContainer;
    private ScrollView scroll;
    private LinearLayout topBar;
    private TextView topTitle;
    private TextView navOverview, navSettings, navGuide, navPrivacy, navAbout;
    private LinearLayout[] langRows = new LinearLayout[3];
    private TextView[] langPills = new TextView[3];
    private LinearLayout[] themeRows = new LinearLayout[3];
    private TextView[] themePills = new TextView[3];
    private final ArrayList<Integer> pageHistory = new ArrayList<Integer>();
    private TextView buildFooter;
    private FrameLayout.LayoutParams footerLp;
    private boolean drawerOpen;
    private int currentPage = 0;

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleHelper.wrap(newBase));
    }

    // ---------- Material 3 palette ----------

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

    private void resolvePalette(boolean dark) {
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
            if (dark) {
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
                cSurface = pick(n1, 0.985f);
                cSurfaceLow = pick(n1, 0.975f);
                cSurfaceContainer = pick(n1, 0.955f);
                cSurfaceHigh = pick(n1, 0.930f);
                cSurfaceHighest = pick(n1, 0.900f);
                cOnSurface = pick(n1, 0.10f);
                cOnSurfaceVariant = pick(n1, 0.30f);
                cOutline = pick(n1, 0.45f);
                cOutlineVariant = pick(n1, 0.80f);

                cPrimary = pick(a1, 0.35f);
                cOnPrimary = pick(a1, 0.99f);
                cPrimaryContainer = pick(a1, 0.90f);
                cOnPrimaryContainer = pick(a1, 0.20f);

                cSecondaryContainer = pick(a2, 0.90f);
                cOnSecondaryContainer = pick(a2, 0.20f);

                cTertiaryContainer = pick(a3, 0.90f);
                cOnTertiaryContainer = pick(a3, 0.20f);
            }
        } else if (dark) {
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
        } else {
            // Material 3 baseline light scheme (purple)
            cSurface = 0xFFFEF7FF;
            cSurfaceLow = 0xFFF7F2FA;
            cSurfaceContainer = 0xFFF3EDF7;
            cSurfaceHigh = 0xFFECE6F0;
            cSurfaceHighest = 0xFFE6E0E9;
            cOnSurface = 0xFF1D1B20;
            cOnSurfaceVariant = 0xFF49454F;
            cOutline = 0xFF79747E;
            cOutlineVariant = 0xFFCAC4D0;

            cPrimary = 0xFF6750A4;
            cOnPrimary = 0xFFFFFFFF;
            cPrimaryContainer = 0xFFEADDFF;
            cOnPrimaryContainer = 0xFF21005D;

            cSecondaryContainer = 0xFFE8DEF8;
            cOnSecondaryContainer = 0xFF1D192B;

            cTertiaryContainer = 0xFFFFD8E4;
            cOnTertiaryContainer = 0xFF31111D;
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

    private TextView label(CharSequence text, float sizeSp, int color, boolean medium) {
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
        c.setPadding(dp(18), dp(16), dp(18), dp(18));
        c.setBackground(roundBg(cSurfaceContainer, 24f, 1f, alpha(cOutlineVariant, 0.28f)));
        return c;
    }

    private View divider() {
        View v = new View(this);
        v.setBackgroundColor(alpha(cOutlineVariant, 0.5f));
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

    private TextView bullet(String text) {
        TextView t = label("•  " + text, 13.5f, cOnSurfaceVariant, false);
        t.setLineSpacing(dp(2.5f), 1f);
        t.setPadding(0, dp(7), 0, dp(7));
        return t;
    }

    private LinearLayout noteCard(String title, String... paragraphs) {
        LinearLayout c = card();
        c.addView(sectionTitle(title));
        for (int i = 0; i < paragraphs.length; i++) {
            TextView t = label(paragraphs[i], 13.5f, cOnSurfaceVariant, false);
            t.setLineSpacing(dp(2.5f), 1f);
            t.setPadding(0, i == 0 ? 0 : dp(10), 0, 0);
            c.addView(t);
        }
        return c;
    }

    private LinearLayout infoRow(String title, String body) {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(0, dp(9), 0, dp(9));
        col.addView(label(title, 15, cOnSurface, true));
        TextView d = label(body, 13, cOnSurfaceVariant, false);
        d.setLineSpacing(dp(2), 1f);
        d.setPadding(0, dp(3), 0, 0);
        col.addView(d);
        return col;
    }

    private interface OnCheckedChangeListener {
        void onCheckedChanged(IosSwitch sw, boolean isChecked);
    }

    /** iOS-style switch: green track when on, grey when off, white sliding knob. */
    private class IosSwitch extends View {
        private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint knobPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final ArgbEvaluator evaluator = new ArgbEvaluator();
        private final int colorOn = 0xFF34C759;
        private final int colorOff;
        private boolean checked;
        private float fraction;
        private ValueAnimator animator;
        private OnCheckedChangeListener listener;

        IosSwitch() {
            super(MainActivity.this);
            colorOff = ThemeHelper.isDark(MainActivity.this) ? 0xFF39393D : 0xFFE9E9EA;
            setClickable(true);
            setFocusable(true);
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
            knobPaint.setColor(Color.WHITE);
            knobPaint.setShadowLayer(dp(1.5f), 0, dp(1), 0x40000000);
        }

        void setOnCheckedChangeListener(OnCheckedChangeListener l) {
            listener = l;
        }

        boolean isChecked() {
            return checked;
        }

        void setChecked(boolean value) {
            setChecked(value, false);
        }

        void setChecked(boolean value, boolean notify) {
            if (checked == value) {
                if (animator == null && fraction != (value ? 1f : 0f)) {
                    fraction = value ? 1f : 0f;
                    invalidate();
                }
                return;
            }
            checked = value;
            if (animator != null) animator.cancel();
            animator = ValueAnimator.ofFloat(fraction, value ? 1f : 0f);
            animator.setDuration(180);
            animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator a) {
                    fraction = (Float) a.getAnimatedValue();
                    invalidate();
                }
            });
            animator.start();
            if (notify && listener != null) listener.onCheckedChanged(this, value);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (!isEnabled()) return false;
            if (event.getActionMasked() == MotionEvent.ACTION_UP) {
                if (event.getX() >= 0 && event.getX() <= getWidth()
                        && event.getY() >= 0 && event.getY() <= getHeight()) {
                    setChecked(!checked, true);
                    performClick();
                }
            }
            return true;
        }

        @Override
        public boolean performClick() {
            super.performClick();
            return true;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float pad = dp(2f);
            float h = getHeight();
            float w = getWidth();
            float radius = (h - pad * 2) / 2f;
            trackPaint.setColor((Integer) evaluator.evaluate(fraction, colorOff, colorOn));
            canvas.drawRoundRect(pad, pad, w - pad, h - pad, radius, radius, trackPaint);
            float knobRadius = radius - dp(1.5f);
            float cx = pad + radius + fraction * (w - pad * 2 - radius * 2);
            canvas.drawCircle(cx, h / 2f, knobRadius, knobPaint);
        }
    }

    /** Simple three-line hamburger icon inside a tonal circular icon button. */
    private class MenuIconView extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        MenuIconView() {
            super(MainActivity.this);
            p.setColor(cOnSurface);
            p.setStrokeWidth(dp(2.2f));
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStyle(Paint.Style.STROKE);
            GradientDrawable circle = roundBg(cSurfaceHigh, 50f, 0f, 0);
            setBackground(new RippleDrawable(ColorStateList.valueOf(alpha(cOnSurface, 0.14f)),
                    circle, null));
            setClickable(true);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float half = dp(9f);
            float gap = dp(5.5f);
            canvas.drawLine(cx - half, cy - gap, cx + half, cy - gap, p);
            canvas.drawLine(cx - half, cy, cx + half, cy, p);
            canvas.drawLine(cx - half, cy + gap, cx + half, cy + gap, p);
        }
    }

    private TextView navItem(String text) {
        TextView t = label(text, 15, cOnSurfaceVariant, false);
        t.setPadding(dp(18), dp(14), dp(18), dp(14));
        t.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        return t;
    }

    private void styleNav(TextView t, boolean selected) {
        if (selected) {
            t.setBackground(roundBg(cSecondaryContainer, 100f, 0f, 0));
            t.setTextColor(cOnSecondaryContainer);
            t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        } else {
            t.setBackground(null);
            t.setTextColor(cOnSurfaceVariant);
            t.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        }
    }

    // ---------- activity ----------

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        boolean dark = ThemeHelper.isDark(this);
        resolvePalette(dark);
        prefs = getSharedPreferences(FloatingService.PREFS, MODE_PRIVATE);
        // Paint the window with our own surface colour before the first frame so
        // recreating (language/theme switch) never flashes black or bright white.
        try {
            getWindow().setBackgroundDrawable(new ColorDrawable(cSurface));
        } catch (Exception ignored) {
        }

        // Always draw edge-to-edge and handle the system bar insets ourselves, so the
        // app bar never sits underneath the status bar / clock.
        Window w = getWindow();
        if (Build.VERSION.SDK_INT >= 30) {
            w.setDecorFitsSystemWindows(false);
            try {
                WindowInsetsController ctrl = w.getInsetsController();
                if (ctrl != null) {
                    int barsMask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                            | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                    ctrl.setSystemBarsAppearance(dark ? 0 : barsMask, barsMask);
                }
            } catch (Exception ignored) {
            }
        } else {
            int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
            if (!dark) {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                        | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
            w.getDecorView().setSystemUiVisibility(flags);
        }
        w.setStatusBarColor(Color.TRANSPARENT);
        w.setNavigationBarColor(Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= 29) {
            w.setNavigationBarContrastEnforced(false);
        }

        rootFrame = new FrameLayout(this);
        rootFrame.setBackgroundColor(cSurface);

        LinearLayout base = new LinearLayout(this);
        base.setOrientation(LinearLayout.VERTICAL);

        // --- top app bar ---
        topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(dp(12), dp(8), dp(16), dp(8));

        MenuIconView menuBtn = new MenuIconView();
        menuBtn.setContentDescription(getString(R.string.menu_open));
        menuBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openDrawer();
            }
        });
        topBar.addView(menuBtn, new LinearLayout.LayoutParams(dp(44), dp(44)));

        topTitle = label(getString(R.string.page_overview), 22, cOnSurface, true);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        tlp.leftMargin = dp(12);
        topBar.addView(topTitle, tlp);

        BubbleView miniLogo = new BubbleView(this);
        topBar.addView(miniLogo, new LinearLayout.LayoutParams(dp(34), dp(34)));

        base.addView(topBar, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        // --- scrollable page area ---
        scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        scroll.setBackgroundColor(Color.TRANSPARENT);
        scroll.setPadding(0, dp(4), 0, dp(12));
        scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);

        pageContainer = new LinearLayout(this);
        pageContainer.setOrientation(LinearLayout.VERTICAL);
        pageContainer.setPadding(dp(16), dp(4), dp(16), dp(24));
        scroll.addView(pageContainer, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));
        base.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        rootFrame.addView(base, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        // --- small build credit in the bottom corner ---
        buildFooter = label(getString(R.string.build_by), 11, alpha(cOnSurfaceVariant, 0.75f), false);
        buildFooter.setGravity(Gravity.CENTER);
        buildFooter.setClickable(false);
        buildFooter.setFocusable(false);
        footerLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        footerLp.leftMargin = dp(16);
        footerLp.rightMargin = dp(16);
        footerLp.bottomMargin = dp(10);
        rootFrame.addView(buildFooter, footerLp);

        // --- scrim + navigation drawer ---
        scrim = new View(this);
        scrim.setBackgroundColor(0x99000000);
        scrim.setAlpha(0f);
        scrim.setVisibility(View.GONE);
        scrim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                closeDrawer();
            }
        });
        rootFrame.addView(scrim, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        drawer = buildDrawer();
        FrameLayout.LayoutParams dlp = new FrameLayout.LayoutParams(
                dp(312), FrameLayout.LayoutParams.MATCH_PARENT, Gravity.START | Gravity.TOP);
        dlp.topMargin = 0;
        rootFrame.addView(drawer, dlp);

        rootFrame.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets in) {
                int top, bottom, left, right;
                if (Build.VERSION.SDK_INT >= 30) {
                    Insets bars = in.getInsets(
                            WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                    top = bars.top;
                    bottom = bars.bottom;
                    left = bars.left;
                    right = bars.right;
                } else {
                    top = in.getSystemWindowInsetTop();
                    bottom = in.getSystemWindowInsetBottom();
                    left = in.getSystemWindowInsetLeft();
                    right = in.getSystemWindowInsetRight();
                }
                applyInsets(top, bottom, left, right);
                return in;
            }
        });

        setContentView(rootFrame);
        if (Build.VERSION.SDK_INT >= 33) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    OnBackInvokedDispatcher.PRIORITY_DEFAULT,
                    new OnBackInvokedCallback() {
                        @Override
                        public void onBackInvoked() {
                            handleBack();
                        }
                    });
        }
        if (saved != null) {
            ArrayList<Integer> history = saved.getIntegerArrayList(STATE_HISTORY);
            if (history != null) pageHistory.addAll(history);
        }
        int startPage = saved != null ? saved.getInt(STATE_PAGE, 0) : 0;
        if (startPage == 0) pageHistory.clear();
        selectPage(Math.max(0, Math.min(4, startPage)), false);
        rootFrame.requestApplyInsets();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_PAGE, currentPage);
        outState.putIntegerArrayList(STATE_HISTORY, new ArrayList<Integer>(pageHistory));
    }

    /** Place the app bar, page area and drawer clear of the status/navigation bars. */
    private void applyInsets(int top, int bottom, int left, int right) {
        if (topBar != null) {
            topBar.setPadding(dp(12) + left, dp(8) + top, dp(16) + right, dp(8));
        }
        if (scroll != null) {
            scroll.setPadding(left, dp(4), right, dp(12) + bottom + dp(22));
        }
        if (footerLp != null) {
            footerLp.leftMargin = dp(16) + left;
            footerLp.rightMargin = dp(16) + right;
            footerLp.bottomMargin = dp(10) + bottom;
        }
        if (drawer != null) {
            drawer.setPadding(dp(12) + left, dp(24) + top, dp(12) + right, dp(18) + bottom);
        }
    }

    private LinearLayout buildDrawer() {
        LinearLayout d = new LinearLayout(this);
        d.setOrientation(LinearLayout.VERTICAL);
        d.setPadding(dp(12), dp(24), dp(12), dp(18));
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setColor(cSurfaceLow);
        float r = dp(28);
        bg.setCornerRadii(new float[]{0, 0, r, r, r, r, 0, 0});
        d.setBackground(bg);
        d.setElevation(dp(3));
        d.setVisibility(View.GONE);
        d.setClickable(true);

        // header
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(10), 0, dp(10), 0);
        BubbleView logo = new BubbleView(this);
        header.addView(logo, new LinearLayout.LayoutParams(dp(52), dp(52)));
        LinearLayout hcol = new LinearLayout(this);
        hcol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        hlp.leftMargin = dp(14);
        hcol.addView(label(getString(R.string.app_name), 19, cOnSurface, true));
        TextView ver = label(getString(R.string.drawer_version_fmt, versionName()),
                12.5f, cOnSurfaceVariant, false);
        ver.setPadding(0, dp(2), 0, 0);
        hcol.addView(ver);
        header.addView(hcol, hlp);
        d.addView(header, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        d.addView(drawerLabel(getString(R.string.drawer_section_menu)), lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, dp(10), dp(22), 0, dp(6)));
        navOverview = navItem(getString(R.string.page_overview));
        navOverview.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectPageAndClose(0);
            }
        });
        d.addView(navOverview);
        d.addView(drawerGap(dp(4)));

        navSettings = navItem(getString(R.string.page_settings));
        navSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectPageAndClose(1);
            }
        });
        d.addView(navSettings);
        d.addView(drawerGap(dp(12)));

        d.addView(drawerLabel(getString(R.string.drawer_section_info)));
        navGuide = navItem(getString(R.string.page_guide));
        navGuide.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectPageAndClose(2);
            }
        });
        d.addView(navGuide);
        d.addView(drawerGap(dp(4)));

        navPrivacy = navItem(getString(R.string.page_privacy));
        navPrivacy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectPageAndClose(3);
            }
        });
        d.addView(navPrivacy);
        d.addView(drawerGap(dp(4)));

        navAbout = navItem(getString(R.string.page_about));
        navAbout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectPageAndClose(4);
            }
        });
        d.addView(navAbout);

        View spacer = new View(this);
        d.addView(spacer, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        TextView foot = label(getString(R.string.drawer_footer), 11.5f, cOnSurfaceVariant, false);
        foot.setGravity(Gravity.CENTER);
        foot.setLineSpacing(dp(2), 1f);
        d.addView(foot, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        return d;
    }

    private TextView drawerLabel(String text) {
        TextView t = label(text, 11.5f, cPrimary, true);
        t.setLetterSpacing(0.14f);
        t.setPadding(dp(18), 0, 0, 0);
        return t;
    }

    private View drawerGap(int h) {
        View v = new View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, h));
        return v;
    }

    private void openDrawer() {
        if (drawerOpen) return;
        drawerOpen = true;
        int w = dp(312);
        drawer.setVisibility(View.VISIBLE);
        drawer.setTranslationX(-w);
        drawer.animate().translationX(0f).setDuration(240)
                .setInterpolator(new DecelerateInterpolator()).start();
        scrim.setVisibility(View.VISIBLE);
        scrim.animate().alpha(1f).setDuration(240).start();
    }

    private void closeDrawer() {
        if (!drawerOpen) return;
        drawerOpen = false;
        scrim.animate().alpha(0f).setDuration(180).withEndAction(new Runnable() {
            @Override
            public void run() {
                if (!drawerOpen) scrim.setVisibility(View.GONE);
            }
        }).start();
        drawer.animate().translationX(-dp(312)).setDuration(200)
                .setInterpolator(new AccelerateInterpolator())
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        if (!drawerOpen) drawer.setVisibility(View.GONE);
                    }
                }).start();
    }

    private void selectPageAndClose(int page) {
        closeDrawer();
        if (page == 0) {
            // Overview is the root: Back from here leaves the app instead of
            // jumping back to a page visited earlier.
            pageHistory.clear();
        } else if (page != currentPage) {
            pageHistory.add(currentPage);
        }
        selectPage(page, true);
    }

    private void selectPage(int page, boolean animate) {
        currentPage = page;
        String[] titles = {
                getString(R.string.page_overview),
                getString(R.string.page_settings),
                getString(R.string.page_guide),
                getString(R.string.page_privacy),
                getString(R.string.page_about)
        };
        topTitle.setText(titles[Math.max(0, Math.min(titles.length - 1, page))]);
        styleNav(navOverview, page == 0);
        styleNav(navSettings, page == 1);
        styleNav(navGuide, page == 2);
        styleNav(navPrivacy, page == 3);
        styleNav(navAbout, page == 4);

        permPill = statePill = assistantPill = transPill = null;
        stateSubtitle = tapModeSubtitle = readingSubtitle = null;
        transBtn = null;
        circletActions = null;
        tapTranslateSwitch = null;
        iosToggle = null;
        readingSwitch = null;
        langRows[0] = langRows[1] = langRows[2] = null;
        langPills[0] = langPills[1] = langPills[2] = null;
        themeRows[0] = themeRows[1] = themeRows[2] = null;
        themePills[0] = themePills[1] = themePills[2] = null;

        pageContainer.removeAllViews();
        if (page == 0) buildOverview();
        else if (page == 1) buildSettings();
        else if (page == 2) buildGuide();
        else if (page == 3) buildPrivacy();
        else buildAbout();

        if (scroll != null) scroll.scrollTo(0, 0);
        refresh();
    }

    // ---------- pages ----------

    private void buildOverview() {
        // 1) Floating button: state + primary on/off action + overlay permission
        LinearLayout floatCard = card();
        pageContainer.addView(floatCard, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, 0, dp(4), 0, 0));
        floatCard.addView(sectionTitle(getString(R.string.overview_section_float)));

        LinearLayout headRow = new LinearLayout(this);
        headRow.setOrientation(LinearLayout.HORIZONTAL);
        headRow.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout headCol = new LinearLayout(this);
        headCol.setOrientation(LinearLayout.VERTICAL);
        headCol.addView(label(getString(R.string.overview_float_title), 16, cOnSurface, true));
        stateSubtitle = label(getString(R.string.tap_subtitle_state_translate), 13, cOnSurfaceVariant, false);
        stateSubtitle.setLineSpacing(dp(2), 1f);
        stateSubtitle.setPadding(0, dp(3), dp(10), 0);
        headCol.addView(stateSubtitle);
        headRow.addView(headCol, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        iosToggle = new IosSwitch();
        iosToggle.setContentDescription(getString(R.string.overview_float_title));
        iosToggle.setChecked(prefs.getBoolean(FloatingService.KEY_ENABLED, false) && canOverlay());
        iosToggle.setOnCheckedChangeListener(new OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(IosSwitch sw, boolean isChecked) {
                onToggle();
            }
        });
        LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(dp(52), dp(32));
        swLp.leftMargin = dp(12);
        headRow.addView(iosToggle, swLp);
        floatCard.addView(headRow);

        floatCard.addView(divider(), lp(LinearLayout.LayoutParams.MATCH_PARENT, dp(1),
                0, dp(16), 0, dp(12)));

        permPill = pill(getString(R.string.pill_not_granted));
        floatCard.addView(statusRow(getString(R.string.perm_overlay), permPill));

        // 2) Tap behaviour + translate
        LinearLayout tapCard = card();
        pageContainer.addView(tapCard, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, 0, dp(12), 0, 0));
        tapCard.addView(sectionTitle(getString(R.string.overview_section_tap)));

        LinearLayout swRow = new LinearLayout(this);
        swRow.setOrientation(LinearLayout.HORIZONTAL);
        swRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout swCol = new LinearLayout(this);
        swCol.setOrientation(LinearLayout.VERTICAL);
        swCol.addView(label(getString(R.string.tap_switch_title), 16, cOnSurface, true));
        tapModeSubtitle = label(getString(R.string.tap_sub_auto), 13, cOnSurfaceVariant, false);
        tapModeSubtitle.setLineSpacing(dp(2), 1f);
        tapModeSubtitle.setPadding(0, dp(3), dp(12), 0);
        swCol.addView(tapModeSubtitle);
        swRow.addView(swCol, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        tapTranslateSwitch = new IosSwitch();
        tapTranslateSwitch.setChecked(prefs.getBoolean(FloatingService.KEY_TAP_TRANSLATE, true));
        attachSwitchListener();
        LinearLayout.LayoutParams tswLp = new LinearLayout.LayoutParams(dp(52), dp(32));
        tswLp.leftMargin = dp(8);
        swRow.addView(tapTranslateSwitch, tswLp);
        tapCard.addView(swRow);

        tapCard.addView(divider(), lp(LinearLayout.LayoutParams.MATCH_PARENT, dp(1),
                0, dp(14), 0, dp(12)));

        transPill = pill(getString(R.string.pill_disabled));
        tapCard.addView(statusRow(getString(R.string.perm_accessibility), transPill));

        transBtn = makeButton(getString(R.string.btn_translate_now), BTN_TONAL);
        transBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onTranslate();
            }
        });
        tapCard.addView(transBtn, lp(LinearLayout.LayoutParams.MATCH_PARENT, dp(48),
                0, dp(14), 0, 0));

        // 2b) Reading mode for manga and web pages: auto-translate when scrolling stops
        LinearLayout readCard = card();
        pageContainer.addView(readCard, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, 0, dp(12), 0, 0));
        readCard.addView(sectionTitle(getString(R.string.overview_section_reading)));

        LinearLayout readRow = new LinearLayout(this);
        readRow.setOrientation(LinearLayout.HORIZONTAL);
        readRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout readCol = new LinearLayout(this);
        readCol.setOrientation(LinearLayout.VERTICAL);
        readCol.addView(label(getString(R.string.reading_switch_title), 16, cOnSurface, true));
        readingSubtitle = label(getString(R.string.reading_sub_off), 13, cOnSurfaceVariant, false);
        readingSubtitle.setLineSpacing(dp(2), 1f);
        readingSubtitle.setPadding(0, dp(3), dp(12), 0);
        readCol.addView(readingSubtitle);
        readRow.addView(readCol, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        readingSwitch = new IosSwitch();
        readingSwitch.setContentDescription(getString(R.string.reading_switch_title));
        readingSwitch.setChecked(prefs.getBoolean(ScreenTranslator.KEY_AUTO_PAGE, false));
        readingSwitch.setOnCheckedChangeListener(new OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(IosSwitch sw, boolean isChecked) {
                if (isChecked && !ScreenTranslator.isAccessibilityEnabled(MainActivity.this)) {
                    readingSwitch.setChecked(false);
                    showAccessibilityDialog();
                    return;
                }
                ScreenTranslator.setAutoPage(MainActivity.this, isChecked);
                refresh();
                Toast.makeText(MainActivity.this,
                        isChecked ? getString(R.string.toast_reading_on)
                                : getString(R.string.toast_reading_off),
                        Toast.LENGTH_SHORT).show();
            }
        });
        LinearLayout.LayoutParams rswLp = new LinearLayout.LayoutParams(dp(52), dp(32));
        rswLp.leftMargin = dp(8);
        readRow.addView(readingSwitch, rswLp);
        readCard.addView(readRow);

        TextView readHint = label(getString(R.string.reading_hint), 12, cOnSurfaceVariant, false);
        readHint.setLineSpacing(dp(2), 1f);
        readHint.setPadding(0, dp(12), 0, 0);
        readCard.addView(readHint);

        // 3) Circle to Search
        LinearLayout circletCard = card();
        pageContainer.addView(circletCard, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, 0, dp(12), 0, 0));
        circletCard.addView(sectionTitle(getString(R.string.overview_section_circle)));

        assistantPill = pill(getString(R.string.assistant_checking));
        circletCard.addView(statusRow(getString(R.string.assistant_row), assistantPill));

        circletActions = new LinearLayout(this);
        circletActions.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams calp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        calp.topMargin = dp(14);
        circletCard.addView(circletActions, calp);

        TextView hint = label(getString(R.string.overview_hint), 12, cOnSurfaceVariant, false);
        hint.setGravity(Gravity.CENTER);
        hint.setPadding(0, dp(16), 0, 0);
        pageContainer.addView(hint);
    }

    private LinearLayout makeLanguageRow(final String lang, String title, String subtitle) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(12), dp(14), dp(12));

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.addView(label(title, 15.5f, cOnSurface, true));
        TextView sub = label(subtitle, 12.5f, cOnSurfaceVariant, false);
        sub.setLineSpacing(dp(1.5f), 1f);
        sub.setPadding(0, dp(2), dp(10), 0);
        col.addView(sub);
        row.addView(col, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView pill = pill(getString(R.string.lang_selected));
        row.addView(pill);

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onLanguageSelected(lang);
            }
        });

        int idx = LocaleHelper.LANG_SYSTEM.equals(lang) ? 0
                : (LocaleHelper.LANG_VI.equals(lang) ? 1 : 2);
        langRows[idx] = row;
        langPills[idx] = pill;
        return row;
    }

    private void buildSettings() {
        LinearLayout langCard = card();
        pageContainer.addView(langCard, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, 0, dp(4), 0, 0));
        langCard.addView(sectionTitle(getString(R.string.settings_section_language)));

        langCard.addView(makeLanguageRow(LocaleHelper.LANG_SYSTEM,
                getString(R.string.lang_system_title), getString(R.string.lang_system_sub)));
        langCard.addView(divider(), lp(LinearLayout.LayoutParams.MATCH_PARENT, dp(1), 0, dp(4), 0, dp(4)));
        langCard.addView(makeLanguageRow(LocaleHelper.LANG_VI,
                getString(R.string.lang_vi_title), getString(R.string.lang_vi_sub)));
        langCard.addView(divider(), lp(LinearLayout.LayoutParams.MATCH_PARENT, dp(1), 0, dp(4), 0, dp(4)));
        langCard.addView(makeLanguageRow(LocaleHelper.LANG_EN,
                getString(R.string.lang_en_title), getString(R.string.lang_en_sub)));

        TextView note = label(getString(R.string.settings_lang_note), 13, cOnSurfaceVariant, false);
        note.setLineSpacing(dp(2.5f), 1f);
        note.setPadding(dp(6), dp(14), dp(6), 0);
        pageContainer.addView(note);

        LinearLayout themeCard = card();
        pageContainer.addView(themeCard, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, 0, dp(14), 0, 0));
        themeCard.addView(sectionTitle(getString(R.string.settings_section_theme)));

        themeCard.addView(makeThemeRow(ThemeHelper.THEME_SYSTEM,
                getString(R.string.theme_system_title), getString(R.string.theme_system_sub)));
        themeCard.addView(divider(), lp(LinearLayout.LayoutParams.MATCH_PARENT, dp(1), 0, dp(4), 0, dp(4)));
        themeCard.addView(makeThemeRow(ThemeHelper.THEME_LIGHT,
                getString(R.string.theme_light_title), getString(R.string.theme_light_sub)));
        themeCard.addView(divider(), lp(LinearLayout.LayoutParams.MATCH_PARENT, dp(1), 0, dp(4), 0, dp(4)));
        themeCard.addView(makeThemeRow(ThemeHelper.THEME_DARK,
                getString(R.string.theme_dark_title), getString(R.string.theme_dark_sub)));

        TextView themeNote = label(getString(R.string.settings_theme_note), 13, cOnSurfaceVariant, false);
        themeNote.setLineSpacing(dp(2.5f), 1f);
        themeNote.setPadding(dp(6), dp(14), dp(6), 0);
        pageContainer.addView(themeNote);
    }

    private LinearLayout makeThemeRow(final String theme, String title, String subtitle) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(12), dp(14), dp(12));

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.addView(label(title, 15.5f, cOnSurface, true));
        TextView sub = label(subtitle, 12.5f, cOnSurfaceVariant, false);
        sub.setLineSpacing(dp(1.5f), 1f);
        sub.setPadding(0, dp(2), dp(10), 0);
        col.addView(sub);
        row.addView(col, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView pill = pill(getString(R.string.lang_selected));
        row.addView(pill);

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onThemeSelected(theme);
            }
        });

        int idx = ThemeHelper.THEME_SYSTEM.equals(theme) ? 0
                : (ThemeHelper.THEME_LIGHT.equals(theme) ? 1 : 2);
        themeRows[idx] = row;
        themePills[idx] = pill;
        return row;
    }

    private void onThemeSelected(String theme) {
        if (theme.equals(ThemeHelper.getTheme(this))) return;
        ThemeHelper.setTheme(this, theme);
        recreateSmoothly();
    }

    private void onLanguageSelected(String lang) {
        if (lang.equals(LocaleHelper.getLanguage(this))) return;
        boolean systemRecreate = LocaleHelper.setLanguage(this, lang);
        CircleTileService.refresh(this);
        if (!systemRecreate) recreateSmoothly();
    }

    private void recreateSmoothly() {
        try {
            getWindow().setBackgroundDrawable(new ColorDrawable(cSurface));
        } catch (Exception ignored) {
        }
        recreate();
        try {
            overridePendingTransition(0, 0);
        } catch (Exception ignored) {
        }
    }

    private void refreshSettings() {
        String current = LocaleHelper.getLanguage(this);
        String[] langs = {LocaleHelper.LANG_SYSTEM, LocaleHelper.LANG_VI, LocaleHelper.LANG_EN};
        for (int i = 0; i < 3; i++) {
            LinearLayout row = langRows[i];
            TextView pill = langPills[i];
            if (row == null || pill == null) continue;
            boolean selected = langs[i].equals(current);
            GradientDrawable content = selected ? roundBg(cSecondaryContainer, 20f, 0f, 0) : null;
            row.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(alpha(cOnSurface, 0.08f)), content, null));
            if (selected) {
                pill.setVisibility(View.VISIBLE);
                pill.setText(getString(R.string.lang_selected));
                stylePill(pill, cPrimaryContainer, cOnPrimaryContainer);
            } else {
                pill.setVisibility(View.GONE);
            }
        }
        refreshTheme();
    }

    private void refreshTheme() {
        String current = ThemeHelper.getTheme(this);
        String[] themes = {ThemeHelper.THEME_SYSTEM, ThemeHelper.THEME_LIGHT, ThemeHelper.THEME_DARK};
        for (int i = 0; i < 3; i++) {
            LinearLayout row = themeRows[i];
            TextView pill = themePills[i];
            if (row == null || pill == null) continue;
            boolean selected = themes[i].equals(current);
            GradientDrawable content = selected ? roundBg(cSecondaryContainer, 20f, 0f, 0) : null;
            row.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(alpha(cOnSurface, 0.08f)), content, null));
            if (selected) {
                pill.setVisibility(View.VISIBLE);
                pill.setText(getString(R.string.lang_selected));
                stylePill(pill, cPrimaryContainer, cOnPrimaryContainer);
            } else {
                pill.setVisibility(View.GONE);
            }
        }
    }

    private void buildGuide() {
        LinearLayout guide = card();
        pageContainer.addView(guide, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, 0, dp(4), 0, 0));
        guide.addView(sectionTitle(getString(R.string.guide_section)));
        guide.addView(stepRow("1", getString(R.string.guide_step1_title), getString(R.string.guide_step1_body)));
        guide.addView(stepRow("2", getString(R.string.guide_step2_title), getString(R.string.guide_step2_body)));
        guide.addView(stepRow("3", getString(R.string.guide_step3_title), getString(R.string.guide_step3_body)));
        guide.addView(stepRow("4", getString(R.string.guide_step4_title), getString(R.string.guide_step4_body)));
        guide.addView(stepRow("5", getString(R.string.guide_step5_title), getString(R.string.guide_step5_body)));

        LinearLayout tips = card();
        pageContainer.addView(tips, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, 0, dp(12), 0, 0));
        tips.addView(sectionTitle(getString(R.string.tips_section)));
        tips.addView(bullet(getString(R.string.tip_1)));
        tips.addView(bullet(getString(R.string.tip_2)));
        tips.addView(bullet(getString(R.string.tip_3)));
        tips.addView(bullet(getString(R.string.tip_4)));
        tips.addView(bullet(getString(R.string.tip_5)));
    }

    private void buildPrivacy() {
        LinearLayout card = card();
        pageContainer.addView(card, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, 0, dp(4), 0, 0));
        card.addView(sectionTitle(getString(R.string.privacy_section)));

        card.addView(infoRow(getString(R.string.privacy_overlay_title), getString(R.string.privacy_overlay_body)));
        card.addView(infoRow(getString(R.string.privacy_notif_title), getString(R.string.privacy_notif_body)));
        card.addView(infoRow(getString(R.string.privacy_acc_title), getString(R.string.privacy_acc_body)));
        card.addView(infoRow(getString(R.string.privacy_vibrate_title), getString(R.string.privacy_vibrate_body)));
        card.addView(infoRow(getString(R.string.privacy_boot_title), getString(R.string.privacy_boot_body)));

        LinearLayout web = noteCard(getString(R.string.privacy_no_internet_title),
                getString(R.string.privacy_no_internet_body1),
                getString(R.string.privacy_no_internet_body2),
                getString(R.string.privacy_no_internet_body3));
        pageContainer.addView(web, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, 0, dp(12), 0, 0));
    }

    private void buildAbout() {
        LinearLayout head = card();
        pageContainer.addView(head, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, 0, dp(4), 0, 0));
        BubbleView logo = new BubbleView(this);
        LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams(dp(72), dp(72));
        logoLp.gravity = Gravity.CENTER_HORIZONTAL;
        logoLp.bottomMargin = dp(10);
        head.addView(logo, logoLp);
        TextView name = label(getString(R.string.app_name), 22, cOnSurface, true);
        name.setGravity(Gravity.CENTER);
        head.addView(name);
        TextView ver = label(getString(R.string.about_version_fmt, versionName()), 13, cOnSurfaceVariant, false);
        ver.setGravity(Gravity.CENTER);
        ver.setPadding(0, dp(4), 0, 0);
        head.addView(ver);

        LinearLayout credits = noteCard(getString(R.string.about_credits_section),
                getString(R.string.about_credits_1),
                getString(R.string.about_credits_2),
                getString(R.string.about_credits_3),
                getString(R.string.about_credits_4));
        pageContainer.addView(credits, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, 0, dp(12), 0, 0));

        Button repo = makeButton(getString(R.string.btn_open_github), BTN_TONAL);
        repo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openUrl(PROJECT_URL);
            }
        });
        pageContainer.addView(repo, lp(LinearLayout.LayoutParams.MATCH_PARENT, dp(50),
                0, dp(14), 0, 0));

        Button rel = makeButton(getString(R.string.btn_latest_release), BTN_OUTLINED);
        rel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openUrl(RELEASES_URL);
            }
        });
        pageContainer.addView(rel, lp(LinearLayout.LayoutParams.MATCH_PARENT, dp(46),
                0, dp(10), 0, 0));
    }

    private String versionName() {
        try {
            PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
            return pi.versionName;
        } catch (Exception e) {
            return "2.2";
        }
    }

    private void openUrl(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Exception e) {
            Toast.makeText(this, url, Toast.LENGTH_LONG).show();
        }
    }

    // ---------- logic ----------

    private boolean canOverlay() {
        return Settings.canDrawOverlays(this);
    }

    private void onToggle() {
        boolean can = canOverlay();
        if ((prefs.getBoolean(FloatingService.KEY_ENABLED, false) && can)
                || FloatingService.running) {
            prefs.edit().putBoolean(FloatingService.KEY_ENABLED, false).apply();
            ScreenTranslator.setAutoPage(this, false);
            try {
                startService(new Intent(this, FloatingService.class)
                        .setAction(FloatingService.ACTION_HIDE));
            } catch (Exception ignored) {
            }
            CircleTileService.refresh(this);
            refresh();
            return;
        }
        prefs.edit().putBoolean(FloatingService.KEY_ENABLED, true).apply();
        if (!can) {
            Toast.makeText(this, getString(R.string.toast_overlay_needed), Toast.LENGTH_LONG).show();
            openOverlaySettings();
            return;
        }
        requestNotificationPermission();
        startBubble();
        CircleTileService.refresh(this);
        refresh();
    }

    private void startBubble() {
        try {
            Intent i = new Intent(this, FloatingService.class)
                    .setAction(FloatingService.ACTION_SHOW);
            startForegroundService(i);
        } catch (Exception e) {
            Toast.makeText(this, getString(R.string.toast_cant_start_fmt, String.valueOf(e.getMessage())),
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

    private void launchCirclet() {
        ScreenTranslator.openCircleSearch(this);
    }

    private void onTranslate() {
        if (ScreenTranslator.isAccessibilityEnabled(this)) {
            ScreenTranslator.translateNow(this);
            return;
        }
        showAccessibilityDialog();
    }

    private void showAccessibilityDialog() {
        new android.app.AlertDialog.Builder(this)
                .setTitle(getString(R.string.dlg_acc_title))
                .setMessage(getString(R.string.dlg_acc_message))
                .setPositiveButton(getString(R.string.dlg_app_settings), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        openAppDetails();
                    }
                })
                .setNeutralButton(getString(R.string.dlg_accessibility), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        ScreenTranslator.openAccessibilitySettings(MainActivity.this);
                    }
                })
                .setNegativeButton(getString(R.string.dlg_close), null)
                .show();
    }

    private void openAppDetails() {
        try {
            startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:" + getPackageName())));
        } catch (Exception e) {
            Toast.makeText(this, getString(R.string.toast_open_settings_manual), Toast.LENGTH_LONG).show();
        }
    }

    private void attachSwitchListener() {
        if (tapTranslateSwitch == null) return;
        tapTranslateSwitch.setOnCheckedChangeListener(new OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(IosSwitch sw, boolean isChecked) {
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
                        isChecked ? getString(R.string.toast_tap_translate_on)
                                : getString(R.string.toast_tap_translate_off),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void refreshAssistant() {
        if (circletActions == null) return;
        boolean google = ScreenTranslator.isGoogleAssistant(this);
        if (assistantPill != null) {
            if (google) {
                assistantPill.setText("Google");
                stylePillPositive(assistantPill);
            } else {
                assistantPill.setText(getString(R.string.assistant_not_set));
                stylePillWarn(assistantPill);
            }
        }
        circletActions.removeAllViews();
        Button open = makeButton(getString(R.string.btn_open_circle), BTN_TONAL);
        open.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                launchCirclet();
            }
        });
        circletActions.addView(open, lp(LinearLayout.LayoutParams.MATCH_PARENT, dp(48), 0, 0, 0, 0));

        if (!google) {
            Button set = makeButton(getString(R.string.btn_set_assistant), BTN_OUTLINED);
            set.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ScreenTranslator.openAssistantSettings(MainActivity.this);
                }
            });
            circletActions.addView(set, lp(LinearLayout.LayoutParams.MATCH_PARENT, dp(44),
                    0, dp(10), 0, 0));
        }
    }

    private void refreshTranslate() {
        if (transPill != null) {
            if (ScreenTranslator.isAccessibilityEnabled(this)) {
                transPill.setText(getString(R.string.pill_enabled));
                stylePillPositive(transPill);
            } else {
                transPill.setText(getString(R.string.pill_disabled));
                stylePillWarn(transPill);
            }
        }
        boolean tapTranslate = prefs.getBoolean(FloatingService.KEY_TAP_TRANSLATE, true);
        if (tapTranslateSwitch != null) {
            tapTranslateSwitch.setChecked(tapTranslate);
        }
        boolean autoPage = prefs.getBoolean(ScreenTranslator.KEY_AUTO_PAGE, false);
        boolean acc = ScreenTranslator.isAccessibilityEnabled(this);
        if (readingSwitch != null) {
            readingSwitch.setChecked(autoPage);
        }
        if (readingSubtitle != null) {
            int res;
            if (!acc) res = R.string.reading_sub_need_acc;
            else if (autoPage) res = R.string.reading_sub_on;
            else res = R.string.reading_sub_off;
            readingSubtitle.setText(getString(res));
        }
    }

    private void refresh() {
        if (prefs == null) return;
        boolean can = canOverlay();
        boolean on = prefs.getBoolean(FloatingService.KEY_ENABLED, false) && can;

        if (permPill != null) {
            if (can) {
                permPill.setText(getString(R.string.pill_granted));
                stylePillPositive(permPill);
            } else {
                permPill.setText(getString(R.string.pill_not_granted));
                stylePillWarn(permPill);
            }
        }

        if (statePill != null) {
            if (on) {
                statePill.setText(getString(R.string.overview_state_on));
                stylePillPositive(statePill);
            } else {
                statePill.setText(getString(R.string.overview_state_off));
                stylePillNeutral(statePill);
            }
        }

        if (iosToggle != null) {
            iosToggle.setChecked(on);
        }

        boolean tapTranslate = prefs.getBoolean(FloatingService.KEY_TAP_TRANSLATE, true);
        boolean acc = ScreenTranslator.isAccessibilityEnabled(this);
        if (stateSubtitle != null) {
            stateSubtitle.setText(getString(tapTranslate && acc
                    ? R.string.tap_subtitle_state_translate
                    : R.string.tap_subtitle_state_open));
        }
        if (tapModeSubtitle != null) {
            int res;
            if (tapTranslate && acc) res = R.string.tap_sub_auto;
            else if (tapTranslate) res = R.string.tap_sub_need_acc;
            else res = R.string.tap_sub_off;
            tapModeSubtitle.setText(getString(res));
        }

        refreshAssistant();
        refreshTranslate();
        refreshSettings();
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
            ScreenTranslator.setAutoPage(this, false);
            try {
                startService(new Intent(this, FloatingService.class)
                        .setAction(FloatingService.ACTION_HIDE));
            } catch (Exception ignored) {
            }
            CircleTileService.refresh(this);
        }
        refresh();
    }

    private void handleBack() {
        // One Back press leaves the app from any page (and closes the drawer first if open).
        pageHistory.clear();
        if (drawerOpen) closeDrawer();
        finish();
    }

    @Override
    public void onBackPressed() {
        handleBack();
    }
}
