# ML Kit runtime applicability — static evidence pass

Date: 2026-12-27  
Scope: source/manifest/dependency evidence for the selected Cefrium 0.24.0 full-GMS composition. No Android build, merged-manifest generation, instrumentation or runtime network capture was performed.

## Findings

1. Arcane selects `com.cefrium:cefrium-sdk:0.24.0`, which brings Cefrium's `cefrium-gms` module. The app dependency excludes only the Play Core group and `play-services-identity-credentials`; it does not exclude ML Kit.
2. Arcane's source `app/src/main/AndroidManifest.xml` does not declare `MlKitInitProvider` or `FirebaseInitProvider`.
3. Arcane's `ArcaneApplication.onCreate()` contains no direct ML Kit or Firebase initialization/API call. It initializes the native core asynchronously and starts Cefrium EasyList/AdBlock list loading.
4. Cefrium's current component inventory states that the GenAI Prompt API and its ML Kit GenAI dependencies are off in Cefrium builds. It separately says that the no-GMS composition removes eleven manifest components, including `FirebaseInitProvider` and `MlKitInitProvider`, which otherwise run at every app start. Since Arcane uses full GMS, these providers are expected to be contributed by the dependency manifest; the exact merged manifest has not been generated in this metadata-only pass.
5. Google's ML Kit terms state that ML Kit API input and output processing happens on-device and that ML Kit does not send that input/output to Google. The same terms state that ML Kit APIs may contact Google for fixes, updated models and hardware-accelerator compatibility information, and send performance/utilization metrics; developers must inform users as required by applicable law.
6. Provider startup is not proof that an ML Kit feature API is invoked, nor proof that metrics/network traffic occurs. Conversely, the GenAI Prompt API being disabled does not establish that all ML Kit common initialization is inert.

## Decision

- Do not remove ML Kit dependencies or disable Cefrium's provider based on static evidence alone. The GMS composition is retained for the five user-selected browser features.
- Keep runtime applicability unresolved. The next evidence step requires the actual merged manifest and a controlled runtime observation of first launch/network behavior, with no user input or content submitted to an ML Kit API.
- If a runtime ML Kit API is used, evaluate Google's metrics disclosure requirements and applicable privacy notice before any distribution. Do not treat provider presence alone as an API-use determination.
- No code or dependency changes were made.

## Evidence

- Arcane app manifest: `app/src/main/AndroidManifest.xml`.
- Arcane application startup: `app/src/main/java/com/revivelabs/arcanebrowser/ArcaneApplication.kt`.
- Dependency selection and exclusions: `app/build.gradle.kts`.
- Cefrium component inventory: https://cefrium.com/components/ (GMS table; GenAI status; no-GMS manifest component comparison).
- ML Kit Terms & Privacy: https://developers.google.com/ml-kit/terms (sections “General Terms” and “Privacy”).
- Google SDK/ML Kit terms review: `docs/reports/google-sdk-terms-review.md`.

## Verification boundary

A source manifest is not the merged manifest. The expected provider merge and its exact initialization behavior must be confirmed from the resolved Cefrium 0.24.0 AARs and the final merged APK manifest. Runtime metrics/network behavior requires controlled device or emulator observation. Stage 8 build/runtime authorization remains required; no build or tests were run.


## Stage 8 authorized verification attempt — 2026-12-27

The user authorized the bounded merged-manifest and controlled first-launch verification pass. A dedicated manual-only GitHub Actions workflow was added at `.github/workflows/stage8-manifest-runtime-probe.yml`.

