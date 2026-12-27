# Manual text review — Gradle runtime embedded notices

Date: 2026-12-27  
Scope: the 21 unique, non-empty text payloads extracted from 134 resolved non-Cefrium JAR/AAR runtime artifacts (36 archive entries; 21 SHA-256-distinct payloads). Source inventory: `docs/reports/gradle-runtime-artifact-notices.md`. This is a text-level license/notice review, not a legal opinion or a determination that every named work is linked into Arcane.

## Result

- All 21 unique payloads were retrieved and text-inspected.
- The ordinary AndroidX / Guava / Dagger / Kotlin notices include Apache-2.0 and MIT terms, plus BSD-style and other third-party notices in aggregated Google files.
- The Google `third_party_licenses.txt` payloads are broad bundled notice catalogs. Some contain license texts for named projects whose inclusion in the corresponding AAR/JAR, or in the final APK, is not established by the notice file alone.
- Several catalogs include higher-attention license texts: GPL-2.0, LGPL-2.1, EPL-1.0 and Netscape Public License 1.1 (NPL-1.1; a Mozilla Public License 1.1 variant). Their presence is a tracing flag, not proof that copyleft-covered code is linked into Arcane.
- ML Kit notice catalogs also embed the Android SDK License Agreement. This is separate from the OSS notices and from the separately reviewed Android SDK / ML Kit service terms.
- No dependency was removed or changed based on a notice string. The exact binary/object-level correlation remains open.

## Payload-to-coordinate mapping

The hash is the SHA-256 filename under `docs/third-party/runtime-notices/`. Coordinates are from the generated artifact report; repeated coordinates share byte-identical notice text.

| SHA-256 prefix | Runtime coordinate(s) | Text-level findings |
|---|---|---|
| `241481c4` | `com.google.firebase:firebase-measurement-connector:19.0.0` | AndroidX annotation-experimental / apksig and Google common notices; Apache-2.0 and MIT notice texts. |
| `4227d84c` | `com.google.android.gms:play-services-cloud-messaging:17.4.0` | Aggregated Google notice catalog; Apache-2.0, MIT, BSD-style, GPL-2.0, ICU, EPL and NPL/GPL-related license texts occur in the catalog. |
| `495d4981` | `com.google.android.gms:play-services-base:18.11.1`; `play-services-basement:18.12.0` | Aggregated Google notice catalog; Apache-2.0, MIT, BSD-style, GPL-2.0, ICU, EPL and NPL/GPL-related texts. |
| `4a79af4b` | `com.google.android.gms:play-services-gcm:17.0.0` | ICU4C/Unicode, PCRE, Protobuf Nano, RE2, darts_clone, SGI STL (GPL runtime exception), UTF-8, FlatBuffers, SafeParcelable and zlib notices. |
| `5c733d3e` | `com.google.android.datatransport:transport-runtime:5.0.0` | Apache-2.0 and Dagger notice text. |
| `709d1d1d` | `com.google.android.gms:play-services-location:21.4.0` | Aggregated Google notice catalog; Apache-2.0, MIT, BSD-style, GPL-2.0, ICU, EPL and NPL/GPL-related texts. |
| `809fa1ed` | AndroidX ConstraintLayout 2.2.1 / constraintlayout-core 1.1.1; Core 1.16.0 / core-ktx 1.16.0 / core-viewtree 1.0.0; CustomView 1.2.0; DynamicAnimation 1.1.0; Graphics Shapes 1.0.1 / graphics-shapes-android 1.0.1; MediaRouter 1.8.0-beta01; ProfileInstaller 1.4.0 | Apache-2.0 license text. |
| `80f044f8` | `play-services-flags:18.1.0`; `play-services-stats:17.0.2`; `firebase-iid-interop:17.1.0` | AndroidX lifecycle / apksig and Google common notice text; Apache-2.0 and MIT. |
| `86ed829b` | `com.google.mlkit:common:18.11.0` | Android SDK License Agreement plus a broad OSS catalog: Apache-2.0, MIT, BSD-style, GPL-2.0, LGPL-2.1, EPL-1.0, NPL-1.1/GPL-2.0, ICU and public-domain notices. |
| `9737f036` | `play-services-tasks:18.4.1` | Aggregated Google notice catalog; includes Apache-2.0, MIT, BSD-style, GPL-2.0, ICU, EPL and NPL/GPL-related texts. |
| `a1db1c75` | `play-services-auth-base:18.3.0` | Aggregated Google notice catalog; includes Apache-2.0, MIT, BSD-style, GPL-2.0, LGPL-2.1, EPL and NPL/GPL-related texts. |
| `a344fdfb` | `play-services-vision-common:19.1.3`; `play-services-vision:20.1.3` | AndroidX lifecycle / apksig and Google common notice text; Apache-2.0 and MIT. |
| `af106893` | `play-services-clearcut:17.0.0`; `play-services-phenotype:17.0.0` | ICU4C/Unicode, PCRE, Protobuf Nano, RE2, darts_clone, SGI STL exception, UTF-8, FlatBuffers, SafeParcelable and zlib notices. |
| `b2c6f7ea` | `play-services-cast:22.2.0` | Aggregated Google notice catalog; includes Apache-2.0, MIT, BSD-style, GPL-2.0, LGPL-2.1, EPL and NPL/GPL-related texts. |
| `c5946545` | `com.google.mlkit:genai-schema:1.0.0-alpha1` | Kotlin-related notice set; Apache-2.0, MIT and EPL-1.0 text. |
| `cbe3a38a` | `com.google.mlkit:genai-prompt:1.0.0-beta4` | Android SDK License Agreement plus broad OSS catalog; Apache-2.0, MIT, BSD-style, GPL-2.0, LGPL-2.1, EPL-1.0, NPL-1.1/GPL-2.0, ICU and public-domain notices. |
| `cfc7749b` | `com.google.guava:failureaccess:1.0.3` | Apache-2.0 license text. |
| `dfdb24b6` | `play-services-auth-api-phone:18.3.1` | Aggregated Google notice catalog; includes Apache-2.0, MIT, BSD-style, GPL-2.0, LGPL-2.1, EPL and NPL/GPL-related texts. |
| `e0118dda` | `play-services-iid:17.0.0` | AndroidX documentfile/print/versioned-parcelable and Google common notices; Apache-2.0 and MIT. |
| `e0a539fa` | `play-services-cast-framework:22.2.0` | Aggregated Google notice catalog; includes Apache-2.0, MIT, BSD-style, GPL-2.0, LGPL-2.1, EPL and NPL/GPL-related texts. |
| `e2ae718e` | `com.google.mlkit:genai-common:1.0.0-beta4` | Android SDK License Agreement plus broad OSS catalog; Apache-2.0, MIT, BSD-style, GPL-2.0, LGPL-2.1, EPL-1.0, NPL-1.1/GPL-2.0, ICU and public-domain notices. |

