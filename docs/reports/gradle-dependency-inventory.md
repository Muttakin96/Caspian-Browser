# Gradle dependency inventory — 2026-12-27

## Scope and method

GitHub Actions workflow `Gradle dependency inventory`, run [52021646407](https://github.com/Muttakin96/Arcane-Browser/actions/runs/52021646407), completed successfully on commit `c01670933bfbb1e91828b85636ea1e836ec0b994`.

The workflow resolved only `:app:dependencies` for `releaseRuntimeClasspath` and `debugRuntimeClasspath`, with Gradle dependency locking and SHA-256 dependency-verification metadata generation. It did not invoke `preBuild`, `buildRustAndroid`, Android compilation, Rust compilation, APK packaging, or tests.

## Generated artifacts

- `app/gradle.lockfile`: 273 locked module entries across 48 Gradle configurations.
- `gradle/verification-metadata.xml`: 415 component/version entries and 718 SHA-256 artifact hashes. Gradle metadata verification is enabled. Signature verification is disabled; the file currently provides checksum-based verification, not publisher-signature verification.
- `docs/reports/gradle-release-runtime-dependencies.txt`
- `docs/reports/gradle-debug-runtime-dependencies.txt`

Both runtime reports resolve the same 152 selected group/artifact/version coordinates. The reports and generated metadata are committed in `08a4685540eccefdc2c7d36f9cf2937276200b85`.

## Direct runtime dependencies observed

- Cefrium SDK 0.24.0.
- libtorrent4j Java API 2.1.0-39 and Android artifacts for arm, arm64, and x86_64.
- AndroidX AppCompat 1.7.0, MediaRouter (requested 1.7.0; selected 1.8.0-beta01 transitively), Core 1.16.0, and Browser 1.8.0.
- Kotlin standard library resolves to 2.3.21.

The three libtorrent4j ABI artifacts are all present in the resolved graph. The app's ABI filters list arm64-v8a, armeabi-v7a, and x86_64, but final APK/native packaging has not been built or verified.

## Dependency review findings — follow-up required

1. **Cefrium GMS transitive surface:** the runtime graph includes `com.cefrium:cefrium-gms:0.24.0`, which brings Firebase Messaging 26.0.1, Firebase measurement/installation components, ML Kit GenAI Prompt 1.0.0-beta4 and schema 1.0.0-alpha1, and `protobuf-javalite:4.37.0-RC1`. These are resolved dependencies, not proof that Arcane invokes their functionality. Confirm which Cefrium features require this artifact and whether a supported non-GMS/optional variant exists before considering exclusions. Do not exclude components speculatively.
2. **AndroidX MediaRouter prerelease:** the app directly requests 1.7.0, but Gradle selects 1.8.0-beta01. Trace the Cefrium constraint/request and verify compatibility before forcing a version or changing the direct declaration.
3. **Publisher signatures:** Gradle signature verification remains disabled. SHA-256 verification is now pinned for resolved artifacts, but it does not independently authenticate publishers. Do not enable signature verification globally without checking which dependencies publish verifiable signatures and planning a controlled migration.
4. **License reconciliation:** this graph is the input for transitive Android dependency license/notice review. Component metadata and checksum entries do not establish license correctness. Reconcile the resolved runtime coordinates, POM license declarations, packaged native contents, and existing third-party notices before any distribution decision.

## Verification boundary

This successful run proves dependency graph resolution and generation of lock/checksum metadata in CI. It does not prove Android or Rust compilation, runtime compatibility, final APK contents, ABI packaging, native linkage, binary size, or application behavior. Those remain Stage 8 verification tasks.