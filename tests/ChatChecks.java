/* SPDX-License-Identifier: GPL-3.0-only */
import tp75.extension.zalo.chat.ExternalLinkPolicy;
import tp75.extension.zalo.chat.SeenBypass;
import java.util.concurrent.atomic.AtomicBoolean;

public final class ChatChecks {
    private static void check(boolean result) { if (!result) throw new AssertionError(); }

    public static void main(String[] args) throws Exception {
        for (String url : new String[]{"https://zalo.me/user", " HTTPS://CHAT.ZALOAPP.COM:443/x ", "https://zalo.me./a"}) {
            check(ExternalLinkPolicy.isHttpUrl(url));
            check(ExternalLinkPolicy.isZaloLink(url));
        }
        for (String url : new String[]{"https://example.org/x", "https://zalo.me.example.org", "https://notzalo.me", "https://zalo.me@evil.example/x"}) {
            check(ExternalLinkPolicy.isHttpUrl(url));
            check(!ExternalLinkPolicy.isZaloLink(url));
        }
        for (String url : new String[]{null, "", "javascript:alert(1)", "intent://example.org", "file:///sdcard/x", "https://", "https://bad host/x", "https://zalo.me\\@evil.example"}) {
            check(!ExternalLinkPolicy.isHttpUrl(url));
            check(!ExternalLinkPolicy.isZaloLink(url));
        }
        check(!SeenBypass.isActive());
        SeenBypass.run(() -> {
            check(SeenBypass.isActive());
            SeenBypass.run(() -> check(SeenBypass.isActive()));
            check(SeenBypass.isActive());
            AtomicBoolean inherited = new AtomicBoolean(true);
            Thread worker = new Thread(() -> inherited.set(SeenBypass.isActive()));
            worker.start(); worker.join();
            check(!inherited.get());
        });
        check(!SeenBypass.isActive());
        try {
            SeenBypass.run(() -> { throw new Exception("fixture"); });
            throw new AssertionError("exception swallowed");
        } catch (Exception expected) { check(expected.getMessage().equals("fixture")); }
        check(!SeenBypass.isActive());
        System.out.println("PASS HTTP URI/domain policy and manual-seen bypass isolation/nesting/exception cleanup");
    }
}
