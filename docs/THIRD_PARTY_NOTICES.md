# Third-party notices

## AndroidX runtime libraries

Caspian Browser directly uses these AndroidX libraries:

- AppCompat 1.7.0
- MediaRouter 1.7.0
- Core 1.16.0
- Browser 1.8.0

AndroidX libraries are distributed under the Apache License 2.0.

- Project and license: https://github.com/androidx/androidx
- License text: https://github.com/androidx/androidx/blob/androidx-main/LICENSE.txt
- AndroidX overview: https://developer.android.com/jetpack/androidx

The complete resolved AndroidX transitive dependency list is recorded in `docs/reports/gradle-dependency-inventory.md`; embedded JAR/AAR notice extraction is complete and its exact extracted files are retained in `docs/third-party/android-runtime-notice-files.tar.gz`. The direct-dependency notice is not a substitute for review of every extracted notice.

## Rust Cargo dependencies

The locked Android-target Cargo inventory currently contains 119 unique registry packages. Exact license and notice files are retained in `docs/third-party/cargo-android-license-files.tar.gz`, with per-file SHA-256 entries in `docs/reports/cargo-license-files-manifest.md`. A bounded triage of less-common license families and package-level embedded notices is recorded in `docs/reports/cargo-license-uncommon-family-triage.md`.

The inventory includes MIT/Apache alternatives and additional Unicode-3.0, ISC, Zlib, Boost Software License 1.0, Unlicense, CDLA-Permissive-2.0 and BSD-3-Clause declarations. Some crates contain additional third-party notices (notably ring, atomic-waker, cfg_aliases, cesu8, tracing-core, rand-family crates, utf8_iter and utf_types); these must be preserved alongside the package's primary license. The committed archive was extracted by metadata-only GitHub Actions and all 210/210 manifest entries matched their SHA-256 values, with zero missing files or mismatches (runs 51994163219 and 51994662570). The exact archived package-specific notices, including the five additional COPYRIGHT files, are recorded in docs/reports/cargo-license-archive-verification.md and reviewed in docs/reports/cargo-license-text-review.md. This is archive-integrity and targeted notice evidence, not a complete legal review or final recipient-facing notice bundle. The final linked-component graph and selected license alternatives remain to be reconciled before distribution.

## Android Gradle Plugin

The project uses Android Gradle Plugin 9.4.0 as a build-time tool. The plugin is licensed under Apache License 2.0.

- Project: https://developer.android.com/studio/build
- License: https://www.apache.org/licenses/LICENSE-2.0

This is a build-tool dependency, not an application runtime component.

## EasyList and EasyPrivacy

Caspian Browser uses the EasyList and EasyPrivacy filter subscriptions for ad and tracker request blocking. The subscriptions are fetched and cached by Cefrium at runtime; Caspian Browser does not bundle modified copies of the filter files.

**Attribution:** The EasyList authors — https://easylist.to/

**Licensing:** The EasyList repository states that its contents, including EasyList and EasyPrivacy, are dual-licensed under either the GNU General Public License version 3 or any later version, or the Creative Commons Attribution-ShareAlike 3.0 Unported license or any later version. The applicable license files and terms are published by the maintainers.

- EasyList: https://easylist.to/easylist/easylist.txt
- EasyPrivacy: https://easylist.to/easylist/easyprivacy.txt
- License terms: https://easylist.to/pages/licence.html
- Maintainer credits: https://easylist.to/pages/about.html

Caspian Browser uses the subscriptions as published and does not claim authorship of their rules.

## libtorrent4j and bundled native dependencies

Caspian Browser directly declares libtorrent4j 2.1.0-39 and its Android ABI artifacts for arm, arm64 and x86_64. The published Maven metadata identifies the libtorrent4j artifacts as MIT-licensed. The bounded ABI-symbol/source-path/build-recipe correlation and its confidence limits are consolidated in `docs/reports/native-component-evidence.md`.

- Project: https://github.com/aldenml/libtorrent4j
- License: https://github.com/aldenml/libtorrent4j/blob/master/LICENSE.md
- Published artifact metadata: https://central.sonatype.com/artifact/org.libtorrent4j/libtorrent4j/2.1.0-39

**Native component source and license findings (release 2.1.0-39):**

The upstream release source is pinned to libtorrent4j commit `da7d2403f06a0939bc2c51a88e67a6c4a85512ef`. Its changelog identifies OpenSSL 3.5.5, Boost 1.90.0 and libdatachannel revision `a4d3211da33bc1114ae50d2dd12f4186b67aaba4`. The wrapper's `LibTorrent.revision()` identifies libtorrent revision `24a3adf35d3e689bde700371337aad61b160bafa`.

