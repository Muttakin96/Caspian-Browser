# ADR 0019: Profile-scoped ads and tracker protection

- Status: Accepted
- Date: 2026-12-24

## Context

Cefrium 0.23.0 supports EasyList-format request filtering, per-browser enablement, and per-profile site exceptions. The filter lists are not bundled and must be loaded by the application. Site exceptions are held by Cefrium only for the current process, so Arcane must persist normal-profile choices and reapply them when profiles are opened.

## Decision

- Load EasyList and EasyPrivacy using Cefrium's daily-cached list loaders at Application startup.
- Enable filtering by default for normal browser profiles; allow users to disable it independently per profile.
- Persist normal-profile enablement and site exceptions in Arcane preferences.
- Offer a current-site exception action in More and exception removal in Settings.
- Apply the profile exception set before creating a normal browser session and update the active profile when exceptions change.
- Keep private sessions protected by default. Do not persist private browsing exceptions.
- Use Cefrium's native filtering rather than a Java interceptor on every request.

## Consequences

Filtering work remains inside Cefrium's request path and avoids app-side per-request callbacks. Actual blocking depends on at least one filter list loading successfully; the preference can be enabled before lists are available. A site exception exempts that site and its subdomains for the selected profile. Private per-site exception management and site-data/cookie controls remain future work. No build or runtime verification is claimed.
