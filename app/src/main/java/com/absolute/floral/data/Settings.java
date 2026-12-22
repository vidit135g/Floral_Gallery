package com.absolute.floral.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.net.Uri;
import android.preference.PreferenceManager;
import android.util.Log;

import com.absolute.floral.R;
import com.absolute.floral.styles.Cards;
import com.absolute.floral.styles.Cards2;
import com.absolute.floral.styles.List;
import com.absolute.floral.styles.NestedRecyclerView;
import com.absolute.floral.styles.Parallax;
import com.absolute.floral.styles.Style;
import com.absolute.floral.themes.BlackTheme;
import com.absolute.floral.themes.DarkTheme;
import com.absolute.floral.themes.LightTheme;
import com.absolute.floral.themes.Theme;
import com.absolute.floral.util.SortUtil;

public class Settings {

    public static final int DEFAULT_COLUMN_COUNT = 4;
    private static final String PREF_KEY_HIDDEN_FOLDERS = "HIDDEN_FOLDERS";

    private String theme;
    private boolean storageRetriever;
    private int style;
    private int columnCount;
    private int sort_albums_by;
    private int sort_album_by;
    private boolean hiddenFolders;
    private boolean showVideos;
    private boolean use8BitColor;
    private boolean cameraShortcut;
    private Uri removableStorageTreeUri;
    private boolean virtualDirectories;
    @SuppressWarnings("FieldCanBeLocal")
    private boolean fadeImages = false;
    private boolean showAnimations;
    private boolean maxBrightness;
    private float prevBrightness;
    private boolean autoPlayMotion = true;
    private boolean loopVideos = true;

    private static Settings instance;

    public static Settings getInstance(Context context) {
        if (instance == null) {
            instance = new Settings(context);
        }
        return instance;
    }

    private Settings(Context context) {
        SharedPreferences sharedPreferences
                = PreferenceManager.getDefaultSharedPreferences(context);

        theme = sharedPreferences.getString(
                context.getString(R.string.pref_key_theme),
                context.getString(R.string.LIGHT_THEME_NAME));

        storageRetriever = sharedPreferences.getBoolean(
                context.getString(R.string.pref_key_media_retriever),
                false);

        style = sharedPreferences.getInt(
                context.getString(R.string.pref_key_style),
                context.getResources().getInteger(R.integer.STYLE_PARALLAX_VALUE));

        columnCount = sharedPreferences.getInt(
                context.getString(R.string.pref_key_column_count),
                DEFAULT_COLUMN_COUNT);

        sort_albums_by = sharedPreferences.getInt(
                context.getString(R.string.pref_key_sort_albums),
                SortUtil.BY_NAME);

        sort_album_by = sharedPreferences.getInt(
                context.getString(R.string.pref_key_sort_album),
                SortUtil.BY_DATE);

        showVideos = sharedPreferences.getBoolean(
                context.getString(R.string.pref_key_show_videos),
                true);

        hiddenFolders = sharedPreferences.getBoolean
                (PREF_KEY_HIDDEN_FOLDERS, false);

        use8BitColor = sharedPreferences.getBoolean(
                context.getString(R.string.pref_key_8_bit_color),
                false);

        cameraShortcut = sharedPreferences.getBoolean(
                context.getString(R.string.pref_key_camera_shortcut),
                true);

        removableStorageTreeUri = Uri.parse(sharedPreferences.getString(
                context.getString(R.string.pref_key_removable_storage_treeUri),
                ""));

        virtualDirectories = sharedPreferences.getBoolean(
                context.getString(R.string.pref_key_virtual_directories),
                true);

        showAnimations = sharedPreferences.getBoolean(
                context.getString(R.string.pref_key_animations),
                true);

        maxBrightness = sharedPreferences.getBoolean(
                context.getString(R.string.pref_key_max_brightness),
                false);

        autoPlayMotion = sharedPreferences.getBoolean("pref_key_autoplay_motion", true);
        loopVideos = sharedPreferences.getBoolean("pref_key_loop_videos", true);
    }

    /* ---- Apple-Photos Settings sheet: persisting setters ---- */

    public String getProfileName(Context c) {
        return PreferenceManager.getDefaultSharedPreferences(c)
                .getString("pref_profile_name", "Vidit Gupta");
    }
    public void setProfileName(Context c, String v) {
        saveString(c, "pref_profile_name", v == null ? "" : v.trim());
    }