| Component | Exact source/version evidence | Upstream license evidence | Distribution note |
|---|---|---|---|
| try_signal | Linked statically by the pinned libtorrent4j Android recipe; submodule path `deps/try_signal` in libtorrent | Upstream `arvidn/try_signal` `LICENSE` at commit `105cce59972f925a33aa6b1c3109e4cd3caf583d` states BSD 3-Clause and copyright 2016 Arvid Norberg; an independent libtorrent source-package record identifies the same `deps/try_signal` path and commit as BSD-3-Clause. | Preserve the BSD 3-Clause notice. The libtorrent `24a3adf...` tree's GitHub Contents API identifies the exact `deps/try_signal` gitlink as `105cce59972f925a33aa6b1c3109e4cd3caf583d`; the BSD 3-Clause license was retrieved at that exact revision. |
| libtorrent | `24a3adf35d3e689bde700371337aad61b160bafa` | Upstream `LICENSE` is a BSD-style 3-clause license; its license file also contains notices for additional embedded source files. | Preserve the libtorrent copyright, conditions and disclaimer; audit the additional file-specific notices against the actual Android build. |
| OpenSSL | 3.5.5 (libtorrent4j 2.1.0-39 changelog) | OpenSSL 3.x is Apache-2.0. | Include the applicable OpenSSL license/notice in the shipped notices. |
| Boost | 1.90.0 (libtorrent4j 2.1.0-39 changelog) | Boost Software License 1.0. | Include the Boost license notice if Boost code is linked into the native library. |
| libdatachannel | `a4d3211da33bc1114ae50d2dd12f4186b67aaba4` | MPL-2.0. | Important: executable-form distribution requires making the corresponding source form available and informing recipients how to obtain it under MPL-2.0 section 3.2. Verify source delivery for the exact shipped build. |
| libjuice | `5948a4162d37bc213d6051b67ee2876ccc5a99a6` (libdatachannel submodule) | MPL-2.0. | Same MPL source-availability review if included in the shipped binary. |
| usrsctp | `fec583d54493f879d2ae44a743423bf8a04371ab` (libdatachannel submodule) | BSD-style 3-clause license. | Retain copyright, conditions and disclaimer if included. |
| plog | `94899e0b926ac1b0f4750bfbd495167b4a6ae9ef` (libdatachannel submodule) | MIT. | Retain MIT notice if included. |
| libsrtp | `ee1a77c9f9dc02c42bda9901038c500c5efe4cfa` (libdatachannel submodule) | BSD-style 3-clause license. | Its presence as a submodule does not by itself prove it is enabled in this Android build; confirm build flags and binary linkage. |
| nlohmann/json | `55f93686c01528224f448c19128836e7df245f72` (libdatachannel submodule) | MIT. | Upstream README describes it as required for examples; do not attribute it as bundled in the app without build evidence. |

**MPL-2.0 corresponding-source availability checkpoint:**

A manual source-package workflow and release procedure are documented in [`third-party/MPL-2.0-SOURCE-DELIVERY.md`](MPL-2.0-SOURCE-DELIVERY.md). The initial candidate at https://github.com/Muttakin96/Caspian-Browser/releases/tag/mpl-source-candidate-51ed8bde37b7 (run [51997904341](https://github.com/Muttakin96/Caspian-Browser/actions/runs/51997904341)) contains only the libdatachannel source tree and is superseded because it omits the parent libtorrent4j Android build scripts/configuration. The expanded workflow packages the exact libtorrent4j 2.1.0-39 source repository, Android build scripts/configuration and recursive submodules, verifying the pinned libtorrent, libdatachannel and libjuice commits. It completed successfully in run [52003501708](https://github.com/Muttakin96/Caspian-Browser/actions/runs/52003501708) and published [expanded candidate release](https://github.com/Muttakin96/Caspian-Browser/releases/tag/mpl-source-candidate-34a7f1d297e7). GitHub reports the archive asset digest `sha256:2d236f7fe7dba9fe4c0455736d3586e9557385b447046900886eafaacb0f1dd9`. A separate GitHub Actions runner downloaded the published archive, passed the packaged `SHA256SUMS.txt` check, matched the downloaded bytes to GitHub's asset digest, and verified the Android build inputs, recursive submodule paths and pinned source manifest in run [52004731847](https://github.com/Muttakin96/Caspian-Browser/actions/runs/52004731847). Exact shipped-binary reconciliation remains pending. The repository is private, so this candidate release is not recipient-accessible and cannot be the final source link for APK users; the verified archive must be published at a recipient-accessible location alongside the eventual APK. The pinned parent build repository, Android build scripts/configuration, and recursive submodule revisions are recorded in [the MPL source build-input audit](reports/mpl-source-build-input-audit.md). The MPL candidate remains non-final until it is reconciled against the exact shipped binary (including modifications/build inputs), and published with the matching APK.

The pinned libtorrent4j 2.1.0-39 Android recipe statically links libdatachannel, whose pinned source tree includes libjuice. Their exact public source revisions are:

- libdatachannel `a4d3211da33bc1114ae50d2dd12f4186b67aaba4`: https://github.com/paullouisageneau/libdatachannel/tree/a4d3211da33bc1114ae50d2dd12f4186b67aaba4
- libjuice `5948a4162d37bc213d6051b67ee2876ccc5a99a6`: https://github.com/paullouisageneau/libjuice/tree/5948a4162d37bc213d6051b67ee2876ccc5a99a6

