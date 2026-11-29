/* Adapted from Nezumi v1.8.1, GPLv3; local TP75 options, no upstream logger. See THIRD-PARTY-NOTICES.md. */
package tp75.extension.zalo.chat;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import tp75.extension.zalo.NezumiOptions;
import android.view.View;
import java.lang.reflect.Method;

/**
 * Applies Zalo's own "Chọn cách mở link" choice (Settings > Privacy) to every link surface.
 * Only active when the user picked "Mở bằng trình duyệt web"; with the default "Mở bằng Zalo"
 * every method here reports "not handled" so the original code runs unchanged.
 * Zalo's own hosts (zalo.me, zaloapp.com and their subdomains) always stay in-app.
 */
public final class ExternalLinks {
    /** Zalo's per-account preference key; 0 = web browser, 1 = Zalo (default). */
    private static final String JUMP_LINK_MODE_KEY = "JUMP_LINK_MODE_SETTING_${UserID}";
    private static final int MODE_BROWSER = 0;
    private static final int MODE_ZALO = 1;

    private ExternalLinks() { }

    /**
     * Patch-generated body: reads the setting exactly like Zalo's link opener
     * (preference-key resolver + int preference getter, using {@code fallback} as default).
     * Do not call with a fallback other than {@link #MODE_ZALO}.
     */
    public static int jumpLinkMode(String key, int fallback) {
        return fallback;
    }

    /** Patch-generated body: Zalo's plain ACTION_VIEW opener (shows its own toast on failure). */
    public static void openInBrowser(Context context, String url) { }

    public static boolean isBrowserMode() {
        if (!NezumiOptions.isExternalLinksEnabled()) return false;
        try {
            return jumpLinkMode(JUMP_LINK_MODE_KEY, MODE_ZALO) == MODE_BROWSER;
        } catch (Exception | LinkageError failure) {
            return false;
        }
    }

    /**
     * Replacement result for Zalo's "is this a Zalo-controlled domain" check.
     * Returns -1 to run the original check (setting = Zalo), otherwise 1 for Zalo hosts, 0 for others.
     */
    public static int zaloDomainOverride(String url) {
        if (!isHttpUrl(url) || !isBrowserMode()) return -1;
        return isZaloLink(url) ? 1 : 0;
    }

    /**
     * Opens {@code url} in the external browser when the setting is "web browser", the URL is
     * http(s) and not a Zalo host. Returns false (caller continues with the original code) otherwise.
     *
     * @param host a Context, a View, or a Zalo screen/fragment exposing a public getContext().
     */
    public static boolean openExternally(Object host, String url) {
        try {
            if (url == null) return false;
            String trimmed = url.trim();
            if (!isHttpUrl(trimmed) || isZaloLink(trimmed) || !isBrowserMode()) return false;
            Activity activity = activityOf(contextOf(host));
            if (activity == null) return false;
            openInBrowser(activity, trimmed);
            return true;
        } catch (Exception | LinkageError failure) {
            return false;
        }
    }

    static boolean isHttpUrl(String url) { return ExternalLinkPolicy.isHttpUrl(url); }
    static boolean isZaloLink(String url) { return ExternalLinkPolicy.isZaloLink(url); }

    private static Activity activityOf(Context context) {
        for (int depth = 0; context != null && depth < 16; depth++) {
            if (context instanceof Activity) return (Activity) context;
            if (!(context instanceof ContextWrapper)) return null;
            Context base = ((ContextWrapper) context).getBaseContext();
            if (base == context) return null;
            context = base;
        }
        return null;
    }

    private static Context contextOf(Object host) {
        if (host == null) return null;
        if (host instanceof Context) return (Context) host;
        if (host instanceof View) return ((View) host).getContext();
        try {
            Method getContext = host.getClass().getMethod("getContext");
            Object context = getContext.invoke(host);
            return context instanceof Context ? (Context) context : null;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            return null;
        }
    }
}
