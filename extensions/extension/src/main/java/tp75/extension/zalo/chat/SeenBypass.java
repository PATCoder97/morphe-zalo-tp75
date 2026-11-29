/* SPDX-License-Identifier: GPL-3.0-only */
package tp75.extension.zalo.chat;

/** A manual acknowledgement may bypass privacy only on its sending thread, during that call. */
public final class SeenBypass {
    private static final ThreadLocal<Boolean> ACTIVE = new ThreadLocal<>();
    private SeenBypass() { }

    public interface Action { void run() throws Exception; }
    public static boolean isActive() { return Boolean.TRUE.equals(ACTIVE.get()); }

    public static void run(Action action) throws Exception {
        Boolean previous = ACTIVE.get();
        ACTIVE.set(Boolean.TRUE);
        try { action.run(); }
        finally {
            if (previous == null) ACTIVE.remove();
            else ACTIVE.set(previous);
        }
    }
}
