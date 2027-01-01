# Design

## Context

The reactor currently builds one library. Its test-only `GaugeDemo` runs outside
the checkout as an independent consumer. Keep that check independent of the
application. The [JavaFX contract](../../specs/radial-gauge-javafx/spec.md)
already provides the binding, immutable scale, CSS, resizing and motion we need.

## Goals / Non-Goals

Exercise the exported API as a developer would, with one source of readings and
one live preview. Keep draft edits local to the application. Avoid a second scale
model, rendering code, a control registry or a dependency on test sources.

## Decisions

### Application boundary and launch

Aggregate `showcase/javafx/pom.xml` in the root POM. Use the existing parent,
project version, release 25, JavaFX Controls 27.0.1.1 and test-only JUnit Jupiter
6.1.3 to match the tested radial stack. Declare direct dependencies on the radial library and JavaFX Controls in the
application. Module `dev.exoticaui.javafx.showcase` requires `javafx.controls`
and `dev.exoticaui.javafx.radialgauge`. Export only the application entry package
to `javafx.graphics` for JavaFX startup. No library requires the application.
This follows ADRs 0001–0004 without a new architectural decision.

Pin `org.openjfx:javafx-maven-plugin:0.0.8` in parent plugin management and
configure its modular main class only in the application. This version's run goal
invokes process-classes and accepts a module-qualified entry point. Test it on
JDK 25 with the actual dependencies before accepting the launch instructions.

From the root, install the parent and library with
`./mvnw -pl :radial-gauge-javafx -am clean install`, then run
`./mvnw -pl :showcase-javafx javafx:run`. Repeat installation after library changes.
This costs a local install but avoids applying the launch goal to every project
selected by `-am` or constructing OS-specific module paths. Keep launch outside
the verification lifecycle.

### One view and one source

Build the scene in Java on the JavaFX Application Thread. Give a StackPane the
growing preview area and put labeled native controls and selectable example text
in a scrollable side panel. Bound the minimum window size so the dial can still
use its recommended 240 px square. Reuse the packaged default skin and toggle
its `dark` class. Scope theme changes to the dial. Rebuilding the scene would
discard focus and bindings.

Bind `gauge.valueProperty()` to the slider and `animatedProperty()` to the
checkbox. Enable the numeric readout explicitly to show the target during motion.
Let the gauge own its animation. Use view-scoped handlers, unbind and detach
listeners when retiring the view, and allow normal JavaFX exit on window close.
Keep the short examples static and test their Java statements against the public
API. Generating source on every input change would add a second formatting path.

### Commit a complete range

Treat both text fields as drafts until Apply. Parse trimmed decimal values with
a dot separator and optional exponent. Construct one candidate `RadialScale`
from both bounds and the current angles, intervals, subdivisions and zones.
Delegate span and graduation validation to that constructor. Explain parse or
scale errors beside the fields and keep drafts available for correction.

After validation, save the old slider reading and clamp it to the new bounds.
Expand the slider limits to encompass both ranges before narrowing them so
disjoint edits cannot force an unintended intermediate endpoint. Set the final
slider value and install the new scale once in the same FX event before layout.
Scale replacement settles any motion. The application chooses a new input when
the slider can no longer represent the old one. The gauge itself still retains
raw input on scale replacement as specified by
[the shared contract](../../specs/radial-gauge/spec.md).

### Verification

Run the new module's JUnit logic and shown-stage tests with the existing
Surefire configuration. Extend the report check in `.github/` to require both
showcase suites alongside both radial suites on Linux with Xvfb and on Windows.
Check actual wrapper and plugin startup separately on a desktop. Inspect the
installed radial descriptor, dependency tree and CSS using the existing external
consumer instructions, since a reactor launch alone can hide packaging mistakes.

## Risks / Trade-offs

- Stale local snapshot → Document the install step next to launch and test with
  a fresh local Maven repository.
- Long numbers can crowd dial labels → Retain the component's documented sizing
  limits and check representative positive, negative and decimal ranges.
- Pulse timing differs between CI hosts → Check immediate readout and final
  settlement with bounded waits off the FX thread. Leave interpolation timing
  to the existing radial tests.
