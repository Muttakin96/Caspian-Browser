# Changelog

## 2026-12-24 — Architecture reset

- Began an architectural reset after identifying that the original architecture and roadmap omitted the user's explicit Rust requirement.
- Re-established Kotlin + native Android Views/XML for Android UI, platform APIs, tabs, profile registry, and lifecycle.
- Re-established Rust as a required core for performance-sensitive networking, regular HTTP/HTTPS download processing, network utilities, and media/stream/playlist processing.
- Kept Cefrium/Chromium behind an engine-neutral browser adapter; browser rendering and page execution are not moving into Rust.
- Recorded complete profile isolation across Kotlin and Rust, including explicit profile IDs on every Rust operation and no global active-profile routing state.
- Recorded one shared tab collection for normal and split-window browsing.
- Added the shared Download Acceleration setting to the plan: HTTP Range segmentation for regular downloads with safe single-stream fallback, and independent torrent peer/connection concurrency tuning.
- Deferred Tor completely for this implementation pass: no Arti, Orbot, bundled Tor daemon, settings, or routing code.
- Existing Kotlin/Cefrium/libtorrent4j source is now a candidate for audit and selective reuse, not automatically accepted as the revised architecture.
- No source implementation, build, or test was performed in this documentation pass.
