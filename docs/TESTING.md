# Testing and verification

**Status (2026-12-30):** The optimized release AAB build and native/manifest inspection passed in Stage 8 run [#69](https://github.com/Muttakin96/Caspian-Browser/actions/runs/52727538850). The API 35 16 KB emulator was created and internal staging readiness passed, but Android's emulated primary storage never reached the mounted state. The workflow correctly stopped before APK installation, so the app was not installed, launched, or navigated and no HTTPS CONNECT result was obtained. This is an emulator storage readiness failure, not evidence of a browser networking failure. Run [#64](https://github.com/Muttakin96/Caspian-Browser/actions/runs/52606615230) separately passed installation, launch, and a 90-second first-launch observation, but did not navigate to a website. Stage 8 therefore remains incomplete.

The startup and memory-pressure source changes are merged into `main` in commit [3058480](https://github.com/Muttakin96/Caspian-Browser/commit/305848008a58508637cb3307af6998aa14420018). They have not yet had a dedicated Gradle build, automated test run, emulator runtime test, or physical-device benchmark after the merge. No measured RAM or performance improvement is claimed.

## Memory-safety remediation verification

The 2026-12-30 boundary-audit remediations are committed to `main`: patched `bytes` dependency, pre-copy JNI/Kotlin string limits, bounded torrent metadata and magnet inputs, bounded checkpoint parsing, and a Rust string-length boundary unit test. Stage 8 includes `cargo audit --locked`. The Rust safety pipeline is being migrated from CircleCI's GitHub Actions compatibility mode to native CircleCI; the native configuration runs `cargo test --locked --workspace` and `cargo audit` once the CircleCI project config source is switched. These changes are source-complete but remain unverified until the native pipeline completes successfully. A green release build and emulator probe still do not replace malformed-input tests or physical-device validation. See [SECURITY.md](../SECURITY.md) for the exact limits and remaining native-boundary gaps.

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

## Rust safety CI

The native CircleCI configuration is defined in [`.circleci/config.yml`](../.circleci/config.yml). It runs the Rust workspace tests with the repository-pinned Rust 1.85.1 toolchain and runs `cargo-audit` using stable Rust. Cargo registry and Git dependency data are cached using keys derived from `rust-toolchain.toml` and `Cargo.lock`.

**Migration status (2026-12-31):** The native config has been added, but the CircleCI project must be switched from the GitHub Actions workflow-file config source to `.circleci/config.yml` in Project Settings → Project Setup. Keep the existing [GitHub Actions-compatible workflow](../.github/workflows/rust-safety.yml) until a native CircleCI run succeeds; remove the compatibility workflow only after that verification. Other GitHub Actions workflows are outside this Rust-safety migration and remain unchanged.
