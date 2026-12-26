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

The exact retained 0.24.0 SPDX file was re-read from the repository during this follow-up: it still contains one package record, zero file records, and one relationship with an undefined Chromium package reference; `documentDescribes` also points to that undefined ID. Its package comment explicitly omits the bundled third-party component records. The official Codeberg release download host was not accessible through the available retrieval path, so no replacement artifact or changed signature was independently obtained. Keep the signed original unchanged and leave the corrected-upstream-SPDX distribution gate open.

Current official references:
- Cefrium component inventory: https://cefrium.com/components/
- Cefrium release verification and SBOM description: https://cefrium.com/verify/
- Cefrium 0.24.0 release notes: https://cefrium.com/releases/
