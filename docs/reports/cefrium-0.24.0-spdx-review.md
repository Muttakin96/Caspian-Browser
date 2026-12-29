# Cefrium 0.24.0 SPDX and NOTICE review

- SPDX version: SPDX-2.2
- SPDX package records: 1
- SPDX file records: 0
- NOTICE license sections: 327
- Defined SPDX element IDs: SPDXRef-DOCUMENT, SPDXRef-Package-chromium-engine

## SPDX reference validation

**Invalid internal references detected:**

- documentDescribes refers to undefined element ID SPDXRef-Package-Chromium.
- relationships.spdxElementId refers to undefined element ID SPDXRef-Package-Chromium.

## Inventory coverage

The single package record describes Chromium 158.0.8127.108 and sets filesAnalyzed to false. Its package comment explicitly says bundled third-party components are omitted from the SPDX document because their versions are unknown and are instead listed in the accompanying NOTICE. The NOTICE contains the license sections counted above.

## Disposition

The signed upstream files are retained unchanged. Do not treat this SPDX file as a complete third-party component inventory. Preserve and distribute the accompanying NOTICE. The undefined IDs in documentDescribes and the CONTAINS relationship must be referred to Cefrium for correction; do not silently rewrite the signed upstream SBOM.

References:
- SPDX 2.2.2 package identifiers: https://spdx.github.io/spdx-spec/v2.2.2/package-information/
- SPDX 2.2.2 relationships: https://spdx.github.io/spdx-spec/v2.2.2/relationships-between-SPDX-elements/


## Follow-up review — current Cefrium documentation (2026-12-27)

The current official Cefrium documentation now publishes a separate generated component inventory. Its “What is inside” page states that the engine builds in 310 third-party components and presents a component list; the verification page says each release's SBOM names the embedded engine and third-party components. This is useful supplementary inventory evidence, but it is not a corrected copy of the retained signed 0.24.0 SPDX artifact.

The exact retained 0.24.0 SPDX file was re-read from the repository during this follow-up: it still contains one package record, zero file records, and one relationship with an undefined Chromium package reference; documentDescribes also points to that undefined ID. Its package comment explicitly omits the bundled third-party component records. The official Codeberg release download host was not accessible through the available retrieval path, so no replacement artifact or changed signature was independently obtained. Keep the signed original unchanged and leave the corrected-upstream-SPDX distribution gate open.

Current official references:
- Cefrium component inventory: https://cefrium.com/components/
- Cefrium release verification and SBOM description: https://cefrium.com/verify/
- Cefrium 0.24.0 release notes: https://cefrium.com/releases/


## Follow-up investigation — generator behavior and previous-release comparison (2026-12-27)

### Findings

1. **The 0.24.0 file is authentic, not a damaged transfer.** Its SHA-256 is `9d24c727191d2af2b12bb14d3793901fe309a54731da204b8e22ead7722b98c8`, matching the entry in the retained signed `SHA256SUMS-0.24.0`. The detached signature on that manifest was previously verified against Cefrium's published maintainer fingerprint. This establishes byte integrity and provenance of the manifest; it does not establish SPDX correctness.

2. **The dangling ID has a plausible generation/normalization explanation.** The SBOM identifies its creator as `Tool: spdx_writer.py` and its namespace as Chromium's `tools/licenses` path. Chromium's published SPDX writer constructs package IDs from the package name, preserving case, and uses the root package ID in `documentDescribes` and generated relationships. For a root package named `Chromium`, that convention produces `SPDXRef-Package-Chromium`. Cefrium's retained package record instead declares `SPDXRef-Package-chromium-engine`, while the generated references retain the former ID. This is consistent with a package-ID rename/normalization step that failed to update references, or inconsistent root-package metadata. The exact 158-branch generator/post-processing source was not retrieved, so this is a strong hypothesis, not a confirmed root cause.

3. **The omitted component records appear intentional, not accidental truncation.** The package comment explicitly says third-party components are excluded because their versions are unknown and versionless entries are believed to cause scanner findings; the NOTICE carries their license texts. Cefrium's current component page separately lists 310 engine components by name. However, SPDX 2.2.2 makes PackageVersion optional (0..1), so unknown versions do not, by themselves, prevent recording package names as package entries. The stated scanner rationale is therefore a design choice, not a technical requirement of SPDX. The omission also conflicts with Cefrium's public verification/components documentation, which says the SBOM names the embedded engine and every third-party component.

4. **The defect is machine-readable and material.** SPDX package IDs are the identifiers used by other elements, and relationships must refer to defined elements. A JSON parser accepting the file does not validate these cross-references. The file is syntactically valid JSON but semantically inconsistent as an SPDX document.

### 0.23.0 comparison status

Cefrium's official release page confirms 0.23.0 was published with Chromium 158.0.8127.18, before 0.24.0's Chromium 158.0.8127.108. Its verification page documents the signed `SHA256SUMS-0.23.0` and names the corresponding SBOM asset. The actual 0.23.0 Codeberg release assets could not be retrieved through the available network path during this investigation (Codeberg release endpoints were blocked/unavailable). Therefore, **we have not verified whether 0.23.0 has the same SPDX defect**. Do not infer that it is clean or downgrade to it on this evidence.

