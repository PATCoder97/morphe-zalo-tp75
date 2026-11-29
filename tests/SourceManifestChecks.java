/* SPDX-License-Identifier: GPL-3.0-only */
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

/** Mirrors the LocalDateTime.parse call in Morphe Manager's ReleaseAsset serializer. */
public final class SourceManifestChecks {
    public static void main(String[] args) {
        if (args.length != 1) throw new IllegalArgumentException("Expected manifest created_at");
        LocalDateTime.parse(args[0]);
        try {
            LocalDateTime.parse("2026-11-29T08:40:20Z");
            throw new AssertionError("Regression fixture must fail Morphe's date parser");
        } catch (DateTimeParseException expected) {
            // The previous manifest used this UTC-offset form, which Morphe rejects.
        }
        System.out.println("PASS Morphe LocalDateTime parser and rejected Z-suffix regression");
    }
}
