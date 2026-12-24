# Arcane Browser

An Android-first browser project focused on performance, flexibility, customization, modularity, and privacy.

## Current project decisions

- **Project name:** Arcane Browser
- **Repository:** `Muttakin96/Arcane-Browser` (private)
- **Initial platform:** Android
- **Selected initial browser engine:** Cefrium
- **Engine architecture:** Engine-agnostic boundary; Cefrium is the first implementation, not the architecture itself.
- **UI approach:** Native Android Views with XML layouts; Jetpack Compose is not part of the initial plan.
- **Proposed application ID:** `com.revivelabs.arcanebrowser`.
- **Backend:** No backend is currently planned.
- **iOS:** A possible future platform, not part of the initial implementation scope.

## Project status

The repository is at the foundation stage. Product architecture, Android baseline, package identity, module layout, and build configuration must be verified and documented before implementation choices are treated as final.

See [the roadmap](docs/ROADMAP.md), [architecture notes](docs/ARCHITECTURE.md), and [decision records](docs/DECISIONS/).

## Documentation policy

Documentation is maintained alongside implementation. Planned, experimental, and implemented behavior must be clearly distinguished. Update the relevant documentation whenever code or project decisions change.

## Development

Setup and build instructions will be added after the Android toolchain, Gradle configuration, and supported Android baseline are selected and verified.
