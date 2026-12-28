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

## Run #48 — pending verification

Workflow run: https://github.com/Muttakin96/Arcane-Browser/actions/runs/52389252042

- Triggered from commit `1b359e35b235585175fa62fbf9ddfab4a2e385db`.
- At the time of this report, the run had been reported as progressing through the release AAB build/manifest inspection stage.
- The corrected install command, first launch, HTTPS destination capture, and evidence commit remain unverified until this run completes successfully.

## Remaining Stage 8 boundary

A successful workflow run will provide only the evidence covered by this manifest/runtime probe. It does not by itself complete the broader Stage 8 build, ABI, lifecycle, privacy, security, compatibility, performance, or physical-device verification. Record each result and failure before changing implementation.
