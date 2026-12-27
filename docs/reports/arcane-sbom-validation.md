# Arcane Browser provisional SPDX inventory validation

- Generated: 2026-12-27T00:32:54Z
- SPDX version: 2.3
- Source inventory digest: a86c85700cbce82774c6d0a890274153061c3f9e6bb4b7312312557f0ba29ec1
- Gradle release/debug runtime coordinates: 145
- Cargo Android-target registry package union: 119
- Total SPDX package records including Arcane root: 265
- SPDX relationships: 264
- Duplicate SPDX IDs: 0
- Dangling SPDX relationships: 0
- Selected GMS integrations present: 5/5
- Excluded Play Core and Digital Credentials packages present: no

## Evidence boundary

This is a provisional dependency-inventory SBOM, not a final SBOM for a built APK. Gradle entries come from release/debug runtime graphs. Cargo entries come from the Android-target-filtered registry package union and may include build/procedural-macro dependencies. licenseConcluded is NOASSERTION for every package; POM/manifest declarations are recorded as metadata only.

Native static components evidenced by published libtorrent4j ABI ELF symbols, source-path strings and the pinned upstream build recipe are documented separately. They are not represented as independently confirmed linked packages because exact object-level correlation and final Arcane APK contents have not been verified.

No Android/Rust compilation, APK packaging or application tests were run.
- External SPDX validation: spdx-tools 0.8.3 — passed.
