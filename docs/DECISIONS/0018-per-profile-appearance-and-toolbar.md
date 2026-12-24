# ADR 0018: Per-profile appearance and toolbar customization

- Status: Accepted
- Date: 2026-12-24

## Context

Browser profiles isolate browsing data and search preferences. Appearance and toolbar preferences must follow the same profile boundary, but the profile used to customize should not be coupled to the profile selected for future tabs.

## Decision

- Store appearance and toolbar preferences by stable profile ID.
- Provide a dedicated Customize profile selector in Settings, independent of New tab profile.
- Offer three curated palettes: Arcane Violet, Midnight Blue, and Obsidian.
- Allow an optional six-digit custom accent color; clearing it restores the selected palette accent.
- Initial toolbar options are Home shortcut visibility and compact spacing.
- Keep back, forward, tabs, and More controls available.
- Use the Default profile appearance for private tabs, whose browsing context has no persistent profile ID.
- Remove customization preferences when their profile is deleted.
- Keep motion behavior shared across profiles.

## Consequences

Customization is predictable across tabs belonging to the same profile and does not silently change new-tab behavior. Runtime palette application covers the active browser shell, address field, navigation and toolbar accents, tab-overview surface/actions, and each tab card using that tab's own profile palette. Settings remains a neutral management surface; the selected tab's profile appearance is applied when returning to the browser. No build or runtime verification is claimed at this stage.
