# ADR 0021: Session-only private site-data management

**Status:** Accepted

## Context

Arcane already provides profile-scoped site-data inventory, per-site clearing, and cookie metadata inspection/deletion for normal profiles. Private browsing uses a temporary in-memory incognito context and already has automatic cleanup plus a confirmed **Clear private session** action.

A separate private cookie/site-data manager would add another UI and management path for temporary data, while increasing the amount of private-state metadata exposed to the application. Selective deletion is not necessary to provide a clear and understandable private-session cleanup boundary.

## Decision

- Do not add private cookie inspection, private site-data inventory, or selective private site-data deletion.
- Keep the Settings site-data and cookie manager limited to persistent normal profiles.
- Keep private cookies and site data inside the temporary incognito context; do not copy them into persistent application storage or normal-profile inventory.
- Provide whole-context cleanup through the existing confirmed **Clear private session** action and automatic cleanup when the final private tab closes, the browser task finishes, or the process dies.
- Clearing the private session must close private page sessions before the incognito keeper, clear temporary private website-permission decisions and content-protection exceptions, cancel pending private download consent, and discard unfinished private staging data.
- Do not change normal-profile site-data or cookie-management behavior.

## Consequences

The private interface stays smaller and exposes less temporary browsing state to app-level management. Users cannot selectively inspect or remove one private site's data; they can clear the entire private session instead. This is an intentional privacy and implementation-complexity tradeoff, not a claim that websites cannot use cookies or storage during the session. Private data remains available to websites within that temporary context until it is cleared or the context ends.
