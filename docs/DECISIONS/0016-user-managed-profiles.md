# ADR 0016: User-managed persistent browser profiles

**Status:** Accepted  
**Date:** 2026-12-24

## Decision

Expose persistent normal-profile management only through the dedicated Settings screen for the initial implementation.

- Keep the built-in `default` profile as the protected Default profile.
- Let users create profiles, rename their display labels, select the profile inherited by newly created normal tabs, and delete unused profiles.
- Existing normal tabs retain their assigned profile ID when the selected profile changes.
- Private tabs remain isolated from named profiles and do not inherit the selected normal profile.
- Use app-generated stable IDs containing only Cefrium-supported characters; display names remain independent metadata.
- Scope search-provider preferences, bookmarks, history, website permission decisions, and download records to the corresponding profile.

## Deletion policy

A profile cannot be deleted while any normal tab references it or while one of its downloads is in progress. The built-in Default profile cannot be deleted.

Deletion uses the engine-neutral `BrowserEngine.deleteProfile` contract. The Cefrium adapter calls `CefriumProfile.delete(id)`; Arcane never edits Cefrium's data directory. Cefrium may return false after accepting deferred deletion for the next process start when it has already opened the profile during the current run. Arcane removes the profile from its registry and deletes Arcane-owned bookmarks, history, saved permission decisions, and search preference only after the engine API call returns without throwing.

## Consequences

- Switching the selected profile affects only future normal tabs; it does not silently move existing tabs or their data.
- The Settings screen manages the selected profile's search and saved website permission preferences.
- Download observation and history are profile-aware.
- Profile deletion is intentionally blocked rather than migrating or closing tabs implicitly.
- Appearance and toolbar customization remain later Stage 4 work.
- Build and runtime verification remain deferred until all implementation stages are complete.
