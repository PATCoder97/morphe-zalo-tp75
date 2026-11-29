/* SPDX-License-Identifier: GPL-3.0-only */
package tp75.extension.zalo.call;

/** Android-free call generation guard. Accessed only on the main thread. */
public final class AutoRecordingState {
    private int generation;
    private boolean active;
    private boolean started;

    public int begin() {
        generation++;
        active = true;
        started = false;
        return generation;
    }

    public void end() {
        generation++;
        active = false;
        started = false;
    }

    public void pause() {
        generation++;
        started = false;
    }

    public int generation() { return generation; }

    public boolean mayStart(int token, boolean enabled, boolean connected) {
        return token == generation && active && !started && enabled && connected;
    }

    public boolean markStarted(int token, boolean enabled, boolean connected) {
        if (!mayStart(token, enabled, connected)) return false;
        started = true;
        return true;
    }
}
