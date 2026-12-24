# ADR 0015: Separate persistent settings from quick actions

**Status:** Implemented in source; verification deferred  
**Date:** 2026-12-24

## Context

The More menu was accumulating both immediate page actions and persistent browser configuration. Keeping every setting there makes the menu harder to scan as configuration grows, while adding Settings to bottom navigation would create an unnecessary primary destination.

## Decision

Keep the Settings entry inside the More menu and open a dedicated Settings screen from it.

- More retains immediate actions: bookmark this page, bookmarks, history, downloads, clear history, and Android Location access.
- Settings contains persistent browser preferences and saved website-access management.
- Search engine selection moves to Settings and continues using the existing app-private preference key and provider values.
- Site permissions management moves to Settings and continues using the existing profile-scoped permission store. Until profile selection is implemented, this screen manages the default normal profile.
- Location access remains in More because it is an immediate Android prerequisite; it does not grant website permission by itself.
- Do not add Settings to bottom navigation.

## Consequences

The More menu remains action-oriented, while persistent preferences have a stable home that can grow with future settings. Existing search-engine selections and saved permission decisions are retained; no migration is required.

## Verification

The screen and navigation are implemented in source. Build, UI, and persistence verification remain deferred until all planned implementation stages are complete.
