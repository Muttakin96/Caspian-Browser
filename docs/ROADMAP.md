# Arcane Browser implementation roadmap

This is the consolidated roadmap. It preserves the original nine-stage product plan and its feature requirements while integrating the revised Kotlin + Rust + direct JNI architecture. The original stage numbering and scope remain intact; Rust work is placed in the stages where it belongs rather than replacing the product roadmap.

**Status policy:** A checked item means its source implementation was present in the pre-reset project or has since been added. It does not mean that implementation has passed the revised architecture audit or final verification. Items marked for audit must be checked against current source before reuse or modification. A stage is complete only when its implementation, documentation, and exit criteria are verified.

**Verification policy:** Do not run builds or tests during implementation. Consolidated build, runtime, compatibility, security, and performance verification is Stage 8, after all implementation stages are complete. Source-level checkmarks are not build/runtime verification.

## Distribution intent (2026-12-27)

Arcane Browser is currently intended for the user's personal use, not public or commercial distribution. Do not treat public-distribution codec patent clearance as a blocker for ongoing personal-use engineering. Before any decision to publish or distribute Arcane publicly, reassess H.264/AAC patent licensing for the actual territories, distribution model and selected Cefrium SDK, along with recipient-facing source delivery and other release obligations. This deferral does not waive or remove applicable open-source license, attribution or notice obligations during development and use.

## Stage 0 — Foundation and architecture

**Status: Architecture and bounded Stages 1–7 source audits are documented; the Gradle 9.7.1 wrapper and Cargo.lock are committed; Cefrium release assets/signature/AAR checksum, libtorrent4j ABI binaries, and Cargo license archive integrity are verified. The bounded Cargo uncommon-family and package-specific notice review is complete. Remaining gates: Gradle resolved runtime graph/verification metadata, final linked-component/license-election reconciliation and recipient-facing notice packaging, MPL corresponding-source delivery, reproducible build/CI closure, and Stage 8 verification. The defective/incomplete signed Cefrium 0.24.0 SPDX SBOM is a tracked upstream supply-chain risk, not a development-entry blocker; vendor clarification was requested by email on 2026-12-27. Independently generate and validate Arcane's own SBOM during Stage 8. Codec patent clearance remains deferred until public distribution is considered.**

### Original project foundation
- [x] Establish project identity, private repository, and documentation baseline.
- [x] Record Cefrium as the initial browser engine and preserve an engine-agnostic boundary.
- [x] Select Kotlin with native Android Views and XML; exclude Jetpack Compose.
- [x] Establish the single `:app` module.
- [x] Pin application ID `com.revivelabs.arcanebrowser` and initial version `0.1.0`.
- [x] Add Gradle settings, version catalog, app configuration, manifest, Activity, and layout.
- [x] Add Cefrium 0.24.0 and documented AndroidX runtime dependencies.
- [x] Generate adaptive launcher resources from project artwork.
- [x] Add the official Gradle 9.7.1 wrapper scripts/JAR and pin the distribution URL with its published SHA-256 checksum; execution/build verification remains Stage 8.
- [x] Review Cefrium 0.23.0 public API signatures used by the adapter against official API documentation.
- [ ] Verify Cefrium artifact resolution and adapter compilation during Stage 8.
- [x] Generate and commit the root Cargo.lock with the pinned Rust 1.85.1 GitHub Actions workflow; declare it as an input to the Gradle native build task.
- [ ] Establish and verify reproducible build/CI execution during Stage 8.
- [ ] Resolve the Gradle runtime dependency graph, complete dependency locking and verification metadata during Stage 8.
- [x] Complete bounded Cargo license-family triage for Unicode-3.0, ISC, Zlib, BSL-1.0, Unlicense, CDLA-Permissive-2.0, BSD-3-Clause and embedded notices (see `docs/reports/cargo-license-uncommon-family-triage.md`).
- [x] Review canonical texts for the uncommon license families and public exact-version/source mirrors for selected package notices; record the precise evidence boundary in `docs/reports/cargo-license-text-review.md`.
- [x] Extract the retained Cargo archive and verify all 210 manifest entries against SHA-256 values; complete the bounded manifest-driven review of package-specific notices, including retained COPYRIGHT, NOTICES.md, LICENSE-THIRD-PARTY and nested notice files (see docs/reports/cargo-license-archive-verification.md and docs/reports/cargo-license-text-review.md).
- [ ] Complete the remaining manual legal review of retained native/Cargo license texts, select permitted license alternatives where needed, and reconcile the final Android linked-component graph during Stage 8.
- [ ] Complete license election, final linked-component reconciliation, attribution and source-delivery review, and recipient-facing consolidated notice packaging before distribution.