## License and notice obligations identified in the text

- **Apache-2.0:** retain applicable copyright, patent, trademark and attribution notices; include a copy of the license; mark modified files; preserve applicable NOTICE attributions. The license does not grant trademark rights.
- **MIT:** reproduce the copyright notice and permission notice in copies or substantial portions.
- **BSD-style notices:** preserve copyright notice, conditions and disclaimer; do not use contributor names for endorsement where the clause prohibits it.
- **ICU / Unicode:** retain the copyright and permission notice with copies and associated documentation as stated in the notice; observe the linked Unicode Terms of Use.
- **zlib / PCRE / RE2 / FlatBuffers / Protobuf / SafeParcelable and other permissive notices:** preserve the individual copyright and permission/disclaimer text applicable to each identified component. The catalog's own exact text is retained in the source payloads.
- **GNU GPL-2.0 / LGPL-2.1, EPL-1.0 and NPL-1.1:** the full license texts occur in some Google notice catalogs. One NPL section explicitly says Rhino used in GWT is dual-licensed under NPL-1.1 / GPL. A separate LGPL-2.1 section identifies `kotlinc/lib/trove4j.jar`. An EPL-1.0 text appears after an unqualified `Files:` marker. These entries need package/object provenance before deciding whether any corresponding copyleft obligations attach to shipped Arcane code.
- **SGI STL:** the notice expressly states the GNU libstdc++ GPL exception for use of the identified STL portion; do not misclassify this exception text as an unqualified GPL grant.
- **Android SDK License Agreement:** included verbatim in some ML Kit notice catalogs. Its presence is tracked separately; it is not an OSS license and does not, by itself, show that SDK platform binaries are bundled in the app.

## Risk and applicability findings

