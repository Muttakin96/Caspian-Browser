# ADR 0002: Use native Android Views and XML layouts initially

- **Status:** Accepted
- **Date:** 2026-12-24

## Context

Arcane Browser is an Android-first application. The user's established Android project approach uses Kotlin with native Android Views and XML layouts. Jetpack Compose has not been established as a technology used in those projects.

## Decision

Use native Android Views with XML layouts for the initial Android UI. Jetpack Compose is not part of the initial stack.

## Consequences

- Reuse established Android UI patterns and skills.
- Build custom visuals and interactions with native Views where practical.
- Evaluate performance and maintainability using real implementation evidence.
- Reconsider another UI toolkit only through an explicit architecture decision, not by default.
