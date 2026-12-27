# Google notice-catalog artifact provenance scan

Date: 2026-12-27

Metadata-only scan of exact JAR/AAR artifacts in the resolved runtime inventory. It inspects archive member names, nested JAR member names and class-file constant bytes for names associated with ambiguous notice entries. String matches are leads, not proof of licensing scope; absence of a string is not proof that code is absent (relocation, obfuscation and native code are not resolved).

- High-attention notice-bearing coordinates selected: 12
- No build, compilation, tests, APK packaging or code execution performed.

## com.google.android.gms:play-services-auth-api-phone:18.3.1

- Artifact SHA-256: 0a30a72786b37b64487af94614bbaefdfe8af44971cdbe5410b6f66f1f74fcb8 (matches inventory)
- Notice payload SHA-256: dfdb24b6d4fb476e69e8939c5d09af96a334876d3a2b3ff259ec3c36add2c9e4
- Notice markers: Apache-2.0; MIT; BSD-3-Clause; GPL-2.0
- Top-level archive entries: 6
- Nested JARs inspected: 1
- Notice/license paths: third_party_licenses.json, third_party_licenses.txt
- Candidate path/class-string matches: 0
- third_party_licenses.json structure:
  - third_party_licenses.json: object, 23 entries; sample=[('Animal Sniffer', {'length': 1096, 'start': 19}), ('Checker Framework Annotations', {'length': 1892, 'start': 1149}), ('Dagger', {'length': 11358, 'start': 3052}), ('Error Prone', {'length': 11357, 'start': 14426}), ('Guava JDK5', {'length': 11358, 'start': 25798}), ('Guava JDK7', {'length': 11362, 'start': 37171}), ('J2ObjC', {'length': 81066, 'start': 48544}), ('JSR 250', {'length': 11358, 'start': 129622}), ('JSR 305', {'length': 1602, 'start': 140992}), ('JSR 330', {'length': 11365, 'start': 142606}), ('JSpecify', {'length': 11358, 'start': 153984}), ('Jakarta Inject', {'length': 11357, 'start': 165361}), ('JsInterop Annotations', {'length': 11307, 'start': 176744}), ('Kotlin', {'length': 28564, 'start': 188062}), ('Kotlin coroutines', {'length': 11357, 'start': 216648}), ('Protocol Buffers', {'length': 1732, 'start': 228026}), ('Protocol Buffers for Java', {'length': 1732, 'start': 229788}), ('SafeParcelable library', {'length': 11358, 'start': 231547}), ('apksig', {'length': 10695, 'start': 242916}), ('gsfclient', {'length': 11358, 'start': 253625})]
- High-attention license text mapped by third_party_licenses.json:
  - J2ObjC: GPL-2.0; byte range start=48544, length=81066; Files label contexts=[]
  - Kotlin: EPL-1.0; byte range start=188062, length=28564; Files label contexts=[(1, '', 'Files: kotlinc/*', ''), (207, '', 'Files: kotlinc/lib/kotlin-compiler.jar', ''), (233, '', 'Files:', ''), (266, '', 'Files:', ''), (294, '', 'Files:', ''), (515, '', 'Files:', '')]
- Nested JAR inventory:
  - classes.jar (61 entries)
- No candidate name/class-string matches found.

## com.google.android.gms:play-services-auth-base:18.3.0

- Artifact SHA-256: a435a7aae89b1977b2441d5bd24b70bf3a002d297b5796163a07c5cfc4f0958e (matches inventory)
- Notice payload SHA-256: a1db1c757b24dc7f278100b387a3d09ce661530dc6ae5469dcdff43bc6c96d0f
- Notice markers: Apache-2.0; MIT; BSD-3-Clause; GPL-2.0
- Top-level archive entries: 7
- Nested JARs inspected: 1
- Notice/license paths: third_party_licenses.json, third_party_licenses.txt
- Candidate path/class-string matches: 5
- third_party_licenses.json structure:
  - third_party_licenses.json: object, 27 entries; sample=[('Animal Sniffer', {'length': 1096, 'start': 19}), ('Checker Framework Annotations', {'length': 1892, 'start': 1149}), ('Dagger', {'length': 11358, 'start': 3052}), ('Error Prone', {'length': 11357, 'start': 14426}), ('Google Auto', {'length': 11358, 'start': 25799}), ('Guava JDK5', {'length': 11358, 'start': 37172}), ('Guava JDK7', {'length': 11362, 'start': 48545}), ('HighwayHash', {'length': 11359, 'start': 59923}), ('J2ObjC', {'length': 81008, 'start': 71293}), ('JSR 250', {'length': 11358, 'start': 152313}), ('JSR 305', {'length': 1602, 'start': 163683}), ('JSR 330', {'length': 11365, 'start': 165297}), ('JSpecify', {'length': 11358, 'start': 176675}), ('Jakarta Inject', {'length': 11357, 'start': 188052}), ('JsInterop Annotations', {'length': 11307, 'start': 199435}), ('Kotlin', {'length': 112095, 'start': 210753}), ('Kotlin coroutines', {'length': 11357, 'start': 322870}), ('Protocol Buffers for Go v2', {'length': 1479, 'start': 334258}), ('Protocol Buffers for Java', {'length': 1732, 'start': 335767}), ('SafeParcelable library', {'length': 11358, 'start': 337526})]