### Revised architecture and Rust foundation
- [x] Establish Kotlin/native Views/XML + Rust core + Cefrium adapter technology split.
- [x] Keep Kotlin responsible for Android UI, platform APIs/lifecycle, tabs, profile registry, and browser-engine adapter.
- [x] Assign performance-sensitive networking, regular HTTP transfer processing, reusable network utilities, and selected media/playlist processing to Rust where appropriate. Rust is the chosen native-core language for its memory-safety advantages and reduced exposure to common memory-corruption vulnerabilities; unsafe code, dependencies, logic and JNI boundaries still require security review.
- [x] Keep Cefrium 0.24.0 behind an engine-neutral adapter; keep browser page networking and playback inside Chromium unless a separately approved integration changes that boundary.
- [x] Record strict profile isolation across Kotlin and Rust; Rust must never rely on a mutable global active-profile value.
- [x] Record one shared tab collection for normal and split-window browsing.
- [x] Record one shared Download Acceleration setting with separate HTTP and torrent concurrency behavior.
- [x] Defer Tor completely for this implementation pass; do not add Arti, Orbot, a bundled daemon, or Tor-specific settings/code.
- [x] Add root Cargo workspace and platform-independent `rust/arcane-core` crate.
- [x] Add `rust/arcane-net` and `rust/arcane-jni` crate boundaries.
- [x] Define validated profile/operation identities, typed core errors, and cooperative cancellation.
- [x] Select direct JNI as the Kotlin–Rust bridge standard, matching StreamPortal; do not introduce UniFFI unless explicitly approved.
- [x] Define supported Android ABIs, pinned Rust toolchain, cargo-ndk integration, and generated native-library packaging.
- [x] Enforce cargo-ndk 3.5.4 at the Gradle native-build boundary before invoking the Android Rust build.
- [x] Cross-check the selected JDK 25 / Gradle 9.7.1 / AGP 9.4.0 combination against official Gradle, Android Gradle Plugin, and Cefrium compatibility requirements; build verification remains Stage 8.
- [x] Complete bounded source ownership audits for Stages 1–7 and record retain/adapt decisions for the components reviewed; an exhaustive repository-wide file-by-file classification is not claimed.
- [x] Map the audited feature behavior, persistence, dependencies, and lifecycle ownership in `docs/RESET_AUDIT.md` and the stage checkpoints.
- [x] Commit Cargo.lock and wire it into Gradle native-task input tracking; the workflow performs dependency resolution only and is not a build/test.
- [ ] Complete reproducible build/CI verification and the Gradle runtime dependency graph/locking during Stage 8.
- [x] Retrieve and verify Cefrium 0.24.0 NOTICE, SPDX SBOM, signed checksum manifest and detached signature; retain the signed upstream files unchanged. The SBOM itself is structurally defective and incomplete. A vendor clarification/correction request was sent on 2026-12-27; this is a tracked, non-blocking upstream risk, not a development gate. Cefrium's 310-component inventory is supplementary evidence, not a corrected signed SBOM. Generate and validate Arcane's own SBOM during Stage 8.
- [x] Inspect published libtorrent4j 2.1.0-39 ABI binaries for all supported Android ABIs and retain hashes, build IDs and symbol/source evidence.
- [x] Collect and retain exact license/notice files for all 119 Android-target Cargo registry packages (210 files, zero missing); complete manual legal review separately.
- [ ] Before public distribution, obtain written H.264/AAC patent-rights confirmation for the selected Cefrium SDK and the actual intended distribution territories/model. Deferred while Arcane remains personal-use only.
- [x] Publish the initial libdatachannel-only source candidate (run [51997904341](https://github.com/Muttakin96/Arcane-Browser/actions/runs/51997904341)); later review found it omitted the parent libtorrent4j Android build scripts/configuration, so it is superseded. Expand and successfully run the workflow to package the exact pinned libtorrent4j build repository, Android scripts/configuration and recursive source submodules (run [52003501708](https://github.com/Muttakin96/Arcane-Browser/actions/runs/52003501708); [expanded candidate](https://github.com/Muttakin96/Arcane-Browser/releases/tag/mpl-source-candidate-34a7f1d297e7)). Independent archive verification passed in separate-runner workflow [52004420007](https://github.com/Muttakin96/Arcane-Browser/actions/runs/52004420007): the downloaded archive passed its packaged SHA-256 check, matched GitHub's asset digest, and passed archive-path, Android build-input, recursive submodule-path and pinned-manifest checks. Exact shipped-binary reconciliation and final recipient-facing publication remain open.

**Exit criteria:** The original Android project baseline and product requirements remain documented; Kotlin/Rust/engine boundaries and bounded Stages 1–7 source audits are explicit. The wrapper and Cargo lockfile inputs are committed, and Gradle rejects an unpinned cargo-ndk version before native compilation. Cefrium's signed release files, the published libtorrent4j ABI inspection and the exact Cargo license-file archive are retained. Remaining engineering prerequisites are resolved Gradle runtime graph/locking, final linked-component/license-election reconciliation and recipient-facing notice preparation, and reproducible CI verification. The defective upstream Cefrium SBOM is tracked but does not block implementation; Arcane's own SBOM is generated and validated during Stage 8. Exact MPL binary/source correspondence and recipient-accessible source publication are release obligations to complete if an APK is distributed; they are not a current personal-use development blocker. Codec patent clearance is likewise deferred until public distribution is considered. Stage 8 verifies build/runtime behavior.

## Stage 1 — Browser architecture and application shell

**Status: Shell/session source audit complete; runtime verification remains pending for Stage 8**

- [x] Define application-owned browser engine/session contract.
- [x] Define tab, profile, and live-session ownership/lifecycle policy, including private-context continuity.
- [x] Implement process-retained workspace and normal-tab metadata persistence; keep private metadata memory-only.
- [x] Implement two-instance manager policy with private-context keeper and normal-tab LRU behavior.
- [x] Implement initial Cefrium adapter behind the engine-neutral contract.
- [x] Own the tab workspace and session manager from ArcaneApplication.
- [x] Connect tab selection/closure/creation to session activation and keeper synchronization.
- [x] Attach active browser surfaces to the browser content host and restore saved URLs after session eviction.
- [x] Connect initial back, forward, home, and address submission controls.
- [x] Implement Arcane identity with premium-minimal visual direction and two-column tab overview.
- [ ] Audit and retain/adapt the Kotlin native Views/XML shell; keep Compose excluded.
- [ ] Re-establish Activity/process lifecycle, renderer recovery, permissions, and surface attachment without stale Activity references.
- [ ] Re-verify two-live-browser resource budget and private-context keeper behavior under the revised ownership model.
- [x] Define native resource lifetime, callback/error ownership, and teardown: Tokio runtime/HTTP transport are process-lifetime; the process-owned download manager uses bounded executors; JNI response handles close explicitly; profile/private teardown drains operations before clearing state. Do not add an artificial Activity/global shutdown API.
- [ ] Final shell/session lifecycle verification in Stage 8.

**Exit criteria:** The application shell owns browser state cleanly, engine-specific types do not leak beyond the adapter, and Activity/process/session lifecycle behavior is verified.

## Stage 2 — Cefrium integration

**Status: Cefrium 0.24.0 paired SDK/plugin update recorded; existing adapter source audit retained; artifact/build/runtime verification remains pending for Stage 8**