# Architecture reset source audit

**Status:** Initial inventory only; full file-by-file audit pending  
**Baseline:** main at commit bfdf0a1bb1393c078b41cb7a7bd5154b0059280b, before the reset documentation commits.

This audit records observed source ownership, not runtime correctness. No builds or tests have been run.

## Repository findings

- The original repository had one Android Gradle module (:app), 33 Kotlin source files, XML layouts, Cefrium 0.23.0, and libtorrent4j 2.1.0-39.
- There were no .rs files, Cargo manifest, Rust toolchain file, native Rust build integration, JNI bridge, or UniFFI setup.
- Regular browser downloads were initiated and observed through Cefrium's profile download APIs. Kotlin coordinated destinations, staging, records, and publishing; no Rust HTTP downloader existed.
- Torrent transfers were implemented in Kotlin around libtorrent4j's Java API and native artifacts.
- Browser media playback remained inside Cefrium with its native Android media-session integration.
- The profile registry and tab workspace were Kotlin-owned. Tab records carry profile IDs; split view uses the shared tab workspace.
- The Cefrium adapter was already separated from the app-owned browser-engine interface.

## Initial file classification

| Existing source | Initial disposition | Reason / required follow-up |
|---|---|---|
| BrowserEngine, BrowserSession, engine API models | Retain as candidates | App-owned browser boundary is useful; audit Android types and future profile/network policy. |
| CefriumBrowserEngine, CefriumBrowserSession | Adapt | Keep all Cefrium-specific types and lifecycle calls isolated; verify API/runtime later. |
| BrowserSessionManager | Retain/adapt | Kotlin owns Activity/View lifecycle; audit session/profile identity and resource policy. |
| BrowserProfileStore, TabWorkspace | Retain/adapt | Correct ownership direction; strengthen stable profile identity and cross-layer isolation. |
| BrowserDownloadCoordinator, DownloadFileStore | Adapt | Kotlin should retain Android destination, SAF/MediaStore, consent and lifecycle; transfer bytes move to Rust. |
| TorrentEngine, torrent store/publisher/scheduler/services | Retain behind contract initially | Existing libtorrent4j implementation is a source candidate; compare alternatives only with measured evidence. |
| BrowserPreferences, search, permission and history stores | Retain/adapt | Kotlin-owned preferences and Android/browser policy; ensure all state is profile-scoped. |
| MainActivity, SettingsActivity, BrowserMotion, XML layouts | Retain/adapt | Kotlin/native Views remain required; audit responsibilities and keep Rust out of UI. |

## Immediate migration implications

1. Regular HTTP/HTTPS download execution must move from Cefrium's direct file-download path to an Arcane-owned request/transfer flow backed by Rust. Cefrium should continue to report download intent/metadata through the adapter; Kotlin should own consent and destination selection; Rust should own the transfer.
2. The torrent subsystem must remain behind an app-owned interface so the shared acceleration preference can tune torrent concurrency without coupling Settings to libtorrent4j.
3. Every transfer must carry an explicit profile identity and operation identity. Private transfers must remain ephemeral and must not persist private metadata.
4. Browser page traffic should remain in Chromium unless a separately approved feature requires a different route. Rust's download networking must not silently become a global proxy for all browser traffic.
5. No existing source should be removed until the complete audit maps its callers, persistence formats, lifecycle, and user-visible behavior.

## Audit still required

- Full MainActivity/SettingsActivity responsibility and state-flow audit.
- All profile-scoped stores and deletion lifecycle.
- Permission prompts and Cefrium callback lifecycle.
- Regular download callback, resume semantics, and private staging behavior.
- Torrent session lifecycle, native ABI packaging, fast-resume, seeding, and background jobs.
- Ad/tracker list network behavior and its relationship to profile policy.
- Split view and private-context keeper memory/session budget.
- Existing dependency versions, licenses, Gradle/AGP constraints, and CI setup.
