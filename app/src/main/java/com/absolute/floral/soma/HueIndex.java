package com.absolute.floral.soma;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * The dominant hue of a photograph, as one of {@link #BUCKETS} bands.
 *
 * This is the second axis the library is navigated on. It is deliberately
 * arithmetic and nothing more: decode the file at 1/32 scale, walk the pixels,
 * and keep the hue that carries the most saturated weight. No model, no
 * inference, no network - which is the reason a gallery that promises nothing
 * leaves the phone can afford it at all, and the reason a cloud gallery has
 * never had much reason to build it.
 *
 * Results are memoised by path. Nothing is written to disk: the whole index for
 * a large library is a few thousand ints, it rebuilds in the background, and a
 * cache that cannot go stale is worth more here than one that persists.
 */
public final class HueIndex {

    private HueIndex() {}

    /** Twelve bands of 30 degrees. Fewer reads as coarse; more is noise. */
    public static final int BUCKETS = 12;

    /** Returned while a photograph has not been measured yet. */
    public static final int UNKNOWN = -1;

    /** A photograph with no colour worth speaking of - greys, snow, documents. */
    public static final int NEUTRAL = -2;

    private static final Map<String, Integer> CACHE = new ConcurrentHashMap<>();
    private static final Map<String, Boolean> INFLIGHT = new ConcurrentHashMap<>();

    // One thread. The index is a background courtesy and must never contend
    // with scrolling for cores.
    private static final ExecutorService POOL = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "floral-hue");
        t.setPriority(Thread.MIN_PRIORITY);
        return t;
    });

    public interface OnMeasured { void measured(String path, int bucket); }

    /** The band for a path, or UNKNOWN if it has not been measured yet. */
    public static int get(String path) {
        if (path == null) return UNKNOWN;
        Integer v = CACHE.get(path);
        return v == null ? UNKNOWN : v;
    }

    /** Measure in the background if it has not been measured already. */
    public static void request(final String path, final OnMeasured cb) {
        if (path == null || CACHE.containsKey(path)) return;
        if (INFLIGHT.putIfAbsent(path, Boolean.TRUE) != null) return;
        POOL.execute(() -> {
            int bucket = measure(path);
            CACHE.put(path, bucket);
            INFLIGHT.remove(path);
            if (cb != null) cb.measured(path, bucket);
        });
    }

    /** Measure whatever is still missing, then call {@code done} on the worker thread. */
    public static void measureAll(final java.util.List<String> paths, final Runnable done) {
        POOL.execute(() -> {
            for (String p : paths) {
                if (p != null && !CACHE.containsKey(p)) CACHE.put(p, measure(p));
            }
            done.run();
        });
    }

    /** Which bands hold at least one of these photographs. */
    public static boolean[] present(Iterable<String> paths) {
        boolean[] out = new boolean[BUCKETS];
        for (String p : paths) {
            int b = get(p);
            if (b >= 0) out[b] = true;
        }
        return out;
    }

    private static final String[] NAMES = { "Red", "Amber", "Lime", "Green", "Emerald", "Teal",
            "Sky", "Blue", "Violet", "Purple", "Magenta", "Rose" };

    public static String name(int bucket) {
        return bucket >= 0 && bucket < BUCKETS ? NAMES[bucket] : "No clear colour";
    }

    /** How many of the paths given already have a measurement. */
    public static int measuredCount(Iterable<String> paths) {
        int n = 0;
        for (String p : paths) if (p != null && CACHE.containsKey(p)) n++;
        return n;
    }

    /**
     * Does this photograph belong to the band selected on the rail?
     *
     * An unmeasured photograph answers true. The rail dims what does not match,
     * and dimming a picture merely because a background thread has not reached
     * it yet would make the library flicker as it scrolled.
     */
    public static boolean matches(String path, int selectedBucket) {
        if (selectedBucket < 0) return true;
        int b = get(path);
        if (b == UNKNOWN) return true;
        if (b == NEUTRAL) return false;
        return b == selectedBucket;
    }

    /** The representative colour of a band, for drawing the rail itself. */
    public static int bandColor(int bucket, boolean dark) {
        float h = bucket * (360f / BUCKETS) + (360f / BUCKETS / 2f);
        return Color.HSVToColor(new float[]{ h, dark ? 0.58f : 0.62f, dark ? 0.72f : 0.80f });
    }

    private static int measure(String path) {
        Bitmap bmp = null;
        try {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, o);
            if (o.outWidth <= 0 || o.outHeight <= 0) return NEUTRAL;

            // Aim for roughly a 64px long edge. Enough pixels for the dominant
            // hue to be stable, few enough that a large library is cheap.
            int longEdge = Math.max(o.outWidth, o.outHeight);
            int sample = Math.max(1, Integer.highestOneBit(Math.max(1, longEdge / 64)));
            BitmapFactory.Options d = new BitmapFactory.Options();
            d.inSampleSize = sample;
            d.inPreferredConfig = Bitmap.Config.RGB_565;
            bmp = BitmapFactory.decodeFile(path, d);
            if (bmp == null) return NEUTRAL;

            float[] weight = new float[BUCKETS];
            float colourful = 0f;
            int total = 0;
            float[] hsv = new float[3];
            int w = bmp.getWidth(), h = bmp.getHeight();
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    Color.colorToHSV(bmp.getPixel(x, y), hsv);
                    total++;
                    // Near-black, near-white and near-grey pixels carry no hue
                    // worth counting, and a photograph is mostly those.
                    if (hsv[1] < 0.22f || hsv[2] < 0.12f || hsv[2] > 0.97f) continue;
                    float v = hsv[1] * hsv[2];
                    colourful += v;
                    int b = ((int) (hsv[0] / (360f / BUCKETS))) % BUCKETS;
                    weight[b] += v;
                }
            }
            if (total == 0 || colourful / total < 0.06f) return NEUTRAL;

            int best = 0;
            for (int i = 1; i < BUCKETS; i++) if (weight[i] > weight[best]) best = i;
            return weight[best] <= 0f ? NEUTRAL : best;
        } catch (Throwable t) {
            // A gallery must survive anything that calls itself an image.
            return NEUTRAL;
        } finally {
            if (bmp != null) bmp.recycle();
        }
    }
}
