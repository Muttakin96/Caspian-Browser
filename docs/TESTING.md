# Testing and verification

**Status (2026-12-29):** The optimized release AAB build, static manifest/native-object inspection, and clean API 37.2 x86_64 emulator boot passed in Stage 8 run [52428046329](https://github.com/Muttakin96/Arcane-Browser/actions/runs/52428046329). The corrected `/data/local/tmp` staging gate passed, and all four APK splits transferred and passed remote SHA-256 verification. The supported host-side `adb install-multiple` command then remained in Package Manager installation for its full 600-second timeout. Diagnostics show repeated Package Manager/system-server lock contention and ANRs in unrelated emulator system apps (including telephony and Google services); `/data` had approximately 4.3 GB free. No successful installation, first launch, HTTPS capture, or browser interaction was established. This is an emulator installation/system-load failure, not an observed Arcane crash. Commit [6e46c1b](https://github.com/Muttakin96/Arcane-Browser/commit/6e46c1b1f6f52e24f69ba79534ebe625bdaa8f04) switches the probe to the lean API 37.2 Google ATD image, increases emulator memory to 6 GiB, extends the bounded install wait to 900 seconds, and captures the last ANR on failure. Static ELF alignment checks remain the evidence for 16 KB native alignment; the runtime emulator is not being used as the sole 16 KB alignment test. See the [Stage 8 run 47–50 report](reports/stage8-run-47-48-progress.md) and [Dec 27–29 reconciliation](reports/dec27-29-implementation-and-stage8-reconciliation.md).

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
