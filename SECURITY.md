# Security Review Guidelines

Use this file as supplementary repository-specific security-review guidance.

## Review priorities

- Treat browser content, downloaded files, extensions or integrations, intents, deep links, and inter-process messages as untrusted unless validated.
- Review navigation, origin checks, file/content access, JavaScript bridges, custom schemes, downloads, and external-app handoffs for privilege escalation and cross-origin data exposure.
- Verify profile isolation across cookies, cache, local storage, permissions, history, downloads, and private sessions. Check cleanup and lifecycle transitions.
- Review Cefrium integration and engine configuration for unsafe defaults, exposed debugging interfaces, insecure certificate handling, and unintended access to local resources.
- Review JNI and Rust FFI boundaries for input validation, lifetime/ownership mistakes, panic or exception propagation, unsafe blocks, data races, and memory/resource leaks.
- Check secrets, OAuth tokens, credentials, and sensitive browsing data for secure storage, redaction, and accidental logging or backup exposure.
- Check network and download code for TLS validation, redirect handling, MIME/content validation, path traversal, partial-file handling, integrity, and safe fallback behavior.
- Check dependency, native build, and packaging changes for supply-chain risk, untrusted sources, unnecessary permissions, and license/notice obligations.

## Finding requirements

- Report only concrete, plausible vulnerabilities introduced or materially worsened by the change.
- State the affected asset, attacker capability, preconditions, impact, and exact file/line.
- Distinguish exploitable vulnerabilities from defense-in-depth recommendations; do not inflate severity.
- Never recommend disabling certificate validation or weakening origin/profile boundaries as a workaround.
- Do not expose credentials, tokens, private browsing data, or unsafe exploit instructions in review comments.
- If the diff lacks enough context, identify the missing evidence instead of claiming a confirmed vulnerability.
- An incomplete or failed security review is never a clean result.
