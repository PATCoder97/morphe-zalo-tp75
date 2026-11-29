/* GPLv3; video holder hide/restore adapted from Zeldris v1.14.0 NewsfeedPromotions.java.
 * TP75 switches, video-only filter and no upstream logger. See THIRD-PARTY-NOTICES.md.
 */
package tp75.extension.zalo.ads;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public final class AdHooks {
    public static final String MESSAGES = "hide_message_ads";
    public static final String FEED = "hide_feed_ads";
    public static final String VIDEOS = "hide_suggested_videos";
    public static final String NOTIFICATIONS = "filter_promo_notifications";
    private static final Map<View, Hidden> HIDDEN = new WeakHashMap<>();

    private AdHooks() { }

    private static final class Hidden {
        final int height;
        final int visibility;
        Hidden(View view) { height = view.getLayoutParams().height; visibility = view.getVisibility(); }
    }

    public static boolean enabled(Context context, String key) {
        if (context == null) return false;
        try { return context.getSharedPreferences("tp75_settings", Context.MODE_PRIVATE).getBoolean(key, true); }
        catch (RuntimeException unavailablePreferences) { return false; }
    }

    public static void setEnabled(Context context, String key, boolean enabled) {
        if (!MESSAGES.equals(key) && !FEED.equals(key) && !VIDEOS.equals(key) && !NOTIFICATIONS.equals(key)) return;
        context.getSharedPreferences("tp75_settings", Context.MODE_PRIVATE).edit().putBoolean(key, enabled).apply();
    }

    public static boolean isMessageAdsHidden(Context context) { return enabled(context, MESSAGES); }

    private static Context app() {
        try { return (Context) Class.forName("com.zing.zalo.MainApplication").getMethod("getAppContext").invoke(null); }
        catch (ReflectiveOperationException | RuntimeException unavailableContext) { return null; }
    }

    public static List<?> filterFeedAds(List<?> items) {
        return AdPolicy.filterFeed(items, enabled(app(), FEED));
    }

    /** Called only in the two validated SOCIAL_STORY / ZALO_VIDEO dispatcher arms. */
    public static boolean filterPromoNotifications() { return enabled(app(), NOTIFICATIONS); }

    public static boolean hideSuggestedVideo(Object holder) {
        if (holder == null || !"yv9".equals(holder.getClass().getName())) return false;
        try {
            Object itemView;
            try { itemView = holder.getClass().getField("a").get(holder); }
            catch (NoSuchFieldException missing) { itemView = holder.getClass().getField("itemView").get(holder); }
            if (!(itemView instanceof View)) return false;
            View view = (View) itemView;
            ViewGroup.LayoutParams layout = view.getLayoutParams();
            if (layout == null) return false;
            if (AdPolicy.isVideoSection(holder, enabled(view.getContext(), VIDEOS))) {
                if (!HIDDEN.containsKey(view)) HIDDEN.put(view, new Hidden(view));
                layout.height = 0;
                view.setLayoutParams(layout);
                view.setVisibility(View.GONE);
                return true;
            }
            Hidden previous = HIDDEN.remove(view);
            if (previous != null) {
                layout.height = previous.height;
                view.setLayoutParams(layout);
                view.setVisibility(previous.visibility);
            }
        } catch (ReflectiveOperationException | RuntimeException unknownHolder) { }
        return false;
    }
}
