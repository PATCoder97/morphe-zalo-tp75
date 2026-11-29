/* SPDX-License-Identifier: GPL-3.0-only
 * Native bridge identifiers and lifecycle adapted from Zensetting zen.19 / Nezumi v1.8.1.
 * TP75 controller: no upstream logger or recording library; snapshots the native call display name.
 */
package tp75.extension.zalo.call;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.Toast;
import java.io.File;
import java.lang.reflect.Method;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class CallRecorder {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final AutoRecordingState STATE = new AutoRecordingState();
    private static final ExecutorService SAVER = Executors.newSingleThreadExecutor();
    private static final String PREFS = "tp75_settings";
    private static final String ENABLED = "auto_call_recording";
    private static volatile boolean recording;
    private static volatile boolean ended = true;
    private static volatile long startedElapsed;
    private static Context application;
    private static Runnable pending;
    private static Object recordingPeer;
    private static File recordingFile;
    private static String recordingName;
    private static boolean outgoing;
    private static long startedWallTime;

    private CallRecorder() { }

    public static boolean enabled(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(ENABLED, false);
    }

    public static void setEnabled(Context context, boolean value) {
        Context app = context.getApplicationContext();
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(ENABLED, value).apply();
        MAIN.post(() -> {
            application = app != null ? app : context;
            cancelPending();
            if (!value) {
                STATE.pause();
                stop();
            }
            else schedule();
        });
    }

    public static void onMakeCall() { begin(true); }
    public static void onIncomingCall() { begin(false); }

    private static void begin(boolean isOutgoing) {
        ended = false;
        MAIN.post(() -> {
            cancelPending();
            stop();
            STATE.begin();
            outgoing = isOutgoing;
        });
    }

    public static void onCallState(int state) {
        if (state == 6) onCallEnded();
        else MAIN.post(CallRecorder::schedule);
    }

    public static void onCallEnded() {
        ended = true;
        // Stop before returning to Zalo's teardown callback: posting native stop
        // could leave a freed peer pointer by the time the main thread handles it.
        stop();
        MAIN.post(() -> {
            STATE.end();
            cancelPending();
        });
    }

    private static Context appContext() {
        if (application != null) return application;
        try {
            Context value = (Context) Class.forName("com.zing.zalo.MainApplication")
                .getMethod("getAppContext").invoke(null);
            if (value != null) application = value.getApplicationContext();
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
        return application;
    }

    private static void cancelPending() {
        if (pending != null) MAIN.removeCallbacks(pending);
        pending = null;
    }

    private static void schedule() {
        Context app = appContext();
        int token = STATE.generation();
        if (ended || app == null || pending != null || !STATE.mayStart(token, enabled(app), true)) return;
        pending = new Runnable() {
            private int remaining = 40;
            @Override public void run() {
                if (pending != this) return;
                boolean allowed = enabled(app);
                if (ended || !STATE.mayStart(token, allowed, true)) { pending = null; return; }
                if (connected()) {
                    Object peer = peer();
                    if (peer != null && start(app, peer)) {
                        STATE.markStarted(token, allowed, true);
                        pending = null;
                        return;
                    }
                }
                if (--remaining > 0) MAIN.postDelayed(this, 250);
                else {
                    pending = null;
                    if (connected()) toast(app, "TP75: Không thể bắt đầu ghi âm cuộc gọi này");
                }
            }
        };
        MAIN.post(pending);
    }

    public static boolean isRecording() { return recording; }
    public static long elapsedMs() {
        return recording ? Math.max(0, SystemClock.elapsedRealtime() - startedElapsed) : 0;
    }

    private static synchronized boolean start(Context app, Object peer) {
        if (ended || !enabled(app) || !connected()) return false;
        File file = null;
        try {
            File dir = new File(app.getCacheDir(), "tp75_call_rec");
            if (!dir.isDirectory() && !dir.mkdirs()) throw new IllegalStateException("Recording cache unavailable");
            file = File.createTempFile("call-", ".wav", dir);
            String name = callerName(app);
            nativeRecord(peer, true, file.getAbsolutePath());
            recordingPeer = peer;
            recordingFile = file;
            recordingName = name;
            startedWallTime = System.currentTimeMillis();
            startedElapsed = SystemClock.elapsedRealtime();
            recording = true;
            return true;
        } catch (ReflectiveOperationException | RuntimeException | java.io.IOException failure) {
            if (file != null) file.delete();
            return false;
        }
    }

    private static synchronized void stop() {
        if (!recording) return;
        Context app = appContext();
        File wav = recordingFile;
        Object peer = recordingPeer;
        long when = startedWallTime;
        boolean wasOutgoing = outgoing;
        String name = recordingName;
        recording = false;
        recordingPeer = null;
        recordingFile = null;
        recordingName = null;
        try {
            nativeRecord(peer, false, "");
        } catch (ReflectiveOperationException | RuntimeException failure) {
            toast(app, "TP75: Lỗi dừng ghi âm; bản ghi có thể chưa đầy đủ");
        }
        if (app == null || wav == null) return;
        SAVER.execute(() -> {
            try {
                Thread.sleep(400); // Give Zalo's native writer time to finish its WAV header.
                RecordingSaver.save(app, wav, name, wasOutgoing, when, 2000);
            } catch (InterruptedException failure) {
                Thread.currentThread().interrupt();
                toast(app, "TP75: Lưu bản ghi bị gián đoạn; tệp tạm được giữ lại");
            } catch (RuntimeException failure) {
                toast(app, "TP75: Không lưu được bản ghi; tệp tạm được giữ lại");
            }
        });
    }

    /** Native call-model display name (Nezumi v1.8.1 b(Context), d()); no separate contacts query. */
    private static String callerName(Context context) {
        try {
            Object callback = Class.forName("vsv").getMethod("d").invoke(null);
            if (callback == null) return null;
            Object model = callback.getClass().getMethod("c").invoke(callback);
            if (model == null) return null;
            try {
                Object value = model.getClass().getMethod("b", Context.class).invoke(model, context);
                if (value instanceof String && !((String) value).trim().isEmpty()) return (String) value;
            } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailableDisplayName) {
                // Older host configurations may only supply the fallback call name.
            }
            Object value = model.getClass().getMethod("d").invoke(model);
            return value instanceof String ? (String) value : null;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailableCallName) {
            return null;
        }
    }

    private static boolean connected() {
        try {
            Object callback = Class.forName("vsv").getMethod("d").invoke(null);
            if (callback == null) return false;
            Object model = callback.getClass().getMethod("c").invoke(callback);
            return model != null && Boolean.TRUE.equals(model.getClass().getMethod("n").invoke(model));
        } catch (ReflectiveOperationException | RuntimeException failure) { return false; }
    }

    private static Object peer() {
        try {
            Object holder = Class.forName("dx2").getMethod("a").invoke(null);
            return holder == null ? null : holder.getClass().getField("a").get(holder);
        } catch (ReflectiveOperationException | RuntimeException failure) { return null; }
    }

    private static void nativeRecord(Object peer, boolean start, String path) throws ReflectiveOperationException {
        if (peer == null) return;
        long pointer = peer.getClass().getField("e").getLong(peer);
        if (pointer == 0) throw new IllegalStateException("No call peer");
        Method method = Class.forName("com.vng.zing.vn.zrtc.PeerJNI")
            .getMethod("zrtc_peer_start_record_audio", long.class, boolean.class, String.class);
        Object result = method.invoke(null, pointer, start, path);
        if (Boolean.FALSE.equals(result)) throw new IllegalStateException("Native recorder rejected operation");
    }

    static void toast(Context context, String text) {
        if (context != null) MAIN.post(() -> Toast.makeText(context, text, Toast.LENGTH_LONG).show());
    }
}
