# ADR 0025 — Shared Download Acceleration Levels

**Status:** Product behavior accepted; implementation gated by the regular-download authentication boundary  
**Date:** 2026-12-25

## Context

Arcane has two independent transfer engines. Cefrium currently executes regular browser downloads, while libtorrent4j owns torrent piece scheduling. The planned Rust HTTP transport is not yet connected to regular downloads.

## Decision

Expose one global **Download Acceleration** setting under Settings → Downloads with three levels:

- **Off** — regular downloads use one HTTP stream; torrents retain libtorrent's default connection behavior.
- **Balanced** — regular downloads use a moderate, bounded number of HTTP Range segments when the server supports safe assembly; torrents use a moderate, bounded session connection limit.
- **Fast** — regular downloads use a higher but still bounded number of HTTP Range segments; torrents use a higher but still bounded session connection limit.

**Balanced is the default.**

Regular and torrent concurrency are tuned independently. Torrent downloads already fetch pieces concurrently; they must not be routed through or segmented by the regular HTTP downloader. Regular downloads must fall back to one stream when Range support, known length, validators, or response consistency are insufficient.

The torrent setting must adjust actual connection concurrency, not the peer-list cache size. The pinned libtorrent4j 2.1.0-39 API exposes the session-wide `SessionManager.maxConnections(int)` / `SettingsPack.connectionsLimit(int)` controls. The inspected `TorrentHandle` API does not expose a per-torrent connection-limit setter, so the initial control is session-wide. Numeric caps remain an implementation detail to select conservatively; do not use unlimited values.

## Security and integration gate

The current engine-neutral `BrowserDownloadRequest` contains URL, suggested filename, MIME type, tab identity and private-mode identity, but no request headers. The current Rust JNI API exposes GET/HEAD without custom request headers, and the Rust transport rejects Cookie and Authorization headers and has no credential store.

Therefore, routing regular downloads through Rust without an explicit credential bridge could break authenticated downloads or silently download login/error pages. Do not bypass Cefrium's current download path until the integration preserves the originating profile's authentication context, private-session behavior, cancellation, and profile-deletion drain semantics.

Any approved credential bridge must be request-scoped and in-memory only: no cookie persistence, logging, cross-profile reuse, or private-cookie retention. The transfer must fall back to Cefrium when safe authenticated transfer cannot be established.

## Tradeoffs

Higher concurrency can increase throughput when the server/network is the bottleneck, but can also increase CPU, memory, battery, thermal and network load. It cannot guarantee faster downloads. All levels must remain bounded, and the Fast level must not create unbounded workers or requests.

## Implementation status

The three levels and Balanced default are accepted. The preference, Settings UI, regular segmented downloader, and torrent connection tuning are **not implemented** by this decision. Regular-download integration remains blocked on approval and design of the request-scoped authentication bridge. No build or test is authorized before Stage 8.
