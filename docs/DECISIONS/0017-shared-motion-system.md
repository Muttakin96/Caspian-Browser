# ADR 0017: Shared restrained motion system

- **Status:** Accepted
- **Date:** 2026-12-24

## Context

Arcane Browser requires polished, premium motion while retaining its cool magical minimal visual identity and keeping CPU, memory, and battery overhead low. Motion should be consistent rather than implemented as unrelated one-off effects.

## Decision

Use a small shared helper built on native Android View animation APIs. Screen entrances use a restrained fade and slight scale transition with a consistent ease-out curve. Skip custom animation when Android reports system animations are disabled. Do not animate browser engine surfaces, add perpetual decorative motion, or introduce a third-party animation framework for these effects.

Apply the shared entrance treatment to AlertDialogs and the selected tab card in the overview. Extend the same motion language to sheets and control feedback where useful. Motion quality and reduced-motion behavior remain part of final verification.

## Consequences

- Native Views remain the only UI technology.
- Screen transitions, AlertDialogs, and the selected tab card gain a consistent initial motion treatment.
- The helper stays small and avoids extra runtime dependencies.
- This is an initial foundation, not completion of all planned motion polish.
- No build or runtime verification is claimed at this stage.
