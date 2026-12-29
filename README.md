# Caspian Browser

An Android-first browser focused on performance, flexibility, profile isolation, customization, and privacy.

## Current architecture

- **Android application:** Kotlin with native Android Views/XML. Jetpack Compose is excluded.
- **Native core:** Rust owns performance-sensitive networking, regular HTTP/HTTPS download processing, and reusable network utilities. Add Rust media/stream/playlist processing only when a distinct Caspian-owned feature requires it; ordinary HTML5 playback and media sessions remain inside Chromium/Cefrium.
- **Kotlin–Rust bridge:** Direct JNI, standardized with StreamPortal; UniFFI is not used.
- **Browser engine:** Cefrium 0.24.0 is pinned behind an engine-neutral adapter. It embeds Chromium 158.0.8127.108. Caspian remains pinned to Cefrium 0.24.0 (2026-12-24); upstream 0.24.1 (2026-12-28) retains the same Chromium revision and fixes extension-page handling and the upstream SPDX SBOM. Upgrade review remains open; the current Stage 8 build still uses 0.24.0. This paired SDK/plugin update retains the existing adapter and browser ownership boundaries. Cefrium 0.24.0 adds private-CA trust, isolated-world JavaScript and unpacked Manifest V3 extensions; extension support adds about 4.7 MB per ABI. Its plugin rejects dependency graphs resolving Guava below 31; Cefrium's published 0.24.0 dependency inventory lists Guava 33.7.2-jre. The project's direct dependency catalog does not declare Guava separately. The resolved Gradle graph and optimized release AAB build have since been verified in Stage 8 run [#64](https://github.com/Muttakin96/Caspian-Browser/actions/runs/52606615230); adapter compilation and native ABI packaging passed. Release package-size evidence is recorded under `docs/reports/stage8-*`. Full runtime feature verification remains open.
- **Torrent engine:** Existing libtorrent4j 2.1.0-39 implementation remains the initial candidate behind an Caspian-owned contract; replacement requires measured evidence.
- **Profiles:** Strict isolation across browser storage, preferences, network requests, transfers, and Rust-owned temporary state.
- **Tabs:** One shared tab collection for normal and split-window browsing.
- **Downloads:** One shared Download Acceleration setting controls HTTP Range segmentation and torrent peer/connection concurrency separately.
- **Tor:** Deferred; no Arti, Orbot, bundled daemon, Tor settings, or Tor routing code in the current implementation pass.
- **Backend:** None planned.

## Android baseline

The Android baseline is JDK 25, Gradle 9.7.1, AGP 9.4.0, compile/target SDK 37, min SDK 29, Cefrium SDK/plugin 0.24.0, and ABIs arm64-v8a, armeabi-v7a, and x86_64. The JDK/Gradle/AGP version requirements have been cross-checked against the official compatibility documentation. The Gradle 9.7.1 wrapper is committed with the official Gradle 9.7.1 startup scripts and wrapper JAR; its distribution URL is pinned with the official SHA-256 checksum. This establishes the wrapper configuration, not a successful project build. See [ADR 0004](docs/DECISIONS/0004-android-project-baseline.md).

## Reset and native integration status

Stages 1–7 source implementation and bounded audits are substantially complete; final build/runtime verification is reserved for Stage 8. The root Cargo workspace contains a platform-independent `caspian-core` crate, an `caspian-net` HTTP transport crate, and a separate `caspian-jni` Android bridge crate. Kotlin loads the JNI library through one bridge class; the application performs a version/name compatibility handshake on a short-lived background thread.

Gradle invokes pinned `cargo-ndk` for arm64-v8a, armeabi-v7a, and x86_64 and packages the generated libraries from the app's `jniLibs` directory. The JNI surface exposes HTTP response streaming, status/final-URL metadata, cancellation, and explicit handle close. A single two-worker Tokio runtime and reusable HTTP client are initialized lazily on the first native HTTP request; loading the library or performing the startup handshake does not start Tokio workers. Kotlin owns the response handle through an `AutoCloseable` wrapper. The native HTTP path is now connected to Cefrium download callbacks for eligible HTTP(S) GET requests. Kotlin retains destination consent, profile-scoped records, staging, publishing and lifecycle; POST/non-GET requests and native failures remain on the Cefrium fallback path. Request-scoped URL-matched cookies are obtained from the originating Cefrium profile in memory only, redirects are resolved explicitly, and Rust has no cookie jar or credential store. Single-stream and segmented workers support validator-safe pause/resume with atomic normal-profile checkpoints; completed native-download history is persisted per record, while private records/checkpoints remain memory-only. This remains source-level feature integration, with an initial release build and x86_64 emulator smoke test now completed: Stage 8 run [#64](https://github.com/Muttakin96/Caspian-Browser/actions/runs/52606615230) built the optimized AAB, installed its device-specific APK splits on an Android API 35 16 KB emulator, launched Caspian, and confirmed Cefrium reported its browser ready. The probe did not navigate to a website, so browser page loading, HTTP/HTTPS behavior, Android trust-store/proxy integration, downloads, physical-device behavior, and security/performance remain unverified.

## Native build prerequisites

Install the Rust toolchain pinned in [rust-toolchain.toml](rust-toolchain.toml), Android NDK through the Android SDK, and `cargo-ndk 3.5.4`:

```sh
rustup component add rustfmt
rustup target add aarch64-linux-android armv7-linux-androideabi x86_64-linux-android
cargo install cargo-ndk --version 3.5.4 --locked
cargo ndk --version # must report cargo-ndk 3.5.4
```

Gradle's `:app:preBuild` task first runs `verifyCargoNdk`, which rejects any `cargo ndk --version` output that does not identify cargo-ndk 3.5.4, then invokes `cargo ndk`. The Android NDK must be discoverable by cargo-ndk from the installed Android SDK/environment. Generated native libraries are ignored by Git and rebuilt as part of Android builds. The root `Cargo.lock` is committed and is an input to the Gradle native-build task. The manually dispatched **Generate Cargo.lock** workflow in GitHub Actions regenerates it with the pinned Rust 1.85.1 toolchain. This workflow performs dependency resolution only and does not build or test the app.

Stage 8 consolidated verification is underway. Run [#64](https://github.com/Muttakin96/Caspian-Browser/actions/runs/52606615230) successfully compiled the optimized release AAB, packaged all three native ABIs, generated and checksum-verified x86_64 device APK splits, installed them on a clean API 35 16 KB emulator, and launched the app. Cefrium reported `browser ready`, and Android displayed `MainActivity`. That run did not navigate to a website. Run [#67](https://github.com/Muttakin96/Caspian-Browser/actions/runs/52621957982) adds an explicit `https://example.com` navigation and HTTPS CONNECT assertion; its outcome is pending. Physical-device tests and broader feature, security, compatibility, and performance verification remain outstanding.

## Documentation

- [Architecture](docs/ARCHITECTURE.md)
- [Implementation roadmap](docs/ROADMAP.md)
- [Architecture reset source audit](docs/RESET_AUDIT.md)
- [Changelog](docs/CHANGELOG.md)
- [Decisions](docs/DECISIONS/)
- [Testing plan](docs/TESTING.md)
- [Third-party notices](docs/THIRD_PARTY_NOTICES.md)