- High-attention license text mapped by third_party_licenses.json:
  - J2ObjC: GPL-2.0; byte range start=71293, length=81008; Files label contexts=[]
  - Kotlin: GPL-2.0, LGPL-2.1, EPL-1.0, NPL-1.1, MPL-1.1; byte range start=210753, length=112095; Files label contexts=[(1, '', 'Files: kotlinc/*', ''), (207, '', 'Files: kotlinc/lib/trove4j.jar', ''), (725, '', 'Files:', ''), (1700, '', 'Files:', ''), (1721, '', 'Files: kotlinc/lib/kotlin-compiler.jar', ''), (1747, '', 'Files:', ''), (1780, '', 'Files:', ''), (1808, '', 'Files:', ''), (2029, '', 'Files:', '')]
- Nested JAR inventory:
  - classes.jar (904 entries)
- Candidate matches:
  - nested path: classes.jar!/META-INF/third_party.kotlin.protobuf.src.commonMain.kotlin.com.google.protobuf.kotlin_only_for_use_in_proto_generated_code_its_generator_and_tests.kotlin_module
  - nested path: classes.jar!/META-INF/third_party.kotlin.protobuf.src.commonMain.kotlin.com.google.protobuf.kotlin_shared_runtime.kotlin_module
  - class constant protobuf: classes.jar!/com/google/android/gms/internal/auth/zzaae.class
  - class constant protobuf: classes.jar!/com/google/android/gms/internal/auth/zzaar.class
  - class constant protobuf: classes.jar!/com/google/android/gms/internal/auth/zzadk.class

## com.google.android.gms:play-services-base:18.11.1

- Artifact SHA-256: 07f3a7cc24ecaed8b59b5f9ee909a7d7ced547984554ef31e84ac6efeb26b3ad (matches inventory)
- Notice payload SHA-256: 495d49812bed7beaa237193d7d5859a57a4986b3044f259bc3e24a7fdbd45602
- Notice markers: Apache-2.0; MIT; BSD-3-Clause; GPL-2.0
- Top-level archive entries: 131
- Nested JARs inspected: 1
- Notice/license paths: third_party_licenses.json, third_party_licenses.txt
- Candidate path/class-string matches: 0
- third_party_licenses.json structure:
  - third_party_licenses.json: object, 22 entries; sample=[('Animal Sniffer', {'length': 1096, 'start': 19}), ('Checker Framework Annotations', {'length': 1892, 'start': 1149}), ('Dagger', {'length': 11358, 'start': 3052}), ('Error Prone', {'length': 11357, 'start': 14426}), ('Guava JDK5', {'length': 11358, 'start': 25798}), ('Guava JDK7', {'length': 11362, 'start': 37171}), ('J2ObjC', {'length': 114258, 'start': 48544}), ('JSR 250', {'length': 11358, 'start': 162814}), ('JSR 305', {'length': 1602, 'start': 174184}), ('JSR 330', {'length': 11365, 'start': 175798}), ('JSpecify', {'length': 11358, 'start': 187176}), ('Jakarta Inject', {'length': 11357, 'start': 198553}), ('JsInterop Annotations', {'length': 11307, 'start': 209936}), ('Kotlin', {'length': 28564, 'start': 221254}), ('Kotlin coroutines', {'length': 11357, 'start': 249840}), ('Protocol Buffers for Java', {'length': 1732, 'start': 261227}), ('SafeParcelable library', {'length': 11358, 'start': 262986}), ('apksig', {'length': 10695, 'start': 274355}), ('gsfclient', {'length': 11358, 'start': 285064}), ('java_annotations', {'length': 9116, 'start': 296443})]
- High-attention license text mapped by third_party_licenses.json:
  - J2ObjC: GPL-2.0; byte range start=48544, length=114258; Files label contexts=[(1453, '', 'File: jre_emul/android/platform/external/icu/android_icu4j/src/main/tests/android/icu/dev/test/stringprep/PunycodeReference.java', ''), (1474, '', 'File: jre_emul/android/platform/libcore/jsr166-tests/src/test/java/jsr166/AbstractExecutorServiceTest.java', ''), (1484, '', 'File: jre_emul/android/platform/libcore/luni/src/main/java/org/w3c/dom/Attr.java', ''), (1530, '', 'File: jre_emul/android/platform/libcore/luni/src/main/java/org/xml/sax/AttributeList.java', ''), (1568, '', 'Files: protobuf/*', ''), (1835, '', 'Files: jre_emul/android/platform/external/icu/android_icu4j/src/main/tests/android/icu/dev/data/CollationTest_NON_IGNORABLE_SHORT.txt', '')]
  - Kotlin: EPL-1.0; byte range start=221254, length=28564; Files label contexts=[(1, '', 'Files: kotlinc/*', ''), (207, '', 'Files: kotlinc/lib/kotlin-compiler.jar', ''), (233, '', 'Files:', ''), (266, '', 'Files:', ''), (294, '', 'Files:', ''), (515, '', 'Files:', '')]
