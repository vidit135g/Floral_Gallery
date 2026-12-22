package com.absolute.floral.data;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.MediaStore;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Width / height of every photo and video, keyed by path.
 *
 * Read in one MediaStore query per media type rather than by decoding files:
 * the platform already knows these numbers. Anything it does not know is
 * treated as square, which is exactly what the grid showed before.
 */
public final class AspectIndex {

    private AspectIndex() {}

    private static final Map<String, Float> CACHE = new ConcurrentHashMap<>();
    private static volatile int version = 0;
    private static volatile boolean loading = false;

    /** Changes whenever new measurements arrive, so layouts know to recompute. */
    public static int version() { return version; }

    public static float get(String path) {
        Float a = path == null ? null : CACHE.get(path);
        return a == null ? 1f : a;
    }

    public static void load(Context context, final Runnable done) {
        if (loading) return;
        loading = true;
        final ContentResolver cr = context.getApplicationContext().getContentResolver();
        new Thread(() -> {
            // indexing yields to the UI: it starts exactly when the app is opening
            android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);
            int before = CACHE.size();
            try {
                read(cr, MediaStore.Images.Media.EXTERNAL_CONTENT_URI, true);
                read(cr, MediaStore.Video.Media.EXTERNAL_CONTENT_URI, false);
            } finally {
                loading = false;
            }
            if (CACHE.size() != before) {
                version++;
                if (done != null) done.run();
            }
        }, "floral-aspect").start();
    }

    private static void read(ContentResolver cr, Uri uri, boolean images) {
        String[] projection = images
                ? new String[]{ MediaStore.MediaColumns.DATA, "width", "height", "orientation" }
                : new String[]{ MediaStore.MediaColumns.DATA, "width", "height" };
        try (Cursor c = cr.query(uri, projection, null, null, null)) {
            if (c == null) return;
            while (c.moveToNext()) {
                String path = c.getString(0);
                int w = c.getInt(1), h = c.getInt(2);
                if (path == null || w <= 0 || h <= 0) continue;
                int rotation = images ? c.getInt(3) : 0;
                if (rotation == 90 || rotation == 270) { int t = w; w = h; h = t; }
                // Panoramas and tall screenshots are clamped so one picture
                // cannot flatten or stretch the whole row it sits in.
                CACHE.put(path, Math.max(0.6f, Math.min(2.0f, w / (float) h)));
            }
        } catch (RuntimeException e) {
            // Permission withdrawn or a vendor provider missing a column:
            // the grid simply stays square.
            e.printStackTrace();
        }
    }
}
