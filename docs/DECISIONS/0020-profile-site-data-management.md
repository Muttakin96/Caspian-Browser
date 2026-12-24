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
- Do not expose private browsing data in the persistent Settings inventory; the regular manager operates only on a selected normal profile.
- Do not claim per-site clearing removes the shared HTTP cache.
- Use Cefrium's experimental profile cookie manager through engine-neutral BrowserCookie metadata. Enumerate the profile's cookies and filter by the selected site's host, including parent-domain cookies applicable to that host. Delete through the manager's URL-plus-name API using the cookie's domain context, path, and Secure attribute. Never display cookie values. Cefrium does not expose a deletion key for an individual cookie object, so cookies sharing the same applicable URL and name may be removed together.

## Consequences

Users can inspect site storage/cookie counts and clear all data attributed to a site in a profile. Clearing may sign the user out or reset that site's local state. Cookie inspection and deletion are available per site. Private cookie/site-data inspection and selective deletion are intentionally out of scope; whole-session cleanup is defined in ADR 0021.
