# Gradle dependency inventory — 2026-12-27

## Scope and method

GitHub Actions workflow `Gradle dependency inventory`, run [52021646407](https://github.com/Muttakin96/Arcane-Browser/actions/runs/52021646407), completed successfully on commit `c01670933bfbb1e91828b85636ea1e836ec0b994`.

The workflow resolved only `:app:dependencies` for `releaseRuntimeClasspath` and `debugRuntimeClasspath`, with Gradle dependency locking and SHA-256 dependency-verification metadata generation. It did not invoke `preBuild`, `buildRustAndroid`, Android compilation, Rust compilation, APK packaging, or tests.

## Generated artifacts

- `app/gradle.lockfile`: 273 locked module entries across 48 Gradle configurations.
- `gradle/verification-metadata.xml`: 415 component/version entries and 718 SHA-256 artifact hashes. Gradle metadata verification is enabled. Signature verification is disabled; the file currently provides checksum-based verification, not publisher-signature verification. Current counts, bootstrap provenance and the bounded PGP policy are recorded in `docs/reports/gradle-publisher-signature-policy.md`.
- `docs/reports/gradle-release-runtime-dependencies.txt`
- `docs/reports/gradle-debug-runtime-dependencies.txt`

The initial full-GMS reports resolved 150 coordinates. After the approved exclusions for unselected Play Core and Digital Credentials, the refreshed release and debug reports each resolve the same 145 selected external coordinates. The regenerated lockfile reflects the current graph. The SHA-256 verification metadata was also pruned of the five now-unresolved components; checksum verification remains enabled and publisher-signature verification remains disabled. The refreshed reports and lockfile were committed by the successful metadata-only inventory run.

## Direct runtime dependencies observed

- Cefrium SDK 0.24.0.
- libtorrent4j Java API 2.1.0-39 and Android artifacts for arm, arm64, and x86_64.
- AndroidX AppCompat 1.7.0, MediaRouter (requested 1.7.0; selected 1.8.0-beta01 transitively), Core 1.16.0, and Browser 1.8.0.
- Kotlin standard library resolves to 2.3.21.

The three libtorrent4j ABI artifacts are all present in the resolved graph. The app's ABI filters list arm64-v8a, armeabi-v7a, and x86_64, but final APK/native packaging has not been built or verified.

## Dependency review findings — follow-up required

1. **Cefrium GMS transitive surface:** the selected full-GMS composition intentionally retains WebOTP, Cast, FCM Web Push, Barcode Detection and fused Geolocation. The resolved graph also contains Firebase measurement/installation support and ML Kit GenAI Prompt/schema artifacts; Cefrium states its GenAI Prompt API is disabled in its builds. Do not infer that every transitive library is directly invoked by Arcane, and do not exclude further components without exact engine/runtime evidence.
2. **AndroidX MediaRouter prerelease:** the app directly requests 1.7.0, but the selected Cast Framework branch requests 1.8.0-beta01. The exact dependencyInsight reports identify this path. The beta remains a known compatibility risk; do not force a version without runtime evidence.
3. **Publisher signatures:** Gradle signature verification remains disabled. SHA-256 verification is now pinned for resolved artifacts, but it does not independently authenticate publishers. Do not enable signature verification globally without checking which dependencies publish verifiable signatures and planning a controlled migration.
4. **License reconciliation:** this graph is the input for transitive Android dependency license/notice review. Component metadata and checksum entries do not establish license correctness. Reconcile the resolved runtime coordinates, POM license declarations, packaged native contents, and existing third-party notices before any distribution decision.

## Verification boundary

This successful run proves dependency graph resolution and generation of lock/checksum metadata in CI. It does not prove Android or Rust compilation, runtime compatibility, final APK contents, ABI packaging, native linkage, binary size, or application behavior. Those remain Stage 8 verification tasks.

## Cefrium module choice: full Google integration versus no-Google runtime

Cefrium's official component documentation confirms that `cefrium-sdk` is a POM aggregate for `cefrium-sdk-core`, `cefrium-gms`, and the codec-enabled native engine modules. It also documents a supported no-Google composition using `cefrium-sdk-core` plus one native engine module per ABI. The native engine module family has separate `native-codecs-<abi>` and `native-libre-<abi>` artifacts, so a core + native-codecs composition is the apparent way to retain H.264/AAC while leaving `cefrium-gms` out. Verify the exact 0.24.0 artifact names and plugin checks before changing the dependency declaration.

The current full SDK brings the GMS surface into Arcane. Cefrium documents the no-Google trade-off: WebOTP, Cast, Web Push via FCM, and Barcode Detection are unavailable; platform location providers replace fused location. Cefrium also reports that the no-Google variant removes the Firebase/MlKit initializer providers, eleven manifest components, and three permissions (`WAKE_LOCK`, C2DM receive, and AICore bind-service). This is a real browser-feature decision, not a harmless dependency cleanup.

**Current decision:** retain the full GMS composition for the five selected browser capabilities. The `cefrium-sdk` dependency excludes only `com.google.android.play` and `play-services-identity-credentials`; the successful release/debug resolution confirms all five selected integration paths remain and neither excluded group resolves. The no-Google composition was rejected because it would remove or alter selected browser capabilities. See Cefrium's [component inventory](https://cefrium.com/components/) and [adopting guide](https://cefrium.com/guides/adopting-cefrium/).

The MediaRouter beta selection is associated with the GMS/Cast dependency branch: Cast Framework requests `1.8.0-beta01`, and Gradle selects it over Arcane's direct `1.7.0` request. The exact paths are isolated in the committed dependencyInsight reports. This remains a compatibility item for later runtime verification.


## Cast/MediaRouter source-use check

A bounded source scan of all 43 Kotlin files under `app/src/main/java` found no imports or references to AndroidX MediaRouter, Google Cast APIs, or Google Play Services APIs. Arcane retains the Cast/GMS dependencies because Cefrium provides browser-level Cast integration; the absence of direct app API references does not establish that the engine feature is unused. The selected Cast Framework branch still resolves MediaRouter `1.8.0-beta01`.


## Runtime POM license-metadata extraction — 2026-12-27

The metadata-only extraction was rerun against the approved composition and processed all 145 selected release/debug runtime coordinates:

- 140 coordinates contain a POM license declaration.
- 5 coordinates have no license declaration in the retrieved POM: `com.google.auto.service:auto-service-annotations:1.1.1`, `com.google.guava:failureaccess:1.0.3`, `com.google.guava:guava:33.7.2-jre`, `com.google.guava:listenablefuture:9999.0-empty-to-avoid-conflict-with-guava`, and `com.google.protobuf:protobuf-javalite:4.37.0-RC1`.
- The full per-coordinate declaration and retrieval evidence is in `docs/reports/gradle-runtime-license-inventory.md`.

Do not infer that the five undeclared components are unlicensed. Their exact-version upstream/artifact evidence has been recorded in `docs/reports/gradle-license-manual-verification.md`: four Apache-2.0 and one BSD-3-Clause. The report also contains Google ML Kit Terms of Service and Android SDK License entries; these are not interchangeable with an open-source license grant and need separate terms review. POM metadata is only a discovery aid, not a legal determination.

The earlier 45-path extraction was superseded by the final targeted refresh: 134 binary artifacts inspected, 36 non-empty notice/license files retained, 9 empty candidates skipped, and 21 unique text payloads. The 21 unique payloads have now received a text-level review recorded in `docs/reports/gradle-runtime-notice-review.md`. This discovery/review does not prove notice completeness or code inclusion. Remaining work is exact binary/object provenance, runtime Google/ML Kit applicability, Cefrium's signed NOTICE/SBOM limitations, and final linked-component reconciliation.


## Manual license verification follow-up

All five coordinates whose POMs lacked a license element have now been assigned a supported upstream/artifact license identification: Auto Service annotations, Guava, FailureAccess and ListenableFuture are Apache-2.0; protobuf-javalite is BSD-3-Clause. Exact evidence links and version scope are recorded in `docs/reports/gradle-license-manual-verification.md`. This closes the five-item metadata gap, not the complete Android license review. Exact JAR contents and notice payloads still need reconciliation.


## MediaRouter and Cast dependencyInsight — 2026-12-27

Workflow run [52025387432](https://github.com/Muttakin96/Arcane-Browser/actions/runs/52025387432) completed successfully and committed:

- `docs/reports/gradle-mediarouter-dependency-insight.txt`
- `docs/reports/gradle-play-services-cast-dependency-insight.txt`

The exact selected MediaRouter version is `1.8.0-beta01`. Gradle reports the current selection is enforced by dependency locking, originally selected by conflict resolution between `1.8.0-beta01` and Arcane's direct `1.7.0` request. The request paths identify:

- `cefrium-sdk:0.24.0` -> `cefrium-sdk-core:0.24.0` -> MediaRouter `1.7.0`.
- `cefrium-sdk:0.24.0` -> `cefrium-gms:0.24.0` -> `play-services-cast-framework:22.2.0` -> MediaRouter `1.8.0-beta01`.
- The same GMS/Cast branch also includes `play-services-cast:22.2.0`, which requests MediaRouter `1.2.2`.

Therefore, the beta is not coming from Arcane's direct version declaration; it enters through Cefrium's GMS Cast Framework branch and wins the version conflict. The dependency lock then pins that selected result. The Cast report confirms both Play Services Cast artifacts originate from `cefrium-gms:0.24.0`.

**Decision unchanged:** do not force MediaRouter 1.7.0 or exclude Cast/GMS dependencies yet. The full-GMS versus no-Google Cefrium choice remains a product decision because the no-Google variant removes Cast and other browser capabilities. If full GMS remains selected, the beta dependency is a known release risk that needs compatibility review before Stage 8 build/runtime acceptance.


## Cefrium GMS library roles and Google terms review — 2026-12-27

Cefrium's current component inventory identifies the purpose and whether its engine code calls each GMS dependency. The official page is https://cefrium.com/components/ (release component inventory). Relevant findings:

- WebOTP uses `play-services-auth-api-phone`.
- Cast uses `play-services-cast` and `play-services-cast-framework`; Cefrium core uses AndroidX MediaRouter for Cast device pickers.
- Web Push over FCM uses Firebase Messaging and its support libraries.
- Barcode detection uses Play Services Vision.
- Geolocation uses fused Play Services location.
- Digital Credentials uses `play-services-identity-credentials`.
- ML Kit GenAI dependencies are present in the GMS POM, but Cefrium explicitly says its Prompt API is off in Cefrium builds.
- Play Core `app-update` is compiled into Chromium Java but Cefrium never starts it; `review` is not called by Chromium/Cefrium classes; `feature-delivery` is for an app that delivers the engine as a dynamic feature module, which Arcane does not currently do.

A bounded GitHub source search found no direct imports/references in Arcane's app source to Google Play Core, Firebase, ML Kit, Play Services or Google Cast APIs. This does not prove that Cefrium's browser engine does not invoke its documented web-platform integrations; the official component inventory identifies the GMS uses above.

**Terms implications:**

- Play Core's official terms say Google-provided redistributable object code/header files may be copied and distributed solely as part of an API Client, and must not be modified or made into derivative works: https://developer.android.com/guide/playcore/license. Because Cefrium states that the included Play Core features are unused by the engine and Arcane does not directly call them, these four Play Core coordinates are candidates for a narrow exclusion from Cefrium GMS. Do not exclude them until the dependency edge and absence of runtime references are confirmed and the project approves the change.
- The Android SDK License Agreement covers the Android SDK and Google APIs add-ons; it separately says components under open-source licenses are governed by those open-source terms: https://developer.android.com/studio/terms. A POM entry naming this agreement does not, by itself, establish the precise redistribution terms of every Play Services binary. Keep the Google artifact terms review open.
- ML Kit's general terms apply to use of ML Kit APIs and describe on-device processing plus API usage metrics; GenAI has additional restrictions, including age and app-audience requirements: https://developers.google.com/ml-kit/terms and https://developers.google.com/ml-kit/genai-terms. Cefrium states the GenAI Prompt API is disabled in its builds, and Arcane has no direct ML Kit imports, so do not treat these GenAI terms as an active feature requirement unless that API is enabled or invoked later.

**Potential targeted cleanup, not yet approved:** exclude the `com.google.android.play` group from the transitive `cefrium-gms` dependency while retaining the rest of GMS. This would remove Play Core app-update, feature-delivery, review and core-common artifacts without intentionally removing WebOTP, Cast, FCM Web Push, Barcode Detection or fused location. Before applying it, confirm the resolved paths and that no engine startup path loads these classes. This is distinct from choosing the no-Google composition, which removes the full GMS surface and changes the browser features listed above. No exclusion or module change has been made.


## Approved five-feature GMS composition and refreshed dependency graph — 2026-12-27

The selected Cefrium GMS-backed browser features are WebOTP, Cast/Presentation API, Web Push via FCM, Barcode Detection and fused Geolocation. The app excludes the `com.google.android.play` group and `com.google.android.gms:play-services-identity-credentials`; no other GMS components were excluded. A successful metadata-only workflow run [52029977977](https://github.com/Muttakin96/Arcane-Browser/actions/runs/52029977977) confirms that release and debug runtime graphs each retain `play-services-auth-api-phone`, Cast Framework/Cast, `firebase-messaging`, Play Services Vision and `play-services-location`, and contain neither Play Core nor Digital Credentials. Both graphs contain 145 selected external coordinates. The regenerated `app/gradle.lockfile` reflects that graph.

The SHA-256 verification metadata was subsequently pruned of exactly five components that no longer resolve: `play-services-identity-credentials`, Play Core `app-update`, `core-common`, `feature-delivery` and `review`. No selected integration dependency was removed. Gradle publisher-signature verification remains disabled; SHA-256 verification authenticates downloaded bytes against the committed metadata but does not independently authenticate publishers.

The current POM inventory covers 145 coordinates: 140 POM declarations and five separately verified omissions. The current embedded artifact report covers 134 binary JAR/AAR artifacts and 36 non-empty extracted text notice/license files. Neither extraction is a complete legal or final-binary inventory. No Android/Rust compilation, APK packaging or application tests were run.


## Publisher-signature policy follow-up — 2026-12-27

The current verification metadata contains 410 component/version entries and 708 SHA-256 entries; all 708 are marked `Generated by Gradle`. There are no PGP entries or trusted keys, and `verify-signatures` remains false. The five excluded Play Core/Digital Credentials components were removed from this file. Keep SHA-256 verification enabled; do not enable global PGP trust until the selected artifact signature availability and publisher key provenance are audited. The Cefrium signed release manifest remains independently verified. See `docs/reports/gradle-publisher-signature-policy.md`. A checksum generated by Gradle detects later byte changes but does not independently authenticate the original publisher.


## Embedded notice manifest refinement — 2026-12-27

The targeted refresh workflow [52032918310](https://github.com/Muttakin96/Arcane-Browser/actions/runs/52032918310) regenerated the notice archive and report without repeating Gradle dependency resolution. It inspected the same 134 binary JAR/AAR artifacts, retained 36 non-empty notice/license files, and skipped 9 empty candidate files. The generated manifest lists each retained archive path and SHA-256; 21 distinct notice-file hashes occur across the 36 retained files. This is the final retained corpus for the current metadata-only pass. The 21 unique payloads have since been text-inspected; completeness, binary/object provenance and final linked-component reconciliation remain open. See `docs/reports/gradle-runtime-notice-review.md`.


## ML Kit startup evidence boundary — 2026-12-27

Arcane's source manifest and `ArcaneApplication.onCreate()` contain no direct ML Kit provider declaration or API call. Cefrium's full-GMS inventory says `MlKitInitProvider` and `FirebaseInitProvider` otherwise run at every app start and are removed by the no-GMS variant; Cefrium also says GenAI Prompt is off. Arcane retains full GMS for the five selected browser capabilities. The expected provider merge is not confirmed because no merged manifest/build was generated. Google states ML Kit API input/output remains on-device, while APIs may contact Google for updates/compatibility and send performance/utilization metrics; runtime use and metrics remain unverified. See `docs/reports/mlkit-runtime-applicability.md`. Do not remove ML Kit dependencies or claim metrics are active/inactive based on provider presence alone.


## Google embedded notice catalog provenance — 2026-12-27

A targeted metadata-only scan verified the exact artifact SHA-256 for 12 Google Play Services/ML Kit AARs and inspected nested `classes.jar` entries and the `third_party_licenses.json` offset index. GPL/LGPL/EPL/NPL/MPL texts map to J2ObjC/Kotlin catalog records. Kotlin paths explicitly name compiler/build-tool artifacts; J2ObjC records contain Android platform/test source paths in some variants. No matching J2ObjC, ICU, jsr166, DOM/SAX, Kotlin compiler, Trove, Rhino/GWT, ASM or Eclipse paths/class constants were found in the scanned Java archives. Protobuf matches correspond to the Protocol Buffers notice. This is not proof of absence from native libraries or final APK; preserve the vendor notices and keep final linked-component reconciliation open. Full evidence: `docs/reports/google-notice-artifact-provenance.md`.
