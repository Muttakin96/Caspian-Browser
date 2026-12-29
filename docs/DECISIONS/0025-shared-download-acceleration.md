# ADR 0025 — Shared Download Acceleration Levels

**Status:** Product behavior accepted; bounded HTTP worker and torrent connection tuning connected to the coordinator at source level; Stage 8 verification pending  
**Date:** 2026-12-25

## Context

Caspian has two independent transfer engines. The native Rust HTTP transport now executes eligible GET regular downloads through the Kotlin coordinator; Cefrium remains the fallback for non-GET requests and native failures. libtorrent4j continues to own torrent piece scheduling.

## Decision

Expose one global **Download Acceleration** setting under Settings → Downloads with three levels:

- **Off** — regular downloads use one HTTP stream; torrents retain libtorrent's default connection behavior.
- **Balanced** — regular downloads use a moderate, bounded number of HTTP Range segments when the server supports safe assembly; torrents use a moderate, bounded session connection limit.
- **Fast** — regular downloads use a higher but still bounded number of HTTP Range segments; torrents use a higher but still bounded session connection limit.

**Balanced is the default.**

Regular and torrent concurrency are tuned independently. Torrent downloads already fetch pieces concurrently; they must not be routed through or segmented by the regular HTTP downloader. Regular downloads must fall back to one stream when Range support, known length, validators, or response consistency are insufficient.

The torrent setting must adjust actual connection concurrency, not the peer-list cache size. The pinned libtorrent4j 2.1.0-39 API exposes the session-wide `SessionManager.maxConnections(int)` / `SettingsPack.connectionsLimit(int)` controls. The inspected `TorrentHandle` API does not expose a per-torrent connection-limit setter, so the initial control is session-wide. Initial bounded values: Off retains libtorrent's 200-connection default; Balanced uses 300; Fast uses 450. Regular HTTP uses one stream for Off, three segments for Balanced, and six for Fast. Segment sizes are 4 MiB for Balanced and 8 MiB for Fast. These are conservative initial caps, not measured performance claims; validate and tune at Stage 8. Never use unlimited values.

## Security and integration gate

The engine-neutral `BrowserDownloadRequest` now contains the originating normal-profile ID (null for private sessions) and a transient cookie-header provider bound by the Cefrium adapter to the exact originating profile. The provider retrieves only the cookies matching the supplied HTTP(S) URL and refuses results after session closure. The Rust JNI API now accepts an optional Cookie value, one byte-range request and optional If-Range validator separately from ordinary request headers. Rust validates a single `bytes=start-end` or `bytes=start-` range, rejects malformed/multi-range values, keeps the cookie out of Debug output, disables automatic redirects, and exposes only an allowlist of non-sensitive response metadata. It still has no cookie jar or credential store. The Kotlin segmented worker performs validator-backed Range probing, bounded requests and positional assembly, and is now selected by the coordinator's native runner.

This is why native takeover is restricted to GET requests with a profile-scoped cookie bridge and explicit redirect handling. Native failures and unexpected HTML responses fall back to the still-pending Cefrium callback; POST/form requests remain on Cefrium. Runtime verification of authentication, private-session behavior, cancellation and profile-deletion drains remains a Stage 8 requirement.

Any approved credential bridge must be request-scoped and in-memory only: no cookie persistence, logging, cross-profile reuse, or private-cookie retention. The transfer must fall back to Cefrium when safe authenticated transfer cannot be established.

## Approved authentication bridge

The user approved a request-scoped, in-memory cookie bridge on 2026-12-26.

