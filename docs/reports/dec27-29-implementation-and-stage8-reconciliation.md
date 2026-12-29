# Dec 27–29 implementation and Stage 8 reconciliation

**Audit scope:** Git history on main from 2026-12-26 through 2026-12-29, Stage 8 workflow history, current roadmap/changelog/architecture/testing documents, and latest workflow run #48. This is a documentation reconciliation, not a new code audit or a claim that Stage 8 runtime testing has passed.

## Findings

The recent work was not entirely undocumented. The roadmap and changelog already contained substantial Dec 26–28 records, including dependency and notice inventory, ML Kit applicability review, release optimization, the AAB size baseline, and repeated Stage 8 probe progress. However, the top-level testing status had become stale: it described the earlier universal-APK timeout and did not identify the latest split-install failure/fix or the live state of run #48. The rapid CI repair iterations were also difficult to follow as one sequence.

## Implementation and workflow changes found in Git history

### Source/build changes

- Dec 27: repaired Kotlin compilation issues exposed by the first authorized Stage 8 build, including MainActivity typing/navigation-state issues, torrent-name access/predicate handling, native download result/checkpoint nullability, and passing operation identifiers into worker tasks. The libtorrent4j name access was corrected to the API name getter. These were compile-compatibility fixes; they do not establish runtime correctness.
- Dec 27–28: enabled release-only R8 minification/optimization and resource shrinking, preserved JNI native-method entry points with a narrow keep rule, and enabled ABI split delivery while retaining arm64-v8a, armeabi-v7a, and x86_64. The successful optimized AAB baseline and measured ZIP-entry totals are recorded in the existing changelog and docs/reports/stage8-release-aab-size.txt.
- Dec 28: revised the Stage 8 probe to install a device-specific APK set derived from the release AAB instead of the 765 MB universal debug APK. The probe stages four split APK files separately and verifies their SHA-256 values before installation.

### Stage 8 CI investigation and fixes

- Initial probe work encountered SDK package/catalog and API 37.2 image-selection issues, emulator startup/CPU and disk constraints, and an emulator storage-readiness race. The workflow was adjusted to use current API 37.2 SDK/image paths, explicitly permit TCG, bound emulator userdata/startup, reclaim runner disk, retain boot diagnostics, and wait for writable storage before installation.
- The proxy capture path required corrections to CONNECT header parsing and response formatting. The probe is designed to capture first-launch HTTPS destinations without decrypting traffic.
- The release install path exposed a 765 MB universal-APK installation timeout. The workflow moved to a bundletool-generated x86_64 split set, retained all release ABIs in the AAB, and added checksum verification and more generous remote checksum timeouts.
- Run #47 (https://github.com/Muttakin96/Caspian-Browser/actions/runs/52377219397) successfully transferred and checksum-verified all four staged APK splits, then failed because adb shell pm install-multiple was not recognized by the emulator shell. Commit 1b359e35b235585175fa62fbf9ddfab4a2e385db changed the command to adb shell cmd package install-multiple -r.
- At audit time, run #48 (https://github.com/Muttakin96/Caspian-Browser/actions/runs/52389252042) had successfully completed JDK/SDK/NDK/Rust setup and optimized release AAB build plus manifest/native-object inspection. Its clean API 37.2 emulator creation step was still in progress. Install, first launch, HTTPS capture and browser behavior were therefore still unverified.

## Documentation reconciliation performed

- Updated docs/TESTING.md so its status reflects run #48 and the concrete run #47 install failure/fix, rather than the obsolete universal-APK-only status.
- Added this report to consolidate implementation changes, CI failure/fix sequence and evidence boundary without duplicating the existing dependency/license reports or release-size report.
- Existing roadmap and changelog already record the Dec 26–28 architecture, dependency, release-optimization and Stage 8 work; no duplicate replacement sections were added.

## Remaining verification gates

1. Complete run #48 and inspect its actual job conclusion and logs.
2. Confirm device-specific split installation succeeds, the app launches, and HTTPS destination capture behaves as intended.
3. Review the four Cefrium R8 identifier-name warnings against release mapping and runtime behavior; do not add speculative keep rules.
4. Exercise browser navigation and relevant startup paths, then proceed to lifecycle, profile/privacy, downloads, security, compatibility and performance tests.
5. Perform physical-device installation and testing. Emulator smoke testing alone cannot close this gate.

**Evidence boundary:** A successful AAB build and manifest/native-object inspection are established. A successful device-specific installation, first launch, HTTPS capture, and browser functionality are not established by the evidence available in this audit.