# Testing and verification

**Status (2026-12-30):** Stage 8 run [#64](https://github.com/Muttakin96/Caspian-Browser/actions/runs/52606615230) passed the optimized release AAB build, R8/resource shrinking, manifest/native-object inspection, API 35 Google APIs 16 KB x86_64 emulator creation, device-specific split generation and SHA-256-verified transfer, PackageInstaller commit, clean install, app launch, and 90-second first-launch observation. Cefrium logged `browser ready`, and Android logged `Displayed ... MainActivity`; no app fatal exception appeared in the filtered runtime log. The run did **not** navigate to a website, and its HTTPS CONNECT capture was empty, so it did not establish browser page loading or network success. Run [#67](https://github.com/Muttakin96/Caspian-Browser/actions/runs/52621957982) was cancelled before emulator install when a later workflow update superseded it. Run [#69](https://github.com/Muttakin96/Caspian-Browser/actions/runs/52727538850) adds an emulator primary-storage readiness gate before install, followed by explicit navigation to `https://example.com` and an HTTPS CONNECT assertion; it is currently in progress. See the [Stage 8 runtime evidence](reports/stage8-runtime-probe-summary.md).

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

## Performance and memory-pressure checks

- The process no longer initializes the Rust/JNI native core at application startup. Native HTTP operations initialize it on first use through the bridge.
- When Android reports `TRIM_MEMORY_RUNNING_LOW` or a more severe level, the session manager closes inactive cached browser sessions while preserving the active tab and the hidden private-context keeper. Both visible sessions remain alive in split view.
- Verify memory trimming with one and two normal tabs, split view, and private browsing. Confirm that returning to an evicted tab restores its saved URL and that the active page remains usable.
- Capture app and Chromium child-process PSS/RSS before and after memory pressure. This source change is not a measured RAM reduction until device data is collected.
- Verify first native HTTP download still initializes the Rust bridge successfully. Startup no longer preloads it.

## Build policy

Stage 8 is the authorized verification phase once implementation/source audits are complete. A successful build is not proof of runtime correctness. The current CI path builds the optimized release AAB, derives a device-specific APK set using checksum-pinned bundletool, and exercises that set on the Android API 35 Google APIs 16 KB x86_64 emulator (while compiling against the project's API 37.2 platform). This is a CI smoke test, not a substitute for installation and testing on the agreed physical Android device(s). Do not claim runtime verification until the app has launched and its relevant browser behavior has been exercised.