- The Cefrium adapter obtains the cookie header for the exact download URL from the originating `CefriumProfile` via `CefriumCookieManager.getCookie(url, callback)`. This API returns the cookies that profile would send to that URL; do not enumerate the profile's entire cookie jar.
- Normal downloads resolve only their originating named profile. Private downloads resolve only Cefrium's in-memory incognito profile. Never fall back from a missing private profile to Default.
- Cookie values are passed directly through the Kotlin → direct JNI → Rust request boundary in memory. The JNI/Rust argument path now exists, with request Debug output redacted and automatic redirects disabled so a cookie cannot be forwarded by an implicit redirect. The download coordinator now calls this path for eligible GET requests. Values must not enter preferences, download records, logs, crash messages, persistent queues, or UI models. Release references as soon as the request/redirect chain no longer needs them.
- Rust may attach the cookie header only to the matching request URL. The caller must handle redirects explicitly, re-check URL scope, and never forward a cookie header to a different origin; it must obtain a fresh URL-scoped cookie header for each destination. Range segment requests must use the same validated final resource URL and the same profile-scoped cookie source. Rust returns redirect metadata without following it. A Kotlin worker-thread helper now resolves up to ten redirects, validates each credential-free HTTP(S) target, closes each intermediate response, and fetches a fresh cookie header for every hop. It is connected through the native runner; cancellation now suppresses late cookie callbacks so cookie values are not retained after cancellation.
- Do not enable a general-purpose cookie jar or credential store in Rust. No cookies are copied back from Rust responses.
- Cookie bridging does not automatically cover HTTP Basic/Digest authentication, client certificates, browser-generated authorization headers, or other Chromium-only authentication state. If the native path cannot safely preserve the required authentication behavior, retain the Cefrium download path for that request.
- Private cookie strings are transient and must be dropped on cancellation, completion, private-context teardown, and all error paths.
- The coordinator now routes eligible GET requests through the native worker only after destination consent. The Cefrium callback remains pending until native success (then it is canceled) or native failure (then the same staging path is handed to Cefrium). Existing Cefrium records/actions remain in the same list. Profile deletion closes native admission and drains before removing profile-owned state; private teardown closes admission, drains and only then closes the incognito keeper. These are source-level changes and still require Stage 8 runtime verification.

The Cefrium adapter holds the exact `CefriumProfile` used by each browser session and now exposes that profile through an engine-neutral, transfer-only URL cookie provider. Its existing cookie-management UI intentionally exposes cookie metadata only; the transfer capability remains separate and does not widen the UI model.

## Approved native HTTP pause/resume policy

The user approved the following policy on 2026-12-26:

- A paused native download may retain partial bytes only when the server supports byte ranges and the partial data is bound to a usable entity validator: a strong ETag, or Last-Modified when no strong ETag is available.
- Resume must send Range from the exact verified offset (or re-request only fully completed segments) with If-Range, and must verify the response is 206 with the exact Content-Range, expected total length, unchanged final resource URL, identity content encoding, and matching validator before accepting bytes.
- If any required capability or consistency check is absent or changes, discard the partial data and restart from byte zero. Never append to an unverified partial file or silently mix bytes from different resource versions.
- Explicit user cancellation and private-session teardown discard partial data. Pause is a distinct state and must not be implemented as cancellation that destroys a valid checkpoint.
- Checkpoint metadata must be durable and atomic for normal downloads, scoped to the originating profile and operation, and must not contain cookie values or other authentication material. Private download checkpoints are memory-only and are discarded when the private context ends; they are never recovered after process death.
- Until durable checkpointing, cancellation/drain, profile deletion coordination and UI state transitions are integrated, Cefrium remains the active regular-download executor. Do not expose native pause/resume controls prematurely.

The native single-stream worker now distinguishes pause from cancel and can persist/resume a normal or private checkpoint only when the response confirms byte ranges, known total length, identity encoding and a strong ETag or Last-Modified validator. Resume sends Range plus If-Range and verifies 206, exact Content-Range/total, stable final URL, identity encoding and unchanged validator before appending. Invalid checkpoints or responses are discarded and restarted from zero. Segmented transfers now stop cleanly on pause and atomically persist completed batch ranges after forcing their bytes to storage. Resume validates the saved staging file, original segment size and exact segment boundaries, then requests only missing ranges with the original final URL and If-Range validator. In-flight segments from a paused batch are not marked complete and are safely re-requested. The checkpoint store is now connected through the native runner and coordinator. Normal checkpoint metadata is durable and restored into the existing download list; private checkpoints remain memory-only and are discarded during private teardown. Segmented pauses now resume from durably completed batches; incomplete segments are re-requested. Cefrium remains the fallback path. Source-only implementation; Stage 8 verification remains pending.

## Tradeoffs

Higher concurrency can increase throughput when the server/network is the bottleneck, but can also increase CPU, memory, battery, thermal and network load. It cannot guarantee faster downloads. All levels must remain bounded, and the Fast level must not create unbounded workers or requests.

## Implementation status

