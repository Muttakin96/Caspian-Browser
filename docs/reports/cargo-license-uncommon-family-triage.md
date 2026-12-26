# Cargo license review — uncommon license and notice triage

Date: 2026-12-27

## Scope and evidence

This checkpoint reviews the exact locked-package declarations and retained-file manifest in `docs/reports/cargo-license-files-manifest.md`. It is a bounded license-family and notice-obligation triage, not a substitute for a legal review of every retained text. It does not infer that every package is linked into the final JNI binary.

The manifest covers 119 unique Android-target registry packages and 210 retained license/notice files, with no package missing a matching license/notice file. The files are archived in `docs/third-party/cargo-android-license-files.tar.gz`; per-file SHA-256 values are in the manifest.

## Less-common license families identified

| Family / package examples | Declared expression | Distribution handling identified |
|---|---|---|
| Unicode-3.0 — ICU4X packages, litemap, tinystr, writeable, yoke/zerovec families | Unicode-3.0 | Preserve the Unicode license/copyright notice with redistributed copies or substantial portions as applicable. Do not collapse this into a generic MIT/Apache notice. |
| ISC — rustls-webpki, untrusted; also an option for rustls/hyper-rustls | ISC or Apache-2.0 OR ISC OR MIT | Preserve the ISC copyright, permission and disclaimer text for components distributed under this license. |
| Zlib — lru-slab, tinyvec | MIT/Apache-2.0/Zlib alternatives | Retain the exact Zlib text and any attribution/alteration notice required by that text; keep the alternatives distinct rather than treating the expression as a single combined license. |
| BSL-1.0 — ryu | Apache-2.0 OR BSL-1.0 | Retain the Boost Software License 1.0 text and its copyright notice if this alternative is used. |
| Unlicense — memchr, same-file, walkdir | Unlicense OR MIT or slash-form equivalent | Retain both the Unlicense dedication/disclaimer and the separately supplied MIT text; do not assume every jurisdiction treats a public-domain dedication identically. |
| CDLA-Permissive-2.0 — webpki-roots | CDLA-Permissive-2.0 | Preserve the complete CDLA notice and its conditions; keep this license visible in the notices inventory rather than normalizing it to a generic permissive label. |
| BSD-3-Clause — subtle | BSD-3-Clause | Preserve copyright, conditions and disclaimer. |

These expressions are crate metadata. Where an expression offers alternatives, the manifest alone does not establish which option the project has elected or whether a given package's code is present in the final distributed binary.

## Additional embedded notices requiring explicit retention

- `ring 0.17.14` declares `Apache-2.0 AND ISC` and ships separate `LICENSE-BoringSSL`, `LICENSE-other-bits`, a Fiat notice and vendored once_cell MIT/Apache notices. Preserve the full set; the top-level expression alone is not an adequate notice bundle.
- `atomic-waker 1.1.2` includes `LICENSE-THIRD-PARTY`; retain it with the selected license texts.
- `cfg_aliases 0.2.2` includes `NOTICES.md`; retain it.
- `tracing-core 0.1.37` includes `src/spin/LICENSE`; retain it.
- `unicode-ident 1.0.27` declares `(MIT OR Apache-2.0) AND Unicode-3.0`; the Unicode notice is an additional condition, not an alternative to MIT/Apache.
- `cesu8 1.1.0` carries `COPYRIGHT-RUST.txt`; the earlier review identified adapted Rust standard-library code. Retain that attribution material.
- `jni-sys-macros 0.4.1` has supplemental MIT/Apache texts retrieved from the exact matching upstream workspace commit because the published crate archive omitted them. Keep the provenance note and both files.

## Triage outcome

1. No newly identified copyleft/source-offer license family appears in this Cargo registry inventory based on the declared expressions recorded in the manifest. This is not a conclusion about native dependencies, Cefrium, or other non-Cargo components.
2. The inventory has specific notice-retention requirements beyond the generic MIT/Apache texts, especially for ring, Unicode-3.0, CDLA-Permissive-2.0 and package-level third-party notices.
3. The existing archive/manifest collection is adequate as a retained evidence set, but it is not yet a recipient-facing consolidated notice bundle.
4. The final linked-component inventory and exact license selection remain dependent on the Stage 8 resolved/build outputs and must not be guessed from Cargo metadata alone.

## Review status and remaining work

The bounded text and notice review is now recorded in `docs/reports/cargo-license-text-review.md`. That review covers the canonical texts for the identified less-common license families, targeted exact-version mirrors for selected package bundles, and every package-specific notice surfaced by the manifest-driven pass. The 210 retained files are individually hash-recorded in the manifest and archive-verified; selected embedded COPYRIGHT/LICENSE texts and their exact hashes are reproduced in `docs/reports/cargo-license-archive-verification.md`.

- [x] Complete the bounded uncommon-license-family and manifest-identified package-notice review; preserve per-file hashes and the documented retention requirements.
- [ ] Do not describe this as a line-by-line legal review of all 210 retained files; any broader legal review remains separate.
- [ ] Reconcile the Cargo package set with the actual final Android native link/build graph during Stage 8.
- [ ] Generate and inspect a recipient-facing consolidated notice bundle after dependency/build inputs are frozen and before any public distribution.

No legal clearance is claimed. No Gradle/Rust/Android build or tests were run for this checkpoint.
