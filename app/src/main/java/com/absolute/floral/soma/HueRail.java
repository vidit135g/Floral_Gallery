package com.absolute.floral.soma;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;

/**
 * The colour axis: a rail of {@link HueIndex#BUCKETS} bands down the edge of
 * the library.
 *
 * Scroll moves the library through time, which is the only axis a phone gallery
 * has ever offered. This is the second one. Drag or tap a band and the
 * photographs that do not share that light recede; let go and all of it comes
 * back.
 *
 * The bands recede rather than disappearing on purpose. Filtering a library
 * down to a handful of matches loses your place in it; dimming keeps the shape
 * of the whole collection on screen while the matches stand out of it.
 */
public class HueRail extends View {

    public interface OnBand { void onBand(int bucket); }

    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();

    private int selected = -1;
    private boolean dark = false;
    private OnBand listener;

    // A tap that lands on the band already selected clears it. Without this the
    // only way out of a selection is to leave the tab, which means the library
    // can be left looking as though most of it has gone missing.
    private boolean tapToClear = false;

    public HueRail(Context c) {
        super(c);
        edge.setStyle(Paint.Style.STROKE);
        setClickable(true);
    }

    public void setOnBand(OnBand l) { this.listener = l; }

    public void setDark(boolean d) { this.dark = d; invalidate(); }

    // Bands with no photograph behind them. Selecting one would only blank the
    // whole library, so they are drawn as stubs and ignore touch.
    private boolean[] present;

    public void setPresent(boolean[] p) { present = p; invalidate(); }

    private boolean has(int band) { return present == null || present[band]; }

    public int selected() { return selected; }

    public void clear() {
        if (selected == -1) return;
        selected = -1;
        invalidate();
        if (listener != null) listener.onBand(-1);
    }

    private int bandAt(float y) {
        float usable = getHeight() - getPaddingTop() - getPaddingBottom();
        if (usable <= 0) return -1;
        int b = (int) ((y - getPaddingTop()) / (usable / HueIndex.BUCKETS));
        return Math.max(0, Math.min(HueIndex.BUCKETS - 1, b));
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override public boolean onTouchEvent(MotionEvent e) {
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN: {
                getParent().requestDisallowInterceptTouchEvent(true);
                int b = bandAt(e.getY());
                tapToClear = (b == selected);
                if (b != selected && has(b)) {
                    selected = b;
                    invalidate();
                    if (listener != null) listener.onBand(selected);
                }
                return true;
            }
            case MotionEvent.ACTION_MOVE: {
                int b = bandAt(e.getY());
                if (b != selected && has(b)) {
                    // A drag is a scrub through the hues, not a tap, so it
                    // cancels the clear the finger landed with.
                    tapToClear = false;
                    selected = b;
                    invalidate();
                    if (listener != null) listener.onBand(selected);
                }
                return true;
            }
            case MotionEvent.ACTION_UP: {
                getParent().requestDisallowInterceptTouchEvent(false);
                if (tapToClear) clear();
                tapToClear = false;
                performClick();
                return true;
            }
            case MotionEvent.ACTION_CANCEL: {
                getParent().requestDisallowInterceptTouchEvent(false);
                tapToClear = false;
                return true;
            }
        }
        return super.onTouchEvent(e);
    }

    @Override public boolean performClick() { return super.performClick(); }

    @Override protected void onDraw(Canvas canvas) {
        float top = getPaddingTop(), bottom = getHeight() - getPaddingBottom();
        float usable = bottom - top;
        if (usable <= 0) return;
        float band = usable / HueIndex.BUCKETS;
        float w = getWidth();
        float gap = Soma.dp(getContext(), 1.5f);

        for (int i = 0; i < HueIndex.BUCKETS; i++) {
            boolean on = i == selected;
            boolean any = selected >= 0;
            // The selected band widens and the rest step back, so the rail
            // reports its own state without needing a cursor drawn over it.
            float inset = on ? 0f : (!has(i) ? w * 0.40f : any ? w * 0.30f : w * 0.18f);
            r.set(inset, top + i * band + gap / 2f, w, top + (i + 1) * band - gap / 2f);
            fill.setColor(HueIndex.bandColor(i, dark));
            fill.setAlpha(!has(i) ? 55 : on || !any ? 255 : 110);
            float rad = r.width() / 2f;
            canvas.drawRoundRect(r, rad, rad, fill);
        }
    }
}
