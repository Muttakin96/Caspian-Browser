# Security and privacy

**Status:** Initial principles; this is not a completed threat model or security audit.

## Principles

- Treat web content, downloads, redirects, and external intents as untrusted input.
- Request only permissions needed for a user-visible feature.
- Keep profile browsing data isolated according to the documented profile model.
- Do not silently weaken TLS or certificate validation.
- Keep private browsing data out of persistent history and other ordinary profile stores as specified by its behavior contract.
- Make proxy and Tor routing failures fail closed for profiles configured to require that routing.
- Do not claim DRM, paywall, authentication, or access-control bypass capabilities.
- Avoid logging sensitive browsing data, credentials, or full URLs unnecessarily.

## Required design work

Before implementing privacy-sensitive features, document the threat model, data flows, storage locations, permission requirements, failure modes, and verification cases.

Security claims must be supported by implementation review and tests. This document does not certify the application as secure.
