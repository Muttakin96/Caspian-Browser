# Stage 8 install and runtime probe progress

Updated: 2026-12-29

## Scope

This report records the evidence and workflow corrections from Stage 8 runs #47, #48, and #49. It is an incremental execution record, not a claim that Stage 8 is complete.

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


## Run #49 — internal staging passed; install command rejected

Workflow run: https://github.com/Muttakin96/Arcane-Browser/actions/runs/52421083088

- Triggered by commit `24acc8a2bf70eccfa180fcf2774fba48e2ef4c22`.
- JDK/SDK/NDK/Rust setup, optimized release AAB build, manifest/native inspection, and clean API 37.2 x86_64 emulator boot passed.
- The corrected internal staging readiness check passed. All four APK splits were pushed to `/data/local/tmp/arcane-stage8` and their device-side SHA-256 values matched the host values.
- Installation failed immediately with `Unknown command: install-multiple`. The workflow had used `adb shell cmd package install-multiple`; `install-multiple` is an adb host command, not a supported `cmd package` subcommand on this emulator.
- No APK installation, first launch, HTTPS destination capture, or browser interaction was established. This is a CI command-selection failure, not an observed Arcane runtime failure.

## Corrective change after run #49

Commit `1f8d725ed59d609b32ca5ac02cfbfc0503f8da0a` changes the install invocation to the supported host-side command:

```sh
adb install-multiple -r "${DEVICE_APKS[@]}"
```

It uses the locally built, bundletool-selected APK split files. The preceding staging and checksum evidence remains useful for verifying the exact split set, while adb handles the package installation through its supported host interface. A new run is required to verify installation and first launch.
