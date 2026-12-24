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
