package com.absolute.floral.bento;

/**
 * Colour + geometry tokens for the bento mosaic.
 *
 * Floral draws no colour of its own. Every coloured pixel on screen should
 * belong to a photograph, so the tiles that frame those photographs are
 * achromatic: they separate from one another by value, never by hue.
 *
 * The previous ramps were twelve saturated pastels - peach, sky, lavender,
 * butter, mint, rose - sitting directly beside thumbnails. A gallery's chrome
 * is a frame, and that frame was painted brighter than the pictures in it.
 * Tone alone is enough to tell two tiles apart; it is not enough to compete
 * with a photograph, which is the entire point.
 */
public final class Bento {

    private Bento() {}

    /** Set once from the active Soma skin, before any tile is drawn. */
    private static boolean dark = false;

    public static void setDark(boolean isDark) { dark = isDark; }

    public static boolean isDark() { return dark; }

    /**
     * Three-stop ramps: a lighter top-left, a mid body, a deeper bottom-right,
     * so light still falls across a tile from the top-left and the mosaic keeps
     * its dimension. Only the value moves. The twelve steps walk a deliberately
     * narrow range - a tile should read as a different piece of the same
     * material, not as a different material.
     */
    private static final int[][] LIGHT = {
            { 0xFFF7F7F8, 0xFFF1F1F3, 0xFFE9E9EC },
            { 0xFFF4F4F6, 0xFFEDEDF0, 0xFFE4E4E8 },
            { 0xFFF8F8F9, 0xFFF2F2F4, 0xFFEBEBEE },
            { 0xFFF2F2F4, 0xFFEAEAEE, 0xFFE0E0E5 },
            { 0xFFF6F6F7, 0xFFEFEFF2, 0xFFE7E7EB },
            { 0xFFF3F3F5, 0xFFECECEF, 0xFFE2E2E7 },
            { 0xFFF9F9FA, 0xFFF3F3F5, 0xFFECECEF },
            { 0xFFF1F1F3, 0xFFE9E9ED, 0xFFDEDEE4 },
            { 0xFFF5F5F7, 0xFFEEEEF1, 0xFFE6E6EA },
            { 0xFFF7F7F9, 0xFFF0F0F3, 0xFFE8E8EC },
            { 0xFFF2F2F5, 0xFFEBEBEF, 0xFFE1E1E6 },
            { 0xFFF6F6F8, 0xFFF0F0F2, 0xFFE9E9ED },
    };

    /**
     * The old ramps had no dark set at all - every tile stayed light and its ink
     * stayed near-black, so on the dark and OLED themes the home screen lit up
     * with twelve pale blocks. These are the same twelve steps inverted.
     */
    private static final int[][] DARK = {
            { 0xFF1E1E20, 0xFF191919, 0xFF131314 },
            { 0xFF212123, 0xFF1C1C1E, 0xFF161618 },
            { 0xFF1C1C1E, 0xFF171718, 0xFF121213 },
            { 0xFF242427, 0xFF1E1E21, 0xFF18181A },
            { 0xFF1F1F21, 0xFF1A1A1C, 0xFF141415 },
            { 0xFF222225, 0xFF1D1D1F, 0xFF171719 },
            { 0xFF1B1B1C, 0xFF161617, 0xFF111112 },
            { 0xFF262629, 0xFF202023, 0xFF1A1A1D },
            { 0xFF202022, 0xFF1B1B1D, 0xFF151516 },
            { 0xFF1D1D1F, 0xFF18181A, 0xFF131314 },
            { 0xFF232326, 0xFF1E1E20, 0xFF18181B },
            { 0xFF1F1F22, 0xFF1A1A1C, 0xFF141416 },
    };

    public static final int[][] GRADIENTS = LIGHT;

    public static int[] gradient(int i) {
        return (dark ? DARK : LIGHT)[wrap(i)];
    }

    private static int wrap(int i) {
        int n = LIGHT.length;
        return ((i % n) + n) % n;
    }

    /** Ink reads against the tile's own value, so it has to follow the theme. */
    public static int inkOn(int gradientIndex) {
        return dark ? 0xFFEDEDEF : 0xFF1B1B1F;
    }

    public static int subInkOn(int gradientIndex) {
        return dark ? 0x99EDEDEF : 0x991B1B1F;
    }

    /** A translucent chip behind an icon so it reads against the tile. */
    public static int chipOn(int gradientIndex) {
        return dark ? 0x1AFFFFFF : 0x0D000000;
    }

    /**
     * Ambient shadow. It used to be tinted toward each tile's hue so tiles
     * "floated in their own colour"; with no hue left to borrow it is plain
     * depth, and much lighter, because a neutral shadow at the old strength
     * reads as grime rather than lift.
     */
    public static int shadowOn(int gradientIndex) {
        return dark ? 0x59000000 : 0x1F000000;
    }

    public static final float RADIUS = 28f;   // dp
    public static final float GAP = 10f;
    public static final int COLS = 6;
}
