package com.absolute.floral.ui.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.FrameLayout;

/**
 * A FrameLayout that is as tall as it is wide, unless a justified row has
 * given it an explicit height.
 */
public class SquareFrameLayout extends FrameLayout {
    private int rowHeight = 0;

    public SquareFrameLayout(Context c) { super(c); }
    public SquareFrameLayout(Context c, AttributeSet a) { super(c, a); }
    public SquareFrameLayout(Context c, AttributeSet a, int s) { super(c, a, s); }

    public void setRowHeight(int px) {
        if (px == rowHeight) return;
        rowHeight = px;
        requestLayout();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, rowHeight > 0
                ? MeasureSpec.makeMeasureSpec(rowHeight, MeasureSpec.EXACTLY)
                : widthMeasureSpec);
    }
}