- Nested JAR inventory:
  - classes.jar (449 entries)
- No candidate name/class-string matches found.

## com.google.android.gms:play-services-basement:18.12.0

- Artifact SHA-256: 30e9df7012c15ef31a4b288b3d77eb4550b195a0581675cad121b0b4bbc47b76 (matches inventory)
- Notice payload SHA-256: 495d49812bed7beaa237193d7d5859a57a4986b3044f259bc3e24a7fdbd45602
- Notice markers: Apache-2.0; MIT; BSD-3-Clause; GPL-2.0
- Top-level archive entries: 88
- Nested JARs inspected: 1
- Notice/license paths: third_party_licenses.json, third_party_licenses.txt
- Candidate path/class-string matches: 0
- third_party_licenses.json structure:
  - third_party_licenses.json: object, 22 entries; sample=[('Animal Sniffer', {'length': 1096, 'start': 19}), ('Checker Framework Annotations', {'length': 1892, 'start': 1149}), ('Dagger', {'length': 11358, 'start': 3052}), ('Error Prone', {'length': 11357, 'start': 14426}), ('Guava JDK5', {'length': 11358, 'start': 25798}), ('Guava JDK7', {'length': 11362, 'start': 37171}), ('J2ObjC', {'length': 114258, 'start': 48544}), ('JSR 250', {'length': 11358, 'start': 162814}), ('JSR 305', {'length': 1602, 'start': 174184}), ('JSR 330', {'length': 11365, 'start': 175798}), ('JSpecify', {'length': 11358, 'start': 187176}), ('Jakarta Inject', {'length': 11357, 'start': 198553}), ('JsInterop Annotations', {'length': 11307, 'start': 209936}), ('Kotlin', {'length': 28564, 'start': 221254}), ('Kotlin coroutines', {'length': 11357, 'start': 249840}), ('Protocol Buffers for Java', {'length': 1732, 'start': 261227}), ('SafeParcelable library', {'length': 11358, 'start': 262986}), ('apksig', {'length': 10695, 'start': 274355}), ('gsfclient', {'length': 11358, 'start': 285064}), ('java_annotations', {'length': 9116, 'start': 296443})]
- High-attention license text mapped by third_party_licenses.json:
  - J2ObjC: GPL-2.0; byte range start=48544, length=114258; Files label contexts=[(1453, '', 'File: jre_emul/android/platform/external/icu/android_icu4j/src/main/tests/android/icu/dev/test/stringprep/PunycodeReference.java', ''), (1474, '', 'File: jre_emul/android/platform/libcore/jsr166-tests/src/test/java/jsr166/AbstractExecutorServiceTest.java', ''), (1484, '', 'File: jre_emul/android/platform/libcore/luni/src/main/java/org/w3c/dom/Attr.java', ''), (1530, '', 'File: jre_emul/android/platform/libcore/luni/src/main/java/org/xml/sax/AttributeList.java', ''), (1568, '', 'Files: protobuf/*', ''), (1835, '', 'Files: jre_emul/android/platform/external/icu/android_icu4j/src/main/tests/android/icu/dev/data/CollationTest_NON_IGNORABLE_SHORT.txt', '')]
  - Kotlin: EPL-1.0; byte range start=221254, length=28564; Files label contexts=[(1, '', 'Files: kotlinc/*', ''), (207, '', 'Files: kotlinc/lib/kotlin-compiler.jar', ''), (233, '', 'Files:', ''), (266, '', 'Files:', ''), (294, '', 'Files:', ''), (515, '', 'Files:', '')]
- Nested JAR inventory:
  - classes.jar (377 entries)
- No candidate name/class-string matches found.

## com.google.android.gms:play-services-cast-framework:22.2.0

