# Third-party notices

## EasyList and EasyPrivacy

Arcane Browser uses the EasyList and EasyPrivacy filter subscriptions for ad and tracker request blocking. The subscriptions are fetched and cached by Cefrium at runtime; Arcane Browser does not bundle modified copies of the filter files.

**Attribution:** The EasyList authors — https://easylist.to/

**Licensing:** The EasyList repository states that its contents, including EasyList and EasyPrivacy, are dual-licensed under either the GNU General Public License version 3 or any later version, or the Creative Commons Attribution-ShareAlike 3.0 Unported license or any later version. The applicable license files and terms are published by the maintainers.

- EasyList: https://easylist.to/easylist/easylist.txt
- EasyPrivacy: https://easylist.to/easylist/easyprivacy.txt
- License terms: https://easylist.to/pages/licence.html
- Maintainer credits: https://easylist.to/pages/about.html

Arcane Browser uses the subscriptions as published and does not claim authorship of their rules.

## libtorrent4j

Arcane Browser uses libtorrent4j 2.1.0-39, including its Android native ABI artifacts, for BitTorrent protocol support. It is licensed under the MIT License.

- Project: https://github.com/aldenml/libtorrent4j
- License: https://github.com/aldenml/libtorrent4j/blob/master/LICENSE.md

## Reqwest

Arcane Browser's initial Rust HTTP transport uses Reqwest 0.12.24 with its asynchronous streaming and Rustls TLS features. Reqwest is dual-licensed under MIT or Apache License 2.0.

- Project: https://github.com/seanmonstar/reqwest
- License: https://github.com/seanmonstar/reqwest/blob/master/LICENSE-MIT or https://github.com/seanmonstar/reqwest/blob/master/LICENSE-APACHE

The complete transitive Rust dependency/license inventory remains part of the pending dependency audit.

## Tokio

Arcane Browser's asynchronous Rust HTTP transport uses Tokio 1.48.0 for async timing and cancellation polling. Tokio is licensed under MIT.

- Project: https://github.com/tokio-rs/tokio
- License: https://github.com/tokio-rs/tokio/blob/master/LICENSE

## bytes

Arcane Browser's asynchronous Rust HTTP transport exposes response chunks using bytes 1.10.1. The bytes crate is licensed under MIT.

- Project: https://github.com/tokio-rs/bytes
- License: https://github.com/tokio-rs/bytes/blob/master/LICENSE

## Cefrium SDK and embedded engine

Arcane Browser uses the standard Cefrium Android SDK 0.24.0 (`com.cefrium:cefrium-sdk:0.24.0`) and the matching Gradle plugin. Cefrium is licensed under the GNU Lesser General Public License version 3.0 or later. The embedded CEF and Chromium components are licensed under BSD 3-Clause and include additional third-party components with their own notices.

**Required attribution:**

This app uses Cefrium (https://cefrium.com), licensed under the GNU Lesser General Public License v3.0 or later (https://www.gnu.org/licenses/lgpl-3.0.html). Cefrium includes CEF and Chromium, licensed under the BSD 3-Clause license. Their third-party notices are published with each exact Cefrium release.

**Release-specific notice and verification:** The exact upstream `cefrium-sdk-0.24.0-NOTICE.txt` and `cefrium-sdk-0.24.0.spdx.json` are the authoritative version-specific third-party inventory. The release's `SHA256SUMS-0.24.0` and `SHA256SUMS-0.24.0.asc` must also be retrieved and verified against Cefrium's published signing fingerprint before distribution. These exact artifacts have not yet been independently retrieved or verified, so this section is not a substitute for them. Keep this release-artifact verification as a distribution blocker until the official files and signature are checked.

**Redistribution constraints:** Keep the Cefrium library replaceable, including `libcef.so` as a separate file and the SDK's ProGuard rules; retain copyright and license notices; publish corresponding source for any modifications made to Cefrium itself; and do not prohibit reverse engineering of the library for debugging in the app's terms. The selected standard SDK includes H.264 and AAC; codec patent/distribution responsibility remains a release review item.

- Project: https://cefrium.com/
- Source tag: https://codeberg.org/cefrium/cef-android/src/tag/v0.24.0
- Release verification: https://cefrium.com/verify/
- License and redistribution policy: https://cefrium.com/policy/
