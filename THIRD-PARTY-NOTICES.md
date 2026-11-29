# Third-party source

TP75 Patches is an independent derivative, compatible with Morphe. It is not an
official Morphe, Nezumi or Zalo release.

The settings fingerprint and bytecode insertion in `Tp75SettingsPatch.kt`, and
the ARM64 native startup compatibility patch in `NativeSignaturePatch.kt`, are
adapted from **Nezumi-2711/morphe-patches**, commit
`007fb4c92d12c748c1727fa291d5d745c1fd7a07` (release v1.8.1).

Upstream files: `patches/src/main/kotlin/app/template/patches/zalo/ChatReactionPickerPatch.kt`
and `NativeSignaturePatch.kt`. The reaction entitlement patch and upstream feature
extensions are not included. The initial TP75 menu extension was newly written. Version 0.1.1 uses the
host native row APIs and drawable names identified in zeldrisho/morphe-patches
v1.14.0 (commit adcf3bcd013389393fbecd1dea2510cea2cd4776), in
ZeldrisSettings.java and ZeldrisSettingsContent.java. No upstream binary or
full extension is included.

Version 0.2.0 adapts the call lifecycle fingerprints and native bridge identifiers
from MrZen287/zensetting-patches v1.8.0-zen.19, commit
`0eb1f0d8c0031cd462a60c32cb60a78510be29fa` (`CallRecordingPatch.kt`,
`CallRecorder.java`, `CallRecordingUi.java`). The TP75 recorder controller is
rewritten with a generation guard, explicit off-by-default preference and no
contact lookup or upstream logger. Logo animation is adapted and extended with
a REC timer overlay. The recording library and other upstream features are excluded.

`RecordingSaver.java` and `PcmWave.java` adapt PCM16 WAV parsing/AAC encoding from
Nezumi v1.8.1 `RecordingSaver.java`, with stricter input checks, timeout, output
cleanup and TP75 destination. GPLv3 and the upstream NOTICE remain applicable.
All changes are provided as source. No upstream extension DEX is copied.

Source: https://github.com/Nezumi-2711/morphe-patches/tree/007fb4c92d12c748c1727fa291d5d745c1fd7a07

The upstream GPLv3 license and additional notices are retained in `LICENSE` and
`NOTICE`. Modified files are identified above and in their file headers.

Version 0.2.1 adapts the full-window settings page pattern and theme detection
from Nezumi v1.8.1 `ZaloUi.java` (`page`, `isDarkMode`). The native toggle API
names reference Zeldris v1.14.0 `ZeldrisSettingsContent.java`. TP75 provides its
own page content, inset handling and rendered-row palette selection; it does not
include the complete upstream UI helper or logger.

Version 0.2.2 adapts timer-relative REC placement and layout restoration from
Nezumi v1.8.1 `CallRecordingUi.java` (`placeLabel`, `release`, `repoint`), replacing
TP75's logo-relative overlay. It handles the declared audio/video layouts and
hides REC when no supported timer is visible.

Version 0.3.0 adapts Nezumi v1.8.1 `HideMessageAdsPatch.kt`,
`HideFeedAdsPatch.kt` and `FeedAds.java` (feed type 0x51). The TP75 registry/logger
and settings references are replaced with TP75 runtime switches and availability stubs.

Video-section fingerprint/holder handling derives from Zeldris v1.14.0
`HideNewsfeedPromotionsPatch.kt` / `NewsfeedPromotions.java`; TP75 only hides
suggested-video sections via a separate switch and restores recycled views.
Notification-arm fingerprints derive from `notif/Fingerprints.kt` /
`FilterPromoNotificationsPatch.kt`. TP75 replaces unconditional removal with
a switch gate that preserves the original channel assignment when disabled.
These changes target only the pinned 26.11.01 ABI; no upstream binary is copied.

The settings groups/native rows are based on the previously attributed Nezumi
page and Zeldris toggle APIs; TP75 owns the labels, conditional feature list and
persistent switches. No ad SDK, logger, telemetry suppression or OA hiding is included.

Version 0.4.0 adapts Nezumi v1.8.1 `HideBusinessBoxPatch.kt`,
`HideMediaBoxPatch.kt` and `HideTextTypingPatch.kt` from the same pinned commit.
TP75 replaces upstream settings/registry hooks with its own availability stubs,
local off-by-default preferences and Vietnamese labels. Only outgoing text-typing
signals and the two list boxes are targeted. No upstream extension binary,
logging helper or other features are included.

Version 0.5.0 adapts Nezumi v1.8.1 `SendPhotoAsFilePatch.kt`
(the native original-quality implementation, not attachment conversion),
`OpenLinksExternallyPatch.kt`, `ExternalLinks.java`, `HideReadReceiptsPatch.kt`
and `MarkAsRead.java` from the same pinned commit. TP75 adds off-by-default
runtime gates to original-quality overrides and an extra external-links switch,
while retaining Zalo's own link-opening choice. URI parsing and thread-local
manual-seen bypass are implemented in TP75 helpers. The mark-read toolbar uses
host widgets/resources and reflection, copies the message-list snapshot and
only clears local unread state after a native send request returns normally.
No upstream binary, logger, notification mark-read feature or full shared helper
is included. License and upstream NOTICE remain applicable.

Version 0.6.0 adapts Nezumi v1.8.1 `ClonePackagePatch.kt`, preserving manifest,
provider/permission/account identity isolation with TP75 defaults and labels.
DOM transformations are extracted for tests. It also uses the direct native
`com.zing.zalo.zdesign.component.Switch` construction pattern from `ZaloUi.java`
and adapts `ZaloToggle.java` for fallback drawing, with TP75 touch-area, disabled,
RTL and reduced-motion/lifecycle handling. No upstream logging helper is copied.

Version 0.7.0 also adapts the native call-model display-name access from Nezumi
v1.8.1 `CallRecorder.java` (`b(Context)` with `d()` fallback). TP75 snapshots the
name at recording start, captures it into the saver task at stop, and uses its
own tested Unicode-normalizing filename helper. No upstream contact library,
contact ID persistence, logger or recording browser is included.

Version 0.8.0 replaces the custom Dialog page with a BaseSettingView subclass
using the placeholder-superclass approach in Zeldris v1.14.0 ZeldrisSettingsPatch.kt
and ZeldrisSettingsView.java. ABI and XML lifecycle were checked against a
signature-verified Zalo 26.11.01 APK. TP75 inflates the installed host's Messages
settings templates for rows, subtitles, headers and separators at runtime;
no Zalo binary/resource XML is distributed in this repository or patch bundle.
The custom fallback switch drawing code is removed from this version.

The build uses the official Morphe Desktop 2.4.0 all-JAR as a compiler classpath
and Kotlin Compiler 2.4.21 from JetBrains. D8 comes from Android SDK build-tools
36.0.0. The Desktop and Kotlin downloads remain in
`../downloads/build-tools/` with their embedded notices. Their libraries are not
copied into the TP75 patch bundle; the host provides the patcher/Kotlin runtime.
