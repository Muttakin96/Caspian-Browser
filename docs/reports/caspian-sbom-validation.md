# Caspian Browser provisional SPDX inventory validation

- Generated: 2026-12-29T07:26:52Z
- SPDX version: 2.3
- Source inventory digest: ebb3aa6e26f48f37c077d1326a1f385161ec2d36190b6f4c71def126cfdc9611
- Gradle release/debug runtime coordinates: 145
- Cargo Android-target registry package union: 119
- Total SPDX package records including Caspian root and Chromium engine: 266
- SPDX relationships: 265
- Duplicate SPDX IDs: 0
- Dangling SPDX relationships: 0
- Cefrium Chromium engine package present: 158.0.8127.108
- Selected GMS integrations present: 5/5
- Excluded Play Core and Digital Credentials packages present: no

## Evidence boundary

This is a provisional dependency-inventory SBOM, not a final SBOM for a built APK. It omits Gradle plugin/buildscript dependencies and Android SDK/NDK toolchain packages. Gradle entries come from release/debug runtime graphs. Cargo entries come from the Android-target-filtered registry package union and may include build/procedural-macro dependencies. licenseConcluded is NOASSERTION for every package; POM/manifest declarations are recorded as metadata only.

Cefrium 0.24.0 lists 310 internal third-party components, but the retained signed vendor SPDX omits those package records; this inventory records only the Chromium engine root.

Native static components evidenced by published libtorrent4j ABI ELF symbols, source-path strings and the pinned upstream build recipe are documented separately. They are not represented as independently confirmed linked packages because exact object-level correlation and final Caspian APK contents have not been verified.

No Android/Rust compilation, APK packaging or application tests were run.
- External SPDX validation: spdx-tools 0.8.3 — passed.