- Artifact SHA-256: 2edf43be734420442266ae74064351c9b8cc947db2ea666ff37ca3d28a1502d0 (matches inventory)
- Notice payload SHA-256: e0a539faeef461d938fc966a9b40673517b8f96646acf9a4bc3e03d000d6fa19
- Notice markers: Apache-2.0; MIT; BSD-3-Clause; GPL-2.0
- Top-level archive entries: 373
- Nested JARs inspected: 1
- Notice/license paths: third_party_licenses.json, third_party_licenses.txt
- Candidate path/class-string matches: 2
- third_party_licenses.json structure:
  - third_party_licenses.json: object, 30 entries; sample=[('Animal Sniffer', {'length': 1096, 'start': 19}), ('Checker Framework Annotations', {'length': 1892, 'start': 1149}), ('Dagger', {'length': 11358, 'start': 3052}), ('Error Prone', {'length': 11357, 'start': 14426}), ('Firebase', {'length': 11357, 'start': 25796}), ('Google Auto', {'length': 11358, 'start': 37169}), ('Guava JDK5', {'length': 11358, 'start': 48542}), ('Guava JDK7', {'length': 11362, 'start': 59915}), ('HighwayHash', {'length': 11359, 'start': 71293}), ('J2ObjC', {'length': 81008, 'start': 82663}), ('JSR 250', {'length': 11358, 'start': 163683}), ('JSR 305', {'length': 1602, 'start': 175053}), ('JSR 330', {'length': 11365, 'start': 176667}), ('JSpecify', {'length': 11358, 'start': 188045}), ('Jakarta Inject', {'length': 11357, 'start': 199422}), ('JsInterop Annotations', {'length': 11307, 'start': 210805}), ('Kotlin', {'length': 112095, 'start': 222123}), ('Kotlin coroutines', {'length': 11357, 'start': 334240}), ('Protocol Buffers', {'length': 3028, 'start': 345618}), ('Protocol Buffers for Go v2', {'length': 1479, 'start': 348677})]
- High-attention license text mapped by third_party_licenses.json:
  - J2ObjC: GPL-2.0; byte range start=82663, length=81008; Files label contexts=[]
  - Kotlin: GPL-2.0, LGPL-2.1, EPL-1.0, NPL-1.1, MPL-1.1; byte range start=222123, length=112095; Files label contexts=[(1, '', 'Files: kotlinc/*', ''), (207, '', 'Files: kotlinc/lib/trove4j.jar', ''), (725, '', 'Files:', ''), (1700, '', 'Files:', ''), (1721, '', 'Files: kotlinc/lib/kotlin-compiler.jar', ''), (1747, '', 'Files:', ''), (1780, '', 'Files:', ''), (1808, '', 'Files:', ''), (2029, '', 'Files:', '')]
- Nested JAR inventory:
  - classes.jar (480 entries)
- Candidate matches:
  - nested path: classes.jar!/META-INF/third_party.kotlin.protobuf.src.commonMain.kotlin.com.google.protobuf.kotlin_only_for_use_in_proto_generated_code_its_generator_and_tests.kotlin_module
  - nested path: classes.jar!/META-INF/third_party.kotlin.protobuf.src.commonMain.kotlin.com.google.protobuf.kotlin_shared_runtime.kotlin_module

## com.google.android.gms:play-services-cast:22.2.0

- Artifact SHA-256: cd4b488d65b78fa60daa333f690e8f6aa88c444f17f418ed0f487e5a5380e64d (matches inventory)
- Notice payload SHA-256: b2c6f7ea83ae7d27fce2051ecdae888461e585bd7bd4c96872306a54f20e0081
- Notice markers: Apache-2.0; MIT; BSD-3-Clause; GPL-2.0
- Top-level archive entries: 105
- Nested JARs inspected: 1
- Notice/license paths: third_party_licenses.json, third_party_licenses.txt
- Candidate path/class-string matches: 2
- third_party_licenses.json structure:
  - third_party_licenses.json: object, 21 entries; sample=[('Animal Sniffer', {'length': 1096, 'start': 19}), ('Checker Framework Annotations', {'length': 1892, 'start': 1149}), ('Error Prone', {'length': 11357, 'start': 3057}), ('Firebase', {'length': 11357, 'start': 14427}), ('Google Auto', {'length': 11358, 'start': 25800}), ('Guava JDK5', {'length': 11358, 'start': 37173}), ('Guava JDK7', {'length': 11362, 'start': 48546}), ('J2ObjC', {'length': 81008, 'start': 59919}), ('JSR 250', {'length': 11358, 'start': 140939}), ('JSR 305', {'length': 1602, 'start': 152309}), ('JSpecify', {'length': 11358, 'start': 153924}), ('JsInterop Annotations', {'length': 11307, 'start': 165308}), ('Kotlin', {'length': 112095, 'start': 176626}), ('Kotlin coroutines', {'length': 11357, 'start': 288743}), ('SafeParcelable library', {'length': 11358, 'start': 300127}), ('apksig', {'length': 10695, 'start': 311496}), ('cast', {'length': 1536, 'start': 322200}), ('gsfclient', {'length': 11358, 'start': 323750}), ('java_annotations', {'length': 9116, 'start': 335129}), ('kotlinx_atomicfu', {'length': 11356, 'start': 344266})]
