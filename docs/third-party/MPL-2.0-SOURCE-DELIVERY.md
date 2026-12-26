# MPL-2.0 corresponding-source delivery

## Scope

The inspected libtorrent4j 2.1.0-39 Android recipe is pinned to libtorrent4j commit `da7d2403f06a0939bc2c51a88e67a6c4a85512ef`, libtorrent commit `24a3adf35d3e689bde700371337aad61b160bafa`, libdatachannel commit `a4d3211da33bc1114ae50d2dd12f4186b67aaba4`, and nested libjuice commit `5948a4162d37bc213d6051b67ee2876ccc5a99a6`. The native Android build is controlled by the libtorrent4j repository's `swig/android-build` Dockerfile/scripts, `swig/config` Jamfiles and `swig/Jamfile`. The previous candidate archived only the libdatachannel tree; that omitted the parent build scripts and is superseded by the expanded package workflow. MPL-covered components and related findings are identified in [the third-party notices](../../THIRD_PARTY_NOTICES.md).

## Reproducible package candidate

Run **Actions → Publish MPL corresponding-source candidate → Run workflow** on main. The workflow:

1. Checks out libtorrent4j at the exact 2.1.0-39 source commit and initializes all recursive submodules.
2. Verifies the exact libtorrent, libdatachannel and libjuice commits.
3. Retains the complete pinned upstream build repository, Android Docker/build scripts, Boost.Build configuration and recursive source dependencies.
4. Records all key commits and recursive submodule status in the source manifest.
5. Produces a compressed source archive and SHA-256 file, reopens the archive, verifies the checksum and checks for the Android build scripts/configuration and nested libjuice source.
6. Creates a GitHub **pre-release** tagged to the exact Arcane Browser workflow commit and attaches the expanded source archive and checksum. Re-running the workflow for the same commit replaces those assets; a different commit receives a distinct candidate tag.

The GitHub pre-release avoids the repository's Actions artifact-storage quota and provides durable, directly downloadable assets. It is explicitly labelled a candidate, not a release-compliance assertion or final corresponding-source delivery. The Arcane Browser repository is private, so this candidate release is not accessible to ordinary APK recipients; it cannot serve as the recipient-facing source link unless the archive is separately published at a recipient-accessible location.

## Required release procedure

Before shipping an APK that contains these components:

1. Establish that the exact shipped native binary was built from these source revisions. Include all local patches, generated source inputs, relevant build scripts/configuration and any additional MPL-covered source actually incorporated. If revisions or modifications differ, update the workflow and archive accordingly.
2. Inspect the generated archive and its manifest; verify the checksum. Do not rely solely on the workflow's successful status.
3. Publish the corresponding-source archive as a durable asset alongside the exact APK release. Keep it available for the period required by the applicable license terms.
4. In the APK's recipient-facing distribution location and accompanying notices, clearly identify the MPL-covered components and provide a direct, durable way for recipients to obtain the corresponding source. Do not point only to the temporary Actions artifact.
5. Retain the exact archive, checksum, build provenance and release URL for each APK version. Rebuild and publish a new source package whenever the shipped covered source changes.

## Current status and limits

