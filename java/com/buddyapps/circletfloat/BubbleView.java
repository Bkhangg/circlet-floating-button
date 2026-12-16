package com.buddyapps.circletfloat;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/** The small round floating button: white disc with a four-colour Google-style ring. */
public class BubbleView extends View {
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float dp;

    private static final int BLUE = 0xFF4285F4;
    private static final int GREEN = 0xFF34A853;
    private static final int YELLOW = 0xFFFBBC05;
    private static final int RED = 0xFFEA4335;

    public BubbleView(Context c) {
        super(c);
        dp = c.getResources().getDisplayMetrics().density;
        setLayerType(LAYER_TYPE_SOFTWARE, null);
        fill.setColor(0xFFFFFFFF);
        fill.setShadowLayer(dp * 5f, 0f, dp * 2f, 0x66000000);
        ring.setStyle(Paint.Style.STROKE);
        ring.setStrokeCap(Paint.Cap.ROUND);
        dot.setColor(0xFFFFFFFF);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight();
        float cx = w / 2f, cy = h / 2f;
        float pad = dp * 6f;
        float r = Math.min(w, h) / 2f - pad;

        // white disc with soft shadow
        canvas.drawCircle(cx, cy, r, fill);

        // four-colour ring around the centre
        float rr = r * 0.47f;
        ring.setStrokeWidth(r * 0.15f);
        RectF oval = new RectF(cx - rr, cy - rr, cx + rr, cy + rr);
        ring.setColor(BLUE);
        canvas.drawArc(oval, -85f, 74f, false, ring);
        ring.setColor(GREEN);
        canvas.drawArc(oval, 5f, 74f, false, ring);
        ring.setColor(YELLOW);
        canvas.drawArc(oval, 95f, 74f, false, ring);
        ring.setColor(RED);
        canvas.drawArc(oval, 185f, 74f, false, ring);

        // small white centre dot
        canvas.drawCircle(cx, cy, r * 0.16f, dot);
    }
}
