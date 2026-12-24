# ADR 0010: Cefrium surface adapter

**Status:** Implemented in source; public API signatures reviewed against Cefrium 0.23.0 documentation; compilation and runtime behavior not yet verified.

## Decision

- Keep Cefrium SDK types inside `engine/cefrium`; the rest of the application depends only on `engine/api`.
- Use Cefrium's surface rendering mode for normal browser sessions.
- Use `CefriumProfile.get(profileId)` for named persistent normal-tab profiles. If no profile ID is supplied, use Cefrium's default profile.
- Create private sessions with Cefrium's incognito surface overload.
- Map Cefrium navigation callbacks to the app-owned URL, loading, progress, load-error, title, and navigation-state listener methods.
- Forward pause/resume and close to the Cefrium browser.
- Detach the surface from its parent when leaving a host. When the Activity instance changes, call Cefrium's experimental `moveToActivity(Activity)` and obtain the replacement surface container.
- Do not call Cefrium initialization manually; its SDK provider performs normal setup.

## API evidence

The adapter's used API names and signatures were checked against the official Cefrium 0.23.0 API reference:

- `CefriumBrowser.createWithSurface(Activity)`, `createWithSurface(Activity, boolean)`, and `createWithSurface(Activity, CefriumProfile)` are documented overloads.
- `getSurfaceContainer()` returns a `FrameLayout`; `getUrl()`, `getProgress()`, `canGoBack()`, and `canGoForward()` are documented browser methods.
- `setNavigationClient(CefriumNavigationClient)` supports the implemented URL, load-start, loading-state, progress, and load-error callbacks with the parameter types used in source.
- `setChromeClient(CefriumChromeClient)` supports the implemented title callback.
- `CefriumLoadError` exposes `getFailedUrl()`, `getErrorCode()`, and `getDescription()`, matching the Kotlin property accesses in source.
- `onPause()`, `onResume()`, and `close()` are documented lifecycle/resource methods.
- `moveToActivity(Activity)` is experimental. Its documentation says the old surface container is removed and must not be reused; the adapter obtains the replacement container after the move.
- `CefriumProfile.get(String)` returns a named persistent profile. The SDK's default initialization provider removes the need for explicit initialization in ordinary app use.
- Cefrium browser methods and both client callbacks run on the UI thread.

This is a documentation-level signature review, not compilation against the downloaded AAR. Kotlin property syntax and binary compatibility still require an actual build.

## Consequences and limitations

- The adapter is intentionally small; permissions, file chooser, downloads, popup windows, fullscreen, and renderer recovery remain future integration work.
- `moveToActivity` is experimental and must be runtime-tested across Activity recreation.
- Cefrium's incognito profile is shared across private browsers. The current two-session LRU policy can close the final private browser while private tab metadata remains, which clears private cookies and storage. This is a product-policy issue still awaiting explicit resolution.
- No Gradle build or device test has been run. Public API documentation is not a substitute for compilation against the resolved artifact.
