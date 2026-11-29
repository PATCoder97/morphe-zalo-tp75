/* SPDX-License-Identifier: GPL-3.0-only */
package tp75.extension.zalo.chat;

import java.net.URI;
import java.util.Locale;

/** URI parsing only; this class never connects to a server. */
public final class ExternalLinkPolicy {
    private ExternalLinkPolicy() { }

    private static String host(String input) {
        if (input == null) return null;
        try {
            URI uri = URI.create(input.trim());
            String scheme = uri.getScheme();
            if (!"https".equalsIgnoreCase(scheme) && !"http".equalsIgnoreCase(scheme)) return null;
            String host = uri.getHost();
            if (host == null || host.isEmpty()) return null;
            host = host.toLowerCase(Locale.ROOT);
            while (host.endsWith(".")) host = host.substring(0, host.length() - 1);
            return host.isEmpty() ? null : host;
        } catch (IllegalArgumentException malformed) {
            return null;
        }
    }

    public static boolean isHttpUrl(String url) { return host(url) != null; }

    public static boolean isZaloLink(String url) {
        String host = host(url);
        return host != null && (host.equals("zalo.me") || host.endsWith(".zalo.me")
            || host.equals("zaloapp.com") || host.endsWith(".zaloapp.com"));
    }
}
