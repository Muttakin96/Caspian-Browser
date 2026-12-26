# Cargo license text and notice review checkpoint

Date: 2026-12-27

## Scope

This is a bounded text review of the uncommon Cargo license families and the package-specific notices previously identified in the locked Android-target inventory. It covers Unicode-3.0, ISC, Zlib, Boost Software License 1.0, Unlicense, CDLA-Permissive-2.0, BSD-3-Clause, and selected embedded notices.

**Archive verification is now complete:** metadata-only workflow run [51994163219](https://github.com/Muttakin96/Arcane-Browser/actions/runs/51994163219) extracted the committed archive on a GitHub runner and verified all **210/210** manifest entries against their SHA-256 values, with zero missing files and zero mismatches. The workflow also extracted the exact `tracing-core 0.1.37/src/spin/LICENSE` text and recorded its SHA-256 in `docs/reports/cargo-license-archive-verification.md`. This verifies archive integrity against its manifest; it does not prove that every package is linked into the final native binary or constitute legal clearance.

## License-family findings

| Family | Text reviewed | Practical retention requirement |
|---|---|---|
| Unicode-3.0 | SPDX canonical text and an ICU4X Unicode-3.0 copy | Preserve the copyright and permission notice with copies or in associated documentation. Keep the Unicode notice distinct from MIT/Apache for `unicode-ident`, whose expression is conjunctive: `(MIT OR Apache-2.0) AND Unicode-3.0`. |
| ISC | SPDX canonical text; package inventory identifies `rustls-webpki` and `untrusted`, with ISC also an alternative for rustls/hyper-rustls | Retain the relevant copyright notice and the complete permission/disclaimer text for packages distributed under ISC. |
| Zlib | SPDX canonical text; exact-version package mirrors for `tinyvec 1.13.3` and `ryu 1.0.23` were also reviewed for their alternative-license bundle | Preserve the Zlib notice in source distributions, do not misrepresent origin, mark altered source versions, and retain the notice. The expression's alternatives remain alternatives; no project-wide election is inferred. |
| BSL-1.0 | Boost's `LICENSE_1_0.txt` at the Boost 1.90.0 source tag | The full license statement and copyright notices must accompany copies and derivative works, subject to its object-code-only exception. It is an alternative for `ryu`; do not imply it was selected. |
| Unlicense | SPDX canonical text | The dedication is jurisdiction-sensitive as the text itself acknowledges. Keep the complete Unlicense text and any separately supplied MIT alternative; do not describe this as a legal determination that public-domain dedication is effective in every jurisdiction. |
| CDLA-Permissive-2.0 | SPDX canonical text | This is a data agreement, not a conventional software license. When sharing the covered data, make the agreement text available with the data. For `webpki-roots`, retain the complete agreement alongside the root data and do not reduce it to a one-line attribution. |
| BSD-3-Clause | SPDX canonical text | Source redistribution retains copyright, conditions and disclaimer; binary redistribution reproduces them in documentation or other distribution materials. Preserve the non-endorsement condition. |

Canonical references:
- Unicode-3.0: https://raw.githubusercontent.com/spdx/license-list-data/main/text/Unicode-3.0.txt
- ISC: https://raw.githubusercontent.com/spdx/license-list-data/main/text/ISC.txt
- Zlib: https://raw.githubusercontent.com/spdx/license-list-data/main/text/Zlib.txt
- Unlicense: https://raw.githubusercontent.com/spdx/license-list-data/main/text/Unlicense.txt
- CDLA-Permissive-2.0: https://raw.githubusercontent.com/spdx/license-list-data/main/text/CDLA-Permissive-2.0.txt
- BSD-3-Clause: https://raw.githubusercontent.com/spdx/license-list-data/main/text/BSD-3-Clause.txt
- Boost Software License 1.0: https://github.com/boostorg/boost/blob/boost-1.90.0/LICENSE_1_0.txt

## Package-specific notice findings

### ring 0.17.14

A public version-specific source mirror reproduces the crate's license-file sections and their paths. Its top-level `LICENSE` explains that new ring code is ISC-licensed; BoringSSL-derived portions carry Apache-2.0 and some ISC notices. The package also carries:
- `LICENSE-BoringSSL`
- `LICENSE-other-bits`
- `third_party/fiat/LICENSE` (Fiat-crypto authors, Apache-2.0)
- `src/polyfill/once_cell/LICENSE-APACHE`
- `src/polyfill/once_cell/LICENSE-MIT`

The Cargo declaration `Apache-2.0 AND ISC` is consistent with retaining both primary license texts. The extra files are component-level attributions and must not be dropped merely because the crate's top-level expression is short. Keep all six manifest entries. Reference mirror: https://github.com/oceanbase/seekdb/blob/3c757cf0cb804faf533c7db5fe2146d467ca5339/licenses/ring/rust-ring-0.17.14.txt

### atomic-waker 1.1.2

A public exact-version mirror includes `LICENSE-THIRD-PARTY`. That file contains separate Apache-2.0 and MIT attribution/permission blocks with copyright lines for Alex Crichton and the Tokio Authors. Preserve the file in addition to the selected primary license. Reference: https://github.com/isaac-sim/IsaacSim/blob/ad7eb074b8a3e46ba52ab48dd655369119a9d12c/licenses/cargo-atomic-waker-1.1.2.txt

### cfg_aliases 0.2.2

The package's `NOTICES.md` credits code adapted from `tectonic_cfg_support::target_cfg!` and reproduces its MIT notice. This is substantive attribution, not disposable project documentation. Retain the original `NOTICES.md` file and the crate's own MIT license. Reference copy: https://github.com/scode/farhelm/blob/9ab6374da39d1c65fa08c2b5c0b070d408d673e1/crates/farhelm/notices/upstream/cfg_aliases-0.2.2-MIT.txt

### cesu8 1.1.0

The package explains that some code is adapted from Rust's `src/libcore/str.rs` and points to `COPYRIGHT-RUST.txt`. Retain that complete attribution file. The copied Rust notice contains material about unrelated parts of the Rust distribution (including its Windows installer); that text must not be misread as proof that cesu8 itself incorporates those unrelated components. Reference copy: https://github.com/herdrdev/herdr-core/blob/b7a5ad18f4c96ed49d1242d7aa43dc07abfde70e/distribution/notices/registry/cesu8%201.1.0.txt

### ryu 1.0.23 and tinyvec 1.13.3

Exact-version public source mirrors show their package license bundles include Apache-2.0 and the respective alternative license text (Boost BSL-1.0 for ryu; Zlib for tinyvec). Keep the files separate and preserve all available alternatives in the evidence archive. This review does not elect a license for either crate:
- https://github.com/antoinefink/meguri/blob/cc7ded12de81a7e862b95344d4e0b0bc24d8f498/deploy/cloudflare/licenses/ryu-1.0.23-upstream-a9ec8bf6dd5d729d.txt
- https://github.com/antoinefink/meguri/blob/cc7ded12de81a7e862b95344d4e0b0bc24d8f498/deploy/cloudflare/licenses/tinyvec-1.13.3-upstream-2d7e28506ccec609.txt

### tracing-core 0.1.37

The exact archived `src/spin/LICENSE` text was extracted and inspected. It is the MIT License, copyright Mathijs van de Nes (2014), and its SHA-256 is `58545fed1565e42d687aecec6897d35c6d37ccb71479a137c0deb2203e125c79`. Preserve it as an additional embedded third-party notice; it is separate from tracing-core's primary MIT license.

### unicode-ident 1.0.27

The declared expression is conjunctive, not a choice between MIT/Apache and Unicode-3.0. Retain the MIT or Apache text selected for the package **and** the Unicode notice.

### jni-sys-macros 0.4.1

The published crate archive omitted its license files. The project inventory retains supplemental MIT/Apache texts sourced from the exact matching upstream workspace commit `809b4c4939a2a581b84aa17018a5033b71c6d435`. Preserve the provenance record; do not imply those files were inside the published crate archive.

## Review status and remaining actions

- [x] Read canonical SPDX text for Unicode-3.0, ISC, Zlib, Unlicense, CDLA-Permissive-2.0 and BSD-3-Clause.
- [x] Read Boost Software License 1.0 from the Boost 1.90.0 source tag.
- [x] Review public exact-version/source mirrors for ring, atomic-waker, cfg_aliases, cesu8, ryu and tinyvec.
- [x] Extract the committed Cargo archive on a GitHub runner and verify all 210 manifest entries against their SHA-256 values; zero missing entries and zero mismatches.
- [x] Inspect the exact archived `tracing-core 0.1.37/src/spin/LICENSE` text and record its hash and contents in `docs/reports/cargo-license-archive-verification.md`.
- [ ] Review the remaining package-specific notice files under a bounded, manifest-driven pass.
- [ ] Reconcile package selection with the final Android native link graph during Stage 8.
- [ ] Generate and inspect the recipient-facing consolidated notice bundle after build inputs are frozen.

No legal clearance is claimed. No Gradle, Rust, Android build or tests were run.