- High-attention license text mapped by third_party_licenses.json:
  - J2ObjC: GPL-2.0; byte range start=59919, length=81008; Files label contexts=[]
  - Kotlin: GPL-2.0, LGPL-2.1, EPL-1.0, NPL-1.1, MPL-1.1; byte range start=176626, length=112095; Files label contexts=[(1, '', 'Files: kotlinc/*', ''), (207, '', 'Files: kotlinc/lib/trove4j.jar', ''), (725, '', 'Files:', ''), (1700, '', 'Files:', ''), (1721, '', 'Files: kotlinc/lib/kotlin-compiler.jar', ''), (1747, '', 'Files:', ''), (1780, '', 'Files:', ''), (1808, '', 'Files:', ''), (2029, '', 'Files:', '')]
- Nested JAR inventory:
  - classes.jar (760 entries)
- Candidate matches:
  - class constant protobuf: classes.jar!/com/google/android/gms/internal/cast/zzaak.class
  - class constant protobuf: classes.jar!/com/google/android/gms/internal/cast/zzxp.class

## com.google.android.gms:play-services-cloud-messaging:17.4.0

- Artifact SHA-256: c525314ab50fb6bb915da1dab99ea71b45fdb2aeb5ea6b857e7b9562ebbb8c85 (matches inventory)
- Notice payload SHA-256: 4227d84c6fed41e076123d862062bc181db64c83f69a3de1f9cb8e3a672eb832
- Notice markers: Apache-2.0; MIT; BSD-3-Clause; GPL-2.0
- Top-level archive entries: 5
- Nested JARs inspected: 1
- Notice/license paths: third_party_licenses.json, third_party_licenses.txt
- Candidate path/class-string matches: 0
- third_party_licenses.json structure:
  - third_party_licenses.json: object, 22 entries; sample=[('Animal Sniffer', {'length': 1096, 'start': 19}), ('Checker Framework Annotations', {'length': 1892, 'start': 1149}), ('Dagger', {'length': 11358, 'start': 3052}), ('Error Prone', {'length': 11357, 'start': 14426}), ('Guava JDK5', {'length': 11358, 'start': 25798}), ('Guava JDK7', {'length': 11362, 'start': 37171}), ('J2ObjC', {'length': 81008, 'start': 48544}), ('JSR 250', {'length': 11358, 'start': 129564}), ('JSR 305', {'length': 1602, 'start': 140934}), ('JSR 330', {'length': 11365, 'start': 142548}), ('JSpecify', {'length': 11358, 'start': 153926}), ('Jakarta Inject', {'length': 11357, 'start': 165303}), ('JsInterop Annotations', {'length': 11307, 'start': 176686}), ('Kotlin', {'length': 28564, 'start': 188004}), ('Kotlin coroutines', {'length': 11357, 'start': 216590}), ('Protocol Buffers for Java', {'length': 1732, 'start': 227977}), ('SafeParcelable library', {'length': 11358, 'start': 229736}), ('apksig', {'length': 10695, 'start': 241105}), ('gsfclient', {'length': 11358, 'start': 251814}), ('java_annotations', {'length': 9116, 'start': 263193})]
- High-attention license text mapped by third_party_licenses.json:
  - J2ObjC: GPL-2.0; byte range start=48544, length=81008; Files label contexts=[]
  - Kotlin: EPL-1.0; byte range start=188004, length=28564; Files label contexts=[(1, '', 'Files: kotlinc/*', ''), (207, '', 'Files: kotlinc/lib/kotlin-compiler.jar', ''), (233, '', 'Files:', ''), (266, '', 'Files:', ''), (294, '', 'Files:', ''), (515, '', 'Files:', '')]
- Nested JAR inventory:
  - classes.jar (70 entries)
- No candidate name/class-string matches found.

## com.google.android.gms:play-services-location:21.4.0

