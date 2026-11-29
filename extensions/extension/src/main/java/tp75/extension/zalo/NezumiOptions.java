/* SPDX-License-Identifier: GPL-3.0-only */
package tp75.extension.zalo;

import android.content.Context;

/** Optional UI/privacy switches; new options remain off until the user enables them. */
public final class NezumiOptions {
    public static final String BUSINESS = "hide_business_box";
    public static final String MEDIA = "hide_media_box";
    public static final String TYPING = "hide_text_typing";
    private NezumiOptions() { }

    public static boolean enabled(Context context, String key) {
        if (context == null) return false;
        try { return context.getSharedPreferences("tp75_settings", Context.MODE_PRIVATE).getBoolean(key, false); }
        catch (RuntimeException unavailablePreferences) { return false; }
    }

    public static void setEnabled(Context context, String key, boolean value) {
        if (BUSINESS.equals(key) || MEDIA.equals(key) || TYPING.equals(key)) {
            context.getSharedPreferences("tp75_settings", Context.MODE_PRIVATE).edit().putBoolean(key, value).apply();
        }
    }

    public static boolean isBusinessBoxHidden(Context context) { return enabled(context, BUSINESS); }
    public static boolean isMediaBoxHidden(Context context) { return enabled(context, MEDIA); }
    public static boolean isTypingHidden(Context context) { return enabled(context, TYPING); }
}
