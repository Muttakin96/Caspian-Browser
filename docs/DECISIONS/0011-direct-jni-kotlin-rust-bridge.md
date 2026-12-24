# ADR 0011: Direct JNI as the Kotlin–Rust bridge standard

- **Status:** Accepted
- **Date:** 2026-12-24
- **Decision owners:** Project owner

## Context

Arcane Browser requires a Kotlin–Rust boundary for native networking and transfer processing. StreamPortal already has a direct JNI bridge implemented with the Rust `jni` crate and Kotlin native method declarations. Maintaining different bridge technologies across projects would create avoidable differences in build tooling, lifecycle handling, debugging, and maintenance.

## Decision

Use **direct JNI** as the shared Kotlin–Rust bridge standard across StreamPortal and Arcane Browser.

- Keep StreamPortal's existing direct JNI implementation; do not migrate it to UniFFI.
- Implement Arcane Browser's Kotlin–Rust boundary using direct JNI.
- Do not add UniFFI or another parallel binding framework unless the project owner explicitly approves revisiting this decision.

## Implementation constraints

- Keep JNI entry points thin; domain and networking logic belongs in Rust.
- Use explicit native handle ownership and deterministic release when native subsystems own resources.
- Carry profile and operation identity through every profile-scoped request.
- Define cancellation, error propagation, callback/event delivery, and shutdown semantics explicitly.
- Bound native workers, queues, buffers, and callback frequency.
- Avoid per-chunk JNI calls when batching is practical.
- Do not retain Android Activity, View, or Context references in Rust.
- Keep Kotlin declarations and exported Rust JNI symbols/signatures synchronized.
- Integrate native compilation and ABI packaging through a reproducible Android build workflow.

## Consequences

Direct JNI avoids introducing a second bridge technology and aligns Arcane with the existing StreamPortal implementation. It requires careful manual management of JNI signatures, references, threading, and native lifecycle. These costs are accepted in exchange for a single shared approach and direct control over the boundary.

## Implementation status

The initial source-level integration is now present:

- `arcane-jni` is a Rust `cdylib` crate depending on `arcane-core` and `jni`.
- Rust exports a native API version and core-name handshake.
- Kotlin declares matching static native methods and validates the handshake.
- Application startup invokes the handshake on a short-lived background thread.
- Gradle invokes cargo-ndk for arm64-v8a, armeabi-v7a, and x86_64 and packages the generated libraries.

This bootstrap allocates no long-lived native runtime handle. A native shutdown API will be introduced alongside the first resource-owning native subsystem rather than as a no-op.

## Verification status

Source integration is implemented but not built or runtime-verified. No builds or tests have been run, in accordance with the project instruction to defer verification until all implementation stages are complete.
