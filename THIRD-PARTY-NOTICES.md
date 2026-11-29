# Third-party source

TP75 Patches is an independent derivative, compatible with Morphe. It is not an
official Morphe, Nezumi or Zalo release.

The settings fingerprint and bytecode insertion in `Tp75SettingsPatch.kt`, and
the ARM64 native startup compatibility patch in `NativeSignaturePatch.kt`, are
adapted from **Nezumi-2711/morphe-patches**, commit
`007fb4c92d12c748c1727fa291d5d745c1fd7a07` (release v1.8.1).

Upstream files: `patches/src/main/kotlin/app/template/patches/zalo/ChatReactionPickerPatch.kt`
and `NativeSignaturePatch.kt`. The reaction entitlement patch and upstream feature
extensions are not included. The TP75 menu extension is newly written.

Source: https://github.com/Nezumi-2711/morphe-patches/tree/007fb4c92d12c748c1727fa291d5d745c1fd7a07

The upstream GPLv3 license and additional notices are retained in `LICENSE` and
`NOTICE`. Modified files are identified above and in their file headers.

The build uses the official Morphe Desktop 2.4.0 all-JAR as a compiler classpath
and D8 tool, and Kotlin Compiler 2.4.21 from JetBrains. These downloads remain in
`../downloads/build-tools/` with their embedded notices. Their libraries are not
copied into the TP75 patch bundle; the host provides the patcher/Kotlin runtime.
