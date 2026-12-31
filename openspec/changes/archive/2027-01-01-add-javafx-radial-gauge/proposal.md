# Proposal

## Why

ExoticaUI has a verified Java build and a detailed pressure dial, but applications
still need a control that can display a live reading. A standalone radial gauge
will establish one tested mapping for the first JavaFX instrument and its future
specializations.

## What Changes

- Deliver `radial-gauge-javafx` as a separately consumable JavaFX control with
  one minimal vector design, light and dark styling, binding, accessibility,
  optional readout, warning zones and optional needle animation.
- Define shared behavior for a linear scale, atomic configuration, invalid
  readings, ticks, units and motion. Supply portable examples and toolkit tests.
- Support a subclass with its own JavaFX skin in a separate module. Give
  the control a usable 240 × 240 preferred size even with an unmanaged dial.
- Expose immutable ticks and a 1000-unit `RadialDial` for uniform layout,
  rotated artwork, upright labels, concentric arcs and synchronized needles
  driven by an observable angle. Verify the default skin and repeated skin
  replacement in an isolated consumer.
- Exercise the industrial dial's geometry as an ordinary configuration. With
  0–10, a −135° start and 270° sweep, 6.5 must land at +40.5° on a half tick.
  Include paired graduations, two scale arcs and a shadow with fixed offset
  in the design example. Keep industrial styling and defaults in Phase 2.
- Extend root verification to build and test the first real JavaFX module on
  Linux and Windows. Document targeted verification and independent consumption.

The [Phase 0 review](../../../../PROJECT_PLAN.md#phase-0-bootstrap) is complete.
This change covers the first [Phase 1 control](../../../../PROJECT_PLAN.md#phase-1-radial-gauge).
The showcase, pressure control and artwork packaging have separate milestones.
It excludes a generic rendering engine, configurable layer factories, an SVG
importer, a shared runtime module and other platforms.

## Capabilities

### New Capabilities

- `radial-gauge` defines scale geometry, displayed values, markings, zones and animation across platforms.
- `radial-gauge-javafx` defines the control and skin author APIs, native presentation, binding, lifecycle, accessibility and standalone distribution.

### Modified Capabilities

- `java-build` adds module verification, display requirements and CI coverage for toolkit tests to the existing wrapper guarantees.

## Impact

The first child under `foundations/radial-gauge/javafx/` introduces the
`dev.exoticaui:radial-gauge-javafx` artifact and
`dev.exoticaui.javafx.radialgauge` module. Consumers gain a public control
and immutable configuration types. Skin authors can use `RadialScale.ticks()`,
`RadialTick`, `TickType` and `RadialDial` without accessing the private default
skin. JavaFX Controls is its only direct runtime
dependency. The parent supplies the Java 25 baseline, JavaFX and JUnit versions.

The aggregator, CI workflow and checkout documentation will change. Toolkit
tests need a display, including a virtual display on headless Linux. Existing
wrapper commands stay available. There is no existing control API to migrate.