The three levels and Balanced default are accepted. The global preference, Settings UI, bounded HTTP concurrency/segment-size policy, and session-wide torrent connection tuning are implemented in source. `NativeHttpDownloadRunner` selects single-stream for Off; Balanced/Fast attempt validator-backed segmentation and fall back to single-stream only when Range is unsupported or unsafe. The runner is now connected to the coordinator for eligible GET requests. Runtime measurement remains pending. The engine-neutral request capability, Cefrium profile binding, optional JNI/Rust Cookie argument, manual redirect helper, validated single-range/If-Range request parameters, redirect-disable behavior, allowlisted response metadata, bounded single-stream Kotlin worker, and standalone validator-backed segmented worker are implemented in source. The segmented worker requires `206`, `Accept-Ranges: bytes`, known length, a strong ETag or Last-Modified validator, stable final URL and exact per-segment metadata/byte counts. It uses bounded batches and positional writes, and returns unsupported when those conditions are not met so the caller can fall back to single-stream. Both workers are connected to the coordinator. Profile/private admission gates, native records/actions, single-stream pause/resume, normal checkpoint restoration and Cefrium fallback are source-integrated. Stage 8 runtime/performance verification remains pending. Durable normal-profile native download history is implemented with atomic per-record files for state transitions and terminal records; progress callbacks do not trigger disk writes, private records remain memory-only, and cookies/authentication are excluded. No build or test is authorized before Stage 8.

## Coordinator integration update (2026-12-26)

Eligible HTTP(S) GET downloads now enter the native manager after the existing destination-consent step. The manager uses the approved Off/Balanced/Fast runner, bounded queues, profile-scoped URL cookie retrieval, explicit redirect resolution, and the existing staging/publishing path. The original Cefrium callback remains undecided during the native attempt: native success cancels it; native failure hands the same staging destination back to Cefrium. POST and other non-GET requests remain on Cefrium. A response that looks like an unexpected HTML login page is not published as the requested file; it falls back to Cefrium while the original callback is still available. HTTPS-to-HTTP redirects are rejected by the native path and handed back to Cefrium.

The existing download list now displays native records and routes pause/resume/cancel/remove through the coordinator. Normal single-stream checkpoints are restored after process restart; private checkpoints and records remain ephemeral. Profile deletion blocks new native work and drains before deleting profile-owned state. Private-context teardown closes admission and drains before closing the incognito keeper. No build or test was run. Broader retry policy and all runtime/security/performance verification remain open. SAF publication now attempts provider-supported truncation on failure while retaining staged data for retry; provider behavior remains to verify. Durable normal-profile native download history is now persisted in atomic per-record files on state transitions and terminal changes, restored into the download list, and removed with records/profiles; progress callbacks do not cause disk writes and private records remain memory-only.


## Segmented completed-range checkpoint implementation (2026-12-26)

- The segmented worker now uses the stable staging-side `.part` path shared with startup recovery. A checkpoint records the original source/final URL, profile/operation identity, exact staging path and total length, identity encoding, validator, MIME type, original segment size and completed byte ranges.
- After each bounded batch succeeds, the worker forces the staging file before atomically saving that batch's exact ranges. It does not checkpoint partially written segments.
- Resume accepts only a matching staging file with the expected total length and segment-aligned, non-overlapping completed ranges. It retains the original segment size and validator even if the acceleration preference changes. Missing segments are fetched with Range and If-Range and checked for 206, exact Content-Range, total, final URL, encoding and validator.
- If a segment is unsafe or the resource validator changes, the partial file/checkpoint is discarded and the runner falls back to a fresh single-stream request. Explicit cancellation also discards it. Private checkpoints remain in-memory and are cleared at private teardown.
- Source-only implementation. No build or test was run; Stage 8 must verify pause races, process death between data sync/checkpoint/rename, validator changes, storage failures and throughput overhead.


## SAF destination write failure handling (2026-12-26)

- User-selected download destinations are obtained through ActivityResultContracts.CreateDocument. Publication uses truncating `wt` mode so retries replace any existing partial bytes.
- On copy failure, Caspian attempts to truncate the same newly created URI; it does not delete the selected document. The app-owned staging file and remembered destination remain available for retry.
- The display-name preference is intentionally retained after successful destination publication because existing Cefrium download records still use it in the Downloads list.
- This is source-only. Provider-specific truncate semantics remain a Stage 8 verification item.


## Retry policy refinement (2026-12-26)

- Native transfers do not automatically retry or back off. A failure while the original Cefrium callback is pending falls back to Cefrium; after callback ownership has ended, the record becomes Interrupted and the user can choose Resume.
- A resumed single-stream failure preserves only the prior verified offset: appended bytes from the failed attempt are truncated and synced back to that offset before retaining the checkpoint.
- A segmented failure preserves the last atomically saved completed ranges. Bytes written by the failed/uncheckpointed batch are not marked complete and are safely overwritten by full-range requests on the next Resume.
- Explicit cancellation, invalid checkpoints and unsafe Range/validator responses remain destructive or trigger a fresh single-stream fallback as appropriate. This avoids background retry loops and duplicate traffic while retaining already verified work.
- Source-only. Stage 8 must verify failure timing, process death, storage errors and repeat-resume behavior.
