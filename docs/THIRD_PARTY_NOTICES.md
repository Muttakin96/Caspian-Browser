# Third-party notices

## AndroidX runtime libraries

Arcane Browser directly uses these AndroidX libraries:

- AppCompat 1.7.0
- MediaRouter 1.7.0
- Core 1.16.0
- Browser 1.8.0

AndroidX libraries are distributed under the Apache License 2.0.

- Project and license: https://github.com/androidx/androidx
- License text: https://github.com/androidx/androidx/blob/androidx-main/LICENSE.txt
- AndroidX overview: https://developer.android.com/jetpack/androidx

The complete resolved AndroidX transitive dependency list has not yet been captured. This direct-dependency notice is not a substitute for the eventual resolved runtime inventory.

## Android Gradle Plugin

The project uses Android Gradle Plugin 9.4.0 as a build-time tool. The plugin is licensed under Apache License 2.0.

- Project: https://developer.android.com/studio/build
- License: https://www.apache.org/licenses/LICENSE-2.0

This is a build-tool dependency, not an application runtime component.

## EasyList and EasyPrivacy

Arcane Browser uses the EasyList and EasyPrivacy filter subscriptions for ad and tracker request blocking. The subscriptions are fetched and cached by Cefrium at runtime; Arcane Browser does not bundle modified copies of the filter files.

**Attribution:** The EasyList authors — https://easylist.to/

**Licensing:** The EasyList repository states that its contents, including EasyList and EasyPrivacy, are dual-licensed under either the GNU General Public License version 3 or any later version, or the Creative Commons Attribution-ShareAlike 3.0 Unported license or any later version. The applicable license files and terms are published by the maintainers.

- EasyList: https://easylist.to/easylist/easylist.txt
- EasyPrivacy: https://easylist.to/easylist/easyprivacy.txt
- License terms: https://easylist.to/pages/licence.html
- Maintainer credits: https://easylist.to/pages/about.html

Arcane Browser uses the subscriptions as published and does not claim authorship of their rules.

## libtorrent4j and bundled native dependencies

Arcane Browser directly declares libtorrent4j 2.1.0-39 and its Android ABI artifacts for arm, arm64 and x86_64. The published Maven metadata identifies the libtorrent4j artifacts as MIT-licensed.

- Project: https://github.com/aldenml/libtorrent4j
- License: https://github.com/aldenml/libtorrent4j/blob/master/LICENSE.md
- Published artifact metadata: https://central.sonatype.com/artifact/org.libtorrent4j/libtorrent4j/2.1.0-39

**Native-binary inventory remains open:** the 2.1.0-39 release notes identify bundled/upstream components including libtorrent, OpenSSL 3.5.5, Boost 1.90.0 and libdatachannel. The MIT license declared by the Java/SWIG wrapper does not establish the licenses or notice obligations for every component statically or dynamically included in the Android native artifacts. Their exact versions, build configuration, license texts and redistribution obligations must be inventoried from the release source/artifacts before distribution.

- Release notes: https://github.com/aldenml/libtorrent4j/blob/master/changelog.txt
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

The workspace's local `arcane-core`, `arcane-net` and `arcane-jni` crates are project code and are not third-party dependencies. The complete transitive Rust license inventory for all packages in Cargo.lock has not yet been generated or reviewed. The direct-dependency table above is not a substitute for that report.

## Cefrium SDK, Gradle plugin and embedded engine

Arcane Browser uses the standard Cefrium Android SDK 0.24.0 (`com.cefrium:cefrium-sdk:0.24.0`) and the matching Gradle plugin. Cefrium states that its SDK, JNI bridge and Gradle plugin are licensed under the GNU Lesser General Public License version 3.0 or later. The embedded CEF and Chromium components are BSD-licensed and include additional third-party components with their own notices.

**Required attribution:**

This app uses Cefrium (https://cefrium.com), licensed under the GNU Lesser General Public License v3.0 or later (https://www.gnu.org/licenses/lgpl-3.0.html). Cefrium includes CEF and Chromium, licensed under the BSD 3-Clause license. Their third-party notices are published with each exact Cefrium release.

**Release-specific notice and verification:** The exact upstream `cefrium-sdk-0.24.0-NOTICE.txt` and `cefrium-sdk-0.24.0.spdx.json` are the authoritative version-specific third-party inventory. The release's `SHA256SUMS-0.24.0` and `SHA256SUMS-0.24.0.asc` must also be retrieved and verified against Cefrium's published signing fingerprint before distribution. These exact artifacts have not yet been independently retrieved or verified, so this section is not a substitute for them. Keep this release-artifact verification as a distribution blocker until the official files and signature are checked.

**Redistribution constraints:** Keep the Cefrium library replaceable, including `libcef.so` as a separate file and the SDK's ProGuard rules; retain copyright and license notices; publish corresponding source for any modifications made to Cefrium itself; and do not prohibit reverse engineering of the library for debugging in the app's terms. The selected standard SDK includes H.264 and AAC; codec patent/distribution responsibility remains a release review item.

- Project: https://cefrium.com/
- License and redistribution policy: https://cefrium.com/policy/
- Source tag: https://codeberg.org/cefrium/cef-android/src/tag/v0.24.0
- Release verification: https://cefrium.com/verify/

## Inventory status

The sections above identify current direct dependencies and known upstream components. They do not constitute a complete resolved dependency inventory. The following evidence is still required:

1. Gradle release runtime dependency graph, including transitive AndroidX, Cefrium and libtorrent dependencies.
2. Complete Cargo.lock package/license report, including license texts and any packages with missing or ambiguous license metadata.
3. Full native-binary component inventory for libtorrent4j Android artifacts.
4. Exact Cefrium 0.24.0 NOTICE, SPDX SBOM, signed checksum manifest and verified signature.
5. Separate codec patent/distribution review for the standard H.264/AAC build.

No Gradle dependency-resolution task, build, Rust compilation or test has been run. Per project policy, build and test verification remains deferred to Stage 8.