- Artifact SHA-256: d01c5cbb18c46309b1980535acd7b9d49062537a0c666ab2946c9aabc6b4dcbd (matches inventory)
- Notice payload SHA-256: 709d1d1d1d422e3bb7bf87c199f269265e048b4a9a06fda64f90417c0341b145
- Notice markers: Apache-2.0; MIT; BSD-3-Clause; GPL-2.0
- Top-level archive entries: 6
- Nested JARs inspected: 1
- Notice/license paths: third_party_licenses.json, third_party_licenses.txt
- Candidate path/class-string matches: 2
- third_party_licenses.json structure:
  - third_party_licenses.json: object, 26 entries; sample=[('Animal Sniffer', {'length': 1096, 'start': 19}), ('Checker Framework Annotations', {'length': 1892, 'start': 1149}), ('Dagger', {'length': 11358, 'start': 3052}), ('Error Prone', {'length': 11357, 'start': 14426}), ('Google Auto', {'length': 11358, 'start': 25799}), ('Guava JDK5', {'length': 11358, 'start': 37172}), ('Guava JDK7', {'length': 11362, 'start': 48545}), ('HighwayHash', {'length': 11359, 'start': 59923}), ('J2ObjC', {'length': 81008, 'start': 71293}), ('JSR 250', {'length': 11358, 'start': 152313}), ('JSR 305', {'length': 1602, 'start': 163683}), ('JSR 330', {'length': 11365, 'start': 165297}), ('JSpecify', {'length': 11358, 'start': 176675}), ('Jakarta Inject', {'length': 11357, 'start': 188052}), ('JsInterop Annotations', {'length': 11307, 'start': 199435}), ('Kotlin', {'length': 28564, 'start': 210753}), ('Kotlin coroutines', {'length': 11357, 'start': 239339}), ('Protocol Buffers', {'length': 1732, 'start': 250717}), ('Protocol Buffers for Java', {'length': 1732, 'start': 252479}), ('SafeParcelable library', {'length': 11358, 'start': 254238})]
- High-attention license text mapped by third_party_licenses.json:
  - J2ObjC: GPL-2.0; byte range start=71293, length=81008; Files label contexts=[]
  - Kotlin: EPL-1.0; byte range start=210753, length=28564; Files label contexts=[(1, '', 'Files: kotlinc/*', ''), (207, '', 'Files: kotlinc/lib/kotlin-compiler.jar', ''), (233, '', 'Files:', ''), (266, '', 'Files:', ''), (294, '', 'Files:', ''), (515, '', 'Files:', '')]
- Nested JAR inventory:
  - classes.jar (262 entries)
- Candidate matches:
  - nested path: classes.jar!/META-INF/third_party.kotlin.protobuf.src.commonMain.kotlin.com.google.protobuf.kotlin_only_for_use_in_proto_generated_code_its_generator_and_tests.kotlin_module
  - nested path: classes.jar!/META-INF/third_party.kotlin.protobuf.src.commonMain.kotlin.com.google.protobuf.kotlin_shared_runtime.kotlin_module

## com.google.android.gms:play-services-tasks:18.4.1

- Artifact SHA-256: e8e3a012e50209f80ce2d988ad3b31927d20fee155d0b6538859bc0d903673d2 (matches inventory)
- Notice payload SHA-256: 9737f0368fab4ef7d0ed4ea19e4a1b014eee309af6f723975a6595bc58adaeb6
- Notice markers: Apache-2.0; MIT; BSD-3-Clause; GPL-2.0
- Top-level archive entries: 7
- Nested JARs inspected: 1
- Notice/license paths: third_party_licenses.json, third_party_licenses.txt
- Candidate path/class-string matches: 0
- third_party_licenses.json structure:
  - third_party_licenses.json: object, 17 entries; sample=[('Animal Sniffer', {'length': 1096, 'start': 19}), ('Checker Framework Annotations', {'length': 1892, 'start': 1149}), ('Error Prone', {'length': 11357, 'start': 3057}), ('Guava JDK5', {'length': 11358, 'start': 14429}), ('Guava JDK7', {'length': 11362, 'start': 25802}), ('J2ObjC', {'length': 81008, 'start': 37175}), ('JSR 305', {'length': 1602, 'start': 118195}), ('JSpecify', {'length': 11358, 'start': 119810}), ('JsInterop Annotations', {'length': 11307, 'start': 131194}), ('Kotlin', {'length': 28564, 'start': 142512}), ('Kotlin coroutines', {'length': 11357, 'start': 171098}), ('SafeParcelable library', {'length': 11358, 'start': 182482}), ('apksig', {'length': 10695, 'start': 193851}), ('gsfclient', {'length': 11358, 'start': 204560}), ('java_annotations', {'length': 9116, 'start': 215939}), ('kotlinx_atomicfu', {'length': 11356, 'start': 225076}), ('kotlinx_serialization', {'length': 11356, 'start': 236458})]
- High-attention license text mapped by third_party_licenses.json:
  - J2ObjC: GPL-2.0; byte range start=37175, length=81008; Files label contexts=[]
  - Kotlin: EPL-1.0; byte range start=142512, length=28564; Files label contexts=[(1, '', 'Files: kotlinc/*', ''), (207, '', 'Files: kotlinc/lib/kotlin-compiler.jar', ''), (233, '', 'Files:', ''), (266, '', 'Files:', ''), (294, '', 'Files:', ''), (515, '', 'Files:', '')]
- Nested JAR inventory:
  - classes.jar (50 entries)
- No candidate name/class-string matches found.

## com.google.mlkit:common:18.11.0

