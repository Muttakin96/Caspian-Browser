# MPL-2.0 corresponding-source delivery

## Scope

The inspected libtorrent4j 2.1.0-39 Android recipe statically links libdatachannel at commit `a4d3211da33bc1114ae50d2dd12f4186b67aaba4`; that source tree contains libjuice at commit `5948a4162d37bc213d6051b67ee2876ccc5a99a6`. Both are identified as MPL-2.0 components in [the third-party notices](../../THIRD_PARTY_NOTICES.md).

## Reproducible package candidate

Run **Actions → Publish MPL corresponding-source candidate → Run workflow** on main. The workflow:

1. Checks out libdatachannel at the recorded commit.
2. Initializes its recursive submodules and verifies the exact libjuice commit.
3. Records the Arcane workflow's source commit, component commits and recursive submodule status.
4. Produces a compressed source archive and SHA-256 file, reopens the archive to list its contents, verifies the checksum, and checks for the pinned libjuice source and source manifest.
5. Creates a GitHub **pre-release** tagged to the exact Arcane Browser workflow commit and attaches the source archive and SHA-256 file as release assets. Re-running the workflow for the same commit replaces those assets; a different commit receives a distinct candidate tag.

The GitHub pre-release avoids the repository's Actions artifact-storage quota and provides durable, directly downloadable assets. It is explicitly labelled a candidate, not a release-compliance assertion or final corresponding-source delivery.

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
- [x] Replaced temporary Actions artifact retention with a GitHub pre-release containing the archive and checksum as durable release assets.
- [ ] Run the updated workflow and inspect/download the actual GitHub pre-release assets.
- [ ] Reconcile package contents against the exact native build inputs and any local modifications.
- [ ] Publish the verified corresponding-source package alongside the exact APK release and add the recipient-facing link to notices.
- [ ] Verify the source package accompanies the actual APK release.

The MPL-2.0 source-delivery obligation remains **open**. The release-based publishing workflow is implemented, but it has not yet been executed; exact shipped-binary reconciliation and final recipient-facing publication remain outstanding. This document is an engineering procedure, not legal advice or a legal-compliance determination.
