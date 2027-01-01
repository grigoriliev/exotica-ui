# Proposal

## Why

The existing radial example demonstrates a scripted reading change. Developers need a
way to try their own ranges, compare appearances and see how a live binding behaves
as they resize the dial, without editing and recompiling the example.

## What Changes

- Add a separate JavaFX application in `showcase/javafx/` with one resizable
  `RadialGauge`, a value slider, paired range editors, animation toggle and
  light and dark dial themes.
- Show short Java examples alongside the preview. Explain invalid ranges in place
  and keep the last working preview interactive while the user corrects them.
- Document wrapper commands for launch and verification on Unix and Windows.
  Run showcase tests alongside the radial tests in the existing Linux and Windows jobs.
- Leave pressure support and component selection for Phase 2. Exclude custom
  skins, a theme editor, code generation, distribution packages and other platforms.

## Capabilities

### New Capabilities

- `javafx-showcase` covers the interactive preview, editing, feedback and usage examples.

### Modified Capabilities

- `java-build` adds showcase verification, CI coverage and a documented desktop launch sequence.

## Impact

The root reactor gains `dev.exoticaui:showcase-javafx`. It consumes the existing
`radial-gauge-javafx` library and JavaFX Controls, uses JUnit for tests and adds a
Maven launch plugin for the application. Contributors need the existing JDK 25
toolchain, Maven Central access on cache misses and a graphical session for interaction.

The radial API, shared behavior, test vectors and consumer dependencies stay unchanged.
The root README and architecture overview will distinguish the runnable application
from the planned pressure demonstration.
