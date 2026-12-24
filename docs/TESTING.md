# Testing and verification

**Status:** Initial policy; concrete test tooling and device matrix are pending.

## Verification principles

- Define expected behavior before implementing a feature.
- Test lifecycle transitions, failure paths, and state restoration—not only the happy path.
- Verify profile isolation and privacy behavior with explicit test cases.
- Measure CPU, memory, startup, page-load, and battery impact before claiming performance improvements.
- Record device, Android version, engine version, test steps, and observed result for compatibility findings.
- Keep test claims limited to environments actually tested.

## Planned coverage

- Unit tests for browser-domain state and policy.
- Adapter/contract tests for engine integration.
- Instrumented tests for navigation, tabs, lifecycle, and permissions.
- Regression tests for storage, profiles, filtering, downloads, and routing.
- Manual compatibility and performance checks on agreed Android devices.

## Build policy

A documented build procedure will be added after the Android project and toolchain are established. Do not treat a successful build as proof of runtime correctness.
