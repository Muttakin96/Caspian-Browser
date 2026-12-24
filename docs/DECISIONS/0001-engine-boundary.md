# ADR 0001: Keep the browser engine boundary engine-agnostic

- **Status:** Accepted
- **Date:** 2026-12-24

## Context

Arcane Browser has selected Cefrium as its initial Android browser engine. The application must retain the ability to evaluate and integrate another viable engine in the future without designing the entire browser around one engine's API.

## Decision

Define an application-owned engine boundary. Cefrium will be the first adapter behind that boundary. Browser-domain and UI code must not depend directly on Cefrium-specific implementation types.

The boundary should expose only capabilities the browser actually needs. Engine-specific or optional capabilities must be represented explicitly rather than assumed to exist in every engine.

## Consequences

- The initial integration has a small adapter cost.
- Engine replacement or comparison remains possible, but is not guaranteed to be effortless; real differences in capability and behavior must be handled.
- The abstraction must remain minimal and evidence-driven. Do not create speculative layers or mirror an entire engine API.
- Future engine candidates are evaluated neutrally on compatibility, capabilities, performance, security, licensing, and maintenance.

## Rejected approach

Making Cefrium's API the browser's permanent domain model would create avoidable coupling and make future engine evaluation more expensive.
