/* SPDX-License-Identifier: GPL-3.0-only */
package tp75.extension.zalo.call;

import java.text.Normalizer;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Android-free safe filename builder. The displayed peer name is kept only in this filename. */
public final class RecordingName {
    private RecordingName() { }

    public static String base(String displayName, boolean outgoing, long when) {
        String name = displayName == null ? "" : Normalizer.normalize(displayName, Normalizer.Form.NFC)
            .replaceAll("[\\\\/:*?\"<>|\\p{C}]", " ").replaceAll("\\s+", "_")
            .replaceAll("^[._]+|[._]+$", "");
        int length = name.codePointCount(0, name.length());
        if (length > 40) name = name.substring(0, name.offsetByCodePoints(0, 40));
        name = name.replaceAll("[._]+$", "");
        if (name.isEmpty()) name = "call";
        return name + "_" + (outgoing ? "out" : "in") + "_"
            + new SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.US).format(new Date(when));
    }
}
