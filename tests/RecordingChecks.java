/* SPDX-License-Identifier: GPL-3.0-only */
import tp75.extension.zalo.call.AutoRecordingState;
import tp75.extension.zalo.call.PcmWave;
import tp75.extension.zalo.call.RecordingName;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;

public final class RecordingChecks {
    private static void check(boolean condition) {
        if (!condition) throw new AssertionError();
    }

    private static byte[] wave() {
        ByteBuffer b = ByteBuffer.allocate(44 + 64000).order(ByteOrder.LITTLE_ENDIAN);
        b.put("RIFF".getBytes()).putInt(b.capacity() - 8).put("WAVEfmt ".getBytes());
        b.putInt(16).putShort((short) 1).putShort((short) 1).putInt(16000);
        b.putInt(32000).putShort((short) 2).putShort((short) 16);
        b.put("data".getBytes()).putInt(64000);
        return b.array();
    }

    private static PcmWave parse(byte[] data) throws IOException {
        Path p = Files.createTempFile("tp75-wave-check-", ".wav");
        try { Files.write(p, data); return PcmWave.parse(p.toFile()); }
        finally { Files.delete(p); }
    }

    private static void rejects(byte[] data) throws IOException {
        try { parse(data); throw new AssertionError("Malformed WAV was accepted"); }
        catch (IOException expected) { }
    }

    public static void main(String[] args) throws Exception {
        String named = RecordingName.base("Nguyễn Văn An", true, 0);
        check(named.startsWith("Nguyễn_Văn_An_out_"));
        check(named.matches("Nguyễn_Văn_An_out_[0-9]{8}_[0-9]{6}_[0-9]{3}"));
        check(RecordingName.base("Nguye\u0302\u0303n", false, 0).startsWith("Nguyễn_in_"));
        for (String name : new String[]{null, "", "  ", ".._", "\n\t\u202e"}) {
            check(RecordingName.base(name, false, 0).startsWith("call_in_"));
        }
        String sanitized = RecordingName.base("../A/B\\C:*?\"<>|\u0000", true, 0);
        check(sanitized.startsWith("A_B_C_out_"));
        check(!sanitized.contains("/") && !sanitized.contains("\\") && !sanitized.startsWith("."));
        String emojiName = "😀".repeat(45);
        String bounded = RecordingName.base(emojiName, true, 0).split("_out_")[0];
        check(bounded.codePointCount(0, bounded.length()) == 40);
        check(!Character.isHighSurrogate(bounded.charAt(bounded.length() - 1)));
        check(RecordingName.base("a".repeat(41), false, 0).startsWith("a".repeat(40) + "_in_"));
        System.out.println("PASS recording names: Vietnamese normalization, unsafe/empty names, Unicode length and direction/timestamp");
        AutoRecordingState state = new AutoRecordingState();
        check(!state.mayStart(state.generation(), true, true)); // No call.
        int first = state.begin();
        check(!state.mayStart(first, false, true)); // Disabled.
        check(!state.mayStart(first, true, false)); // Still ringing.
        check(state.markStarted(first, true, true));
        check(!state.markStarted(first, true, true)); // Repeated connected callback.
        state.pause();
        check(!state.mayStart(first, true, true)); // Invalidates a pending callback on switch-off.
        check(state.markStarted(state.generation(), true, true)); // Re-enable can start a new segment.
        state.end();
        check(!state.mayStart(first, true, true)); // Delayed poll after end.
        int second = state.begin();
        check(!state.markStarted(first, true, true)); // Callback from previous call.
        check(state.mayStart(second, true, true)); // Next call records independently.
        check(!state.mayStart(second, false, true)); // Switch off during pending poll.
        state.end();
        check(!state.markStarted(second, true, true));
        state.pause();
        check(!state.mayStart(state.generation(), true, true)); // Re-enable after hangup must stay idle.

        PcmWave pcm = parse(wave());
        check(pcm.channels == 1 && pcm.sampleRate == 16000 && pcm.dataOffset == 44 && pcm.dataLength == 64000);
        byte[] unfinished = wave();
        ByteBuffer.wrap(unfinished).order(ByteOrder.LITTLE_ENDIAN).putInt(40, 0);
        check(parse(unfinished).dataLength == 64000); // Native teardown left an unfinished header.
        byte[] unsupported = wave();
        unsupported[34] = 8;
        rejects(unsupported); // Do not feed unsupported 8-bit samples into the AAC encoder.
        byte[] wrongFormat = wave();
        wrongFormat[20] = 3;
        rejects(wrongFormat); // Float is not PCM16.
        byte[] shortFmt = wave();
        ByteBuffer.wrap(shortFmt).order(ByteOrder.LITTLE_ENDIAN).putInt(16, 2);
        rejects(shortFmt);
        rejects(new byte[11]);
        byte[] corrupt = wave();
        corrupt[0] = 0;
        rejects(corrupt);
        System.out.println("PASS recording disabled/ringing/end/duplicate/stale-call guards and PCM WAV parsing/rejection");
    }
}