- Artifact SHA-256: 66408a08dbb2465687ff5dd0c8f6410b56549ce3ecf449d9096f3712282131d0 (matches inventory)
- Notice payload SHA-256: 86ed829b6e5a860ae586e8aef21f14c95fa5f5255f85f6a9388e9c7b3ee48e14
- Notice markers: Apache-2.0; MIT; BSD-3-Clause; GPL-2.0
- Top-level archive entries: 6
- Nested JARs inspected: 1
- Notice/license paths: third_party_licenses.json, third_party_licenses.txt
- Candidate path/class-string matches: 2
- third_party_licenses.json structure:
  - third_party_licenses.json: object, 57 entries; sample=[('Android SDK Platforms', {'length': 16008, 'start': 26}), ('AndroidX activity library', {'length': 10695, 'start': 16064}), ('AndroidX annotation experimental library', {'length': 10691, 'start': 26804}), ('AndroidX annotation library', {'length': 10695, 'start': 37527}), ('AndroidX architecture core common library', {'length': 10694, 'start': 48268}), ('AndroidX architecture core runtime library', {'length': 10694, 'start': 59009}), ('AndroidX asynclayoutinflater library', {'length': 10694, 'start': 69744}), ('AndroidX collection library', {'length': 10695, 'start': 80470}), ('AndroidX concurrent futures library', {'length': 10695, 'start': 91205}), ('AndroidX coordinatorlayout library', {'length': 10695, 'start': 101939}), ('AndroidX core ktx library', {'length': 10695, 'start': 112664}), ('AndroidX core library', {'length': 10695, 'start': 123385}), ('AndroidX cursoradapter library', {'length': 10695, 'start': 134115}), ('AndroidX customview library', {'length': 10695, 'start': 144842}), ('AndroidX documentfile library', {'length': 10695, 'start': 155571}), ('AndroidX drawerlayout library', {'length': 10695, 'start': 166300}), ('AndroidX fragment library', {'length': 10695, 'start': 177025}), ('AndroidX interpolator library', {'length': 10693, 'start': 187754}), ('AndroidX legacy coreui library', {'length': 10695, 'start': 198482}), ('AndroidX legacy coreutils library', {'length': 10695, 'start': 209215})]
- High-attention license text mapped by third_party_licenses.json:
  - J2ObjC: GPL-2.0; byte range start=452156, length=81008; Files label contexts=[]
  - Kotlin: GPL-2.0, LGPL-2.1, EPL-1.0, NPL-1.1, MPL-1.1; byte range start=591616, length=112095; Files label contexts=[(1, '', 'Files: kotlinc/*', ''), (207, '', 'Files: kotlinc/lib/trove4j.jar', ''), (725, '', 'Files:', ''), (1700, '', 'Files:', ''), (1721, '', 'Files: kotlinc/lib/kotlin-compiler.jar', ''), (1747, '', 'Files:', ''), (1780, '', 'Files:', ''), (1808, '', 'Files:', ''), (2029, '', 'Files:', '')]
- Nested JAR inventory:
  - classes.jar (626 entries)
- Candidate matches:
  - class constant protobuf: classes.jar!/com/google/android/gms/internal/mlkit_common/zzax.class
  - class constant protobuf: classes.jar!/com/google/android/gms/internal/mlkit_common/zzbe.class

## com.google.mlkit:genai-common:1.0.0-beta4

- Artifact SHA-256: 2926c5e3f19fc679a0eba8cab2edadeb0c0f1ae2ba14de9bac6bd7a352ae5a56 (matches inventory)
- Notice payload SHA-256: e2ae718e4f45a3e92d339da488fd1fc566fbfe5d007eef161232a3803d30860b
- Notice markers: Apache-2.0; MIT; BSD-3-Clause; GPL-2.0
- Top-level archive entries: 5
- Nested JARs inspected: 1
- Notice/license paths: third_party_licenses.json, third_party_licenses.txt
- Candidate path/class-string matches: 0
- third_party_licenses.json structure:
  - third_party_licenses.json: object, 61 entries; sample=[('Android SDK Platforms', {'length': 16008, 'start': 26}), ('AndroidX activity library', {'length': 10695, 'start': 16064}), ('AndroidX annotation experimental library', {'length': 10691, 'start': 26804}), ('AndroidX annotation library', {'length': 10695, 'start': 37527}), ('AndroidX architecture core common library', {'length': 10694, 'start': 48268}), ('AndroidX architecture core runtime library', {'length': 10694, 'start': 59009}), ('AndroidX asynclayoutinflater library', {'length': 10694, 'start': 69744}), ('AndroidX collection library', {'length': 10695, 'start': 80470}), ('AndroidX compose runtime annotation library', {'length': 10173, 'start': 91213}), ('AndroidX concurrent futures library', {'length': 10695, 'start': 101426}), ('AndroidX coordinatorlayout library', {'length': 10695, 'start': 112160}), ('AndroidX core ktx library', {'length': 10695, 'start': 122885}), ('AndroidX core library', {'length': 10695, 'start': 133606}), ('AndroidX core viewtree library', {'length': 10113, 'start': 144336}), ('AndroidX cursoradapter library', {'length': 10695, 'start': 154484}), ('AndroidX customview library', {'length': 10695, 'start': 165211}), ('AndroidX documentfile library', {'length': 10695, 'start': 175940}), ('AndroidX drawerlayout library', {'length': 10695, 'start': 186669}), ('AndroidX fragment library', {'length': 10695, 'start': 197394}), ('AndroidX interpolator library', {'length': 10693, 'start': 208123})]
