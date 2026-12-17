package com.bkggds.circlefloat;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

/**
 * The floating search button: a glossy white disc with a soft shadow and a
 * four-colour Google-style ring. Tapping it plays a coloured circular ripple
 * that expands outwards like a search pulse.
 */
public class BubbleView extends View {
    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint discPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pulsePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glossPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float dp;
    private float pulse = -1f;
    private ValueAnimator pulseAnim;

    private static final int BLUE = 0xFF4285F4;
    private static final int GREEN = 0xFF34A853;
    private static final int YELLOW = 0xFFFBBC05;
    private static final int RED = 0xFFEA4335;
    private static final int[] PULSE_COLORS = {BLUE, GREEN, YELLOW, RED, BLUE};

    public BubbleView(Context c) {
        super(c);
        dp = c.getResources().getDisplayMetrics().density;
        setLayerType(LAYER_TYPE_SOFTWARE, null);

        shadowPaint.setColor(0xFFFFFFFF);
        shadowPaint.setShadowLayer(dp * 5.5f, 0f, dp * 2.2f, 0x59000000);

        rimPaint.setStyle(Paint.Style.STROKE);
        rimPaint.setStrokeWidth(Math.max(1f, dp * 0.7f));
        rimPaint.setColor(0x1A000000);

        ring.setStyle(Paint.Style.STROKE);
        ring.setStrokeCap(Paint.Cap.ROUND);
        ring.setStrokeJoin(Paint.Join.ROUND);

        pulsePaint.setStyle(Paint.Style.STROKE);
        pulsePaint.setStrokeCap(Paint.Cap.ROUND);

        glossPaint.setColor(0x66FFFFFF);
    }

    /** Play the expanding four-colour circle effect when a search is launched. */
    public void pulse() {
        if (pulseAnim != null) pulseAnim.cancel();
        pulseAnim = ValueAnimator.ofFloat(0f, 1f);
        pulseAnim.setDuration(560);
        pulseAnim.setInterpolator(new DecelerateInterpolator(1.7f));
        pulseAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator a) {
                pulse = (Float) a.getAnimatedValue();
                invalidate();
            }
        });
        pulseAnim.start();
    }

    @Override
    protected void onDetachedFromWindow() {
        if (pulseAnim != null) pulseAnim.cancel();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight();
        float cx = w / 2f, cy = h / 2f;
        float half = Math.min(w, h) / 2f;
        float pad = Math.min(w, h) * 0.14f;
        float r = half - pad;

        // soft drop shadow under the white disc
        canvas.drawCircle(cx, cy, r, shadowPaint);

        // glossy white disc: light top, subtle cool grey at the bottom edge
        discPaint.setShader(new RadialGradient(cx, cy - r * 0.22f, r * 1.25f,
                new int[]{0xFFFFFFFF, 0xFFF9FAFC, 0xFFE7EAF0},
                new float[]{0f, 0.62f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawCircle(cx, cy, r, discPaint);

        // fine rim for definition on bright wallpapers
        canvas.drawCircle(cx, cy, r - rimPaint.getStrokeWidth() / 2f, rimPaint);

        // small top-left gloss crescent
        RectF gloss = new RectF(cx - r * 0.72f, cy - r * 0.78f, cx + r * 0.42f, cy + r * 0.24f);
        canvas.drawArc(gloss, 200f, 62f, false, glossPaint);

        // four-colour ring with rounded ends and even gaps
        float rr = r * 0.50f;
        ring.setStrokeWidth(r * 0.16f);
        RectF oval = new RectF(cx - rr, cy - rr, cx + rr, cy + rr);
        ring.setColor(BLUE);
        canvas.drawArc(oval, -100f, 78f, false, ring);
        ring.setColor(GREEN);
        canvas.drawArc(oval, -12f, 78f, false, ring);
        ring.setColor(YELLOW);
        canvas.drawArc(oval, 76f, 78f, false, ring);
        ring.setColor(RED);
        canvas.drawArc(oval, 164f, 78f, false, ring);

        // expanding four-colour ripple when searching
        if (pulse >= 0f && pulse < 1f) {
            float t = pulse;
            float startR = rr + ring.getStrokeWidth() * 0.5f;
            float endR = half - dp * 1.5f;
            float pr = startR + (endR - startR) * t;
            float ease = 1f - t;
            pulsePaint.setStrokeWidth(Math.max(dp * 1.1f, r * 0.13f * ease));
            SweepGradient sweep = new SweepGradient(cx, cy, PULSE_COLORS, null);
            Matrix m = new Matrix();
            m.setRotate(-90f, cx, cy);
            sweep.setLocalMatrix(m);
            pulsePaint.setShader(sweep);
            pulsePaint.setAlpha((int) (215f * ease * ease));
            canvas.drawCircle(cx, cy, pr, pulsePaint);
        }
    }
}