- The workflow targets the project's configured `compileSdk = 37`, Android NDK r29, pinned Rust 1.85.1/cargo-ndk 3.5.4, and an API 37 Google APIs emulator.
- Run [52038889361](https://github.com/Muttakin96/Arcane-Browser/actions/runs/52038889361) checked the Android SDK catalog using preview channel 3. The subsequent SDK installation reported `Failed to find package 'platforms;android-37'` and exited before Rust toolchain setup, Gradle, compilation, APK packaging, manifest merge, emulator creation or runtime capture.
- An earlier stable-channel attempt also failed to resolve `platforms;android-37` (run [52038750290](https://github.com/Muttakin96/Arcane-Browser/actions/runs/52038750290)). The initial attempt additionally exposed a missing SDK command-line-tools PATH entry, which was corrected.
- The workflow was changed to manual dispatch only while the required platform package is unavailable. Its evidence-commit ordering was also corrected. No debug APK was retained, and no Actions artifact was uploaded because the repository's artifact-storage quota is exhausted.

## Current result and decision

- No merged manifest or packaged DEX/native inventory was produced. The presence or absence of `MlKitInitProvider` and `FirebaseInitProvider` in Arcane's final package therefore remains unknown.
- No emulator first launch occurred; there is no runtime network evidence for ML Kit/Firebase initialization, metrics, model updates or Cefrium list downloads.
- The source-level findings above remain the only supported conclusions. Do not remove ML Kit dependencies, disable providers, or claim that metrics are or are not transmitted based on this blocked attempt.
- No application source, dependency selection, manifest or runtime behavior was changed.
- Resume this exact bounded probe when the Android SDK catalog exposes the project's required API 37 platform package, or when an authorized environment with that exact platform is available. Do not silently lower `compileSdk` or change target behavior to bypass the blocker.



## Correction: API 37.2 SDK package and Android CLI discovery — 2026-12-27

The earlier Stage 8 blocker conclusion was incorrect. The SDK was not absent; the workflow used outdated package identifiers and then misread the Android CLI's default package listing.

- The correct stable platform package for the project's `compileSdk = 37` is `platforms/android-37.2` (slash form in the Android CLI; equivalent semicolon form for legacy `sdkmanager`).
- The current x86_64 Google APIs emulator image is `system-images/android-37.2/google_apis_ps16k/x86_64`. The 16 KB page-size image is the current API 37.2 variant.
- The runner now refreshes the Android command-line tools and uses Android CLI `1.1.17205650`.
- Android CLI `sdk list` without `--all` does not enumerate every remote package. The prior check therefore falsely reported the system image as absent. The workflow now uses `android sdk list --all` before installing exact package paths.
- Corrected workflow run [52039881488](https://github.com/Muttakin96/Arcane-Browser/actions/runs/52039881488) was active at the time of this documentation update. Its SDK installation step had not yet completed; no build/runtime conclusion is available yet.

Do not treat runs 52038889361, 52039712319 or 52039810616 as evidence that API 37.2 is unavailable. The first requested the obsolete `android-37` package ID; later attempts used an incomplete listing guard.

The corrected workflow remains the same bounded Stage 8 probe. It does not lower `compileSdk`, change `targetSdk`, alter app dependencies or application behavior.


## Stage 8 build success and emulator disk constraint — 2026-12-27

Run [52057864143](https://github.com/Muttakin96/Arcane-Browser/actions/runs/52057864143) completed Kotlin/Rust compilation, debug APK packaging, merged-manifest extraction, and native-object inspection successfully. The clean API 37.2 emulator did not boot: the generated AVD requested a 12 GiB userdata partition while the runner had 4.84 GiB available. Emulator diagnostics reported the exact partition-space failure; the first-launch network step was skipped. Evidence was committed by the workflow. This is an emulator provisioning failure, not an application build failure.

The workflow now sets `disk.dataPartition.size=2G` in the freshly created AVD configuration and records available disk space before emulator launch. The API 37.2 16 KB image, compile SDK, target behavior, and application sources are unchanged. The retry is run [52102593644](https://github.com/Muttakin96/Arcane-Browser/actions/runs/52102593644); it is active at the time of this update. Merged-manifest contents and runtime/network behavior remain unreviewed until the probe completes.


## Stage 8 runtime evidence update — 2026-12-30

The earlier static-only evidence boundary has been narrowed by the successful run [#64](https://github.com/Muttakin96/Caspian-Browser/actions/runs/52606615230) against the rebranded Caspian package:

- The optimized release AAB's merged manifest contains both `com.google.mlkit.common.internal.MlKitInitProvider` and `com.google.firebase.provider.FirebaseInitProvider`.
- The release DEX contains Firebase Messaging classes. This is consistent with the selected full-GMS Cefrium dependency composition; it does not establish that Caspian itself invokes an ML Kit feature API.
- On first launch, the log records `FirebaseApp initialization unsuccessful` because no default Firebase options were configured. This is an observed provider outcome, not proof that every Firebase/ML Kit component is inactive.
- Caspian's process started, `MainActivity` was displayed, and Cefrium logged `browser ready`. The filtered runtime log contained no app fatal exception.
- Run #64 did not navigate to a website. Its HTTPS CONNECT capture was empty because the workflow launched the home screen and waited; it is not evidence that browser networking failed or that no provider traffic can ever occur.
- Run [#67](https://github.com/Muttakin96/Caspian-Browser/actions/runs/52621957982) adds explicit navigation to `https://example.com` and an HTTPS CONNECT assertion. At this update it is in progress; no navigation/network conclusion is available yet.

**Decision remains unchanged:** retain the selected GMS dependency composition for now. Do not remove ML Kit/Firebase dependencies or disable providers based only on provider presence, static DEX inventory, or the empty no-navigation capture. If runtime navigation and network evidence becomes available, assess the actual destinations and whether a browser feature invokes an ML Kit API separately.
