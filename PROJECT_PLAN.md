# ExoticaUI project plan

**Beyond ordinary widgets.**

ExoticaUI is an open-source library of specialized controls and displays for existing GUI frameworks.
An application should be able to install one instrument, bind it to its data and style it using the
platform's own APIs. The same input should produce the same reading on every supported platform.

**First milestone** — Deliver two independently consumable JavaFX controls, `RadialGauge` and
`PressureGauge`, with an interactive showcase, tests, documentation and CI. The first proves the
scale and rendering model. The second proves that a specialized instrument can reuse it without
copying code or pulling in unrelated controls.

**Phase 0 reviewed.** The [review record](openspec/changes/archive/2026-12-31-bootstrap-javafx-build/tasks.md#phase-0-review-results)
covers the successful Linux and Windows builds and the remaining Windows environment check.
The [JavaFX radial gauge](foundations/radial-gauge/README.md) is the first [Phase 1](#phase-1-radial-gauge) control.

- [Roadmap](#roadmap)
- [Working with OpenSpec](#working-with-openspec)
- [First milestone](#first-milestone)
- [Milestone acceptance](#milestone-acceptance)
- [Architecture and distribution](#architecture-and-distribution)
- [Later phases](#later-phases)

## Roadmap

Each row suggests a reviewable change. Names are candidates until proposed. A phase can span
several changes. Use `openspec list` for active work and `openspec list --specs` for current capabilities.

| Phase | Suggested change | Depends on | Outcome |
| --- | --- | --- | --- |
| 0 | `bootstrap-javafx-build` | Existing OpenSpec configuration | A clean checkout builds locally and in CI. |
| 1 | `add-javafx-radial-gauge` | Phase 0 review | A standalone radial instrument renders a tested linear scale. |
| 1 | `add-javafx-showcase` | Radial control | A developer can resize, restyle and adjust a live gauge. |
| 2 | `add-javafx-pressure-gauge` | Radial control | A separate artifact provides pressure defaults and industrial styling. |
| 2 | `demonstrate-pressure-gauge` | Showcase and pressure control | Both controls work in the showcase and in independent consumer examples. |

Phases 0–2 form the first milestone. The VU meter, public release, Web and Compose work follow
separately. Defer other platforms, a custom rendering engine, full SVG parser, plugin system,
runtime discovery, visual designer, dashboard builder, code generation and advanced theming.

## Working with OpenSpec

### Where decisions live

| Question | Authoritative location |
| --- | --- |
| What should we work on next, and why? | This plan sets priorities, boundaries and milestone outcomes. |
| Which project conventions apply to changes? | [OpenSpec configuration](openspec/config.yaml) defines the `spec-driven` schema, context and artifact rules. |
| What behavior can consumers rely on today? | `openspec/specs/<capability>/spec.md` holds the current requirements and scenarios. |
| What will change and how will we check it? | `openspec/changes/<change>/` contains the proposal, capability deltas, design and tasks. |
| Why was an approach chosen? | The change's `design.md` explains local trade-offs. Record lasting decisions in `docs/adr/` and summarize the architecture in `ARCHITECTURE.md`. |
| What changed in the past? | `openspec/changes/archive/` preserves the change history. Use release notes for published versions. |

Treat component details below as inputs for proposals. Resolve disagreements with existing specs
through a reviewed delta. Keep task status in `tasks.md` and update this plan when priorities,
scope or milestone outcomes change. Avoid parallel contracts in component-local `spec.yaml` files.

### From proposal to archive

1. **Inspect and explore.** Read the relevant specs, open changes, code, tests and repository
   guidance. Check available tools. Use `openspec-explore` for unresolved design questions.
   Reuse existing capability paths. Choose a verb-led kebab-case name for a new change.
2. **Propose.** Use `openspec-propose` for one outcome. Review the artifacts below together
   before implementation. Resolve decisions that affect public behavior or architecture during
   review. If scope changes, use `openspec-update-change` to reconcile the artifacts.
3. **Apply.** Use `openspec-apply-change` on the selected change. Keep the build working, preserve
   unrelated edits and check off each task in `tasks.md` only after its verification succeeds.
4. **Verify.** Run strict validation, then check every affected scenario against tests or recorded
   observations. Check API compatibility, packaging, dependencies and examples where applicable.
   Report commands, actual results, skipped checks and remaining risks. Artifact validation alone
   cannot establish that the implementation works.
5. **Archive.** Once the work is verified, use `openspec-archive-change` to review and integrate
   the deltas into the main specs and move the change to the archive. Check the resulting specs
   and run `openspec validate --all --strict`. Use `openspec-sync-specs` separately only when
   verified deltas need to reach the main specs while the change remains open.

| Artifact under `openspec/changes/<change>/` | Review questions |
| --- | --- |
| `proposal.md` | Why now? Which components, platforms, capabilities, public APIs, modules and dependencies change? What is excluded or breaking? |
| `specs/<capability>/spec.md` | What observable behavior changes? Which defaults, constraints, invalid inputs, overflow cases and accessibility semantics apply? |
| `design.md` | Which structure, dependency direction, native APIs and resource packaging meet the requirements? What alternatives, trade-offs and compatibility risks matter? |
| `tasks.md` | Does each small, ordered checkbox include a way to verify it? Include unit and integration tests, docs, build and packaging checks alongside the work they cover. |

For a purely internal refactor, tooling or documentation change with no contract impact, set
`skip_specs: true` in the change's `.openspec.yaml` and explain why in the proposal. A documented
build command that contributors rely on is observable behavior and belongs in a spec.

### First proposal

The first change illustrates how to scope a request for an OpenSpec-enabled agent.

> Use `openspec-propose` to plan `bootstrap-javafx-build` from Phase 0 of PROJECT_PLAN.md.
> Specify the clean-checkout build and CI behavior under `java-build`. Include the Maven parent,
> wrapper, Java 25 baseline, documentation and ADRs. Exclude controls, showcase and empty modules.
> Stop after preparing the proposal, specs, design and tasks for review.

To work manually, start with the following commands from the repository root. Create the change
only if it isn't already active and the proposal skill hasn't created it.

```bash
openspec list
openspec list --specs
openspec new change bootstrap-javafx-build
openspec status --change bootstrap-javafx-build
openspec instructions proposal --change bootstrap-javafx-build
```

Write the requested artifact, then repeat `openspec instructions` with `specs`, `design` and
`tasks` as they become ready. The following commands validate the artifacts and show the
implementation instructions. Review the plan before starting the work.

```bash
openspec validate bootstrap-javafx-build --strict
openspec instructions apply --change bootstrap-javafx-build
```

### Example of a shared behavior delta

Use durable capability names. For example, `radial-gauge` owns the scale semantics and
`radial-gauge-javafx` owns binding, CSS and JavaFX lifecycle behavior. One change can update both.
A future Web implementation should reuse the shared scenarios and add only its platform contract.

The following excerpt could start
`openspec/changes/add-javafx-radial-gauge/specs/radial-gauge/spec.md`.

```markdown
## Purpose

Define how radial instruments map numeric readings to needle positions across platforms.

## ADDED Requirements

### Requirement: Linear needle position
The gauge SHALL clamp the reading to the scale bounds for needle placement and
map the result linearly from the start angle to the end angle.

#### Scenario: Reading above the maximum
- **GIVEN** a range of 0 to 100, a start angle of -135° and a clockwise sweep of 270°
- **WHEN** the reading is 120 and animation is disabled
- **THEN** the needle points to 135°
```

Use `SHALL` or `MUST` and at least one testable GIVEN/WHEN/THEN scenario per requirement.
Include a purpose for new capabilities. For existing ones, use the appropriate added, modified,
removed or renamed sections. Include the full updated requirement and all retained scenarios
when modifying behavior. Explain migration for removals.

## First milestone

### Phase 0 bootstrap

Establish a repeatable build for contributors. The baseline is Java 25 per
[the project configuration](openspec/config.yaml). Verify compatible Maven, JavaFX, JUnit and
plugin versions before pinning them. Document the supported JDK and JavaFX versions.

- Add the Maven Wrapper for Unix and Windows. Use `dev.exoticaui:exotica-ui-parent` at
  `0.1.0-SNAPSHOT` as the root parent and aggregator. Centralize encoding, compiler and test
  settings, dependency and plugin versions, metadata and module aggregation.
- Update [README.md](README.md) and [AGENTS.md](AGENTS.md) with verified prerequisites and
  build steps. Add `ARCHITECTURE.md` and keep contributor instructions consistent with this
  workflow.
- Record the reasons, alternatives and consequences for component-first organization, hybrid
  builds, component-level distribution, native rendering and language-independent contracts
  in `docs/adr/`.
- Configure GitHub Actions to check out the repository, select the JDK, cache Maven dependencies
  and run `./mvnw clean verify`. Surface failures. Add a virtual display or supported headless
  setup when JavaFX toolkit tests arrive.

**Review point.** Verify the wrapper from a clean checkout and check the CI result when available.
A parent-only build verifies the build setup. Compilation, toolkit tests and resource packaging
need real modules in Phase 1. Report files changed, decisions, checks, limitations and the next
proposed change. Stop for review before Phase 1.

### Phase 1 radial gauge

Build `radial-gauge-javafx` as both a public control and a reusable foundation. Start with one
minimal vector appearance. Keep the math testable independently of JavaFX rendering.

**Shared behavior.** Define the range, reading, start angle, sweep, major and minor ticks,
numeric scale labels, unit, warning zones, optional numeric readout and optional needle animation.
The zero angle points up and positive angles turn clockwise. For finite inputs and
`minValue < maxValue`, use this
linear mapping for the target position.

```text
displayValue = clamp(value, minValue, maxValue)
fraction     = (displayValue - minValue) / (maxValue - minValue)
angle        = startAngle + fraction * sweepAngle
```

For a start of −135° and a sweep of 270°, use these cases in the shared test vectors.

| Range | Input | Expected angle |
| --- | ---: | ---: |
| 0 to 100 | −20 | −135° |
| 0 to 100 | 0 | −135° |
| 0 to 100 | 50 | 0° |
| 0 to 100 | 100 | 135° |
| 0 to 100 | 120 | 135° |
| −100 to 0 | −50 | 0° |

Reject non-finite numeric inputs. Resolve the following in the proposal and scenarios before
implementing the API.

- Which defaults and angle limits apply? How are ticks generated deterministically?
- How are raw and displayed readings distinguished in the API, readout and accessible value?
- What happens on equal or reversed bounds, arithmetic overflow or invalid bound values?
  Is an atomic range update necessary to avoid invalid intermediate states?
- What happens when animation is disabled or a new reading arrives during movement?

**JavaFX behavior.** Provide observable, bindable properties, configurable preferred dimensions,
aspect-preserving resizing, CSS customization, light and dark appearances and accessible values.
Test direct and bound updates, layout, styling, animation and cleanup when skins are replaced.

**Showcase.** Add `showcase/javafx/` as a separate `showcase-javafx` application. Include a resizable
preview, value slider, range editors, animation toggle, theme selection and short usage examples.
Document how to launch it. Add component selection when the second instrument arrives.

### Phase 2 pressure gauge

Deliver `pressure-gauge-javafx` using the radial foundation. Specify pressure-specific behavior
in `pressure-gauge` and JavaFX-specific styling and API in `pressure-gauge-javafx`. Reference the
shared scale contract instead of repeating it.

| Proposed default | Value |
| --- | --- |
| Range and initial reading | 0 to 10, initially 0 |
| Unit label | `bar` |
| Start and clockwise sweep | −135° and 270° |
| Animation | Enabled, 250 ms |

Changing the label must leave the numeric reading unchanged. Include a scenario for relabeling
a reading of 6.5 bar. Provide an industrial appearance with packaged assets and reuse the existing
needle and scale rendering. Document the trade-off between a separate control and a preset if
the only difference turns out to be configuration. Changing the independent artifact goal
requires an explicit revision to the milestone.

Extend the showcase and demonstrate both controls in consumer examples. A typical JavaFX usage
example should exercise a live binding. The exact API is subject to the change review.

```java
PressureGauge gauge = new PressureGauge();
gauge.setUnit("bar");
gauge.setAnimated(true);
gauge.valueProperty().bind(sensor.pressureProperty());
```

## Milestone acceptance

Run the following checks from the repository root as the corresponding modules become available.

```bash
./mvnw clean verify
./mvnw -pl :radial-gauge-javafx -am clean verify
./mvnw -pl :pressure-gauge-javafx -am clean verify
openspec validate --all --strict
```

| Evidence | Acceptance criteria for Phases 0–2 |
| --- | --- |
| Build and CI | A clean checkout passes the wrapper build locally and on GitHub Actions. Both targeted builds succeed with their required dependencies. |
| Shared behavior | JUnit tests cover endpoints, midpoint, negative ranges, clamping, invalid inputs, tick generation and pressure defaults. Each shared scenario has a corresponding test or documented check. |
| JavaFX integration | Toolkit tests exercise property binding, disabled and enabled animation, resize, styling, accessibility, resource loading and listener cleanup. Run UI operations on the JavaFX Application Thread. |
| Independent consumption | Install the artifacts locally and build a separate consumer for each outside the checkout. Verify JPMS descriptors, dependency trees and packaged assets. Radial works alone. Pressure reuses radial. Neither brings in a showcase, unrelated control or unnecessary dependency. |
| Demonstration | Launch the showcase, switch controls, adjust the range and reading, resize the preview, switch themes and toggle animation. Confirm the displayed results against the scenarios. |
| Documentation | Run the documented examples. Include installation, defaults, binding, styling, preview, supported platforms and known limitations in component READMEs. Update the root catalogue and ADRs. Clearly identify planned features. |
| OpenSpec | Confirm the delivered behavior matches the integrated specs and the completed changes are archived. Record any gaps before declaring the milestone complete. |

## Architecture and distribution

### Component-first repository

Keep each instrument's platform implementations, assets, examples and test data together.
Create directories only when a change supplies real content. This is the intended layout as
the first milestone takes shape.

```text
exotica-ui/
├── openspec/
│   ├── config.yaml
│   ├── specs/<capability>/spec.md
│   └── changes/                    # active changes and archive/
├── pom.xml
├── .mvn/
├── mvnw
├── mvnw.cmd
├── foundations/radial-gauge/
│   ├── README.md
│   ├── tests/test-vectors.json
│   └── javafx/                     # pom.xml, sources, resources and tests
├── components/pressure-gauge/
│   ├── README.md
│   ├── assets/
│   ├── tests/test-vectors.json
│   └── javafx/
├── showcase/javafx/
├── docs/adr/
└── .github/workflows/
```

Add `web/` and `compose/` beside `javafx/` when those platforms begin. Build tools discover
modules here. Shared specs, assets and JSON test vectors remain independent of any build system.
Use vectors for concrete inputs and expected outputs derived from the shared scenarios. Run the
same cases on every implementation. Add visual baselines once rendering stabilizes, allowing
for differences in fonts, antialiasing, scale and rendering engines.

### Modules and dependencies

Dependencies form an acyclic graph. An arrow means "depends on". Layers are optional.

```text
application or showcase → optional bundle → component → foundation → platform core → core
```

- Consumers can depend directly on a component or public foundation. Publish one artifact per
  meaningful component per platform. Bundles declare dependencies without copying code.
- Foundations never depend on specialized instruments. Core modules never import components.
  Keep unrelated controls and different GUI platforms independent of one another.
- Extract `core-java` or `core-javafx` only when real consumers share math, geometry, animation or
  resource-loading logic. Keep JVM code out of language-independent contracts.
- Keep ordinary skins with their controls. Publish larger optional theme collections separately
  when their size or reuse justifies it.
- Use JPMS for JavaFX libraries. Export only public packages, avoid split packages and use
  `requires transitive` when consumers need the dependency through the public API. Verify
  modular and classpath use before release.

### Naming and public APIs

| Context | Convention | Examples |
| --- | --- | --- |
| Brand and repository | PascalCase brand, kebab-case repository | ExoticaUI, `exotica-ui` |
| Components, directories, assets and artifacts | kebab-case | `pressure-gauge`, `needle-shadow.svg`, `pressure-gauge-javafx` |
| Maven group and Java namespace | Provisional lowercase domain | `dev.exoticaui` |
| Java packages and JPMS modules | Lowercase segments | `dev.exoticaui.javafx.pressuregauge` |
| Classes, methods, properties and constants | Platform conventions | `PressureGauge`, `setValue`, `minValue`, `DEFAULT_MAX_VALUE` |
| Web packages and custom elements | Scoped packages and prefixed tags | `@exotica-ui/pressure-gauge`, `exotica-pressure-gauge` |

Preserve meaning across platforms while using idiomatic binding, lifecycle and state management.
For JavaFX, start with a `Control` and corresponding `Skin`. Prefer composition, keep rendering
internals private and release listeners and animations on disposal. Keep blocking work off the
JavaFX Application Thread. Introduce background threads, FXML or frameworks only for a clear need.

### Rendering and assets

Use native rendering. Avoid embedded browsers and cross-platform rendering dependencies.
On JavaFX, start with shapes, `SVGPath`, CSS and native animation. Use Canvas when justified.
Generate ticks, labels, values, warning zones, needle rotation and changing signals in code.

SVG is optional for static layers such as housings, faces, needles and hubs. Prefer
`viewBox="0 0 1000 1000"` for square assets. Document coordinates, layer IDs, bounds, pivots,
anchors, stacking order and themeable colors. JavaFX `SVGPath` accepts path data. Define a
supported subset before adding any pipeline for complete SVG documents.

Package shared resources through each platform's build from a single maintained copy. Published
artifacts must work without the repository or relative source paths. Prefer original artwork.
Check the licenses of dependencies, fonts and graphics against the repository's
[Apache License 2.0](LICENSE).

## Later phases

Treat each phase as a direction for future proposals. Introduce new toolchains and CI workflows
only with the corresponding implementations. Changes to shared specs, vectors, assets or
foundations should run checks for all affected platforms.

### Phase 3 — Analog VU meter

Add an independently consumable `VUMeter` with a configurable decibel scale, analog needle,
overload region, appearance and optional animation. Define the supplied reading and reference
level. Evaluate nonlinear scales and extract only proven common behavior. Extend the showcase
and documentation. Exclude raw audio processing. Make standards claims only after verification.

### Phase 4 — First JavaFX release

Target `0.1.0` using Semantic Versioning and a unified version for published modules. Review
public APIs, dependency trees, packaged resources, consumer examples, compatibility, release
notes and known limitations. Create `dev.exoticaui:exotica-ui-bom` to align Maven versions without
adding dependencies. Offer `dev.exoticaui:exotica-ui-javafx` as an optional aggregate.

Verify namespace ownership, licenses and publishing credentials before public distribution.
Target Maven Central for Java and Compose, and npm for Web. Keep secrets out of the repository
and defer automatic publishing until the release prerequisites are met.

### Phase 5 — Web

Introduce pnpm workspaces, strict TypeScript and tree-shakeable ES modules. Port the radial gauge,
pressure gauge and VU meter incrementally. Provide independent packages, framework-neutral APIs
and native Web Components with explicit registration. Use SVG DOM, Canvas, CSS and browser
animation APIs as appropriate. Run shared vectors, Vitest and browser tests with Playwright.
Deliver a browser showcase.

### Phase 6 — Compose Multiplatform

Introduce the Gradle Wrapper, Kotlin DSL, a version catalog and Kotlin and Compose Multiplatform
plugins. Port the same instruments using state-driven composables, Canvas, DrawScope, Path and
native animation. Verify shared vectors and target-specific behavior on supported Desktop,
Android, iOS and Web targets. Document the tested target matrix, build a showcase and follow
Kotlin Multiplatform publication conventions.

### Phase 7 — Expansion

Prioritize further instruments and controls by demonstrated demand. Candidates include linear
gauges, speedometers, tachometers, level meters, rotary knobs, faders, segmented and dot-matrix
displays, indicators, oscilloscopes, spectrum analyzers and navigation instruments. Consider
additional themes, interactive documentation, authoring tools, community contributions and
new platforms in separate proposals. Introduce machine-readable metadata or generation only
when a concrete consumer needs it and its consistency with OpenSpec can be verified.
