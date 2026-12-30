# Security Review Guidelines

Use this file as supplementary repository-specific security-review guidance.

## Review priorities

- Treat browser content, downloaded files, extensions or integrations, intents, deep links, and inter-process messages as untrusted unless validated.
- Review navigation, origin checks, file/content access, JavaScript bridges, custom schemes, downloads, and external-app handoffs for privilege escalation and cross-origin data exposure.
- Verify profile isolation across cookies, cache, local storage, permissions, history, downloads, and private sessions. Check cleanup and lifecycle transitions.
- Review Cefrium integration and engine configuration for unsafe defaults, exposed debugging interfaces, insecure certificate handling, and unintended access to local resources.
- Review JNI and Rust FFI boundaries for input validation, lifetime/ownership mistakes, panic or exception propagation, unsafe blocks, data races, and memory/resource leaks.
- Check secrets, OAuth tokens, credentials, and sensitive browsing data for secure storage, redaction, and accidental logging or backup exposure.
- Check network and download code for TLS validation, redirect handling, MIME/content validation, path traversal, partial-file handling, integrity, and safe fallback behavior.
- Check dependency, native build, and packaging changes for supply-chain risk, untrusted sources, unnecessary permissions, and license/notice obligations.

## Finding requirements

- Report only concrete, plausible vulnerabilities introduced or materially worsened by the change.
- State the affected asset, attacker capability, preconditions, impact, and exact file/line.
- Distinguish exploitable vulnerabilities from defense-in-depth recommendations; do not inflate severity.
- Never recommend disabling certificate validation or weakening origin/profile boundaries as a workaround.
- Do not expose credentials, tokens, private browsing data, or unsafe exploit instructions in review comments.
- If the diff lacks enough context, identify the missing evidence instead of claiming a confirmed vulnerability.
- An incomplete or failed security review is never a clean result.


## Memory-safety boundary audit — 2026-12-30

Scope: static review of live `main` at `b7e4595660fc6e1e9994ad1cb7676c75c259f02b`. Reviewed all tracked Rust source, direct JNI bridge and Kotlin wrapper, native HTTP workers, checkpoint persistence, Cefrium adapters/session lifecycle, torrent storage/engine integration, Android manifest, Gradle dependency locks, and Cargo.lock. This is a source audit, not runtime proof.

### Positive controls observed

- No explicit Rust `unsafe { ... }` blocks were found in tracked Caspian Rust source. JNI exports use the `jni` crate's typed wrappers rather than app-authored raw-pointer dereferencing.
- The Rust HTTP runtime is bounded to two Tokio worker threads. URL/header validation limits exist, redirects are disabled in the Rust transport and resolved explicitly by Kotlin, and TLS uses Rustls.
- Native HTTP response handles are closed in `finally` blocks in both single-stream and segmented workers. The bridge removes handles from its operation registry on close. No normal-path handle leak was confirmed in the inspected workers.
- Cefrium session wrappers keep a weak Activity reference. The session manager's listener proxy can replace Activity-bound delegates with a no-op listener during host detachment, and the live browser-session cache is capped.
- Kotlin managed memory reduces raw memory-corruption risk, but does not prevent leaks, excessive allocations, resource exhaustion, or bugs inside native dependencies.

### Findings requiring remediation or further proof

1. **High priority — vulnerable direct Rust dependency.** The workspace pins `bytes = "=1.10.1"` in `rust/caspian-net/Cargo.toml` and Cargo.lock. RustSec RUSTSEC-2026-0007 identifies integer-overflow memory corruption in `BytesMut::reserve`, patched in `bytes >=1.11.1`. Caspian's own transport source uses `Bytes`, not `BytesMut::reserve`, so reachability through current app call paths is not established. Nevertheless, the locked dependency is in the affected range and should be upgraded to at least 1.11.1, then checked with `cargo audit`.
2. **Medium — JNI string copies are not bounded before allocation.** `java_string()` converts a Java string into a Rust `String` before URL and cookie limits are applied in `caspian-net`. The Rust URL limit is 8 KiB and cookie/header limit is 8 KiB, but those checks happen after the JNI conversion has allocated the copy. Kotlin URL validation has no matching maximum length. Add pre-conversion UTF-16 length checks at the JNI boundary and matching Kotlin input limits.
3. **Medium — unbounded torrent input reaches native parsing.** `TorrentStore.importTorrentFile()` copies an external content URI into a metadata file without an application-level maximum size. `addMagnet()` checks only the prefix and has no maximum URI length. `TorrentEngine.queueAdd()` passes imported metadata to `TorrentInfo(metadata)`, invoking the native libtorrent4j parser. Add bounded import copying, a torrent metadata size cap, magnet URI length/structure limits, and malformed-input tests. Native parser isolation is not established by inspected app source.
4. **Low/medium — checkpoint JSON reads are unbounded.** `NativeHttpCheckpointStore.load()` and `loadAllNormal()` read complete checkpoint files into memory before parsing; the completed-range array has no explicit count limit at the decode boundary. These are app-private files, so this is mainly corruption/resource-exhaustion hardening, not a demonstrated remote exploit. Enforce maximum file size and range count before parsing.
5. **Medium — Cefrium patch is behind current release.** The app pins the Gradle plugin and SDK to 0.24.0. Cefrium 0.24.1 is the current patch release and retains the same Chromium 158.0.8127.108 engine revision, but fixes extension-page crashes and corrects the release SBOM so it enumerates third-party components inside `libcef.so`. Upgrade plugin and SDK together and re-audit the resolved artifact/SBOM. This is a supply-chain visibility and stability gap, not a newer Chromium security revision.
6. **Unverified — native process isolation.** Cefrium is documented as multi-process, but this source audit did not inspect the final merged manifest or runtime process tree to verify renderer isolation and sandbox restrictions. The libtorrent4j JNI library is another native C++ boundary; its parser and session memory safety are not covered by Caspian's Rust code.
7. **Unverified — automated safety coverage.** No Rust unit/integration test files or Android `src/test`/`src/androidTest` files were found in the current repository tree. `cargo audit`, Miri, sanitizers, fuzzing, and malformed torrent/JNI input tests were not run as part of this audit. Add a dependency advisory check to CI and focused tests before treating the boundary as verified.

