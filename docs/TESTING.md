# Testing and verification

**Status (2026-12-29):** The optimized release AAB build, static manifest/native-object inspection, and clean API 37.2 x86_64 emulator boot passed in Stage 8 run [52389252042](https://github.com/Muttakin96/Arcane-Browser/actions/runs/52389252042). The runtime probe failed before APK transfer or installation because Android's emulated `/storage/emulated/0` FUSE volume remained in `CHECKING` and its external-storage session timed out. No app install, first launch, HTTPS destination capture, or browser interaction was established. This was an emulator storage-service failure, not an observed Arcane app failure. Commit [24acc8a](https://github.com/Muttakin96/Arcane-Browser/commit/24acc8a2bf70eccfa180fcf2774fba48e2ef4c22) removes the irrelevant shared-storage gate and checks the actual internal `/data/local/tmp` APK staging path instead; the correction is awaiting a new run. The preceding run [52377219397](https://github.com/Muttakin96/Arcane-Browser/actions/runs/52377219397) transferred and checksum-verified all four APK splits but failed at installation because it used an unsupported adb shell pm install-multiple command; that command was corrected before run #48. See the [run 47–48 report](reports/stage8-run-47-48-progress.md) and [Dec 27–29 reconciliation](reports/dec27-29-implementation-and-stage8-reconciliation.md).

## Verification principles

- Define expected behavior before implementing a feature.
- Test lifecycle transitions, failure paths, and state restoration.
- Verify profile isolation and privacy behavior with explicit test cases.
- Measure CPU, memory, startup, page-load, and battery impact before claiming performance improvements.
- Record device, Android version, engine version, steps, and observed result.
- Keep test claims limited to environments actually tested.

## Planned coverage

- Build/configuration verification on JDK 25, Gradle 9.7.1, Android SDK 37, AGP 9.4.0.
- Build the optimized release AAB and inspect Play-style ABI-specific APK splits; record compressed download and installed sizes separately for arm64-v8a, armeabi-v7a, and x86_64.
- Verify R8/resource shrinking does not break JNI registration, Cefrium initialization, browser navigation, media, downloads, or manifest-declared Android components.
- Inspect R8's mapping for the four Cefrium dynamic class-name warning targets; do not add broad keep rules or suppress warnings without evidence.
- Unit tests for browser-domain state and policy.
- Adapter/contract tests for engine integration.
- Instrumented tests for navigation, tabs, lifecycle, and permissions.
- Regression tests for storage, profiles, filtering, downloads, and routing.
- Manual compatibility and performance checks on agreed devices.

## Build policy

Stage 8 is the authorized verification phase once implementation/source audits are complete. A successful build is not proof of runtime correctness. The current CI path builds the optimized release AAB, derives a device-specific APK set using checksum-pinned bundletool, and exercises that set on the API 37.2 x86_64 emulator. This is a CI smoke test, not a substitute for installation and testing on the agreed physical Android device(s). Do not claim runtime verification until the app has launched and its relevant browser behavior has been exercised.