    public boolean autoPlayMotion() { return autoPlayMotion; }
    public void setAutoPlayMotion(Context c, boolean v) {
        autoPlayMotion = v; saveBoolean(c, "pref_key_autoplay_motion", v);
    }

    public boolean loopVideos() { return loopVideos; }
    public void setLoopVideos(Context c, boolean v) {
        loopVideos = v; saveBoolean(c, "pref_key_loop_videos", v);
    }

    public void useStorageRetriever(Context c, boolean v) {
        storageRetriever = v; saveBoolean(c, c.getString(R.string.pref_key_media_retriever), v);
    }
    public void use8BitColor(Context c, boolean v) {
        use8BitColor = v; saveBoolean(c, c.getString(R.string.pref_key_8_bit_color), v);
    }
    public void setCameraShortcut(Context c, boolean v) {
        cameraShortcut = v; saveBoolean(c, c.getString(R.string.pref_key_camera_shortcut), v);
    }
    public void showAnimations(Context c, boolean v) {
        showAnimations = v; saveBoolean(c, c.getString(R.string.pref_key_animations), v);
    }
    public void showVideos(Context c, boolean v) {
        showVideos = v; saveBoolean(c, c.getString(R.string.pref_key_show_videos), v);
    }
    public void setMaxBrightness(Context c, boolean v) {
        maxBrightness = v; saveBoolean(c, c.getString(R.string.pref_key_max_brightness), v);
    }
    public void setTheme(Context c, String v) {
        theme = v; saveString(c, c.getString(R.string.pref_key_theme), v);
    }

    /*Getter & Setter*/
    public String getTheme() {
        return theme;
    }

    public Theme getThemeInstance(Context context) {
        String theme = getTheme();
        Resources res = context.getResources();

            if (theme.equals(res.getString(R.string.BLACK_THEME_VALUE))) {
                return new BlackTheme();
            } else if (theme.equals("DARK")
                    || theme.equals(res.getString(R.string.DARK_THEME_VALUE))) {
                return new DarkTheme();
            } else {
                return new LightTheme();
            }

    }

    public void setTheme(String theme) {
        this.theme = theme;
    }

    public boolean useStorageRetriever() {
        return storageRetriever;
    }

    public void useStorageRetriever(boolean storageRetriever) {
        this.storageRetriever = storageRetriever;
    }

    public int getStyle(Context context, boolean pickPhotos) {
        if (pickPhotos && style == NestedRecyclerView.getValue(context)) {
            return Cards2.getValue(context);
        }
        return style;
    }

    public void setStyle(int style) {
        this.style = style;
    }

    public Style getStyleInstance(Context context, boolean pickPhotos) {
        int style = getStyle(context, pickPhotos);
        return getStyleInstance(context, style);
    }

    public Style getStyleInstance(Context context, int style) {
        if (style == Parallax.getValue(context)) {
            return new NestedRecyclerView();
        } else if (style == Cards.getValue(context)) {
            return new Cards();
        } else if (style == Cards2.getValue(context)) {
            return new Cards2();
        } else if (style == NestedRecyclerView.getValue(context)) {
            return new NestedRecyclerView();
        } else if (style == List.getValue(context)) {
            return new List();
        }
        // a value saved by an older release: fall back to the default style,
        // returning null here crashed MainActivity.onCreate
        return new NestedRecyclerView();
    }

    public int getColumnCount(Context context) {
        if (columnCount == 0) {
            columnCount = DEFAULT_COLUMN_COUNT;
        }

        boolean landscape = context.getResources().getBoolean(R.bool.landscape);
        if (landscape) {
            return columnCount + 1;
        }
        return columnCount;
    }

    public int getRealColumnCount() {
        if (columnCount == 0) {
            columnCount = DEFAULT_COLUMN_COUNT;
        }
        return columnCount;
    }

    public void setColumnCount(int columnCount) {
        this.columnCount = columnCount;
    }

    public int sortAlbumsBy() {
        return sort_albums_by;
    }

    public void sortAlbumsBy(Context context, int sort_albums_by) {
        this.sort_albums_by = sort_albums_by;

        String key = context.getString(R.string.pref_key_sort_albums);
        saveInt(context, key, sort_albums_by);
    }

    public int sortAlbumBy() {
        return sort_album_by;
    }

    public void sortAlbumBy(Context context, int sort_album_by) {
        this.sort_album_by = sort_album_by;

        String key = context.getString(R.string.pref_key_sort_album);
        saveInt(context, key, sort_album_by);
    }

