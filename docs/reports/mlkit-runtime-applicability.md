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
