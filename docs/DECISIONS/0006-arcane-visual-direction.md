# ADR 0006: Arcane visual direction

**Status:** Accepted  
**Date:** 2026-12-24

## Decision

Use an Arcane-identity visual direction with premium minimalism for the Android browser shell.

- Near-black, subtly cool background.
- Restrained violet as the signature accent; avoid pervasive glow, neon, and decorative gradients.
- Quiet layered surfaces with low-contrast separation rather than prominent borders or shadows.
- Compact, familiar browser controls and a clear address/search field.
- Portal-inspired identity appears in the mark and home empty state, not across every control.
- Typography is restrained, with spacing and hierarchy doing most of the visual work.

## First browser-shell composition

- Compact brand/profile row.
- Prominent rounded address/search field.
- Spacious home canvas with a custom portal motif and concise guidance.
- Bottom navigation row for back, forward, home, tabs, and menu.

The first shell is presentation-only. Controls are not wired to navigation, tabs, profile switching, or privacy actions until their owning behavior and engine lifecycle are implemented.

## Constraints

- Native Android Views and XML; no Compose.
- Preserve the existing Android theme and engine-agnostic contract.
- Avoid unsupported privacy/security claims.
- No engine session is created by the placeholder activity.
- Visual result has not been build- or device-verified.