- [x] Exact upstream component revisions recorded.
- [x] Manual workflow added to package the pinned source trees and verify the nested libjuice revision.
- [x] Initial package generation and checksum/path verification succeeded (run [51994864291](https://github.com/Muttakin96/Arcane-Browser/actions/runs/51994864291)); its Actions artifact upload failed because the repository storage quota was exhausted.
- [x] Published the initial libdatachannel-only candidate at [release `mpl-source-candidate-51ed8bde37b7`](https://github.com/Muttakin96/Arcane-Browser/releases/tag/mpl-source-candidate-51ed8bde37b7) (run [51997904341](https://github.com/Muttakin96/Arcane-Browser/actions/runs/51997904341)); GitHub reported archive digest `sha256:9858c4d35a67da30ff93f56ad5f71e9d02492bbe37fdd1cee8bb02bac7732465`. This candidate is now known to omit the parent libtorrent4j Android build scripts/configuration and is superseded; do not use it as final corresponding source.
- [x] Expanded workflow completed successfully (run [52003501708](https://github.com/Muttakin96/Arcane-Browser/actions/runs/52003501708)); it verified the pinned libtorrent4j/libtorrent/libdatachannel/libjuice revisions and published [expanded candidate release](https://github.com/Muttakin96/Arcane-Browser/releases/tag/mpl-source-candidate-34a7f1d297e7) with both assets. The archive is 74,064,348 bytes and GitHub reports asset digest `sha256:2d236f7fe7dba9fe4c0455736d3586e9557385b447046900886eafaacb0f1dd9`; the SHA256SUMS asset digest is `sha256:0838d61e75d681923d86adff8b7ac57f7d5efb720db0c38585f28e5bd030602e`. A separate GitHub Actions runner downloaded the published archive and checksum asset in verification run [52004731847](https://github.com/Muttakin96/Arcane-Browser/actions/runs/52004731847). `sha256sum --check` passed, and the runner-computed archive digest matched GitHub's independently reported asset digest exactly. The verifier also inspected the archive listing, confirmed the Android build scripts/configuration and all expected recursive submodule source paths, and checked the pinned revisions in `SOURCE-MANIFEST.md`. This verifies the published archive's integrity and expected structure; it does not establish exact shipped-binary correspondence or legal completeness.
- [x] Independently download the published release assets on a separate runner, verify `SHA256SUMS.txt`, and compare the downloaded archive SHA-256 with GitHub's asset digest (run [52004731847](https://github.com/Muttakin96/Arcane-Browser/actions/runs/52004731847)); checksum, GitHub digest, expected archive paths, recursive submodule paths and pinned manifest checks passed.
- [ ] Reconcile package contents against the exact native build inputs and any local modifications.
- [ ] Publish the verified corresponding-source package alongside the exact APK release and add the recipient-facing link to notices.
- [ ] Verify the source package accompanies the actual APK release.

The earlier candidate at https://github.com/Muttakin96/Arcane-Browser/releases/tag/mpl-source-candidate-51ed8bde37b7 is superseded because it does not include the parent native build scripts/configuration. The expanded candidate is published at https://github.com/Muttakin96/Arcane-Browser/releases/tag/mpl-source-candidate-34a7f1d297e7 and includes the pinned build repository and recursive source dependencies. The exact shipped-binary/source reconciliation remains pending until an APK/native binary exists. Recipient-facing publication alongside the exact APK is conditional on distributing that APK. Arcane is currently personal-use only, so neither task blocks ongoing implementation; if distribution is later planned, complete the reconciliation and publish the corresponding source with the recipient-accessible APK release before distribution. This deferral does not remove applicable MPL obligations if executable binaries are distributed. This document is an engineering procedure, not legal advice or a legal-compliance determination.


## Current project disposition — personal-use development (2026-12-27)

Arcane Browser is currently intended for personal use and is not being distributed to APK recipients. The expanded source candidate remains published in the private repository and independently verified for archive integrity and expected build-input structure. Because no APK/native binary has been produced, exact binary-to-source correspondence cannot yet be established; because there is no recipient distribution, the private candidate's lack of recipient accessibility is not a current implementation blocker.

If the project later prepares an APK for distribution, the release process must first reconcile the exact shipped native binary against the source archive (including local modifications and all build inputs), then publish the matching corresponding-source package at a recipient-accessible location alongside that exact APK and retain it for the applicable MPL period. Do not change repository visibility or publish a public source archive without an explicit project decision.


## Current project disposition — personal-use development (2026-12-27)

Arcane Browser is currently intended for personal use and is not being distributed to APK recipients. The expanded source candidate remains published in the private repository and independently verified for archive integrity and expected build-input structure. Because no APK/native binary has been produced, exact binary-to-source correspondence cannot yet be established; because there is no recipient distribution, the private candidate's lack of recipient accessibility is not a current implementation blocker.

If the project later prepares an APK for distribution, the release process must first reconcile the exact shipped native binary against the source archive (including local modifications and all build inputs), then publish the matching corresponding-source package at a recipient-accessible location alongside that exact APK and retain it for the applicable MPL period. Do not change repository visibility or publish a public source archive without an explicit project decision.