- High-attention license text mapped by third_party_licenses.json:
  - J2ObjC: GPL-2.0; byte range start=471885, length=81066; Files label contexts=[]
  - Kotlin: EPL-1.0; byte range start=611403, length=28564; Files label contexts=[(1, '', 'Files: kotlinc/*', ''), (207, '', 'Files: kotlinc/lib/kotlin-compiler.jar', ''), (233, '', 'Files:', ''), (266, '', 'Files:', ''), (294, '', 'Files:', ''), (515, '', 'Files:', '')]
- Nested JAR inventory:
  - classes.jar (23 entries)
- No candidate name/class-string matches found.

## com.google.mlkit:genai-prompt:1.0.0-beta4

- Artifact SHA-256: 675192b6ba91334ddbfb8cc429a8afb94cba370d927d7dba79525818b7186f6d (matches inventory)
- Notice payload SHA-256: cbe3a38a465434a657f8859c9264b1e8a53f8fa8c67f853db29aeaa4f3797639
- Notice markers: Apache-2.0; MIT; BSD-3-Clause; GPL-2.0
- Top-level archive entries: 6
- Nested JARs inspected: 1
- Notice/license paths: third_party_licenses.json, third_party_licenses.txt
- Candidate path/class-string matches: 4
- third_party_licenses.json structure:
  - third_party_licenses.json: object, 66 entries; sample=[('Android SDK Platforms', {'length': 16008, 'start': 26}), ('AndroidX activity library', {'length': 10695, 'start': 16064}), ('AndroidX annotation experimental library', {'length': 10691, 'start': 26804}), ('AndroidX annotation library', {'length': 10695, 'start': 37527}), ('AndroidX architecture core common library', {'length': 10694, 'start': 48268}), ('AndroidX architecture core runtime library', {'length': 10694, 'start': 59009}), ('AndroidX asynclayoutinflater library', {'length': 10694, 'start': 69744}), ('AndroidX collection library', {'length': 10695, 'start': 80470}), ('AndroidX compose runtime annotation library', {'length': 10173, 'start': 91213}), ('AndroidX concurrent futures library', {'length': 10695, 'start': 101426}), ('AndroidX coordinatorlayout library', {'length': 10695, 'start': 112160}), ('AndroidX core ktx library', {'length': 10695, 'start': 122885}), ('AndroidX core library', {'length': 10695, 'start': 133606}), ('AndroidX core viewtree library', {'length': 10113, 'start': 144336}), ('AndroidX cursoradapter library', {'length': 10695, 'start': 154484}), ('AndroidX customview library', {'length': 10695, 'start': 165211}), ('AndroidX documentfile library', {'length': 10695, 'start': 175940}), ('AndroidX drawerlayout library', {'length': 10695, 'start': 186669}), ('AndroidX fragment library', {'length': 10695, 'start': 197394}), ('AndroidX interpolator library', {'length': 10693, 'start': 208123})]
- High-attention license text mapped by third_party_licenses.json:
  - J2ObjC: GPL-2.0; byte range start=507731, length=81066; Files label contexts=[]
  - Kotlin: EPL-1.0; byte range start=647249, length=28564; Files label contexts=[(1, '', 'Files: kotlinc/*', ''), (207, '', 'Files: kotlinc/lib/kotlin-compiler.jar', ''), (233, '', 'Files:', ''), (266, '', 'Files:', ''), (294, '', 'Files:', ''), (515, '', 'Files:', '')]
- Nested JAR inventory:
  - classes.jar (1478 entries)
- Candidate matches:
  - class constant protobuf: classes.jar!/com/google/android/gms/internal/mlkit_genai_prompt/zzaws.class
  - class constant protobuf: classes.jar!/com/google/android/gms/internal/mlkit_genai_prompt/zzayx.class
  - class constant protobuf: classes.jar!/com/google/android/gms/internal/mlkit_genai_prompt/zzpq.class
  - class constant protobuf: classes.jar!/com/google/android/gms/internal/mlkit_genai_prompt/zzpx.class

## Interpretation boundary

A notice catalog can contain license texts and source paths that do not correspond to code present in the inspected runtime artifact. This scan reports exact archive evidence only. Positive matches require package/source provenance review; negative matches are limited to visible archive paths and scanned class constants. Final APK linkage and native object correlation remain deferred until Stage 8 authorization.