These links identify the upstream source versions used by the inspected build recipe. They are not, by themselves, proof that Caspian's eventual distribution mechanism satisfies MPL-2.0 section 3.2. Before distributing an APK containing these statically linked components, preserve the exact corresponding source for the shipped build (including any local modifications) and provide recipients a durable, clear way to obtain it as required by the license. The project has not yet selected or verified that recipient-facing source-delivery mechanism. Do not mark the MPL source obligation closed solely because the upstream repositories are public.

**Published ABI binary inspection (2026-12-27):**

The exact Maven Central JARs for `libtorrent4j-android-arm`, `libtorrent4j-android-arm64` and `libtorrent4j-android-x86_64`, version `2.1.0-39`, were downloaded and their `libtorrent4j.so` files inspected. All three ELFs are the expected architecture, report as not stripped, and have only `libdl.so`, `libm.so` and `libc.so` as dynamic dependencies. Their SONAME is `libtorrent4j.so`. JAR/ELF SHA-256 hashes and build IDs are recorded in `docs/reports/libtorrent4j-2.1.0-39-abi-inspection.md`.

The full ELF symbol tables provide direct evidence of static components. Across armeabi-v7a, arm64-v8a and x86_64, the report finds 3,678 libtorrent/torrent symbol matches, 38 libjuice symbol matches, 182 usrsctp symbol matches, 520 SCTP symbol matches, and 462/466 Boost symbol matches. OpenSSL-related matches are 42 for armv7/arm64 and 74 for x86_64. The binaries also contain source-path strings for the Boost, OpenSSL 3.5.5, libjuice, usrsctp and libdatachannel source trees. This is strong evidence that those components are present in the published static libraries, not merely named as upstream submodules.

The symbol table contains zero matches for `try_signal` on armeabi-v7a and one on each 64-bit ABI. The pinned upstream Android build recipe requests static try_signal linkage; a zero name match is not proof that an object was omitted (for example, symbols may be inlined or renamed). Keep its source-recipe evidence and BSD notice, but do not claim that every static object has been individually mapped. Likewise, the single `srtp` symbol/string matches are not enough to infer libsrtp linkage; the pinned Boost.Build recipe disables libdatachannel media support. The report and source recipe together establish the strongest defensible component inventory without overclaiming exact object inclusion.

**Libtorrent file-specific notice mapping (source-list evidence):**

The pinned libtorrent `Jamfile` at `24a3adf35d3e689bde700371337aad61b160bafa` declares `puff`, `sha1` and `sha256` in its main `SOURCES` list. The Android wrapper selects the static `/torrent//torrent` target, so these source files are part of the configured libtorrent source target. The same Jamfile places `ed25519` and its implementation files in `KADEMLIA_SOURCES`; DHT is enabled by default in the feature declaration and is not disabled by the Android wrapper. This makes the related notices relevant to the configured build, subject to final object/binary confirmation:

- `puff.c`: Mark Adler attribution; its associated `puff.h` notice governs use and redistribution. Preserve that notice.
- `ed25519`: implementation based on Orson Peters' permissive license notice; preserve its origin/alteration terms and notice.
- `sha1.cpp`: Steve Reid SHA-1 implementation identified as public domain.- `sha256.cpp`: LibTomCrypt-derived SHA-256 implementation identified as public domain.

The license bundle also contains a Boost Software License notice specifically for `bindings/python/src/` and an Apple APSL/BSD notice for `include/libtorrent/_aux/route.h`. These paths are not in the Android wrapper's declared source list; do not treat them as linked Android components solely because their notices appear in the repository license bundle. Header inclusion and final object usage remain subject to binary/source verification.

**Pinned Android build-recipe trace (source-level, not binary inspection):**

The exact 2.1.0-39 release source was inspected at commit `da7d2403f06a0939bc2c51a88e67a6c4a85512ef`:

- `swig/android-build/Dockerfile` pins Android NDK r29, Boost 1.90.0 and OpenSSL 3.5.5. It builds OpenSSL separately for armeabi-v7a, arm64-v8a, x86 and x86_64 using Android API 28 Clang toolchains.
- The per-ABI `b2-*.sh` scripts produce `libtorrent4j.so` for the corresponding ABI, then strip it and run `llvm-readelf -d`. The release scripts package the native output into the corresponding Android JAR artifact.
- `swig/Jamfile` builds the JNI wrapper as a shared library, requests libtorrent as a static dependency, selects OpenSSL crypto and enables WebTorrent. It uses C++17.
- At the pinned libtorrent revision, its `Jamfile` links `try_signal` statically and, with WebTorrent enabled, links libdatachannel statically into the shared wrapper.
- At the pinned libdatachannel revision, its Boost.Build `Jamfile` disables media and WebSocket support, disables libnice, selects OpenSSL, and links static usrsctp and libjuice. Its build rules produce static `libusrsctp.a` and `libjuice-openssl.a`; plog is supplied through headers. This is stronger evidence than submodule presence alone and indicates the generic libdatachannel CMake defaults (including media/libsrtp) are not the build configuration used by this libtorrent4j recipe.

