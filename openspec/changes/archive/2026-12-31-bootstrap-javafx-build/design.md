# Design

## Context

The checkout contains planning documents and OpenSpec configuration. There is no existing POM, wrapper, CI workflow or Java source tree to migrate. The [build contract](specs/java-build/spec.md) applies before any JavaFX module exists.

## Goals / Non-Goals

**Goals**

- Keep local and CI tool selection consistent and make the first real module responsible only for its own dependencies.
- Distinguish evidence for version selection from the checks the root lifecycle actually runs.

**Non-goals**

- No sample module, JPMS descriptor, display server, packaged resource or published artifact. Introduce toolkit infrastructure with the first toolkit tests.

## Decisions

### Select versions against JDK 25

Use JDK 25 for Maven locally and in CI and set the compiler release to 25. A release setting alone cannot establish the running JDK on a POM-only build. Check `java -version` and the wrapper's `--version` output. Make no compatibility claim for other JDKs.

Before committing pins, check upstream compatibility information for stable Maven, Maven Wrapper, OpenJFX, JUnit Jupiter and plugin releases. Prefer a supported JavaFX release tested on JDK 25 over assuming matching major numbers guarantee compatibility. In a disposable project outside the repository, use the candidate toolchain to compile a JavaFX type reference and run a simple Jupiter assertion through Surefire. Record the exact versions and results. Compare the final effective POM with the tested configuration. This checks resolution, compilation and test discovery without creating a permanent example or starting the toolkit.

### Use one root POM and one Maven distribution

- Generate `mvnw`, `mvnw.cmd` and `.mvn/wrapper/maven-wrapper.properties` with the official wrapper. Pin the distribution URL and verified SHA-256 checksum. Preserve Unix execute permission and script line endings. This removes reliance on a contributor's Maven version at the cost of a first-run download.
- Set `pom.xml` to `dev.exoticaui:exotica-ui-parent:0.1.0-SNAPSHOT` with `pom` packaging, project and license metadata, UTF-8 source/report encoding, compiler release and test defaults. Pin lifecycle plugins including Clean, Compiler and Surefire in plugin management. Manage JavaFX and JUnit versions in dependency management so children opt in explicitly.
- Keep aggregation in the parent and add module entries only with real projects. Separate parent and aggregator POMs would add coordination without independent lifecycles. Future JavaFX libraries inherit settings and declare their own dependencies. The parent has no runtime dependencies.

### Exercise the checked-in launchers

Use `.github/workflows/java-build.yml` on pushes and pull requests. Run the required Unix command on Linux and exercise `mvnw.cmd clean verify` under Windows Command Prompt in a second job. The extra runner checks script behavior that a Linux-only workflow misses. Both jobs check out the revision, select JDK 25, enable Maven caching keyed from the POM, print wrapper version information and propagate the verification exit status. Avoid conflicting Java versions in local and CI instructions. No display is needed yet.

### Document boundaries before adding code

Keep setup and supported versions in `README.md`. Align `AGENTS.md` with those commands, the OpenSpec review process and the limits of parent-only verification. In `ARCHITECTURE.md`, distinguish existing paths from planned ones and illustrate the future dependency direction from showcase to components to foundations. Describe public-only JPMS exports and transitive requirements only for dependencies exposed through public APIs.

Write five records under `docs/adr/` with rationale, alternatives and consequences.

| Decision | Alternative and trade-off |
| --- | --- |
| Group by component | Platform-first trees simplify platform navigation but separate related assets and tests. |
| Use hybrid builds | A single tool reduces build entry points but constrains native tooling. Start with Maven alone. |
| Distribute by component and platform | A monolith simplifies version coordination but brings unrelated controls into applications. |
| Render with native APIs | A shared renderer reduces duplication but adds runtime dependencies and complicates platform integration. |
| Share language-independent contracts | Platform-specific specs alone can drift. Shared OpenSpec scenarios and future test vectors require coordination. |

## Risks / Trade-offs

- A warm cache can hide missing prerequisites → repeat clean-checkout checks with empty caches and record download requirements.
- Managed versions can drift from the tested combination → compare local and CI tool versions and repeat the disposable check when changing pins. Phase 1 must verify real modules, toolkit behavior and packaging.
- Hosted checks may be unavailable during local work → record pending results explicitly and inspect the first available run.

## Migration Plan

Land the wrapper, parent, workflow and matching documentation together after review. No consumer migration is required. If the bootstrap must be rolled back, revert these files together so instructions and CI stay aligned.
