# MPL-2.0 corresponding-source delivery

## Scope

The inspected libtorrent4j 2.1.0-39 Android recipe statically links libdatachannel at commit `a4d3211da33bc1114ae50d2dd12f4186b67aaba4`; that source tree contains libjuice at commit `5948a4162d37bc213d6051b67ee2876ccc5a99a6`. Both are identified as MPL-2.0 components in [the third-party notices](../../THIRD_PARTY_NOTICES.md).

## Reproducible package candidate

Run **Actions → Package MPL corresponding source → Run workflow**. It also runs when its workflow file changes on main. The workflow:

1. Checks out libdatachannel at the recorded commit.
2. Initializes its recursive submodules and verifies the exact libjuice commit.
3. Records the Arcane workflow's source commit, component commits and recursive submodule status.
4. Produces a compressed source archive and SHA-256 file, reopens the archive to list its contents, verifies the checksum, and checks for the pinned libjuice source and source manifest.
5. Uploads the archive and checksum as a temporary 90-day Actions artifact.

This is deliberately a packaging aid, not a release-compliance assertion. GitHub Actions artifacts expire after 90 days and are not the recipient-facing distribution mechanism.

## Required release procedure

Before shipping an APK that contains these components:

1. Establish that the exact shipped native binary was built from these source revisions. Include all local patches, generated source inputs, relevant build scripts/configuration and any additional MPL-covered source actually incorporated. If revisions or modifications differ, update the workflow and archive accordingly.
2. Inspect the generated archive and its manifest; verify the checksum. Do not rely solely on the workflow's successful status.
3. Publish the corresponding-source archive as a durable asset alongside the exact APK release. Keep it available for the period required by the applicable license terms.
4. In the APK's recipient-facing distribution location and accompanying notices, clearly identify the MPL-covered components and provide a direct, durable way for recipients to obtain the corresponding source. Do not point only to the temporary Actions artifact.
5. Retain the exact archive, checksum, build provenance and release URL for each APK version. Rebuild and publish a new source package whenever the shipped covered source changes.

## Current status and limits

- [x] Exact upstream component revisions recorded.
- [x] Manual workflow added to package those pinned source trees and verify the nested libjuice revision.
- [x] Generate the package candidate in a GitHub runner and verify its SHA-256 and expected source paths (run [51994864291](https://github.com/Muttakin96/Arcane-Browser/actions/runs/51994864291)).
- [ ] Retain and download the candidate for full archive inspection. The packaging step succeeded, but Actions artifact upload failed because the repository's artifact-storage quota was exhausted; no downloadable artifact was retained.
- [ ] Reconcile package contents against the exact native build inputs and any local modifications.
- [ ] Select and verify a durable recipient-facing release location and notice/link.
- [ ] Verify the source package accompanies the actual APK release.

The MPL-2.0 source-delivery obligation remains **open**. The candidate was generated and locally checksum/path-verified, but retention is blocked by the current Actions storage quota; exact shipped-binary reconciliation and durable recipient-facing publication are also outstanding. This document is an engineering procedure, not legal advice or a legal-compliance determination.
