# Stage 8 install and runtime probe progress

Updated: 2026-12-29

## Scope

This report records the evidence and workflow corrections from Stage 8 runs #47 and #48. It is an incremental execution record, not a claim that Stage 8 is complete.

## Run #47 — evidence

Workflow run: https://github.com/Muttakin96/Arcane-Browser/actions/runs/52377219397

- Release AAB build, manifest/native inspection, and emulator setup completed.
- All four device-targeted APK splits were transferred to the emulator and passed remote SHA-256 verification:
  - base-en: 82,067 bytes
  - base-master: 25,114,073 bytes
  - base-x86_64: 274,346,369 bytes
  - base-xxhdpi: 444,568 bytes
- Installation then failed because the workflow invoked `adb shell pm install-multiple`, which the API 37.2 emulator rejected as an unknown command.
- This failure occurred after successful transfer and checksum verification. It did not establish successful installation or first-launch behavior.

## Corrective change

Commit `1b359e35b235585175fa62fbf9ddfab4a2e385db` changed the install invocation to:

```sh
adb shell cmd package install-multiple -r ...
```

The remote SHA-256 timeout had previously been raised from 45 to 180 seconds in commit `07e6344b1e3dd3ff981315352e8cde5d9d7b52bd` after the x86_64 split exceeded the earlier timeout.

## Run #48 — emulator storage readiness failure

Workflow run: https://github.com/Muttakin96/Arcane-Browser/actions/runs/52389252042

- Triggered from commit `1b359e35b235585175fa62fbf9ddfab4a2e385db`.
- JDK/SDK/NDK/Rust setup, optimized release AAB build, manifest/native inspection, and clean API 37.2 x86_64 emulator boot all passed.
- The runtime probe then failed before APK transfer or installation. Its readiness gate waited for `/storage/emulated/0` to become writable, but Android's emulated FUSE volume remained in `CHECKING` and never reached a stable mounted state.
- The retained storage log records `StorageManagerService` failing to mount `VolumeInfo{emulated;0}` after an external-storage session startup timeout. This is an emulator storage-service failure; it is not evidence of an Arcane crash or a failed package install.
- No first launch occurred and no HTTPS CONNECT destinations were captured. The release AAB's native/manifest inspection remains valid, but runtime verification is still open.

## Corrective change after run #48

Commit `24acc8a2bf70eccfa180fcf2774fba48e2ef4c22` removes the unrelated emulated shared-storage prerequisite. The probe stages APKs under `/data/local/tmp`, so the readiness gate now checks that exact internal staging path for stable writability. It no longer blocks installation on the API 37.2 FUSE mount. A new workflow run is required to verify this correction.

## Remaining Stage 8 boundary

A successful workflow run will provide only the evidence covered by this manifest/runtime probe. It does not by itself complete the broader Stage 8 build, ABI, lifecycle, privacy, security, compatibility, performance, or physical-device verification. Record each result and failure before changing implementation.