    public boolean getHiddenFolders() {
        return hiddenFolders;
    }

    public boolean setHiddenFolders(Context context, boolean hiddenFolders) {
        this.hiddenFolders = hiddenFolders;
        saveBoolean(context, PREF_KEY_HIDDEN_FOLDERS, hiddenFolders);
        return hiddenFolders;
    }

    public boolean use8BitColor() {
        return use8BitColor;
    }

    public void use8BitColor(boolean use8BitColor) {
        this.use8BitColor = use8BitColor;
    }

    public boolean getCameraShortcut() {
        return cameraShortcut;
    }

    public void setCameraShortcut(boolean cameraShortcut) {
        this.cameraShortcut = cameraShortcut;
    }

    public boolean showVideos() {
        return showVideos;
    }

    public void showVideos(boolean hideVideos) {
        this.showVideos = hideVideos;
    }

    public Uri getRemovableStorageTreeUri() {
        Log.d("Settings", "getRemovableStorageTreeUri: " + removableStorageTreeUri);
        return removableStorageTreeUri;
    }

    public boolean getVirtualDirectories() {
        return virtualDirectories;
    }

    @SuppressWarnings("unused")
    public void setVirtualDirectories(Context context, boolean virtualDirectories) {
        this.virtualDirectories = virtualDirectories;
        saveBoolean(context, context.getString(R.string.pref_key_virtual_directories),
                virtualDirectories);
    }

    public boolean fadeImages() {
        return fadeImages;
    }

    public boolean noFolderMode() {
        return false;
    }

    public boolean showAnimations() {
        return showAnimations;
    }

    public void showAnimations(boolean showAnimations) {
        this.showAnimations = showAnimations;
    }

    public boolean isMaxBrightness() {
        return maxBrightness;
    }

    public void setMaxBrightness(boolean maxBrightness) {
        this.maxBrightness = maxBrightness;
    }

    public void setPrevBrightness(float prevBrightness) {
        this.prevBrightness = prevBrightness;
    }

    public float getPrevBrightness() {
        return prevBrightness;
    }

    public void setRemovableStorageTreeUri(Context context, Uri removableStorageTreeUri) {
        this.removableStorageTreeUri = removableStorageTreeUri;
        saveString(context,
                context.getString(R.string.pref_key_removable_storage_treeUri),
                removableStorageTreeUri.toString());
    }

    public static void saveInt(Context context, String key, int value) {
        SharedPreferences sharedPreferences
                = PreferenceManager.getDefaultSharedPreferences(context);
        sharedPreferences
                .edit()
                .putInt(key, value)
                .apply();
    }

    private static void saveBoolean(Context context, String key, boolean value) {
        SharedPreferences sharedPreferences
                = PreferenceManager.getDefaultSharedPreferences(context);
        sharedPreferences
                .edit()
                .putBoolean(key, value)
                .apply();
    }

    private static void saveString(Context context, String key, String value) {
        SharedPreferences sharedPreferences
                = PreferenceManager.getDefaultSharedPreferences(context);
        sharedPreferences
                .edit()
                .putString(key, value)
                .apply();
    }

    public static class Utils {
        public static String getThemeName(Context context, String themeValue) {
            int valuesRes = R.array.theme_values;
            int namesRes = R.array.theme_names;
            return getValueName(context, themeValue, valuesRes, namesRes);
        }

        public static String getStyleName(Context context, int styleValue) {
            int valuesRes = R.array.style_values;
            int namesRes = R.array.style_names;
            return getValueName(context, styleValue, valuesRes, namesRes);
        }


        private static String getValueName(Context context, String value,
                                           int valuesRes, int namesRes) {
            String[] values = context.getResources().getStringArray(valuesRes);
            String[] names = context.getResources().getStringArray(namesRes);

            int index = -1;
            for (int i = 0; i < values.length; i++) {
                if (values[i].equals(value)) {
                    index = i;
                    break;
                }
            }

            if (index >= 0) {
                return names[index];
            }
            return "Error";
        }

        private static String getValueName(Context context, int value,
                                           int valuesRes, int namesRes) {
            int[] values = context.getResources().getIntArray(valuesRes);
            String[] names = context.getResources().getStringArray(namesRes);

            int index = -1;
            for (int i = 0; i < values.length; i++) {
                if (values[i] == value) {
                    index = i;
                    break;
                }
            }

            if (index >= 0) {
                return names[index];
            }
            return "Error";
        }
    }
}
