# 0002. Use each platform's build tools

## Decision

Use the Maven Wrapper and one parent POM for JavaFX. Introduce pnpm for Web
and the Gradle Wrapper for Compose only when those implementations begin.
Keep shared inputs independent of any build system.

## Rationale

Each ecosystem has its own dependency resolution, packaging and testing tools.
A contributor working on the first JavaFX control should only need the Java
toolchain.

## Alternative

One build tool could provide a single entry point, but it would also need to
manage other platforms' tools, caches and release conventions.

## Consequences

List real Java modules in the root aggregator and centralize their versions
and defaults there. Future platforms need separate build entry points and CI
jobs. Each build will need to package shared resources from their maintained
location and verify loading from an installed artifact.
