# Repository Guidance

## Engineering standards

- Preserve the established Rust core, Kotlin Android UI/platform layer, and direct JNI bridge. Do not introduce UniFFI or replace the selected architecture without explicit approval.
- Keep browser-engine integration behind the existing engine-agnostic abstraction. Do not leak Cefrium-specific types or assumptions into shared browser interfaces.
- Follow existing module boundaries, error-handling conventions, ownership/lifetime rules, and build configuration. Inspect surrounding code before proposing changes.
- Prefer minimal, modular changes. Avoid duplicate logic, unnecessary abstractions, dead code, unrelated refactors, and new dependencies without a demonstrated need.
- Prioritize memory safety, security, correctness, responsiveness, low CPU/RAM/battery use, and minimal background work.
- Preserve profile isolation, shared split-window behavior, per-profile appearance and toolbar customization, and documented navigation/download behavior.
- Tor/Orbot integration is deferred. Do not add it without explicit approval.
- Track open-source obligations during development. Before public distribution, reassess codec patent licensing, distribution obligations, and source/release arrangements.

## Android and Rust review

- Review Kotlin lifecycle, process death, permissions, intents, WebView/engine integration, downloads, storage, and multi-window behavior for correctness and resource cleanup.
- Review JNI boundaries for correct types, ownership, lifetime, thread attachment, exception handling, and safe handling of malformed or unexpected inputs.
- Review Rust code for memory safety, panic containment across FFI, concurrency correctness, lock contention, cancellation, and bounded resource use.
- Check that engine-specific operations remain behind the abstraction and that fallback/error states do not leave browser state inconsistent.
- Check profile data isolation, cookie/storage boundaries, private browsing cleanup, download integrity, and permission prompts.
- Do not assume an API or engine capability exists without checking the actual dependency/version and implementation.

## Code Review Rules

- Apply these rules to every pull request, including small and documentation-only changes.
- Read `SECURITY.md` for the supplementary security-review checklist.
- Report only actionable defects, regressions, security risks, or meaningful performance/reliability problems introduced by the change.
- Include severity, exact file/line, a concrete failure scenario, and a minimal fix when clear.
- Separate verified defects from assumptions; request missing context rather than presenting speculation as fact.
- Do not report style preferences or pre-existing issues as new findings.
- Check relevant tests and CI evidence. Never claim a build, benchmark, or device test passed without actual evidence.
- A clean review is not proof of correctness. Failed, skipped, incomplete, or unavailable checks are not approval.
- Review only; do not modify code, approve, or merge a pull request.
