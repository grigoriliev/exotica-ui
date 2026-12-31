# Proposal

## Why

ExoticaUI has no build command or CI check. Establishing one repeatable Java 25 build now lets contributors verify their setup before the first JavaFX control arrives.

## What Changes

- Add the Maven Wrapper for Unix and Windows and a root parent and aggregator at `dev.exoticaui:exotica-ui-parent:0.1.0-SNAPSHOT`.
- Verify compatible Maven, JavaFX, JUnit and build plugin versions before pinning them. Centralize metadata, encoding, compilation, test settings and version management in the parent.
- Run `./mvnw clean verify` on GitHub Actions with JDK 25, Maven caching and visible failures.
- Update `README.md` and `AGENTS.md` with verified setup and commands. Add `ARCHITECTURE.md` and decision records for component organization, hybrid builds, distribution, native rendering and shared contracts.

## Capabilities

### New Capabilities

- `java-build`: Contributors can verify a clean checkout with the wrapper and see the result of the same build in CI.

### Modified Capabilities

## Impact

Contributors need JDK 25 and network access for uncached downloads. The wrapper supplies Maven. JavaFX and JUnit versions are managed for future modules. No library, public API, consumer dependency or compatibility change ships in Phase 0.

The build covers the root POM only. Controls, showcase code, placeholder modules, other platform builds and publishing are out of scope. Stop for review before Phase 1.
