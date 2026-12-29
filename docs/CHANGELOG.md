## 2026-12-29 — Caspian Browser identity migration

- Renamed the Android application ID and namespace to `com.revivelabs.caspianbrowser`, Kotlin package declarations and source paths to `com.revivelabs.caspianbrowser`, and the Gradle root project to `CaspianBrowser`.
- Renamed Rust workspace crates and directories to `caspian-core`, `caspian-net`, and `caspian-jni`; updated JNI exported symbols, native library loading, API handshake identity, and Cargo lockfile package names.
- Replaced the product name across primary UI strings, manifests, resources, workflows, scripts, README, architecture, roadmap, testing, notices, and the visual identity ADR. Old Arcane-named file paths were removed.
- Provisional Caspian SBOM workflow passed in run [52472811995](https://github.com/Muttakin96/Arcane-Browser/actions/runs/52472811995). The Cargo.lock generation workflow resolved dependencies but its commit step failed in runs [52472774820](https://github.com/Muttakin96/Arcane-Browser/actions/runs/52472774820) and [52473007282](https://github.com/Muttakin96/Arcane-Browser/actions/runs/52473007282); the lockfile itself was updated in Git.
- Stage 8 identity-migration verification was queued in run [52473085366](https://github.com/Muttakin96/Arcane-Browser/actions/runs/52473085366) at commit `b30907e`; build/runtime outcome is pending.
- The repository itself remains named `Arcane-Browser` because repository-rename capability is not exposed by the connected GitHub integration. The exact supplied Caspian logo file was not available in the active file runtime, so the launcher artwork has not yet been replaced. No build or device test is claimed for this migration.

## 2026-12-28 — Release AAB verification and device-specific runtime probe

- Stage 8 run [52165658627](https://github.com/Muttakin96/Caspian-Browser/actions/runs/52165658627) built the optimized release AAB successfully with R8 minification and resource shrinking enabled.
- The AAB is 308,238,887 bytes. Compressed native-library entries are 103,150,548 bytes for arm64-v8a, 71,107,904 bytes for armeabi-v7a, and 113,468,833 bytes for x86_64; these are AAB ZIP entry totals, not exact Play download sizes.
- The same run's runtime probe did not reach app launch: installing the 765,366,963-byte universal debug APK timed out after 240 seconds. Emulator boot and proxy setup succeeded. This is an install-path timeout, not evidence of a browser crash.
- R8 emitted four Cefrium identifier-name warnings for optional XR, on-demand, stack-unwinder, and DevUI class-name targets. No broad keep rule or warning suppression was added; the revised workflow now records whether those targets appear in the release mapping, with results pending.
- The Stage 8 workflow now builds only the release AAB, retains all three ABIs in it, generates an x86_64 device-specific APK set with checksum-pinned bundletool 1.18.3, and installs that optimized release set for the runtime probe. It records device-specific APK and estimated download sizes. This revised runtime probe is pending.

## 2026-12-28 — Release package-size optimization baseline

- Enabled R8 code shrinking/optimization and Android resource shrinking for the release build only; debug builds remain unchanged.
- Added a narrow R8 keep rule for classes containing JNI native methods so Rust-registered entry points retain their names and descriptors.
- Explicitly enabled ABI splits for Android App Bundles so Play delivery can select the device ABI while preserving arm64-v8a, armeabi-v7a, and x86_64 support.
- No browser features, Cefrium components, dependencies, or supported ABIs were removed.
- Release AAB generation passed in Stage 8 run [52165658627](https://github.com/Muttakin96/Caspian-Browser/actions/runs/52165658627); release size evidence is recorded in `docs/reports/stage8-release-aab-size.txt`.

## 2026-12-27 — Google AAR notice-catalog provenance scan

- SHA-256 verified and inspected 12 exact Google Play Services/ML Kit AARs, including their nested classes.jar archives and third_party_licenses.json offset mappings.
- Mapped high-attention license text to J2ObjC and Kotlin notice records. Kotlin entries name compiler/build-tool files; some entries have blank Files labels. No candidate J2ObjC/ICU/jsr166/DOM/SAX/Kotlin compiler/Trove/Rhino/GWT/ASM/Eclipse class/path strings were found in the scanned Java archives.
- Protobuf class constants were found in Google internal classes and align with the separately indexed Protocol Buffers notice. The evidence narrows the copyleft finding to upstream catalog provenance, but does not prove absence from native code or the final APK.
- Added `docs/reports/google-notice-artifact-provenance.md` and updated the manual notice review, third-party notices and roadmap. No dependency or notice was removed; no build, compilation, tests or APK packaging were run.

## 2026-12-27 — ML Kit runtime applicability static pass

- Inspected Caspian's source manifest, application startup and selected full-GMS dependency configuration. No direct ML Kit/Firebase API initialization or provider declaration exists in app source.
- Confirmed Cefrium's component inventory says the full-GMS build includes startup providers that the no-GMS variant removes, while GenAI Prompt remains disabled in Cefrium builds.
- Recorded Google's ML Kit privacy terms: API input/output is processed on-device; APIs may still contact Google for updates/compatibility and send performance/utilization metrics. Provider startup alone does not prove API use or metrics transmission.
- Added `docs/reports/mlkit-runtime-applicability.md`. Merged-manifest confirmation and controlled runtime network observation remain open; no dependency or source changes, builds or tests were performed.

## 2026-12-27 — Manual review of embedded Gradle runtime notices

- Retrieved and text-inspected all 21 unique notice payloads from the 36 non-empty embedded JAR/AAR notice files; mapped each SHA-256 to the resolved coordinate(s).
- Recorded Apache-2.0, MIT, BSD-style, ICU/Unicode, zlib, PCRE, Protobuf, FlatBuffers and SafeParcelable notice conditions, plus higher-attention GPL-2.0, LGPL-2.1, EPL-1.0 and NPL-1.1 texts found in broad Google notice catalogs.
- Flagged generic/blank `Files:` copyleft sections for exact provenance tracing. Notice text presence does not establish that the named work is linked into the artifact or final APK.
- Recorded the Android SDK License Agreement text embedded in some ML Kit notice catalogs separately from OSS notices and the existing Google/ML Kit terms review.
- Updated `docs/THIRD_PARTY_NOTICES.md` and the Stage 8 roadmap. No dependency, runtime behavior, or license configuration was changed. No build, compilation, APK packaging or tests were run.

## 2026-12-27 — Refine embedded Android notice archive

- Targeted refresh workflow [52032918310](https://github.com/Muttakin96/Caspian-Browser/actions/runs/52032918310) re-inspected the 134 resolved non-Cefrium JAR/AAR artifacts without rerunning Gradle dependency resolution.
- Retained 36 non-empty notice/license files and skipped 9 empty candidate files; the generated report now lists every archive path and SHA-256. The 36 files have 21 distinct content hashes.
- The archive remains a discovery/retention aid, not proof of complete notice coverage or a substitute for manual text review.

## 2026-12-27 — Verify pruned Gradle checksum metadata

- Added a dedicated metadata-only workflow to resolve release and debug runtime graphs against the pruned gradle/verification-metadata.xml.
- Workflow run [52032233480](https://github.com/Muttakin96/Caspian-Browser/actions/runs/52032233480) passed for both configurations.
- All five selected GMS integrations remain resolved; Play Core and Digital Credentials remain absent.
- No dependency locks or verification metadata were regenerated in this validation workflow; no compilation, Rust build, APK packaging or tests were invoked.

## 2026-12-27 — Set Gradle dependency verification policy

- Confirmed the current verification metadata contains 410 components and 708 SHA-256 entries, with no PGP signatures or trusted keys.
- Kept SHA-256 verification enabled and PGP verification disabled; all checksum origins remain marked Generated by Gradle because they have not all been independently verified against publisher-controlled sources.
- Removed the five excluded Play Core/Digital Credentials components from verification metadata.
- Added a bounded policy report. A future public-distribution review may audit .asc availability and publisher keys before enabling narrowly scoped signature verification.
- No dependency versions or application code were changed.

## 2026-12-27 — Review Google SDK and ML Kit terms metadata

- Reconciled the refreshed POM inventory: 20 Android SDK License declarations and 3 ML Kit Terms declarations remain in the selected 145-coordinate graph; Play Core terms entries are absent after the approved exclusions.
- Added an exact-coordinate review of the Android SDK License Agreement and ML Kit/GenAI terms, distinguishing POM metadata from actual API use and redistribution rights.
- Cefrium states the GenAI Prompt API is disabled in its builds; runtime ML Kit initialization/metrics behavior and per-artifact redistribution applicability remain open.
- No additional GMS dependencies were excluded; all five selected browser capabilities remain intact.
- No build, compilation, APK packaging or application tests were run.

## 2026-12-27 — Generate and validate Caspian provisional SPDX inventory

- Added a metadata-only generator and GitHub Actions workflow for Caspian's provisional SPDX 2.3 dependency inventory.
- The generated document records 145 selected Gradle release/debug runtime coordinates and 119 Cargo Android-target registry packages: 266 package records including Caspian and the Chromium engine, with 265 DESCRIBES relationships.
- Internal checks found no duplicate SPDX IDs or dangling relationships; all five selected GMS integrations are present and Play Core/Digital Credentials are absent.
- The document passed SPDX Tools 0.8.3 validation. Package comments retain POM/Cargo provenance; license conclusions remain NOASSERTION.
- This is not a final built-APK SBOM: Cargo metadata may include build/procedural-macro dependencies, and native static components are described separately because exact object-level correlation and Caspian APK contents are unverified.
- Added a consolidated native component evidence report. Pruned five excluded Play Core/Digital Credentials entries from Gradle SHA-256 verification metadata.
- No Android/Rust compilation, APK packaging or application tests were run.

## 2026-12-27 — Verify selected Cefrium GMS dependencies

- Metadata-only Gradle resolution succeeded for both release and debug after excluding Play Core (`com.google.android.play`) and Digital Credentials (`play-services-identity-credentials`).
- Both runtime graphs retain WebOTP (`play-services-auth-api-phone`), Cast (Cast Framework/Cast), FCM Web Push (`firebase-messaging`), Barcode Detection (Play Services Vision), and fused Geolocation (`play-services-location`). Neither excluded dependency group appears in either graph.
- The selected runtime graph is now 145 external coordinates. The lockfile and generated reports were refreshed; POM metadata covers 145 coordinates (140 declared, five manually verified). Embedded notice scan covers 134 JAR/AAR artifacts and extracted 45 notice/license files.
- At this point the SHA-256 verification metadata still retained historical entries for excluded dependencies; a subsequent cleanup removed those five components. No compilation, APK packaging or application tests were performed.

## 2026-12-27 — Narrow Cefrium GMS dependency composition

- Kept WebOTP, Cast/Presentation API, FCM Web Push, Barcode Detection, and fused Geolocation.
- Excluded the Play Core group (`com.google.android.play`) because Cefrium documents app-update/review as unused and feature-delivery as unnecessary without dynamic-feature delivery.
- Excluded `play-services-identity-credentials` because Digital Credentials is not one of the selected five capabilities.
- Gradle metadata-only dependency verification is pending; runtime/build validation remains deferred to the authorized build/test stage. The exclusion is not considered verified until the resulting graph confirms all five selected integration dependencies remain present.

## 2026-12-27 — Select Cefrium GMS browser capabilities

- Chose to retain WebOTP, Cast/Presentation API, Web Push via FCM, Barcode Detection, and fused Geolocation; the no-Google composition would disable these selected capabilities or require a replacement push transport.
- Digital Credentials is not selected. Play Core app-update, review, and feature-delivery are not selected; Cefrium documents app-update/review as unused and feature-delivery as unnecessary for Caspian's non-dynamic-feature architecture.
- No dependency exclusions have been applied. Play Core and Digital Credentials removal remain subject to dependency-path and runtime/class-loading verification.
- Completed embedded runtime artifact notice extraction: 139 JAR/AAR artifacts inspected and 54 embedded license/notice text files extracted. The generated report and archive are committed; this is discovery evidence, not a complete legal reconciliation.

## 2026-12-27 — Harden Gradle license inventory workflow

- Corrected the dependency-tree parser to include nested Gradle tree entries and exclude constraint-only rows; strict checks against the committed release/debug reports identify 150 selected external coordinates with no unparsed module-coordinate lines.
- Changed license metadata extraction to retrieve the resolved component POMs from the configured Cefrium, Google Maven, and Maven Central repositories when not present in the local Gradle artifact cache. The report records POM source/retrieval results and explicitly treats declarations as metadata, not legal conclusions.
- Fixed the workflow's report staging and Git push race handling. It rebases immediately before pushing and retries bounded non-fast-forward races.
- Added a 20-minute job timeout and cancellation of superseded inventory runs to prevent stale jobs blocking newer runs.
- Current validation run [52024632645](https://github.com/Muttakin96/Caspian-Browser/actions/runs/52024632645) is still in progress. No Android/Rust build, APK packaging, or tests are invoked.

## 2026-12-27 — Bound Cast/MediaRouter source-use review

- Scanned all 43 app Kotlin source files for MediaRouter, Cast, and Google Play Services API references; none were found.
- Confirmed the app still declares AndroidX MediaRouter directly, while Cefrium's GMS/Cast dependency path also supplies it and Gradle selects 1.8.0-beta01.
- Made no dependency changes: absence of direct app API calls does not establish that Cefrium's browser-level Cast integration is unnecessary.
- Recorded the source-use boundary in the dependency inventory and roadmap.

## 2026-12-27 — Record Cefrium GMS module trade-off

- Cross-checked the resolved graph against Cefrium's official module inventory and adopting guide.
- Confirmed the full `cefrium-sdk` aggregate brings `cefrium-gms`; Cefrium documents a supported core + native-engine composition without Google libraries.
- Recorded the browser API trade-offs (WebOTP, Cast, FCM Web Push, Barcode Detection), manifest/startup/permission reduction, and the need for an explicit product decision before changing dependencies.
- Kept the current full SDK unchanged pending that decision; no speculative exclusions or version forcing.
- Updated the dependency inventory report and Stage 8 roadmap. No build or test was run.

## 2026-12-27 — Resolve and lock Gradle runtime dependencies

- Fixed the dependency-inventory workflow's Kotlin DSL issue and completed workflow run [52021646407](https://github.com/Muttakin96/Caspian-Browser/actions/runs/52021646407).
- Generated release/debug runtime dependency reports, `app/gradle.lockfile`, and SHA-256 `gradle/verification-metadata.xml`.
- Recorded the 150 selected external runtime coordinates (excluding constraint-only rows), 273 lock entries, 415 verification components, and 718 artifact hashes in `docs/reports/gradle-dependency-inventory.md`.
- Flagged Cefrium GMS transitive dependencies, the MediaRouter beta selection, signature-verification policy, and transitive license reconciliation for bounded follow-up.
- Dependency resolution only. No Android/Rust build, APK packaging, or tests were run.

## 2026-12-27 — Reconcile Cargo notice-review status and personal-use distribution scope

- Updated the uncommon-license triage checklist to reflect the bounded review now documented in `cargo-license-text-review.md`: canonical uncommon-license texts, targeted package mirrors, and every package-specific notice surfaced by the manifest-driven pass have been reviewed; all 210 retained files remain hash-recorded and archive-verified.
- Kept the limits explicit: this is not a line-by-line legal review of all 210 files, final native link-graph reconciliation still belongs to Stage 8, and the recipient-facing consolidated notice bundle is a pre-distribution task.
- Aligned the roadmap's Stage 0 exit criteria and historical codec note with the current personal-use intent. H.264/AAC patent clearance is deferred until public distribution is considered; no dependency or codec selection changed.
- Documentation-only change. No Gradle, Rust, Android build or tests were run.

## 2026-12-27 — Independently verify the published MPL source candidate

- Added a separate GitHub Actions verification workflow that downloads the expanded pre-release assets, checks the packaged SHA256SUMS file, and compares the downloaded archive bytes with GitHub's server-reported asset digest.
- The first run exposed only a checksum path-prefix mismatch; the verifier was corrected to preserve the archive's packaged `dist/` path.
- Verification passed in run [52004731847](https://github.com/Muttakin96/Caspian-Browser/actions/runs/52004731847). The downloaded archive passed SHA-256 verification, matched GitHub's digest `sha256:2d236f7fe7dba9fe4c0455736d3586e9557385b447046900886eafaacb0f1dd9`, and passed checks for the Android build scripts/configuration, recursive submodule paths and pinned source manifest.
- This verifies the published release bytes and expected source-tree structure, not correspondence with the exact shipped native binary. Exact source/binary reconciliation remains open. The candidate is hosted in the private Caspian Browser repository and is not recipient-accessible; the final source archive must be published at a recipient-accessible location with the APK.

## 2026-12-27 — Recheck Cefrium 0.24.0 SBOM status

- Re-read the retained signed SPDX file: it still has one package record, zero file records, and an undefined Chromium reference; the third-party component records remain omitted.
- Cefrium's current website now publishes a separate 310-component engine inventory and describes the per-release SBOM as covering third-party components. This is useful supplementary evidence, but no corrected signed 0.24.0 SPDX artifact was obtained or verified. The original signed SBOM remains unchanged and the corrected-upstream-SPDX gate remains open.
- Updated the SPDX review report and Stage 0 roadmap with this distinction. No SBOM was synthesized or edited.

## 2026-12-27 — Refresh Cefrium codec patent responsibility evidence

- Rechecked Cefrium's current codec policy: the standard SDK includes H.264/AAC, the `-libre` variant contains royalty-free codecs only, and Cefrium states the redistributor carries its own patent responsibility for added codecs.
- Rechecked Via Licensing's current AVC/H.264 and AAC program pages. H.264 lists media-player software and mobile devices; AAC says developers/manufacturers of end-user encoder/decoder products need a license, while bitstream distribution is a separate activity.
- Updated `docs/THIRD_PARTY_NOTICES.md` to require a written rights determination for Caspian's exact app/distribution model and territories. No codec dependency was changed; this is research, not legal clearance.

## 2026-12-27 — Expand MPL source candidate to include native build inputs

- Source review found the first candidate contained libdatachannel and recursive submodules but omitted the parent libtorrent4j 2.1.0-39 build repository, including its Android Dockerfile/scripts, Boost.Build Jamfiles and ABI build configuration.
- Expanded `.github/workflows/package-mpl-corresponding-source.yml` to pin libtorrent4j `da7d2403f06a0939bc2c51a88e67a6c4a85512ef`, libtorrent `24a3adf35d3e689bde700371337aad61b160bafa`, libdatachannel `a4d3211da33bc1114ae50d2dd12f4186b67aaba4`, and libjuice `5948a4162d37bc213d6051b67ee2876ccc5a99a6`; package the full recursive source/build tree; and assert the key Android build inputs are present.
- The expanded workflow completed successfully in run [52003501708](https://github.com/Muttakin96/Caspian-Browser/actions/runs/52003501708), publishing [expanded candidate release](https://github.com/Muttakin96/Caspian-Browser/releases/tag/mpl-source-candidate-34a7f1d297e7). GitHub reports archive asset digest `sha256:2d236f7fe7dba9fe4c0455736d3586e9557385b447046900886eafaacb0f1dd9` (74,064,348 bytes); independent download/checksum verification remains pending.
- The earlier libdatachannel-only candidate is superseded and must not be used as final corresponding source.
- Added `docs/reports/mpl-source-build-input-audit.md` recording exact upstream commits, recursive submodule pins, Android build scripts and configuration evidence.
- Updated the MPL delivery procedure, third-party notice checkpoint and Stage 0 roadmap. No Gradle/Rust/Android build or tests were run.

## 2026-12-27 — Publish MPL source candidates as GitHub pre-releases

- Replaced the temporary Actions artifact upload with a GitHub pre-release containing the pinned libdatachannel/libjuice source archive and SHA-256 file as durable release assets.
- Each candidate release is tagged to the exact Caspian Browser workflow commit; reruns for the same commit replace the two assets, while different commits receive separate candidate tags.
- Release notes explicitly state that the archive is not yet reconciled with the exact shipped native binary and must not be treated as final MPL corresponding-source delivery.
- Successfully executed run [51997904341](https://github.com/Muttakin96/Caspian-Browser/actions/runs/51997904341), publishing [candidate release](https://github.com/Muttakin96/Caspian-Browser/releases/tag/mpl-source-candidate-51ed8bde37b7) with both assets. GitHub reports archive digest `sha256:9858c4d35a67da30ff93f56ad5f71e9d02492bbe37fdd1cee8bb02bac7732465`; independent download/checksum verification remains pending.
- Updated the source-delivery procedure, third-party notice checkpoint and Stage 0 roadmap. Exact binary/source reconciliation remains open. No Gradle/Rust/Android build or tests were run.

## 2026-12-27 — MPL corresponding-source package candidate

- Added push-on-workflow-change execution and archive checksum/content-path checks to the pinned libdatachannel/libjuice source-packaging workflow.
- Run 51994864291 checked out libdatachannel a4d3211da33bc1114ae50d2dd12f4186b67aaba4 and libjuice 5948a4162d37bc213d6051b67ee2876ccc5a99a6, created the source archive, verified its SHA-256 and confirmed expected source/manifest paths.
- GitHub Actions rejected artifact retention because the repository storage quota is exhausted. The archive was not retained for download; rerun after quota recovery. Exact shipped-binary reconciliation and durable recipient-facing publication remain open. No build or test was run.

## 2026-12-27 — Complete bounded Cargo package-specific notice pass

- Extended the metadata-only archive verifier to extract and SHA-256-check the exact COPYRIGHT files for rand 0.10.5, rand_core 0.10.1, rand_pcg 0.10.3, utf8_iter 1.1.0 and utf_types 1.0.0.
- Reviewed the archived texts: retained Rand Project/Rust Project attribution; Mozilla Foundation attribution; the Rust standard-library adaptation reference in utf8_iter; and utf_types' test-only public-domain qualification.
- Confirmed the archive still verifies 210/210 entries with zero missing files or hash mismatches (workflow run 51994662570). Completed the bounded manifest-driven package-specific notice pass; full legal review, linked-component reconciliation, license election and recipient-facing notice packaging remain open.
- Updated the Cargo review report, third-party notice index and Stage 0 roadmap. Metadata-only workflow; no Gradle build, Rust compilation, Android build or tests were run.

## 2026-12-27 — Cargo license archive integrity verification

- Added a metadata-only GitHub Actions verification workflow. It extracted the committed archive and checked all 210 manifest entries against their SHA-256 hashes: 210 verified, zero missing, zero mismatches.
- Extracted and inspected the exact nested `tracing-core 0.1.37/src/spin/LICENSE`: MIT License, copyright Mathijs van de Nes (2014); SHA-256 recorded in the verification report.
- Updated the Cargo license text review, third-party notice index and Stage 0 roadmap. This is archive-integrity evidence, not a legal clearance or final linked-component audit. No Gradle/Rust/Android build or tests were run.

## 2026-12-27 — Cargo license text and notice review checkpoint

- Reviewed canonical SPDX texts for Unicode-3.0, ISC, Zlib, Unlicense, CDLA-Permissive-2.0 and BSD-3-Clause, plus Boost Software License 1.0 from the Boost 1.90.0 source tag.
- Reviewed public exact-version/source mirrors for ring 0.17.14, atomic-waker 1.1.2, cfg_aliases 0.2.2, cesu8 1.1.0, ryu 1.0.23 and tinyvec 1.13.3; documented retention conditions and attribution details.
- At this earlier checkpoint, archive extraction and exact nested-notice inspection were still outstanding. This was superseded by the later successful archive-verification workflows 51994163219 and 51994662570, which verified all 210 entries and extracted the exact tracing-core and five additional package-specific COPYRIGHT texts.
- Updated the third-party notice index and Stage 0 roadmap. This is a bounded source-text review, not legal clearance or proof of final linked components. No Gradle/Rust/Android build or tests were run.

## 2026-12-27 — Cargo uncommon license-family triage

- Reviewed the locked Cargo inventory's less-common declared license families: Unicode-3.0, ISC, Zlib, BSL-1.0, Unlicense, CDLA-Permissive-2.0 and BSD-3-Clause.
- Flagged additional retained notices for ring (BoringSSL, Fiat, vendored once_cell), atomic-waker, cfg_aliases, tracing-core, unicode-ident, cesu8 and jni-sys-macros.
- Added a bounded triage report. This is inventory-based obligation mapping, not a text-by-text legal review or proof every crate is linked into the final binary. Exact text inspection, linked-component reconciliation and recipient-facing notice packaging remain open. No builds or tests were run.

## 2026-12-27 — MPL corresponding-source packaging preparation

- Added a manual GitHub Actions workflow that checks out the pinned libdatachannel revision, initializes recursive submodules, verifies the exact libjuice revision, and packages a source archive with a manifest and checksum.
- Added a release procedure distinguishing a temporary Actions artifact from durable recipient-facing source delivery. The package must still be reconciled against the exact shipped native binary and any local modifications, then published alongside the APK with a clear recipient link.
- Updated third-party notices and the Stage 0 roadmap. The MPL source-delivery obligation remains open; no legal-compliance claim is made. No Gradle/Rust/Android build or tests were run.

## 2026-12-26 — Direct dependency license inventory checkpoint

- Expanded `docs/THIRD_PARTY_NOTICES.md` to identify current direct AndroidX runtime dependencies (Apache-2.0), Android Gradle Plugin build tooling (Apache-2.0), libtorrent4j Android artifacts (MIT), and direct Rust crates (Reqwest MIT OR Apache-2.0, Tokio MIT, bytes MIT, JNI MIT OR Apache-2.0).
- Recorded an important remaining gap: libtorrent4j 2.1.0-39 release notes identify native components including libtorrent, OpenSSL 3.5.5, Boost 1.90.0 and libdatachannel; their exact bundled license/notice obligations still need artifact-level inventory.
- Kept the complete Gradle runtime graph, Cargo.lock transitive license report, Cefrium 0.24.0 signed release artifacts, codec review and reproducible CI open. No Gradle task, build, Rust compilation or test was run.

# Changelog

## 2026-12-26 — Stage 0 reproducibility preparation

- Added a GitHub Actions workflow that generates and commits the root `Cargo.lock` using the pinned Rust 1.85.1 toolchain. The workflow now rebases before committing to avoid races with newer branch commits. Dependency resolution succeeded and the lockfile was committed; this is not a build or test.
- Declared `Cargo.lock` as an input to the Gradle `buildRustAndroid` task so native outputs are invalidated when the resolved Rust dependency graph changes.
- Updated third-party notices to identify Cefrium 0.24.0 and its exact release artifact names. The NOTICE, SPDX SBOM, checksum manifest and detached signature remain unverified and are still distribution blockers.

## 2026-12-26 — Cefrium 0.24.0 security-maintenance update

- Updated the `cefrium-sdk` dependency and `com.cefrium` Gradle plugin together from 0.23.0 to 0.24.0.
- Kept the existing engine-neutral adapter and did not adopt the new extension or isolated-world APIs.
- Reviewed the official 0.24.0 release notes: no breaking changes were listed for the existing public APIs used by the audited adapter. The published dependency inventory lists Guava 33.7.2-jre; the plugin enforces a minimum of 31, and the app has no direct Guava declaration.- The resolved Gradle graph, artifact resolution/integrity, adapter compilation and package-size impact remain Stage 8 verification items. No build or test was run.

# Changelog

## 2026-12-26 — Native HTTP coordinator integration

- Connected eligible HTTP(S) GET requests to the bounded native manager after destination consent; POST/non-GET requests remain on Cefrium.
- Kept the Cefrium callback pending during native execution: success cancels it, while failure falls back to Cefrium using the same staging path.
- Added native download records and pause/resume/cancel/remove actions to the existing download coordinator and list. Normal single-stream checkpoints restore after process restart; private state remains memory-only.
- Added profile-scoped cookie-provider lookup on Cefrium's UI thread, redirect-scoped cookie refresh, and suppression of late cookie callbacks after cancellation.
- Profile deletion now closes native admission and drains; private teardown drains before closing the incognito keeper. Added safe fallback for unexpected HTML responses and checkpoint protocol continuity across acceleration-setting changes. Added HTTPS-to-HTTP redirect downgrade rejection, orphaned partial cleanup, and recovery of completed staging files renamed immediately before process death. Removed the superseded standalone transfer primitive.
- Added retry from zero after transient restored-transfer failures, cleanup of checkpoints for deleted profiles, and suppression of late Cefrium cancellation callbacks against native-owned staging paths. Checkpoints now retain the originating MIME type, including when a response omits Content-Type.
- Added durable normal-profile native download history using atomic per-record files for state transitions and terminal records. Metadata excludes cookies/authentication and private sessions; progress callbacks do not trigger disk writes. History is restored with the download list and removed with the record/profile. A complete staging file found after process death is recovered for publication even if the last persisted record state was still In Progress; interrupted entries without checkpoints can be resumed from byte zero. Broader retry policy and Stage 8 verification remain open. SAF publication now uses truncating output mode and attempts to clear partial bytes on write failure without deleting the user-selected document; staging remains available for retry. No build or test was run.

## 2026-12-26 — Bounded native HTTP transfer manager foundation

- Added a process-owned native HTTP manager, lazily owned by the Application. It separates transfer workers from segmented-request workers and bounds both queues; overload is rejected rather than queued without limit.
- Added operation-scoped pause/cancel controls and bounded cancel-and-await draining by profile or private-session identity. The manager owns native execution only; the existing coordinator still uses Cefrium for every regular download.
- No build or test was run; coordinator/UI integration remains pending.

## 2026-12-26 — Preserve originating download method

- Added the originating HTTP method to the engine-neutral download request using Cefrium 0.23.0's `DownloadItem.getMethod()` API. Native transfer takeover can now be limited to GET; POST/form downloads remain on Cefrium because the native transport has no request-body replay support.
- Coordinator integration remains pending. No build or test was run.

## 2026-12-26 — Native download control source correction

- Added the missing `AtomicReference` import used by native download pause/cancel control.
- This corrects an obvious Kotlin source dependency; no build or test was run. Native transfer coordinator/UI integration remains pending.

## 2026-12-26 — Validator-safe single-stream pause/resume foundation

- Added distinct running, pause-requested and canceled control states. Pause aborts the active request without marking the transfer canceled; explicit cancel removes the partial file and checkpoint.
- Single-stream downloads use a stable `.part` file and persist a checkpoint only when the server confirms byte ranges, known total length, identity encoding and a strong ETag or Last-Modified validator.
- Resume sends Range plus If-Range and verifies HTTP 206, exact Content-Range/total, stable final URL, identity encoding and unchanged validator before appending. Invalid or mismatched checkpoints are discarded and the transfer restarts from zero.
- Segmented transfers now atomically checkpoint completed batches after forcing their bytes to storage. Resume validates the saved staging file and exact segment boundaries, then requests only missing ranges with the original final URL, segment size and If-Range validator. In-flight segments from a paused batch are safely re-requested; explicit cancellation and invalid resource responses discard the checkpoint and partial file.
- The runner receives the checkpoint store and returns explicit paused/checkpoint status. It is still not connected to the coordinator or UI; Cefrium remains the active regular-download executor.
- No builds or tests were run.

## 2026-12-26 — Native HTTP checkpoint-store foundation

- Added a checkpoint model/store with atomic durable files for normal profiles and memory-only storage for private sessions.
- Checkpoints are scoped by profile and operation and bind to the source/final URL, staging path and staging identity, total length, identity encoding, validator, transfer mode and completed byte ranges.
- Cookie values and authentication material are not part of the checkpoint model. The store is not yet wired to workers, pause/resume controls or coordinator recovery; this does not switch regular downloads away from Cefrium.
- No builds or tests were run.

## 2026-12-26 — Approved validator-safe native HTTP pause/resume policy

- Approved retaining partial native HTTP data only when byte-range support and a strong ETag or Last-Modified validator make resumption safe.
- Resume must use Range plus If-Range and verify 206 status, exact Content-Range, total length, stable final URL, identity encoding and unchanged validator before accepting data.
- If verification is unavailable or fails, discard partial data and restart from zero; never append unverified bytes.
- Pause is distinct from cancel. Explicit cancellation and private-context teardown discard partial data. Normal checkpoints must be atomic, profile-scoped and contain no credentials; private checkpoints remain memory-only and are discarded with the private context.
- This records the approved policy only. Native worker checkpointing and coordinator integration remain pending; Cefrium remains the active regular-download executor. No builds or tests were run.

## 2026-12-26 — Acceleration-aware native HTTP strategy selector

- Added `NativeHttpDownloadRunner` to consume the global acceleration preference: Off selects single-stream; Balanced/Fast attempt validator-backed segmented transfer using the configured segment size and concurrency.
- The runner falls back to single-stream only when the segmented worker reports that Range support or consistency is insufficient. Transport failures and cancellation remain visible errors and are not masked by retrying a second transfer.
- The runner is not yet wired into `BrowserDownloadCoordinator`; Cefrium remains the active regular-download executor.
- No builds or tests were run.

## 2026-12-26 — Shared download acceleration preference

- Added a global Off/Balanced/Fast setting under Settings → Downloads, defaulting to Balanced.
- Regular HTTP policy values are one stream (Off), three 4 MiB segments (Balanced), and six 8 MiB segments (Fast). The worker integration is still pending, so these are policy values only at this point.
- Torrent policy now applies session-wide libtorrent connection limits of 200 (Off/default), 300 (Balanced), and 450 (Fast). A setting change updates an already-running session on its serialized worker.
- Values are bounded and provisional; they are not performance benchmarks. Stage 8 must verify device/network impact and tune if necessary.
- No builds or tests were run.

## 2026-12-26 — Validator-backed segmented HTTP worker

- Added a standalone segmented downloader using a one-byte Range probe. Segmentation is attempted only when the server confirms `206`, `Accept-Ranges: bytes`, a known total length, identity encoding and a strong ETag or Last-Modified validator.
- Each segment uses a bounded `Range` plus `If-Range` request and revalidates status, final URL, validator, exact `Content-Range`, optional Content-Length and actual bytes received before its bytes are written at the expected file offset.
- Segment count is capped at 4096, segment size is bounded to 1–16 MiB, concurrency is bounded to 1–6, and work is submitted in bounded batches. The staging file is preallocated, synced and promoted only after all segments complete.
- If range support or consistency cannot be proven, the worker returns an unsupported result so the caller can use the single-stream worker. Transport errors and cancellation remain errors rather than being silently retried. Worker components are not yet connected to the download coordinator/UI.
- Cancellation now waits for active segment tasks to terminate before temporary staging cleanup, avoiding writers racing with deletion.
- No builds or tests were run.

## 2026-12-26 — Native single-stream download worker

- Added `NativeHttpDownloadWorker` as the safe single-stream baseline. It writes to a unique temporary file in the destination directory, requires HTTP 200 and identity content encoding, validates Content-Length when supplied, syncs the file, then promotes it to the staging path only after a complete transfer.
- Added cancellation state shared with the transfer owner, including active-response cancellation and profile/operation cancellation during JNI open. Progress callbacks are throttled to at most one per 250 ms, plus a final update.
- Rust now explicitly requests `Accept-Encoding: identity`, avoiding transparent compression changing byte counts or invalidating later Range semantics.
- The worker is deliberately not wired into the coordinator yet; existing Cefrium downloads remain the active production path until native lifecycle, records, fallback and profile-drain integration are complete.
- No builds or tests were run.

## 2026-12-26 — Native HTTP contract version 2

- Bumped the Kotlin-facing native API handshake to version 2 because HTTP-open now carries optional Cookie, Range and If-Range request arguments and exposes allowlisted response headers.
- Kotlin and Rust version constants are updated together so an older native library fails the compatibility check rather than being called with the new JNI signature.
- No builds or tests were run.

## 2026-12-26 — Validated Range request plumbing

- Added optional single-byte-range and If-Range parameters to the Kotlin → direct JNI → Rust HTTP request contract.
- Rust accepts only one valid `bytes=start-end` or `bytes=start-` range, rejects malformed and multi-range values, and requires Range when If-Range is supplied.
- Redirect resolution retains the Range request but drops the prior If-Range validator after a redirect so the destination is revalidated independently.
- This is request plumbing only; safe segment planning, validator comparison, concurrent transfer, assembly, fallback and resume remain unimplemented. No builds or tests were run.

## 2026-12-26 — Explicit profile-cookie redirect resolution
- Added a worker-thread Kotlin request helper that follows at most ten HTTP redirects without relying on Reqwest automatic redirects.
- Each redirect response is closed before the next request; each destination URL is validated as credential-free HTTP(S) and obtains a fresh cookie header from the originating profile provider.
- Cookie lookup has a bounded callback wait; late callback results are discarded after timeout/interruption. The helper is not yet connected to the download coordinator, and cancellation during lookup remains pending.
- No builds or tests were run.

## 2026-12-26 — Scoped cookie argument in native HTTP bridge

- Added an optional Cookie argument to the direct JNI HTTP-open contract and a separate Rust request field; request Debug output reports only whether a cookie is present, never its value.
- Disabled automatic Reqwest redirects so a request-scoped cookie cannot be implicitly forwarded; the caller must resolve redirects and obtain a fresh URL-matched cookie header for each request.
- Added a response-header accessor restricted to Location, Content-Length, Accept-Ranges, Content-Range, ETag, Last-Modified, Content-Type and Content-Encoding. Sensitive cookie and authentication response headers are not exposed.
- The native path remains unconnected to the Kotlin download coordinator. Manual redirect handling, transfer ownership/lifecycle, segmented downloads, and torrent acceleration remain pending. No builds or tests were run.

## 2026-12-26 — Profile-bound download cookie capability

- Extended the engine-neutral download request with its originating normal-profile identity and a transient URL-scoped cookie-header provider.
- Bound the provider to the exact Cefrium profile used by the originating session; private sessions use their in-memory incognito profile and expose no persistent profile ID.
- Restricted cookie lookup to HTTP(S) URLs and suppress callback values after the originating session closes. The capability is separate from cookie metadata UI and does not enumerate or persist cookies.
- JNI/Rust cookie transport, redirect re-scoping, regular-download execution, operation draining, segmented transfers, and torrent acceleration remain pending. No builds or tests were run.

## 2026-12-24 — Lazy Tokio runtime and JNI HTTP streaming

- Added one process-level Tokio multi-thread runtime, initialized lazily on the first native HTTP request and bounded to two worker threads; it is reused rather than created per operation.
- Exposed Rust HTTP GET/HEAD through direct JNI with profile/operation identity, status and final-URL metadata, streamed byte chunks, cancellation by identity while waiting for response headers, cancellation by handle after open, and explicit close.
- Added a Kotlin AutoCloseable response owner. Native library compatibility checking remains separate from runtime creation; app startup does not start Tokio workers.
- The JNI layer catches Rust panics at exported operation boundaries. The API is not yet connected to Cefrium downloads or app download UI.
- Native open/read calls must run off the Android main thread. Callers must close response handles. Cancellation during response-header wait uses the profile and operation IDs from a separate thread.
- No builds or tests were run.

# Changelog

## 2026-12-24 — Cancellable asynchronous HTTP streaming

- Replaced the blocking Reqwest client and body reader with asynchronous HTTP execution and chunk streaming.
- Added cancellation-aware waits for response headers and body chunks, a 60-second response-header deadline, and a 30-second body inactivity timeout; cancellation polling interval is 100 ms.
- The transport receives its Tokio runtime from the caller and does not create a runtime, worker pool, or background thread.
- No JNI operation entry points or download integration were added. No builds or tests were run.

## 2026-12-24 — Initial Rust HTTP transport

- Added the `caspian-net` crate with reusable profile/operation-correlated HTTP GET/HEAD execution.
- Added HTTP/HTTPS-only URL validation, rejection of URL credentials and Cookie/Authorization request headers, bounded request headers and redirects, and a 15-second connect timeout.
- Kept TLS certificate verification enabled through Reqwest/Rustls defaults; no cookie jar, credential store, response cache, Android API, downloader, or JNI operation entry point was added.
- Response bodies originally used blocking reads; this was superseded by the cancellable asynchronous streaming implementation above.
- Android trust-store/user-certificate and proxy compatibility remain unverified. Cefrium-triggered downloads and libtorrent4j torrent transfers are unchanged.
- No builds or tests were run.

## 2026-12-24 — Native operation contracts

- Added reusable Rust request/result/event contracts carrying explicit profile and operation identities.
- Added progress snapshots and documented producer-side coalescing to avoid unbounded event queues and per-chunk JNI/UI updates.
- Kept cancellation cooperative and idempotent through a shared token.
- Documented bounded per-subsystem worker/buffer limits; numeric limits and worker management are deferred until real workloads exist.
- No JNI operation entry points, worker pools, builds, or tests were added in this contract-only pass.

## 2026-12-24 — Direct JNI bootstrap

- Added a separate `caspian-jni` Rust `cdylib` crate depending on the platform-independent `caspian-core` crate.
- Added a minimal JNI compatibility handshake exposing the native API version and core identifier.
- Added the matching Kotlin `NativeCoreBridge` and asynchronous `NativeCoreRuntime` startup check.
- Connected native initialization to `CaspianApplication` using a short-lived background thread; existing browser startup remains independent of native availability.
- Pinned the Rust toolchain and cargo-ndk version; added Gradle integration to build and package arm64-v8a, armeabi-v7a, and x86_64 shared libraries.
- Added generated native output and Cargo build artifacts to Git ignore rules.
- Updated architecture, roadmap, and build prerequisites. This is source-level integration only; no builds or tests were run.

## 2026-12-24 — Architecture reset

- Began an architectural reset after identifying that the original baseline omitted the user's explicit Rust requirement.
- Re-established Kotlin + native Android Views/XML for UI, Android platform APIs, tabs, profile registry, and lifecycle.
- Re-established Rust as a required core for performance-sensitive networking, regular HTTP/HTTPS download processing, reusable network utilities, and media/stream/playlist processing.
- Kept Cefrium/Chromium behind an engine-neutral browser adapter; browser rendering and page execution are not moving into Rust.
- Recorded strict profile isolation across Kotlin and Rust, with explicit profile identity on every Rust operation and no global active-profile routing state.
- Recorded one shared tab collection for normal and split-window browsing.
- Added the shared Download Acceleration plan: HTTP Range segmentation with safe single-stream fallback for regular downloads, and independent torrent peer/connection/piece concurrency tuning.
- Deferred Tor completely for this implementation pass: no Arti, Orbot, bundled daemon, settings, or routing code.
- Added a root Cargo workspace and minimal rust/caspian-core crate with validated profile/operation IDs, typed errors, and cooperative cancellation. This is a pure-Rust foundation only; Android binding and native build integration are pending.
- Existing Kotlin/Cefrium/libtorrent4j source is now an audit/reuse candidate, not automatically accepted as compliant with the revised architecture.
- No builds or tests were run.

## 2026-12-26 — Native transfer admission and teardown gate

- Added synchronized admission gates for normal profiles and the private context. New native work is rejected once teardown begins, while work admitted immediately before closure is tracked and included in the drain.
- Added profile block-and-drain and explicit unblock for an aborted deletion. A failed drain leaves the profile blocked.
- Private teardown now clears memory-only checkpoints only after all private operations finish; timeout leaves admission closed and checkpoint data intact until a later successful drain.
- This is not coordinator integration. Cefrium still handles all regular downloads; no build or test was run.



## 2026-12-26 — Segmented HTTP checkpoint/resume

- Replaced segmented pause-from-zero behavior with durable completed-batch checkpoints. Each batch is forced to the staging file before its ranges are atomically persisted.
- Resume verifies checkpoint source URL, staging path/length, original segment size and exact segment boundaries. Remaining segments use the saved final URL and If-Range validator; changed validators, mismatched ranges or unsafe responses discard the partial and fall back to a fresh single-stream transfer.
- A pause during a batch retains only previously checkpointed ranges; unfinished or not-yet-checkpointed segments are safely requested again. Explicit cancellation remains destructive. Private checkpoints stay memory-only.
- No build or test was run; Stage 8 verification remains pending.


## 2026-12-26 — SAF publication failure handling

- SAF publication now opens the CreateDocument URI with truncating write mode so a retry replaces rather than appends to any prior partial content.
- If copying fails, the publisher attempts to truncate the newly created document but does not delete it. The complete app-owned staging file and remembered destination remain available for a later retry.- Completed Cefrium download display-name metadata is intentionally retained after destination URI cleanup because the Downloads list still needs it.
- Provider-specific truncate behavior remains a Stage 8 verification item. No build or test was run.


- Removed the unused synthetic staging-file identity field from native checkpoints. Resume validation relies on the operation/profile key, exact staging path, file length, source URL, validator and completed range boundaries rather than implying an OS-level file identity check.


## 2026-12-26 — Preserve verified checkpoints on transfer errors

- When a resumed single-stream request fails for a non-cancel/non-pause reason, the worker truncates the partial file back to the last saved offset, syncs it, and retains the checkpoint for a later user-triggered Resume.
- When a segmented batch fails, the worker retains the last atomically saved completed ranges and staging file. Segments from the failed/uncheckpointed batch remain unmarked and are requested again on resume.
- Progress is reset to durable bytes before the failure is surfaced. Unsafe Range responses, invalid checkpoints and explicit cancellation still discard the affected partial state. No automatic retry/backoff was added; retry remains user-controlled.
- No build or test was run.


## 2026-12-26 — Motion helper cleanup

- Fixed `AlertDialog.Builder.showWithMotion()` to create the dialog before passing it to the shared motion helper. Each dialog is now shown once instead of receiving a redundant second `show()` call.
- Kept motion limited to lightweight native-View transitions; Chromium surfaces remain unanimated and Android's disabled-animator setting remains respected. No build or test was run.


## Stage 0 — Gradle wrapper (2026-12-26, source/configuration only)

- Added the official Gradle 9.7.1 POSIX and Windows wrapper scripts and the wrapper JAR from the `gradle/gradle` `v9.7.1` source tag.
- Configured `gradle-9.7.1-bin.zip` and pinned its published SHA-256 checksum: `acd53f1edaf02f1a8ff99879f8a34b302661a057d9b063ae9e35b552f804d20a`.
- The POSIX `gradlew` file is committed executable. The wrapper configuration is present, but no Gradle invocation, build, or test was run; Stage 8 remains the verification stage.


## Stage 0 — Cefrium release-artifact verification status (2026-12-26)

- Rechecked the official Cefrium 0.24.0 release and verification documentation. It confirms the versioned NOTICE, SPDX SBOM, signed SHA-256 manifest, and maintainer fingerprint.
- Retried direct retrieval of the four exact Codeberg release assets. The retrieval channel still reports them inaccessible; no artifact contents, signature, or checksum verification are claimed. The distribution blocker remains open.


## Stage 0 — cargo-ndk version enforcement (2026-12-26)

- Added a Gradle preflight task that checks the actual `cargo ndk --version` executable output and rejects versions other than 3.5.4.
- Made the native Rust build task depend on this preflight so the version check cannot be skipped by the normal Android preBuild path.
- Updated README installation and verification instructions. No build or test was run; execution remains deferred to Stage 8.
## 2026-12-26 — libtorrent native dependency trace

- Traced libtorrent4j 2.1.0-39 to upstream source commit `da7d2403f06a0939bc2c51a88e67a6c4a85512ef`.
- Recorded its exact libtorrent revision `24a3adf35d3e689bde700371337aad61b160bafa`, libdatachannel revision `a4d3211da33bc1114ae50d2dd12f4186b67aaba4`, OpenSSL 3.5.5 and Boost 1.90.0.
- Followed libdatachannel's pinned submodules and documented their declared licenses, including MPL-2.0 obligations for libdatachannel/libjuice.
- Kept actual per-ABI binary linkage, optional feature selection, file-specific libtorrent notices and corresponding-source distribution verification open. Source dependency presence is not treated as proof of binary inclusion.



## 2026-12-26 — metadata-only Cargo license inventory workflow

- Added `.github/workflows/cargo-license-inventory.yml`.
- The workflow runs `cargo metadata --locked --format-version 1` using the pinned Rust 1.85.1 toolchain and commits the generated Markdown license-expression inventory to `docs/reports/cargo-dependency-licenses.md`. The first metadata pass resolved 157 registry packages with zero packages missing both `license` and `license_file` metadata. The initial artifact upload failed because the repository's Actions storage quota was exhausted; the workflow was changed to commit the report instead, and the corrected run succeeded.
- The workflow does not run Cargo build, check, test, Gradle, NDK or Android compilation tasks. It reports declared Cargo license metadata only; license-text review and SPDX validation remain manual follow-up.

## 2026-12-27 — Refresh provisional SBOM after embedded-notice recovery

- Re-ran the metadata-only embedded-notice scan with bounded retries after Maven Central intermittently failed to serve `androidx.dynamicanimation:1.1.0`; the final report retains all 36 non-empty notice files across 134 inspected JAR/AAR artifacts.
- Regenerated Caspian's provisional SPDX 2.3 inventory from the refreshed source metadata. The 266-package / 265-relationship document passed internal consistency checks and external `spdx-tools==0.8.3` validation. Source digest: `36e19d7fb28acc7f6c97916c38b215c024d0a05dd5fea94c3441c95fabe5b8b6`.
- This remains a provisional dependency inventory, not a final built-APK SBOM or legal conclusion. Manual review of all 36 notice texts and native/engine component reconciliation remain open. No Android/Rust compilation, tests or APK packaging were run.


## 2026-12-27 — Cefrium SBOM disposition and Stage 0 blocker correction

- Sent the previously reviewed inquiry to `cefrium@proton.me`, asking about the undefined SPDX package references, intentionally omitted third-party package records, availability of a corrected signed artifact, and the authoritative relationship between the signed release and the separate 310-component inventory.
- Recorded the decision in `docs/reports/cefrium-0.24.0-spdx-review.md`: keep the authentic upstream artifacts unchanged; track the defective/incomplete SBOM as a supply-chain documentation risk, not a development-entry blocker. Caspian work does not wait for Cefrium's reply.
- Updated the roadmap and third-party notices accordingly. During Stage 8, generate and validate Caspian's own SBOM from the resolved Gradle graph and actual native-linkage evidence; do not represent it as a corrected Cefrium SBOM.
- Clarified that exact MPL shipped-binary/source correspondence and recipient-accessible source publication are conditional release tasks if an APK is distributed. Caspian is currently personal-use only, so this does not block ongoing implementation. Applicable license and notice obligations remain tracked.
- No engine, dependency, source implementation, or build configuration was changed. No Gradle invocation, build, Rust compilation, Android build or test was run.


## 2026-12-27 — Stage 8 dependency verification started

- Confirmed Stages 1–7 bounded source audits are complete; remaining functional, lifecycle, security, compatibility and performance checks require Stage 8 runtime evidence.
- Enabled Gradle dependency locking for the app and added `.github/workflows/gradle-dependency-inventory.yml`. The workflow resolves release/debug runtime graphs, writes dependency locks and SHA-256 verification metadata, and commits the reports without compiling Android or Rust code.
- First workflow run is queued: [52020582979](https://github.com/Muttakin96/Caspian-Browser/actions/runs/52020582979). No Android build, Rust compilation, APK packaging or device test has been run.
- Moved the broader motion-polish review into the Stage 8 device/UI pass so changes are based on observed behavior rather than speculative animation.


## 2026-12-27 — Correct Gradle dependency catalog accessor

- Inspected failed Stage 8 dependency-inventory run [52020919344](https://github.com/Muttakin96/Caspian-Browser/actions/runs/52020919344). Gradle reached project configuration but failed because `libs.findLibrary(...)` is not a generated version-catalog accessor; the x86_64 alias is exposed as `libs.libtorrent4j.android.x86_64`.
- Replaced the invalid lookup with the generated typed accessor in `app/build.gradle.kts` (commit `ac7241e9e90c264c2d951d22a16b59cbebe0b4f2`). The workflow is configured to rerun on this path; dependency graph and metadata generation remain unverified pending that run.
- This is dependency-resolution/configuration work only. No Rust compilation, Android build, APK packaging or device test was performed.


## 2026-12-27 — Gradle runtime license metadata extraction

- Completed POM license-metadata extraction for all 150 selected external release/debug runtime coordinates in workflow run [52024632645](https://github.com/Muttakin96/Caspian-Browser/actions/runs/52024632645).
- 145 coordinates contain a POM license declaration; five have no declaration and are explicitly listed for package-specific license-text verification. Google ML Kit Terms of Service and Android SDK License metadata are tracked separately from open-source license grants.
- Recorded the results and remaining reconciliation work in `docs/reports/gradle-runtime-license-inventory.md` and `docs/reports/gradle-dependency-inventory.md`.
- This was metadata-only. No dependency changes, Android/Rust compilation, APK packaging or tests were performed.


## 2026-12-27 — Verify undeclared Gradle POM licenses

- Verified the five runtime coordinates whose POMs lacked license elements against exact-version upstream source or artifact metadata.
- Identified Apache-2.0 for Auto Service annotations, Guava, FailureAccess and ListenableFuture; BSD-3-Clause for protobuf-javalite.
- Recorded evidence links and the remaining JAR/notice reconciliation boundary in the Gradle runtime license report.


## 2026-12-27 — Trace Cast-driven MediaRouter beta selection

- Completed metadata-only `dependencyInsight` reports for MediaRouter and Play Services Cast in workflow run [52025387432](https://github.com/Muttakin96/Caspian-Browser/actions/runs/52025387432).
- Confirmed `cefrium-gms` brings Cast Framework 22.2.0, which requests MediaRouter 1.8.0-beta01; the beta wins over Cefrium core's 1.7.0 request and is pinned by dependency locking.
- Preserved the current dependency composition. No forced version, exclusion, or GMS/no-Google product decision was made.


## 2026-12-27 — Review Cefrium GMS component roles and Google terms

- Reconciled the GMS dependency purposes against Cefrium's current component inventory: WebOTP, Cast, FCM Web Push, Barcode Detection, fused location and Digital Credentials.
- Confirmed Cefrium documents ML Kit GenAI as disabled and Play Core app-update/review as unused by its engine; feature-delivery is only relevant to apps using dynamic feature modules.
- Reviewed official Play Core, Android SDK and ML Kit terms at a high level. A narrow Play Core exclusion is a candidate cleanup, but no dependency was changed pending runtime-path confirmation and project approval.
- Recorded the conditional terms and remaining boundaries in the dependency report and third-party notices.
