# Tasks

## 1. Java 25 build and contributor setup

- [x] 1.1 Select JDK 25 and check candidate Maven, wrapper, JavaFX, JUnit and plugin releases against upstream compatibility information. Record versions and evidence from a disposable external build that compiles a JavaFX reference and reports at least one passing Jupiter test.
- [x] 1.2 Generate both wrapper scripts and configuration. Verify the distribution checksum, Unix executable bit and line endings. Compare `./mvnw --version` and `mvnw.cmd --version` against the selected Maven and JDK versions.
- [x] 1.3 Add the root parent and aggregator. Run `./mvnw help:effective-pom` and check `dev.exoticaui:exotica-ui-parent:0.1.0-SNAPSHOT`, POM packaging, metadata, UTF-8, release 25, test settings, managed versions and absence of child modules or runtime dependencies. Run `./mvnw clean verify` from the root.
- [x] 1.4 Check **Unavailable distribution** in a disposable copy with an empty wrapper cache and an unreachable distribution URL. Confirm a download error and nonzero exit. Verify the real wrapper configuration is unchanged.
- [x] 1.5 Update `README.md` and `AGENTS.md` with prerequisites, supported JDK and JavaFX versions, download needs, both wrapper commands and OpenSpec review steps. Check **Interpreting a successful bootstrap** against the effective POM and explain why compilation, toolkit tests and resource packaging remain unverified by the root build.
- [ ] 1.6 Check **First run on Unix** and **First run on Windows** in clean checkouts with empty caches and no system Maven on PATH. Follow the documented steps verbatim. Record successful `./mvnw clean verify` and `mvnw.cmd clean verify` runs and matching Maven versions.

## 2. Continuous verification

- [x] 2.1 Add `.github/workflows/java-build.yml` for pushes and pull requests. Check workflow syntax and inspect both jobs for checkout, JDK 25, Maven caching, version output and platform-specific root commands. Document the CI checks in the README and compare them with the workflow.
- [x] 2.2 Check **Build without a cache hit** using a fresh runner or a local workflow runner with an empty cache. Verify the cache miss, JDK and Maven versions and successful root build in logs.
- [x] 2.3 Check **Failed verification** with a controlled failing wrapper command in a disposable workflow run. Confirm the job fails and logs expose the command output. Check that the committed workflow has no failure injection or error suppression.

## 3. Architecture and decision records

- [x] 3.1 Write five ADRs under `docs/adr/` covering component-first organization, hybrid builds, component-level distribution, native rendering and language-independent contracts. Check that each records reasons, alternatives and consequences.
- [x] 3.2 Add `ARCHITECTURE.md` and link the ADRs and contributor docs. Check local links, compare current paths with the checkout and verify planned dependency directions and JPMS boundaries against the project plan.

## 4. Phase 0 review

- [x] 4.1 Run `openspec validate bootstrap-javafx-build --strict` and repeat `./mvnw clean verify` from a clean checkout. Inspect hosted CI results when available. Record each result separately and identify pending or unavailable checks.
- [x] 4.2 Review the diff for Phase 0 scope. Report changed files, decisions, checks and limitations, including why module-specific and isolated library consumer checks do not yet apply. Identify `add-javafx-radial-gauge` as the next proposal and stop for review.

## Verification notes

- The disposable child project used Oracle JDK 25.0.4, Maven 3.9.16, JavaFX Controls 25.0.5.1 and JUnit Jupiter 6.1.3. Compiler 3.16.0 compiled a reference to `Control.class` with release 25. Surefire 3.7.0 ran one passing test with no skips. Clean 3.5.0, Resources 3.5.0 and Jar 3.5.1 ran in the same build. The probe did not initialize the toolkit.
- Checked the [JavaFX 25 requirements](https://openjfx.io/highlights/25/), [JUnit requirements](https://docs.junit.org/current/overview.html) and Apache plugin requirements including [Wrapper](https://maven.apache.org/tools/wrapper/maven-wrapper-plugin/plugin-info.html) and [Surefire](https://maven.apache.org/surefire/maven-surefire-plugin/plugin-info.html). Wrapper 3.4.0 generated both scripts. The Maven ZIP matched its published SHA-512 before computing the pinned SHA-256.
- `./mvnw help:effective-pom` confirmed the parent coordinates, managed versions, UTF-8, release 25, module-path setting and absence of child modules or direct dependencies. `./mvnw clean verify` passed in the workspace and in two fresh Linux Git clones with empty caches and no system Maven on PATH. The clones preserved executable mode and LF for `mvnw` and CRLF for `mvnw.cmd`. An unreachable URL in a disposable copy produced a distribution installation error and exit 1.
- `actionlint` passed. A local Linux push simulation with `act` logged cache misses for Maven and its wrapper, Temurin 25.0.5.1, Maven 3.9.16 and a successful build. A simulated pull request with a malformed POM in a temporary clone failed with exit 1 and showed the POM error in the Linux step.
- `openspec validate bootstrap-javafx-build --strict` and local documentation link checks passed.

## Phase 0 review results

- The [bootstrap Windows job](https://github.com/grigoriliev/exotica-ui/actions/runs/52987439531) reported misses for both Maven caches. The documented Command Prompt commands ran Maven 3.9.16 from the wrapper distribution on Temurin 25.0.5.1 and the build passed.
- The [JavaFX upgrade run](https://github.com/grigoriliev/exotica-ui/actions/runs/52987861891) at `5844396` passed on Linux and Windows with the same Maven and Java versions. Both jobs restored the wrapper cache. This completes the version comparison in 1.2.
- A fresh Linux clone of `5844396` passed `./mvnw --version` and `./mvnw clean verify` with empty wrapper and dependency caches, no Maven on PATH, Oracle JDK 25.0.4 and Maven 3.9.16.
- Task 1.6 remains open only for a Windows run with system Maven confirmed absent from PATH. The hosted logs confirm the wrapper distribution was used. They do not establish which other executables were on PATH.
- The reviewed changes cover the parent, wrappers, Git settings, CI, documentation, OpenSpec and five ADRs. The parent build verifies setup only. A separate disposable child compiled and loaded JavaFX Controls 27.0.1.1 on JDK 25. Toolkit and library packaging checks await real modules.
- Phase 0 review is complete. The next proposal is `add-javafx-radial-gauge`.
