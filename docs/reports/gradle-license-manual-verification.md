# Gradle runtime dependency manual license verification

This file contains human-reviewed evidence separate from the generated POM inventory. The generated file `gradle-runtime-license-inventory.md` is owned by the workflow and must not be manually edited.

## Manual verification of the five POMs without license declarations

The POM extraction's five "No declaration found" entries were checked against exact-version upstream source or artifact metadata. The absence of a POM license element is a metadata omission, not an absence of license terms.

| Coordinate | Verified license | Evidence |
|---|---|---|
| `com.google.auto.service:auto-service-annotations:1.1.1` | Apache-2.0 | Exact upstream tag `auto-service-1.1.1` includes the Apache-2.0 LICENSE: https://raw.githubusercontent.com/google/auto/auto-service-1.1.1/LICENSE |
| `com.google.guava:failureaccess:1.0.3` | Apache-2.0 | Maven Central/Sonatype identifies the artifact as Guava's separated internal future-access classes and its license as Apache-2.0: https://central.sonatype.com/artifact/com.google.guava/failureaccess |
| `com.google.guava:guava:33.7.2-jre` | Apache-2.0 | Exact upstream Guava tag `v33.7.2` includes Apache-2.0 LICENSE: https://raw.githubusercontent.com/google/guava/v33.7.2/LICENSE |
| `com.google.guava:listenablefuture:9999.0-empty-to-avoid-conflict-with-guava` | Apache-2.0 | Artifact metadata identifies Apache-2.0 and describes this exact version as the empty conflict-avoidance artifact: https://mvnrepository.com/artifact/com.google.guava/listenablefuture/9999.0-empty-to-avoid-conflict-with-guava |
| `com.google.protobuf:protobuf-javalite:4.37.0-RC1` | BSD-3-Clause | Exact-version Maven Central/Sonatype artifact page identifies BSD-3-Clause: https://central.sonatype.com/artifact/com.google.protobuf/protobuf-javalite |

**Reconciliation result:** all five POM omissions now have a supported license identification. Preserve the corresponding canonical license texts and notices in the final third-party notice bundle. This closes the POM-omission subtask only; it does not replace checking the actual resolved JAR contents, generated/bundled code notices, or the final APK contents.

## License-declaration categories across the 145 resolved coordinates

The refreshed POM table contains 140 license declarations. Normalizing equivalent Apache-2.0 spellings yields the following broad classification:

- 105 Apache-2.0 declarations (including equivalent vendor spellings).
- 20 entries name the Android Software Development Kit License.
- 3 entries name ML Kit Terms of Service.
- 6 Cefrium artifacts declare LGPL-3.0-or-later.
- 4 libtorrent4j artifacts declare MIT.
- 1 entry declares BSD-3-Clause.
- 1 entry declares CC0-1.0.
- 5 POMs had no declaration; all five now have exact-version upstream/artifact license evidence documented above (four Apache-2.0, one BSD-3-Clause).

These are POM metadata categories, not a finding that all 20 Android SDK License or 3 ML Kit service-terms entries impose identical obligations on Arcane. The four Play Core terms entries were removed with the excluded Play Core artifacts. The exact artifact terms, the app's use of the corresponding APIs, and any applicable redistributable-code provisions must be assessed separately. The Google terms review is recorded in the dependency inventory report.


The refreshed 145-coordinate graph excludes the four Play Core artifacts and Digital Credentials. Its current POM category counts are 105 Apache-2.0, 20 Android SDK License, 3 ML Kit Terms, 6 LGPL-3.0-or-later, 4 MIT, 1 BSD-3-Clause, and 1 CC0 declaration (140 total), plus five manually verified POM omissions (four Apache-2.0 and one BSD-3-Clause). The Play Core terms category from the superseded 150-coordinate graph no longer applies to the selected graph.
