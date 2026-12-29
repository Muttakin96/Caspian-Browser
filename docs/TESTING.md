# Testing and verification

**Status (2026-12-29):** The optimized release AAB build, static manifest/native-object inspection, and clean API 37.2 x86_64 emulator boot passed in Stage 8 run [52421083088](https://github.com/Muttakin96/Arcane-Browser/actions/runs/52421083088). The corrected `/data/local/tmp` staging gate passed, and all four device-targeted APK splits transferred and passed remote SHA-256 verification. Installation then failed because the workflow incorrectly invoked `adb shell cmd package install-multiple`; API 37.2 returned `Unknown command: install-multiple`. This is a workflow command-selection failure, not an observed Arcane crash. Commit [1f8d725](https://github.com/Muttakin96/Arcane-Browser/commit/1f8d725ed59d609b32ca5ac02cfbfc0503f8da0a) switches to the supported host-side `adb install-multiple` command, using the locally verified APK split files. A new run is required to verify installation and first launch. Earlier run [52389252042](https://github.com/Muttakin96/Arcane-Browser/actions/runs/52389252042) failed at the unrelated emulated shared-storage gate; run [52377219397](https://github.com/Muttakin96/Arcane-Browser/actions/runs/52377219397) had the same unsupported shell-command family. See the [Stage 8 run 47–49 report](reports/stage8-run-47-48-progress.md) and [Dec 27–29 reconciliation](reports/dec27-29-implementation-and-stage8-reconciliation.md).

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