1. **No demonstrated GPL/LGPL/EPL/NPL code linkage.** The notices establish that the texts are distributed inside the relevant artifacts' notice resources. They do not identify every binary file/object governed by each text. Some copyleft sections have blank or generic `Files:` labels. Do not infer that the Arcane APK contains those works from the notice text alone.
2. **Do not delete notice payloads just because a named project is not an obvious direct dependency.** They are upstream-provided notice catalogs; preserve them while tracing their scope.
3. **Google SDK terms remain separately applicable questions.** The Android SDK agreement concerns SDK use and redistribution; ML Kit terms concern API use/processing. Their applicability to the final product must be checked against actual engine runtime behavior and distribution model.
4. **No notice text alone proves final APK inclusion.** The Gradle inventory is a resolved metadata graph, not a linked-object or packaged-APK inventory.
5. **Current use is personal.** No public-distribution clearance is claimed. If public distribution is later planned, finish binary/object correlation, verify the exact applicable license for every shipped component, prepare recipient-facing notices/source materials where required, and obtain legal review of unresolved Google SDK and copyleft provenance questions.

## Remaining bounded work

- Correlate the Google notice-catalog entries to exact AAR/JAR contents and dependency provenance, focusing first on the blank `Files:` GPL/LGPL/EPL/NPL sections.
- Inspect the final merged APK's packaged notice resources and native objects after Stage 8 build authorization.
- Reconcile the result with Cefrium's signed NOTICE and defective/incomplete SPDX artifact; do not synthesize a replacement upstream SBOM.
- Keep Google/ML Kit runtime initialization and metrics validation open until runtime evidence exists.

## Evidence

- Generated coordinate/hash manifest: `docs/reports/gradle-runtime-artifact-notices.md`.
- Original 36 extracted files: `docs/third-party/android-runtime-notice-files.tar.gz`.
- Unique text corpus: `docs/third-party/runtime-notices/<sha256>.txt`.
- Google SDK and ML Kit terms review: `docs/reports/google-sdk-terms-review.md`.
- Native linkage evidence and limits: `docs/reports/native-component-evidence.md`.


## Targeted Google AAR provenance scan — 2026-12-27

A metadata-only workflow downloaded the exact 12 notice-bearing Google Play Services/ML Kit AARs identified by the Gradle inventory and verified each artifact SHA-256 against the inventory. It inspected each AAR's archive paths, nested `classes.jar` member paths and class-file constant bytes, then parsed `third_party_licenses.json` offsets into `third_party_licenses.txt`.

### What the catalog actually maps

- The high-attention text is indexed under two named notice records: **J2ObjC** and **Kotlin**. These are records in the vendor's license catalog, not proof that code for either project is present in the AAR.
- J2ObjC records include GPL-2.0 text. Some catalog variants also enumerate Android source paths for ICU test data, jsr166 tests, W3C DOM/SAX files and `protobuf/*`; other variants carry the GPL text without any `File(s):` mapping.
- Kotlin records include Apache/MIT material and, in some catalog variants, GPL-2.0, LGPL-2.1, EPL-1.0 and NPL/MPL-1.1 texts. The explicit paths include `kotlinc/*`, `kotlinc/lib/kotlin-compiler.jar` and `kotlinc/lib/trove4j.jar`; several additional license sections have blank `Files:` labels.
- The class/archive scan found no path or class-constant matches for J2ObjC, ICU, jsr166, W3C DOM/SAX, Kotlin compiler, Trove, Rhino/GWT, ASM or Eclipse. It did find Protobuf class constants in a small number of Google internal classes; those are consistent with the separately indexed Protocol Buffers notice and are not evidence of the copyleft items above.

### Assessment and limits

The evidence supports treating the GPL/LGPL/EPL/NPL/MPL text as broad or stale upstream notice-catalog content whose relationship to the shipped runtime code is not demonstrated by these AARs. It does **not** establish that the associated code is absent: relocation, obfuscation, native code and final APK transformations are outside this scan. The source paths inside notice records are attribution metadata, not archive member paths. Keep all upstream notice files; do not remove dependencies or notices on this evidence alone.

The scan covers 12 exact published AARs and their nested Java class archives, not Cefrium's engine, native libraries or the final APK. Final object-level linkage and merged-package reconciliation remain open for the authorized Stage 8 build/runtime pass. No build, compilation, tests or APK packaging were run.

Evidence: `docs/reports/google-notice-artifact-provenance.md`; workflow run [52038053046](https://github.com/Muttakin96/Arcane-Browser/actions/runs/52038053046).
