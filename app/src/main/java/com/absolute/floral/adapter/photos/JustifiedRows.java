package com.absolute.floral.adapter.photos;

import com.absolute.floral.data.AspectIndex;
import com.absolute.floral.data.PhotoTimeline;

/**
 * Packs a timeline into justified rows: every photo keeps its own shape, and
 * the photos in a row share one height and together fill the width.
 *
 * Expressed as spans out of {@link #SPANS} so it runs on the GridLayoutManager
 * the library already has, leaving selection, drag-select and pinch untouched.
 */
final class JustifiedRows {

    static final int SPANS = 1000;

    final int[] size, index, group, height;

    /** @param density how many square-ish photos a row should hold (the pinch level) */
    JustifiedRows(PhotoTimeline t, int density, int width) {
        int n = t.rows.size();
        size = new int[n];
        index = new int[n];
        group = new int[n];
        height = new int[n];

        int row = 0, start = 0;
        float sum = 0f;
        for (int i = 0; i < n; i++) {
            PhotoTimeline.Row r = t.rows.get(i);
            if (r.header) {
                if (i > start) { close(t, start, i, sum, density, width, row++); sum = 0f; }
                size[i] = SPANS;
                group[i] = row++;
                start = i + 1;
                continue;
            }
            sum += aspect(r);
            if (sum >= density) {
                close(t, start, i + 1, sum, density, width, row++);
                sum = 0f;
                start = i + 1;
            }
        }
        if (n > start) close(t, start, n, sum, density, width, row);
    }

    private void close(PhotoTimeline t, int from, int to, float sum, int density, int width, int row) {
        // A short final row is not stretched to fill: two photos blown up to
        // the full width would read as more important than everything above.
        float fill = Math.max(sum, density);
        int used = 0;
        for (int i = from; i < to; i++) {
            int s = Math.max(1, (int) (SPANS * aspect(t.rows.get(i)) / fill));
            if (i == to - 1 && sum >= density) s = SPANS - used;
            s = Math.min(s, SPANS - used);
            size[i] = s;
            index[i] = used;
            group[i] = row;
            height[i] = Math.round(width / fill);
            used += s;
        }
    }

    private static float aspect(PhotoTimeline.Row r) {
        return AspectIndex.get(r.item == null ? null : r.item.getPath());
    }
}