These files establish the upstream build recipe and intended static-link relationships. The exact Maven Central ABI JARs have since been extracted and inspected; their ELF symbol tables confirm libtorrent, Boost, OpenSSL-related, libjuice and usrsctp/SCTP symbols in all three ABIs. This corroborates the configured static dependency set, but it does not prove every source-list object or every license boundary. `try_signal` is confirmed as a statically linked build dependency; its exact submodule gitlink SHA and BSD 3-Clause license have been confirmed, and libtorrent file-specific notices have been mapped against the configured Android source lists. See the published ABI inspection report for hashes, build IDs, dynamic dependencies, symbol counts and remaining limits.

OpenSSL 3.5.5's exact upstream tag contains the Apache-2.0 license text; Boost 1.90.0's exact upstream tag contains the Boost Software License 1.0 text. The libtorrent source tree pins libdatachannel as a submodule, and the libdatachannel tree pins the listed nested submodules.

- OpenSSL 3.5.5 license: https://github.com/openssl/openssl/blob/openssl-3.5.5/LICENSE.txt
- Boost 1.90.0 license: https://github.com/boostorg/boost/blob/boost-1.90.0/LICENSE_1_0.txt These source references establish dependency relationships and declared licenses. The published ABI symbol tables corroborate the core static components; exact object-level inclusion remains unproven.

**Remaining native verification:** the published ABI binaries have been inspected and their symbol/source evidence is recorded in `docs/reports/libtorrent4j-2.1.0-39-abi-inspection.md`. The source recipe disables libdatachannel media/WebSocket/libnice and the binary contains libjuice/usrsctp/OpenSSL/Boost evidence. Exact object-level inclusion for every source-list file and the precise MPL-covered boundaries remain unproven; retain this limitation rather than claiming a complete object map.

- libtorrent4j release source: https://github.com/aldenml/libtorrent4j/tree/da7d2403f06a0939bc2c51a88e67a6c4a85512ef
- libtorrent source/license: https://github.com/arvidn/libtorrent/tree/24a3adf35d3e689bde700371337aad61b160bafa
- libdatachannel source/license: https://github.com/paullouisageneau/libdatachannel/tree/a4d3211da33bc1114ae50d2dd12f4186b67aaba4
- libdatachannel license: https://github.com/paullouisageneau/libdatachannel/blob/a4d3211da33bc1114ae50d2dd12f4186b67aaba4/LICENSE
- Release notes: https://github.com/aldenml/libtorrent4j/blob/da7d2403f06a0939bc2c51a88e67a6c4a85512ef/changelog.txt
- Release: https://github.com/aldenml/libtorrent4j/releases/tag/2.1.0-39

## Rust direct dependencies

The root Cargo workspace resolves its Rust dependencies through the committed Cargo.lock. The direct third-party crates currently declared by the workspace are:

| Crate | Pinned version | Declared license |
|---|---:|---|
| reqwest | 0.12.24 | MIT or Apache-2.0 |
| tokio | 1.48.0 | MIT |
| bytes | 1.10.1 | MIT |
| jni | 0.21.1 | MIT or Apache-2.0 |

- Reqwest: https://crates.io/crates/reqwest/0.12.24
- Tokio: https://crates.io/crates/tokio/1.48.0
- bytes: https://crates.io/crates/bytes/1.10.1
- jni: https://crates.io/crates/jni/0.21.1

The workspace's local `caspian-core`, `caspian-net` and `caspian-jni` crates are project code and are not third-party dependencies. The target-filtered Cargo metadata inventory at `docs/reports/cargo-dependency-licenses.md` reports 118 registry packages for arm64-v8a, 118 for armeabi-v7a, and 119 for x86_64; each target has zero packages missing both a `license` expression and `license_file` field. This is declared metadata only, not legal verification or proof that every listed crate is linked into the final library. License expressions and actual license texts/notices still need review, including unusual/compound expressions (Unicode-3.0, CDLA-Permissive-2.0, ISC and optional LGPL expressions).

## Cefrium SDK, Gradle plugin and embedded engine

Caspian Browser uses the standard Cefrium Android SDK 0.24.0 (`com.cefrium:cefrium-sdk:0.24.0`) and the matching Gradle plugin. Cefrium states that its SDK, JNI bridge and Gradle plugin are licensed under the GNU Lesser General Public License version 3.0 or later. The embedded CEF and Chromium components are BSD-licensed and include additional third-party components with their own notices.

**Required attribution:**

