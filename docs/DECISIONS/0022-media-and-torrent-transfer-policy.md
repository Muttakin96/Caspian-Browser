# ADR 0022 — Media sessions and torrent transfer policy

**Status:** Accepted  
**Date:** 2026-12-24

## Context

Stage 6 requires browser media integration and torrent downloads. Browser media should remain in the Chromium engine rather than being extracted into a second player. Torrent transfers require a dedicated BitTorrent engine because Cefrium's download API does not provide torrent protocol behavior. Long-running transfers must respect Android background execution limits.

Torrent seeding is network sharing after the requested payload has completed. It must not continue silently by default.

## Decisions

- Use Cefrium 0.23.0's native Android media-session bridge for web media metadata and playback controls. Keep media playback in Chromium; do not extract streams or add a separate player.
- Use libtorrent4j 2.1.0-39 behind an Arcane-owned torrent adapter. Keep all libtorrent types inside the torrent implementation.
- Support magnet URIs and `.torrent` files. Integrate torrent records into the existing Downloads presentation and destination choices while retaining torrent-specific lifecycle and controls. Default completed payloads to `Downloads/Arcane Browser/<torrent name>`; optionally let the user select one SAF folder for the torrent. Preserve the torrent's relative directory structure in either destination.
- Seeding is **disabled by default**. Normal peer uploads while a torrent is still downloading are unaffected.
- When the user enables seeding, stop it when the first enabled limit is reached. Defaults: upload ratio 1.0 and 60 minutes. Ratio and time limits can be enabled independently, but at least one must remain enabled.
- Seeding preferences are global app settings, not profile settings.
- Use Android User-Initiated Data Transfer jobs on API 34+ when applicable, with a required network and notification. Use a `dataSync` foreground service on API 29–33 and as a fallback if UIDT scheduling fails. Handle system stops by pausing torrents and requesting resume data; handle API 35+ foreground-service timeouts explicitly. Do not promise indefinite background execution.

## Consequences

The torrent engine and its native lifecycle are independent of Cefrium browser sessions. Torrent payload staging and destination publishing need an explicit bridge to the existing download storage flow. The folder-preserving publisher is connected to torrent completion and the Downloads UI. Magnets can be entered in the address field or opened through Android intents; `.torrent` files can be selected or shared into Arcane. The Downloads list presents browser and torrent records, progress, pause/resume/remove actions, and a per-torrent SAF folder choice. The Application-owned torrent engine handles asynchronous additions, status alerts, fast-resume serialization, and configured seeding limits in source. `TorrentTransferScheduler`, the UIDT JobService, and the legacy foreground service now provide source-level execution integration. Resume data and resolved magnet metadata are persisted to app-private storage; active records are queued for restoration on browser startup. Runtime recovery remains unverified. Android may stop background work; Arcane must preserve enough state to resume later. The configured seeding limits must be enforced by the torrent coordinator, not merely displayed in Settings.

## Verification

No builds or tests are run during implementation. After all roadmap stages are implemented, verify magnet and file-based additions, ABI packaging, transfer pause/resume, process-death recovery, destination publishing, seeding default-off behavior, both limit conditions, and Android background execution on supported API levels.
