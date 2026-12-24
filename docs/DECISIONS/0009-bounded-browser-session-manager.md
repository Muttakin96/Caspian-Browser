# ADR 0009: Bounded live browser-session manager

**Status:** Accepted; manager and contract seam implemented, engine adapter pending.

## Decision

- Keep live sessions in an application-owned `BrowserSessionManager`, separate from durable tab metadata.
- Cache at most two sessions globally by default.
- Use an access-ordered map. Activating an existing tab makes its session most recently used.
- Before creating a session at capacity, close the least-recently-used session that is not the currently active tab. The active session is never selected as the eviction candidate.
- Closing a tab closes and removes its cached session. Workspace teardown can close all sessions.
- Forward host pause/resume to every retained session.
- Before Activity destruction, detach all session surfaces while retaining the sessions. A newly created Activity reattaches the selected session through the engine-neutral `attachToHost(Activity)` contract.
- The manager is main-thread-only and does not retain an Activity reference.
- Engine configuration accepts a nullable profile ID; private sessions have no persistent profile ID.

## Scope and limitations

The manager is implemented but is not yet instantiated or called by the Activity because no concrete `BrowserEngine` adapter exists. The Cefrium adapter must implement attach/detach without leaking Cefrium types through the app-owned API. It must also verify the private-context lifetime semantics when a private session is evicted while private tabs remain open.

The two-session limit is a starting policy, not a measured optimum. No build or device memory validation has been performed.
