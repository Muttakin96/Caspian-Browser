# ADR 0010: Cefrium surface adapter

**Status:** Implemented in source; compilation and runtime behavior not yet verified.

## Decision

- Keep Cefrium SDK types inside `engine/cefrium`; the rest of the application depends only on `engine/api`.
- Use Cefrium's surface rendering mode for normal browser sessions.
- Use `CefriumProfile.get(profileId)` for named persistent normal-tab profiles. If no profile ID is supplied, use Cefrium's default profile.
- Create private sessions with Cefrium's incognito surface overload.
- Map Cefrium navigation callbacks to the app-owned URL, loading, progress, load-error, title, and navigation-state listener methods.
- Forward pause/resume and close to the Cefrium browser.
- Detach the surface from its parent when leaving a host. When the Activity instance changes, call Cefrium's `moveToActivity(Activity)` and obtain the replacement surface container.
- Do not call Cefrium initialization manually; its SDK provider performs normal setup.

## API evidence

The adapter is based on the Cefrium 0.23.0 public API: `CefriumBrowser.createWithSurface`, `getSurfaceContainer`, `setNavigationClient`, `setChromeClient`, `onPause`, `onResume`, `close`, and experimental `moveToActivity`. Named profiles are obtained through `CefriumProfile.get`. Cefrium callbacks and browser methods are UI-thread confined.

## Consequences and limitations

- The adapter is intentionally small; permissions, file chooser, downloads, popup windows, fullscreen, and renderer recovery remain future integration work.
- `moveToActivity` is experimental and must be runtime-tested across Activity recreation.
- Cefrium's incognito profile is shared across private browsers. The current two-session LRU policy can close the final private browser while private tab metadata remains, which clears private cookies and storage. This is a product-policy issue still awaiting explicit resolution.
- No Gradle build or device test has been run. Public API documentation is not a substitute for compilation against the resolved artifact.
