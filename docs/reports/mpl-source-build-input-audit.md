# MPL source-package build-input audit

Date: 2026-12-27

## Purpose and evidence boundary

This bounded source audit identifies the upstream repository and build inputs associated with the inspected libtorrent4j 2.1.0-39 Android native artifacts. It is used to scope the source-package candidate; it does not establish that a future Arcane Browser APK contains these exact binaries or that the current candidate satisfies every MPL-2.0 obligation.

Evidence reviewed:
- Signed libtorrent4j release tag `v2.1.0-39`, commit `da7d2403f06a0939bc2c51a88e67a6c4a85512ef`.
- Exact source trees and gitlinks from GitHub's Git Trees API.
- `README.md`, `.gitmodules`, `.github/workflows/android.yml`, `swig/Jamfile`, `swig/android-build/*`, and `swig/config/android-*-config.jam` at that commit.
- Published ABI inspection in [libtorrent4j-2.1.0-39-abi-inspection.md](libtorrent4j-2.1.0-39-abi-inspection.md).

## Pinned source tree

| Repository/component | Revision | Evidence |
|---|---|---|
| libtorrent4j build repository | `da7d2403f06a0939bc2c51a88e67a6c4a85512ef` | Signed release tag `v2.1.0-39` |
| libtorrent | `24a3adf35d3e689bde700371337aad61b160bafa` | `swig/deps/libtorrent` gitlink |
| libdatachannel | `a4d3211da33bc1114ae50d2dd12f4186b67aaba4` | libtorrent `deps/libdatachannel` gitlink |
| libjuice | `5948a4162d37bc213d6051b67ee2876ccc5a99a6` | libdatachannel `deps/libjuice` gitlink |

Other recursive gitlinks are retained and recorded by the package manifest:
- libtorrent: asio-gnutls `a57d4d36923c5fafa9698e14be16b8bc2913700a`, json `21cdb11346ac01313dcdde4beeaf9bceb8f97b67`, try_signal `105cce59972f925a33aa6b1c3109e4cd3caf583d`, and libsimulator `94dc46cccb6fec42072cb193b8a92a1dc84efca0`.
- libdatachannel: json `55f93686c01528224f448c19128836e7df245f72`, libsrtp `ee1a77c9f9dc02c42bda9901038c500c5efe4cfa`, plog `94899e0b926ac1b0f4750bfbd495167b4a6ae9ef`, and usrsctp `fec583d54493f879d2ae44a743423bf8a04371ab`.

## Android build-control files

The parent libtorrent4j repository contains the scripts/configuration that drive the native build. The inspected tree includes:
- `swig/android-build/Dockerfile`: Ubuntu build image; downloads Boost 1.90.0, Android NDK r29 and OpenSSL 3.5.5; prepares per-ABI OpenSSL builds.
- `swig/android-build/b2-arm.sh`, `b2-arm64.sh`, `b2-x86.sh`, `b2-x86_64.sh`: configure toolchains, select ABI-specific OpenSSL roots, invoke Boost.Build and inspect/strip resulting shared libraries.
- `swig/android-build/build-arm.sh`, `build-arm64.sh`, `build-x86.sh`, `build-x86_64.sh`: run the Docker build and package the resulting ABI JAR.
- `swig/config/android-*-config.jam`: ABI-specific compiler/linker configuration.
- `swig/Jamfile`: selects static libtorrent linkage, OpenSSL crypto, WebTorrent support, speed optimization and C++17.
- `swig/deps/libtorrent/Jamfile`: imports the libdatachannel and try_signal projects.

The upstream Android workflow sets Boost 1.90.0, NDK r29 and OpenSSL 3.5.5 and uses Android API level 28 toolchain targets. The libtorrent4j README directs local Android builds through the Docker image and ABI-specific scripts.

## Why the first source candidate was superseded

The first candidate archived the libdatachannel repository and its recursive submodules. It did not include the parent libtorrent4j repository's Android Dockerfile, build scripts, Boost.Build Jamfiles or ABI configuration. Those files are relevant build-control inputs for the native library that contains the MPL-covered components. The first release therefore remains an historical packaging candidate only and must not be presented as final corresponding source.

The expanded workflow `.github/workflows/package-mpl-corresponding-source.yml` now checks out the pinned libtorrent4j repository, initializes recursive submodules, asserts the exact libtorrent/libdatachannel/libjuice revisions, and packages the complete source/build tree. It also asserts that the Android Dockerfile, ARM64 configuration and top-level SWIG Jamfile are present.

## Remaining verification

- [x] Expanded workflow completed successfully (run [52003501708](https://github.com/Muttakin96/Arcane-Browser/actions/runs/52003501708)); the [candidate release](https://github.com/Muttakin96/Arcane-Browser/releases/tag/mpl-source-candidate-34a7f1d297e7) contains the source archive (74,064,348 bytes) and SHA256SUMS.txt. GitHub reports archive asset digest `sha256:2d236f7fe7dba9fe4c0455736d3586e9557385b447046900886eafaacb0f1dd9` and checksum-file asset digest `sha256:0838d61e75d681923d86adff8b7ac57f7d5efb720db0c38585f28e5bd030602e`.
- [x] Independently download the published release assets on a separate GitHub Actions runner and verify `SHA256SUMS.txt`; the downloaded archive digest also matched GitHub's server-reported asset digest (run [52004420007](https://github.com/Muttakin96/Arcane-Browser/actions/runs/52004420007)).
- [x] Inspect the downloaded archive listing and source manifest; verify the Android Docker/build scripts, ABI configuration, top-level Jamfile, all expected recursive submodule source paths, and pinned libtorrent4j/libtorrent/libdatachannel/libjuice revisions (run [52004731847](https://github.com/Muttakin96/Arcane-Browser/actions/runs/52004731847)).
- [ ] Reconcile the exact native shared-library SHA-256/build IDs used in the eventual APK against the inspected Maven JARs and pinned upstream build. No APK release exists yet; the repository currently contains only the two source-candidate pre-releases. The repository is private, so neither candidate release is accessible to ordinary recipients; final source delivery must use a recipient-accessible location.
- [ ] Determine whether any local patches, generated inputs, altered build settings or additional MPL-covered sources were incorporated; add them to the package if present.
- [ ] Publish the verified archive alongside the exact APK and provide the recipient-facing source link.

No Gradle build, Rust compilation, Android build or tests were run. The release-asset verification was a metadata/download/checksum workflow only. This report is an engineering evidence record, not a legal opinion or a declaration of MPL-2.0 compliance.
