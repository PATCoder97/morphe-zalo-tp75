/* SPDX-License-Identifier: GPL-3.0-only */
package tp75.extension.zalo;

import android.content.Context;

/** Optional UI/privacy switches; new options remain off until the user enables them. */
public final class NezumiOptions {
    public static final String BUSINESS = "hide_business_box";
    public static final String MEDIA = "hide_media_box";
    public static final String TYPING = "hide_text_typing";
    public static final String READ_RECEIPTS = "hide_read_receipts";
    public static final String MARK_READ_BUTTON = "show_mark_as_read_button";
    public static final String ORIGINAL_PHOTOS = "original_photo_quality";
    public static final String EXTERNAL_LINKS = "external_browser_links";
    private NezumiOptions() { }

    public static boolean enabled(Context context, String key) {
        if (context == null) return false;
        try { return context.getSharedPreferences("tp75_settings", Context.MODE_PRIVATE).getBoolean(key, false); }
        catch (RuntimeException unavailablePreferences) { return false; }
    }

    public static void setEnabled(Context context, String key, boolean value) {
        if (BUSINESS.equals(key) || MEDIA.equals(key) || TYPING.equals(key)
                || READ_RECEIPTS.equals(key) || MARK_READ_BUTTON.equals(key)
                || ORIGINAL_PHOTOS.equals(key) || EXTERNAL_LINKS.equals(key)) {
            context.getSharedPreferences("tp75_settings", Context.MODE_PRIVATE).edit().putBoolean(key, value).apply();
        }
    }

    public static boolean isBusinessBoxHidden(Context context) { return enabled(context, BUSINESS); }
    public static boolean isMediaBoxHidden(Context context) { return enabled(context, MEDIA); }
    public static boolean isTypingHidden(Context context) { return enabled(context, TYPING); }
    public static boolean isReadReceiptsHidden(Context context) { return enabled(context, READ_RECEIPTS); }
    public static boolean isMarkAsReadButtonShown(Context context) {
        if (context == null) return false;
        try { return context.getSharedPreferences("tp75_settings", Context.MODE_PRIVATE).getBoolean(MARK_READ_BUTTON, true); }
        catch (RuntimeException unavailablePreferences) { return false; }
    }

    private static Context appContext() {
        try {
            return (Context) Class.forName("com.zing.zalo.MainApplication").getMethod("getAppContext").invoke(null);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailableContext) {
            return null;
        }
    }
    public static boolean isOriginalPhotosEnabled() { return enabled(appContext(), ORIGINAL_PHOTOS); }
    public static boolean isExternalLinksEnabled() { return enabled(appContext(), EXTERNAL_LINKS); }
}
