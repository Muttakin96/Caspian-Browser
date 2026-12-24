# ADR 0009: Bounded live browser-session manager

**Status:** Source implementation and initial Activity integration complete; compilation and runtime verification pending.

## Decision

- Keep live sessions in an application-owned `BrowserSessionManager`, separate from durable tab metadata.
- Keep a maximum of two live browser instances by default.
- With no private tabs, cache up to two tab sessions using access-ordered LRU eviction.
- While private tabs exist, reserve one browser instance as a hidden private-context keeper; the remaining slot is for the active tab's page session. Inactive page sessions are closed and restored from their last URL when revisited.
- The keeper has no visible surface attachment, does not represent a user tab, and uses a no-op app listener.
- Create the keeper before creating or relying on a private page session. Release it only after the final private tab closes.
- The keeper participates in host pause/resume, Activity surface detachment, live-session accounting, and workspace teardown.
- Closing a tab closes its page session. After the final private tab's page session is closed, synchronize the manager with the workspace so the keeper can be released.
- Forward host pause/resume to every retained browser instance.
- Before Activity destruction, detach visible surfaces while retaining sessions. The Activity reattaches the selected tab through the engine-neutral contract.
- Replace session listener delegates when a tab is activated and clear delegates on Activity detachment. Cached sessions therefore do not retain a destroyed Activity through their callback listener.
- Engine configuration accepts a nullable profile ID; private sessions have no persistent profile ID.

## Implementation contract

- `activate(privateTab, ...)` creates the keeper first if it does not exist, then creates or restores the private page session.
- Newly created sessions attach to the current Activity and load the tab's last saved URL when one exists.
- Call `synchronizePrivateContext(hasPrivateTabs, activity)` after workspace tab creation/closure and when a new Activity instance takes ownership. Pass true while at least one private tab exists. If the keeper already exists, synchronization attaches it briefly to the new Activity and immediately detaches its surface so the adapter can transfer its browser host without displaying it.
- When the final private tab is closed, call `closeTab(finalPrivateTabId)` first, then synchronize with false. This ensures the page browser closes before the keeper.
- The manager counts the keeper in `liveSessionCount()`. Its surface is detached immediately and is never attached or navigated.
- The manager enforces the reserved single page slot while the keeper exists, even if the non-private cache limit is configured higher.

## Scope and limitations

The manager is owned by `ArcaneApplication` and connected to `MainActivity`. The Activity currently connects tab activation, page surface attachment, URL restoration, back/forward, home, and address submission. Search-query resolution remains unimplemented.

The detached keeper's private-context continuity and Activity transfer behavior still require runtime verification against the resolved Cefrium 0.23.0 artifact. The source has not been compiled against that artifact. The default two-instance limit is a starting policy; no memory profiling has been performed.