### Dependency spot-check

- `serde_json 1.0.157` is at or above the RustSec fixes for the December 2026 advisories reviewed.
- `url 2.5.9` is at the RustSec fix for the nested-`blob:` URL stack-overflow advisory.
- `rustls 0.23.49` and `rustls-webpki 0.103.17` are above the relevant patched versions reviewed.
- `tokio 1.48.0` is below the separately affected 1.54.0 release for the reported `Interval` race.
- These are targeted version checks against the current lockfile, not a complete `cargo audit` result. The `bytes 1.10.1` finding remains open.
- The Android dependency lock pins Cefrium 0.24.0 and libtorrent4j 2.1.0-39. The latter is a native C++ library exposed through SWIG/JNI; its safety must be evaluated independently of Caspian's Rust code.

### Audit status

- Rust source and JNI boundary static review: completed.
- Kotlin/native integration and resource-lifecycle static review: completed.
- Targeted RustSec and upstream release spot-check: completed.
- Code changes: none; this task was an audit.
- Cargo advisory scan, builds, automated tests, fuzzing, merged-manifest sandbox inspection, and device/runtime tests: not performed or not yet verified.
- Remediation status: planned, not implemented.


### Remediation update — 2026-12-30

The following source-level remediations have now been committed to `main`:

- **Patched Rust bytes dependency:** `bytes` is pinned to `1.11.1` in `rust/caspian-net/Cargo.toml` and Cargo.lock, beyond the affected range for RUSTSEC-2026-0007.
- **JNI pre-copy bounds:** JNI checks Java `String.length()` through the typed JNI method-call API before converting values to Rust `String`. Limits are 64 UTF-16 code units for profile IDs, 128 for operation IDs, 8 KiB for URLs and cookie headers, 256 for Range, 1 KiB for If-Range, and 64 for response-header names. Kotlin applies matching input limits before JNI calls. Rust unit tests cover the exact-boundary and over-limit cases.
- **Torrent input bounds:** magnet URIs are capped at 8 KiB and must contain a supported `xt=urn:btih:` or `xt=urn:btmh:` exact-topic parameter. Imported torrent metadata is streamed to disk with an 8 MiB maximum; over-limit imports fail and the temporary torrent directory is cleaned up.
- **Checkpoint bounds:** checkpoint JSON files are capped at 1 MiB before reading, at most 512 checkpoint files are processed per load-all call, and each checkpoint is limited to 4,096 completed ranges before range validation.
- **CI coverage:** Stage 8 now runs `cargo audit --locked` and is triggered by the affected Rust/JNI, torrent, checkpoint, and Cargo lock files. The Cargo lock-generation workflow was also corrected to regenerate against the latest `main` checkout rather than rebasing with an unstaged generated lockfile. A dedicated Rust safety workflow now runs `cargo test --locked --workspace` and `cargo audit --locked` on Rust/Cargo changes.

### Remaining verification and open items

- The source changes are committed, but Rust tests, `cargo audit`, Gradle release build, emulator runtime checks, and device tests remain **unverified** until their current GitHub Actions runs complete and their logs are reviewed.
- Cefrium remains pinned to 0.24.0. The 0.24.1 update is deferred until Gradle can regenerate and verify the dependency-verification metadata and the resolved native SBOM; changing only the version pins would break the repository's dependency-verification policy.
- Native renderer sandbox/process isolation and libtorrent4j parser safety remain **unverified** and require merged-manifest/runtime evidence and independent upstream/native review.
