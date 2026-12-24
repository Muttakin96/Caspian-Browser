# ADR 0009: Bounded live browser-session manager

**Status:** Manager and contract seam implemented; private-context keeper policy accepted, manager update pending.

## Decision

- Keep live sessions in an application-owned `BrowserSessionManager`, separate from durable tab metadata.
- Keep a maximum of two live Cefrium browser instances by default.
- With no private tabs, cache up to two tab sessions using access-ordered LRU eviction.
- While private tabs exist, reserve one browser instance as a hidden private-context keeper; the remaining slot is for the active tab's page session. Inactive tab sessions are closed and restored from their last URL when revisited.
- The keeper has no visible surface attachment, does not represent a user tab, and uses a no-op app listener.
- Create the keeper before relying on the private context; release it only when the final private tab closes.
- The keeper participates in host pause/resume and workspace teardown.
- Closing a tab closes its page session. If it is the final private tab, close the keeper after closing that page session.
- Forward host pause/resume to every retained browser instance.
- Before Activity destruction, detach visible surfaces while retaining sessions. The Activity reattaches the selected tab through the engine-neutral contract.
- The manager is main-thread-only and must not retain an Activity reference beyond the session's documented host-binding behavior.
- Engine configuration accepts a nullable profile ID; private sessions have no persistent profile ID.

## Scope and limitations

The existing manager source does not yet implement the keeper or its reserved-slot behavior. It must be updated before private tabs are integrated into the Activity. Verify that an unattached Cefrium incognito browser keeps the shared context alive and behaves correctly across Activity lifecycle events. If that is not reliable, pause and revisit the design.

The two-instance limit is a starting policy. No build or device memory validation has been performed.
