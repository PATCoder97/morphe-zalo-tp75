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

Source: https://github.com/Nezumi-2711/morphe-patches/tree/007fb4c92d12c748c1727fa291d5d745c1fd7a07

The upstream GPLv3 license and additional notices are retained in `LICENSE` and
`NOTICE`. Modified files are identified above and in their file headers.

The build uses the official Morphe Desktop 2.4.0 all-JAR as a compiler classpath
and Kotlin Compiler 2.4.21 from JetBrains. D8 comes from Android SDK build-tools
36.0.0. The Desktop and Kotlin downloads remain in
`../downloads/build-tools/` with their embedded notices. Their libraries are not
copied into the TP75 patch bundle; the host provides the patcher/Kotlin runtime.
