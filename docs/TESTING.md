# Testing and verification

**Status (2026-12-29):** Stage 8 run [#51](https://github.com/Muttakin96/Caspian-Browser/actions/runs/52444324598) confirmed the optimized release AAB build and static manifest/native-object inspection, but failed before emulator boot: the AVD creation step requested `google_atd`, while the runner had installed only `google_apis_ps16k`; `avdmanager` reported that only the latter was a valid local image path. No APK installation or app runtime test occurred. This was a CI image-name mismatch, not an Caspian app failure. The workflow is corrected to use the installed `google_apis_ps16k` image consistently for catalog validation and AVD creation. Run [#50](https://github.com/Muttakin96/Caspian-Browser/actions/runs/52428046329) remains the latest attempt that reached APK installation; all four APK splits transferred and passed SHA-256 checks, but Package Manager timed out after 600 seconds amid system-server contention. See the [Stage 8 run 47–51 report](reports/stage8-run-47-48-progress.md) and [Dec 27–29 reconciliation](reports/dec27-29-implementation-and-stage8-reconciliation.md).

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
