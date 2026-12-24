# ADR 0020: Profile-scoped site data management

**Status:** Accepted

## Context

Arcane needs a way to show users what websites have stored and let them remove that data without directly manipulating Chromium's shared databases or profile directories.

Cefrium 0.23.0 exposes profile-level site inventory and clearing. Its inventory reports a site identifier, storage bytes, and cookie count. Its clear operation removes cookies, local/session storage, IndexedDB, Cache Storage, service workers, and other per-site stores. Chromium does not attribute the shared HTTP cache to individual sites.

## Decision

- Expose site inventory and per-site clearing through engine-neutral BrowserEngine methods and BrowserSiteData.
- Show inventory for the currently selected normal profile in Settings.
- Require explicit confirmation before clearing a site's data.
- Keep all Cefrium types inside the Cefrium adapter.
- Do not expose private browsing data in the persistent Settings inventory.
- Do not claim per-site clearing removes the shared HTTP cache.
- Defer individual cookie inspection/deletion until the experimental Cefrium cookie manager API and its complete public data model are verified.

## Consequences

Users can inspect site storage/cookie counts and clear all data attributed to a site in a profile. Clearing may sign the user out or reset that site's local state. Individual cookie controls and a private-session privacy panel remain future work.