### Assessment and action

- Keep Caspian pinned to Cefrium 0.24.0. The release page says it is current and that Chromium security fixes are delivered in the next release rather than backported; 0.23.0 carries the older Chromium patch revision.
- Ask Cefrium for either a corrected 0.24.0 SBOM with a new signed checksum manifest/signature, or a patch release (for example 0.24.1) whose signed SBOM passes structural validation. Do not replace the retained original or silently patch its JSON.
- Request clarification on the contradiction between the SBOM's explicit component omission and the website's claim that the SBOM covers every engine component.
- Keep the 310-name inventory and NOTICE as supplementary evidence, not as a substitute for a complete machine-readable component inventory.
- Caspian's provisional SPDX 2.3 dependency-inventory SBOM has been generated and passed SPDX Tools validation. It records the Chromium engine root plus Gradle/Cargo metadata; it does not invent package records for Cefrium's 310 omitted internal components or claim exact native object linkage. It is not a final built-APK SBOM and must not be represented as Cefrium's corrected SBOM.
- No dependency version, engine, or source files were changed. No build, Rust compilation, Android build or tests were run.

### Sources checked

- Cefrium releases and version policy: https://www.cefrium.com/releases/
- Cefrium release signature/SBOM verification procedure: https://cefrium.com/verify/
- Cefrium published engine component inventory: https://cefrium.com/components/
- Cefrium public beta/pre-1.0 status: https://www.cefrium.com/about/
- Chromium SPDX writer implementation (case-preserving ID generation and root references): https://chromium.googlesource.com/chromium/src/+/refs/tags/142.0.7444.176/tools/licenses/spdx_writer.py
- SPDX 2.2.2 package version is optional: https://spdx.github.io/spdx-spec/v2.2.2/package-information/
- SPDX 2.2.2 relationships: https://spdx.github.io/spdx-spec/v2.2.2/relationships-between-SPDX-elements/


## Project decision — development is not blocked by the upstream SBOM (2026-12-27)

The Cefrium 0.24.0 SBOM defect is retained as an upstream supply-chain documentation risk, **not a development-entry blocker**. Caspian remains pinned to Cefrium 0.24.0; no engine migration or dependency change is authorized by this finding.

Work on Caspian's features, source, and documentation may continue. The corrected Cefrium SBOM is not required to complete implementation stages. During Stage 8, Caspian must independently generate and validate its own SBOM from the resolved Gradle dependency graph and evidence of actual native linked components. That independent inventory must not be presented as a correction to Cefrium's upstream SBOM. Any components that cannot be identified or reconciled must remain explicitly classified as unknown or requiring vendor confirmation; the project must not claim complete supply-chain coverage while material gaps remain.

The signed upstream SBOM, NOTICE, checksum manifest, and signature remain preserved unchanged. The 310-component inventory and NOTICE remain supplementary evidence. The request for vendor clarification is useful but non-blocking.

### Vendor inquiry sent

On 2026-12-27, the previously reviewed Gmail draft was sent to `cefrium@proton.me` with subject `Cefrium 0.24.0 — request for corrected signed SPDX SBOM`. It asks whether the current SBOM is intentionally incomplete or defective, requests a corrected complete SPDX artifact with updated checksum/signature if available, and asks how the separate 310-component inventory should be associated with the signed release. No legal conclusion, distribution commitment, or dependency change was made.


## Current release/component inventory cross-check — 2026-12-27

Cefrium's current release page identifies 0.24.0 as the current release and Chromium 158.0.8127.108 as its engine version. Its current component page describes the 0.24.0 SDK composition as 56 direct Maven libraries (14 in core and 42 in GMS), with 140 transitive Gradle-resolved libraries in a Cefrium-only sample app. It separately states that the engine contains 310 third-party components. The published component-name list occupies 310 bullet entries on the page (lines 220–529); the page says the tables are generated from the release itself.

The retained signed 0.24.0 NOTICE contains 327 license sections. These counts are different inventory units: a component may have more than one license/notice section, and the page's component names are not a one-to-one key into the NOTICE. No unsupported one-to-one mapping is inferred. The official page is supplementary name/version evidence; the signed NOTICE remains the actual vendor notice artifact.

The current Cefrium-only Gradle baseline of 140 coordinates is not expected to equal Caspian's 145-coordinate graph: Caspian adds its own direct AndroidX and libtorrent4j dependencies and excludes the five unselected Play Core/Digital Credentials coordinates. The current Caspian graph is separately recorded and resolved.

The provisional Caspian SPDX inventory now records the vendor-declared Chromium engine package (158.0.8127.108) as a distinct package record, with a comment pointing to the defective signed vendor SBOM. It does not fabricate records for the 310 internal components omitted by that SBOM. Those remain a documented vendor-inventory gap, supported by the signed NOTICE and current official component page.

Sources:
- Cefrium 0.24.0 release page: https://cefrium.com/releases/
- Cefrium component inventory: https://cefrium.com/components/
- Retained signed SPDX and NOTICE: `docs/third-party/cefrium/0.24.0/`


**Vendor response status (2026-12-27):** A live Gmail search for a reply from `cefrium@proton.me` after the sent inquiry returned no matching message. The request remains pending; do not resend it unless the user asks.