This app uses Cefrium (https://cefrium.com), licensed under the GNU Lesser General Public License v3.0 or later (https://www.gnu.org/licenses/lgpl-3.0.html). Cefrium includes CEF and Chromium, licensed under the BSD 3-Clause license. Their third-party notices are published with each exact Cefrium release.

**Release-specific notice and verification:** The official Cefrium 0.24.0 Codeberg release NOTICE, SPDX SBOM, signed checksum manifest and detached signature have been retrieved and retained unchanged under `docs/third-party/cefrium/0.24.0/`. The detached signature verifies against the published primary fingerprint `2A84 0ED0 0DE6 69F4 219B 8B33 02A7 9E3B 8215 1695`; the standard SDK AAR retrieved from the official release endpoint also matches the checksum in that signed manifest. Verification evidence is in `docs/reports/cefrium-0.24.0-verification.md`.

**SBOM limitation found during review:** The signed SPDX 2.2 file describes only Chromium 158.0.8127.108 (one package record, zero file records, `filesAnalyzed=false`). Its package comment explicitly says bundled third-party components are omitted because their versions are unknown and are listed in the accompanying NOTICE instead. The NOTICE contains 327 license-notice sections. The SPDX file also has unresolved internal references: `documentDescribes` and the `CONTAINS` relationship refer to `SPDXRef-Package-Chromium`, while the only declared package ID is `SPDXRef-Package-chromium-engine`. Preserve the signed upstream file unchanged; do not represent it as a complete SBOM or silently repair it. The exact findings are recorded in `docs/reports/cefrium-0.24.0-spdx-review.md`. A request for a corrected signed SBOM and clarification was sent to Cefrium on 2026-12-27. This is a tracked upstream supply-chain risk, not a development blocker. The current Cefrium component page describes 0.24.0 as 56 direct Maven libraries (14 core, 42 GMS) and 310 engine third-party components; the 310 names occupy 310 list entries. The signed NOTICE has 327 license sections, a different unit that cannot be mapped one-to-one to the name list. Both are supplementary evidence; the NOTICE remains the actual bundled license-notice artifact. Caspian's provisional SPDX 2.3 dependency-inventory document is generated at `docs/reports/caspian-provisional-dependency-inventory.spdx.json`, with validation/evidence limits in `docs/reports/caspian-sbom-validation.md`. It records the Chromium engine root plus resolved Gradle and Cargo metadata, but it does not fabricate records for the 310 omitted engine components and is not a final SBOM for a built APK. It does not assert every Cargo package is linked into the native library. Native static-component evidence and confidence limits are summarized in `docs/reports/native-component-evidence.md`.

**Redistribution constraints:** Keep the Cefrium library replaceable, including `libcef.so` as a separate file and the SDK's ProGuard rules; retain copyright and license notices; publish corresponding source for any modifications made to Cefrium itself; and do not prohibit reverse engineering of the library for debugging in the app's terms. The selected standard SDK includes H.264 and AAC; codec patent/distribution responsibility remains a release review item.

- Project: https://cefrium.com/
- License and redistribution policy: https://cefrium.com/policy/
- Source tag: https://codeberg.org/cefrium/cef-android/src/tag/v0.24.0
- Release verification: https://cefrium.com/verify/

## H.264/AAC patent and distribution review

The selected `cefrium-sdk` standard variant includes H.264 and AAC in its native codec engine; `cefrium-sdk-libre` contains royalty-free codecs only. Cefrium's current [Trademark & Forks policy](https://cefrium.com/policy/) states that the redistributor's decision to include codecs carries the redistributor's own patent responsibility and that Cefrium assumes no liability for codecs it does not distribute. The SDK's LGPL permission to redistribute the library therefore does not itself grant H.264/AAC patent rights to Caspian.

Public patent-pool materials establish a material licensing risk that must be resolved before public distribution:

- Via Licensing Alliance's [AVC/H.264 program](https://www.via-la.com/licensing-programs/avc-h-264/) expressly lists media-player software and mobile devices among covered product categories. Its page was updated November 1, 2026 and distinguishes codec manufacture/sales from streaming-service licensing; it also states that the executed license agreement is the definitive statement of terms.
- Via's [AAC program](https://www.via-la.com/licensing-programs/aac/) states that manufacturers or developers of end-user encoder/decoder products need a patent license and that end-user products sold directly or through distribution are covered. It separately says there are no patent license fees for distribution of AAC bitstreams. That bitstream rule does not establish that distributing an AAC decoder is royalty-free.
- The Android Compatibility Definition Document warns that Android codec implementations are not represented as free of third-party patents and may require patent licenses. Android platform support therefore must not be treated as proof that Caspian's separately distributed SDK/app is covered: https://source.android.com/docs/compatibility/15/android-15-cdd.

**Project disposition:** patent clearance is unresolved. Do not state that Caspian is licensed, exempt, or royalty-free merely because Cefrium ships the codecs, because Android devices support them, or because the app is free. The current Cefrium policy places responsibility on the redistributor, so the required written determination should come from Via Licensing and/or the relevant patent holders (and may separately ask Cefrium whether any specific sublicense exists for the exact SDK build). The inquiry must describe Caspian as an Android browser distributed as an end-user app, identify the standard Cefrium SDK 0.24.0 and its H.264/AAC decoder functionality, state the intended distribution territories and whether distribution is free/paid, and ask whether a license is required, who must hold it, and whether any existing license or sublicense covers the app. The public pool pages are informative, not a legal determination of Caspian's obligations.

**Current implementation choice:** retain the standard `cefrium-sdk` for the current personal-use build. Do not switch to `cefrium-sdk-libre` without an explicit product decision; the libre variant changes codec support and is not a blanket patent-clearance guarantee. H.264/AAC patent clearance is deferred until public distribution is considered.

## Rust target-filtered license-expression follow-up

The Android-targeted Cargo report includes several less-common expressions. The following package-specific meanings and notice implications have been checked against upstream package documentation/source:

| Locked package(s) | Declared expression | Review finding / notice action |
|---|---|---|
| `unicode-ident 1.0.27` | `(MIT OR Apache-2.0) AND Unicode-3.0` | The Unicode Character Database-derived tables are governed by Unicode License v3; other crate intellectual property is available under MIT or Apache-2.0. Generated files derived from the database require compliance with both parts. Preserve `LICENSE-UNICODE` and the chosen MIT/Apache notice. |
| ICU4X packages at `2.1.1` in the Cargo report | `Unicode-3.0` | ICU4X publishes the Unicode License v3 and identifies portions adapted from ICU4C/ICU4J, including IBM attribution. Preserve the exact Unicode license and accompanying adaptation notice from the locked crate archives. |
| `ring 0.17.14` | `Apache-2.0 AND ISC` | The package documents ISC for new code and Apache-2.0 for BoringSSL-derived portions; it also includes separate third-party once_cell license files. Preserve the package's complete `LICENSE`, `LICENSE-other-bits`, `LICENSE-BoringSSL`, and applicable once_cell license files rather than reducing this to one generic notice. |
| `webpki-roots 1.0.12` | `CDLA-Permissive-2.0` | The package contains Mozilla CA root data derived from CCADB and points to the CCADB Data Usage Terms. Preserve the exact CDLA-Permissive-2.0 agreement text distributed with the crate. |
| `jni-sys-macros 0.4.1` | `MIT OR Apache-2.0` | The published crate archive omits the license files. Exact `LICENSE-APACHE` and `LICENSE-MIT` texts were retrieved from the matching `jni-rs/jni-sys` workspace commit `809b4c4939a2a581b84aa17018a5033b71c6d435` (workspace version 0.4.1) and retained under `docs/third-party/cargo-supplemental/jni-sys-macros-0.4.1/`. |
| `lru-slab 0.1.3` | `MIT OR Apache-2.0 OR Zlib` | Upstream declares three alternative licenses; retain the selected license text/notice. |
| `memchr 2.8.4` | `Unlicense OR MIT` | Upstream confirms either the Unlicense or MIT; retain the selected license text/notice. |
| `tinyvec 1.13.3` | `Zlib OR Apache-2.0 OR MIT` | Upstream declares three alternatives; retain the selected license text/notice. |

References: unicode-ident 1.0.27 (https://docs.rs/crate/unicode-ident/1.0.27 and https://github.com/dtolnay/unicode-ident); ICU4X license (https://github.com/unicode-org/icu4x/blob/main/LICENSE); ring 0.17.14 (https://docs.rs/crate/ring/0.17.14/source/LICENSE and https://docs.rs/crate/ring/0.17.14/source/Cargo.toml.orig); webpki-roots 1.0.12 (https://crates.io/crates/webpki-roots/1.0.12); lru-slab 0.1.3 (https://docs.rs/crate/lru-slab/0.1.3); memchr 2.8.4 (https://crates.io/crates/memchr/2.8.4); tinyvec 1.13.3 (https://crates.io/crates/tinyvec/1.13.3).

This is a targeted review of the less-common expressions in the generated Android-targeted report. It is not a complete manual review of every locked crate archive, does not establish which crates are linked into the final JNI library, and does not replace retaining the exact license files from the locked archives.
**Exact Cargo license-file retention:** The metadata-only workflow fetched the locked crate sources without compiling them, collected the license/notice files for the union of all three Android target graphs, and retained them in `docs/third-party/cargo-android-license-files.tar.gz`. The manifest at `docs/reports/cargo-license-files-manifest.md` records 119 unique registry packages, 210 license/notice files and zero packages missing a matching license/notice file. The jni-sys-macros supplemental license texts above are the only files sourced from the exact upstream workspace commit rather than the published crate archive. This closes file collection/retention, not the legal review of every file, selected license alternative, notice obligation or actual linked-package set.

## Inventory status

The sections above identify current direct dependencies and known upstream components. They do not yet constitute a complete resolved dependency inventory. Remaining evidence:

1. The Gradle release/debug runtime graphs, 145 selected coordinates, lockfile and SHA-256 verification metadata are complete. POM declarations and five manually verified POM omissions are recorded. Embedded JAR/AAR notice extraction is complete as a discovery aid; exact notice review and final linked-component reconciliation remain open.
2. Review the target-filtered Cargo package/license report against the exact crate-archive license files. The metadata report has zero packages missing both license metadata fields for all three Android ABIs; the exact license-file archive and manifest are being generated by the metadata-only workflow. Review any packages reported without a license file and confirm the selected license alternatives.
3. The published libtorrent4j ABI JARs have been inspected; ELF symbol tables confirm libtorrent, Boost, libjuice, usrsctp and OpenSSL-related symbols in all three ABIs. Exact object-level correlation for every source-list file and the MPL corresponding-source delivery mechanism remain open.
4. Cefrium 0.24.0 NOTICE, SPDX SBOM, signed checksum manifest and detached signature are retrieved and verified; the standard SDK AAR matches the signed checksum. The upstream SPDX file has dangling element references and intentionally omits bundled third-party package records. The original is retained unchanged, and a corrected-artifact/clarification request was sent on 2026-12-27. This remains a tracked non-blocking upstream risk; retain Caspian's provisional SPDX inventory and continue final linked-component reconciliation before any distribution; retain/distribute the NOTICE.
5. H.264/AAC patent research is documented. Written patent clearance for the standard SDK is deferred while Caspian remains personal-use only; reassess intended territories, distribution model and recipient-facing obligations before any public distribution.

Gradle dependency-resolution and dependencyInsight tasks have run successfully as metadata-only Stage 8 work. No Android/Rust compilation, APK packaging or application tests have been run; these remain outside the currently authorized metadata-only verification pass.
## Rust package license-expression review

The generated Cargo metadata preserves several legacy slash-form license strings rather than SPDX's `OR` operator. Upstream package documentation confirms the intended alternatives for these packages:

| Crate | Locked version | Metadata string | Upstream license statement / files |
|---|---:|---|---|
| cesu8 | 1.1.0 | `Apache-2.0/MIT` | Crates.io identifies Apache-2.0 OR MIT. Its README additionally identifies adapted Rust standard-library code covered by `LICENSE-RUST.txt`; retain that file and its attribution when redistributing. |
| jni | 0.21.1 | `MIT/Apache-2.0` | Upstream declares Apache-2.0 or MIT at the recipient's option; the package contains `LICENSE-APACHE` and `LICENSE-MIT`. |
| serde_urlencoded | 0.7.1 | `MIT/Apache-2.0` | Upstream declares Apache-2.0 or MIT at the recipient's option and publishes both license files. |
| same-file | 1.0.6 | `Unlicense/MIT` | Upstream describes the crate as dual-licensed under MIT or the Unlicense. |
| walkdir | 2.5.1 | `Unlicense/MIT` | Upstream describes the crate as dual-licensed under MIT or the Unlicense. |

References: https://crates.io/crates/cesu8/1.1.0, https://github.com/jni-rs/jni-rs, https://docs.rs/crate/serde_urlencoded/0.7.1, https://docs.rs/crate/same-file/1.0.6, and https://crates.io/crates/walkdir/2.5.1.

This resolves the meaning of the five slash-form metadata labels at the package-description level; it does not replace retaining the actual license files from the exact locked crate archives or checking every other package's license text. The generated report remains a raw metadata inventory and must not be treated as an SPDX-validated SBOM.


## Cargo license archive integrity verification

The committed `docs/third-party/cargo-android-license-files.tar.gz` archive has been extracted and checked by the metadata-only workflow. All **210/210** file entries in `docs/reports/cargo-license-files-manifest.md` match their recorded SHA-256 hashes; zero files were missing and zero hashes mismatched. The workflow also extracted the exact `tracing-core 0.1.37/src/spin/LICENSE` text, an additional MIT notice (copyright Mathijs van de Nes, 2014), recorded in `docs/reports/cargo-license-archive-verification.md`. This establishes archive/manifest integrity, not the final native link graph, license election, legal clearance or recipient-facing notice bundle.

## Resolved Android runtime dependency inventory (2026-12-27)

The release and debug Gradle runtime graphs resolve the same 145 selected external coordinates after excluding the unselected Play Core group and Digital Credentials dependency. The full graph, dependency locks, and SHA-256 verification metadata are recorded in `docs/reports/gradle-dependency-inventory.md`. POM metadata was extracted for all 145 coordinates: 140 POMs declare license metadata; the other five were manually verified against exact-version upstream source or artifact evidence. The verified identifications are Apache-2.0 for Auto Service annotations 1.1.1, Guava 33.7.2-jre, FailureAccess 1.0.3 and the empty ListenableFuture 9999 artifact, and BSD-3-Clause for protobuf-javalite 4.37.0-RC1. Evidence is recorded in `docs/reports/gradle-license-manual-verification.md`.

Google ML Kit GenAI artifacts declare ML Kit Terms of Service, while two Firebase/ML Kit metadata entries refer to the Android SDK License. These are service/platform terms and must not be presented as ordinary open-source licenses. Review whether the corresponding functionality is included/used and what terms apply before relying on it.

The MediaRouter dependency investigation is complete. Cefrium GMS brings Play Services Cast Framework 22.2.0, which requests MediaRouter 1.8.0-beta01; Cefrium core requests 1.7.0. Gradle selects the beta through version conflict resolution and the generated dependency lock enforces it. The exact dependencyInsight reports are in `docs/reports/gradle-mediarouter-dependency-insight.txt` and `docs/reports/gradle-play-services-cast-dependency-insight.txt`. No version force or exclusion has been applied.

The metadata-only artifact inspection is complete: 134 resolved non-Cefrium JAR/AAR artifacts were inspected, 36 non-empty embedded text license/notice files were retained (9 empty candidates skipped), and artifact SHA-256 values were recorded. A transient Maven Central download failure for `androidx.dynamicanimation:1.1.0` was recovered by the bounded retry; the final 36-file report and archive include its notice. The refreshed 266-package provisional SPDX 2.3 inventory passed internal consistency checks and external SPDX Tools 0.8.3 validation (source digest `36e19d7fb28acc7f6c97916c38b215c024d0a05dd5fea94c3441c95fabe5b8b6`). The generated report is `docs/reports/gradle-runtime-artifact-notices.md`; the extracted files are retained in `docs/third-party/android-runtime-notice-files.tar.gz`. Cefrium is handled separately through its exact signed release NOTICE/SBOM. This extraction is a notice-discovery aid only: artifacts may not carry every required notice internally, and it does not inspect code or establish a complete legal inventory.

**Current boundary:** the 21 unique embedded notice texts have now received a text-level manual review, documented in `docs/reports/gradle-runtime-notice-review.md`. Google service/platform terms have a separate bounded source review. Runtime applicability, exact binary/object-level correlation, final linked-component/notice reconciliation, and recipient-facing distribution materials remain open. Notice catalogs can contain license texts without proving that the corresponding code is linked into Caspian. Do not treat this section as legal clearance or a final distribution notice.


### Google SDK and service terms — conditional review

The resolved GMS graph includes Play Services, Firebase and ML Kit libraries. Play Core and Digital Credentials are excluded from Caspian's selected composition. Cefrium's release component inventory (https://cefrium.com/components/) identifies the five selected browser roles: WebOTP, Cast, FCM Web Push, Barcode Detection and fused Geolocation. It also states that the ML Kit GenAI Prompt API is disabled in Cefrium builds. Caspian's bounded app-source search found no direct imports/references to Firebase, ML Kit, Play Services or Cast APIs; this does not establish that Cefrium's engine-level web-platform integrations are unused. These findings are recorded in docs/reports/gradle-dependency-inventory.md.

The Play Core Terms of Service permit copying/distributing Google's Redistributable Code solely as part of an API Client and prohibit modifying it or creating derivative works: https://developer.android.com/guide/playcore/license. Caspian excludes the entire `com.google.android.play` group because Cefrium documents app-update/review as unused and feature-delivery as unnecessary without dynamic-feature delivery. The successful release/debug graph confirms no Play Core components resolve. This is a dependency-graph result, not a substitute for runtime validation.

The Android SDK License Agreement governs use of the Android SDK/Google API add-ons and says open-source components remain governed by their open-source licenses: https://developer.android.com/studio/terms. Google Play Services POMs name this agreement; that metadata alone does not resolve the exact distribution terms for each binary.

ML Kit general terms apply to API use and describe on-device processing with API usage metrics; GenAI adds age/audience and other restrictions: https://developers.google.com/ml-kit/terms and https://developers.google.com/ml-kit/genai-terms. Cefrium explicitly states that GenAI is disabled in its builds, so do not treat those additional GenAI terms as active for Caspian unless that API is enabled or invoked later.

The selected composition retains GMS for five browser capabilities: WebOTP, Cast, FCM Web Push, Barcode Detection and fused Geolocation. Digital Credentials is not selected. The app's `cefrium-sdk` dependency now excludes `com.google.android.play` (app-update, review, feature-delivery and core-common) and `com.google.android.gms:play-services-identity-credentials`. Cefrium's component documentation says app-update/review are unused by the engine, feature-delivery is only for dynamic-feature delivery, and the engine tolerates missing optional Google libraries. The successful metadata-only Gradle run confirms both release and debug graphs retain `play-services-auth-api-phone` (WebOTP), Cast Framework/Cast, `firebase-messaging` (Web Push), Play Services Vision (Barcode Detection), and `play-services-location` (Geolocation). Neither Play Core nor `play-services-identity-credentials` appears in either resolved graph. Both graphs contain 145 selected external coordinates. The lockfile is regenerated. The SHA-256 verification metadata was pruned of the five excluded component entries; it now matches the selected graph's exclusions. This does not replace runtime validation; no Android/Rust compilation or application tests have been run.


### Embedded runtime notice review — 2026-12-27

The 21 unique text payloads extracted from 36 non-empty embedded notice files were retrieved and manually inspected. The review records coordinate/hash mapping, Apache/MIT/BSD/ICU and other permissive notice conditions, and the presence of GPL-2.0, LGPL-2.1, EPL-1.0, NPL-1.1 and Android SDK License texts in broad Google notice catalogs. These strings do not prove the associated copyleft works are linked into the AAR or final APK; several catalog sections have generic or blank `Files:` labels. Preserve upstream notices while exact binary provenance is traced. See `docs/reports/gradle-runtime-notice-review.md`. No dependency or license configuration was changed.


### Google notice-catalog provenance — 2026-12-27

A targeted scan verified the exact SHA-256 of 12 Google Play Services/ML Kit AARs and inspected their nested Java class archives plus the indexed `third_party_licenses.json` records. High-attention GPL/LGPL/EPL/NPL/MPL text maps to the named J2ObjC and Kotlin notice records. Kotlin record paths name compiler/build-tool files (`kotlinc/*`, `kotlin-compiler.jar`, `trove4j.jar`); some other sections have blank `Files:` labels. J2ObjC records include Android test/platform source paths in some variants. No corresponding J2ObjC, ICU, jsr166, DOM/SAX, Kotlin compiler, Trove, Rhino/GWT, ASM or Eclipse path/class strings were found in the scanned AAR class archives. Protobuf strings were found in Google internal classes and align with the separately indexed Protocol Buffers notice. This narrows the finding to catalog provenance; it is not proof that all such code is absent from native libraries or the final APK. Preserve all upstream notices and keep final linkage reconciliation open. See `docs/reports/google-notice-artifact-provenance.md`.
