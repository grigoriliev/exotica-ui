# Design

## Context

The [proposal](proposal.md) introduces the first child of the Java 25 parent.
The parent manages JavaFX Controls 27.0.1.1 and JUnit Jupiter 6.1.3. The
bootstrap verified compilation in a disposable child. The current reactor
has no sources, toolkit suite or packaged library. Existing Linux and Windows
jobs run only the root wrapper build. The [industrial reference](../../../../components/pressure-gauge/assets/industrial/geometry.md)
is a complete, static example with a separate moving hand.

## Goals / Non-Goals

**Goals**

- Make a useful instrument with one public entry point and scale math that
  can run without starting JavaFX.
- Give applications the accepted sample, displayed target and instantaneous
  angle separately, so a sensor, readout and moving hand can agree.
- Prove that a second skin in another module can reuse scale and needle
  rendering while choosing its own artwork and stacking order.

**Non-goals**

- No production pressure classes, preset, image assets, plugin registry or
  layer factories. No input gestures, sensor transport, conversion or nonlinear scales.
- No showcase application, separate math artifact, publication or baseline
  screenshot suite in this change.

## Decisions

### 1. One independently usable library

Register `foundations/radial-gauge/javafx` in the root POM. Use the existing
parent via `../../../pom.xml`, its release, plugins and managed versions, and
the artifact ID `radial-gauge-javafx`. Declare JavaFX Controls directly and
JUnit Jupiter in test scope. Retain the versions tested by the parent to
isolate any new toolkit or packaging issue. Verify the effective POM and
dependency tree on JDK 25 before diagnosing platform failures.

The JPMS module `dev.exoticaui.javafx.radialgauge` exports the same-named
package with `RadialGauge`, `RadialScale`, `WarningZone`, `RadialTick`,
`TickType` and `RadialDial`. Use
`requires transitive javafx.controls` because `Control` is a public supertype.
Keep the default skin and implementation helpers in unexported packages. A separate core
would impose another artifact on the first consumer without a second
implementation to test its boundary. This follows ADRs
[0001](../../../../docs/adr/0001-component-first.md),
[0003](../../../../docs/adr/0003-component-distribution.md) and
[0004](../../../../docs/adr/0004-native-rendering.md). Record the decision to
support subclassing and composition through public drawing primitives in
`docs/adr/` during implementation. A preset alone cannot change graduation
geometry. Wrapping another control would require forwarding properties and
coordinating two control lifecycles.

### 2. Configure a whole scale

Use immutable records with component accessors matching the
[JavaFX contract](specs/radial-gauge-javafx/spec.md). Include zones in
`RadialScale` so bounds and their dependent settings change together. Two
separate bound setters can temporarily invert the range when changing from
0–100 to 100–200. One object property lets observers receive one valid
replacement. The cost is constructing a new record for a single edit.

Validate before publication. Reject non-finite inputs, reversed or empty
ranges and overflow in the computed span. Check positive counts and
`subdivisions <= 1000 / majorIntervals` before multiplying. The limits bound
the number of generated shapes and labels. Test the smallest representable
intervals for collapsed ticks. Restrict start and sweep to the
[shared limits](specs/radial-gauge/spec.md) so a full dial cannot assign
two endpoint labels to the same direction.

Generate one ordered sequence per drawing pass using `RadialScale.ticks()`.
Keep it in the skin until the scale changes. Compute interior tick values from the index
fraction and span, pin the endpoints to the supplied bounds and check strict
increase. Use the original index fraction for angles to avoid cumulative
addition error. Clamp raw input before subtracting the minimum, then compute
the fraction before multiplying by the sweep. Preserve the unwrapped angle
throughout the motion. Compare expected angles within 1e−9 degrees for
ordinary vector cases. Represent non-finite samples by named cases in JSON.

### 3. Separate accepted readings from motion

Expose JavaFX properties with conventional getters, setters and property
accessors. Use a validated double property for `value`, object property for
`radialScale`, string property for `unit` and boolean properties for
`animated` and `readoutVisible`. Expose the three derived readings as
read-only double properties. Validate primitive and boxed writes before
notifying observers, including boxed nulls. Keep normal JavaFX protection
against writing to a bound property.

For one-way binding, subscribe to the source, sample immediately and on each
change, and cache only accepted samples. Ignore an invalid sample without
disconnecting, coercing it to zero or writing upstream. Detach the prior
subscription on rebind or unbind and retain the accepted value. Use weak
observation with a strongly retained delegate on the gauge to avoid a
long-lived source retaining a discarded control. A listener that corrects
an already published value would expose transient invalid state and could
attempt a write to a bound property. Bidirectional validation is outside
this proposal.

On the JavaFX Application Thread, update the clamped display and target
immediately. A listener can synchronously publish a new scale or input.
Check the reading revision after each notification so an older update
cannot overwrite the newer one. A single control-owned transition drives `needleAngle` using
linear elapsed time. Sample the current position when retargeting. The
shortest circular route could cross the unused arc. Use the signed change
between unwrapped angles instead. A repeated target keeps its deadline.
Test time-dependent interpolation with controlled elapsed times and use
bounded waits for toolkit completion, avoiding assumptions about pulse rate.

Cancel and settle when animation is disabled, the scale changes, the skin
is removed or the gauge loses a showing window or a visible ancestor path. Follow changes
to each parent and its visibility and detach old listeners on reparenting. Any newly attached skin paints
the current angle. Dispose skin-owned bindings and callbacks without calling
`unbind()` on application properties. Keep all UI mutations on the FX thread.
Applications marshal background sensor updates before writing the source.

### 4. Native drawing and the industrial example

#### Proposed public API

Signature sketch for the exported package, with method bodies and imports
omitted. Each public type has its own source file. Record components supply
their usual accessors. The control keeps the application API independent of
the skin's scene graph.

```java
public record WarningZone(double from, double to) {}
public enum TickType { MAJOR, HALF, MINOR }
public record RadialTick(int index, double value, double angle, TickType type) {}

public record RadialScale(double minValue, double maxValue,
                          double startAngle, double sweepAngle,
                          int majorIntervals, int subdivisions,
                          List<WarningZone> warningZones) {
    public double angleFor(double value);
    public List<RadialTick> ticks();
}

public class RadialGauge extends Control {
    public RadialGauge();
    protected Skin<?> createDefaultSkin();

    public final double getValue();
    public final void setValue(double value);
    public final DoubleProperty valueProperty();
    public final RadialScale getRadialScale();
    public final void setRadialScale(RadialScale scale);
    public final ObjectProperty<RadialScale> radialScaleProperty();
    public final String getUnit();
    public final void setUnit(String unit);
    public final StringProperty unitProperty();
    public final boolean isAnimated();
    public final void setAnimated(boolean animated);
    public final BooleanProperty animatedProperty();
    public final boolean isReadoutVisible();
    public final void setReadoutVisible(boolean visible);
    public final BooleanProperty readoutVisibleProperty();

    public final double getDisplayValue();
    public final ReadOnlyDoubleProperty displayValueProperty();
    public final double getTargetAngle();
    public final ReadOnlyDoubleProperty targetAngleProperty();
    public final double getNeedleAngle();
    public final ReadOnlyDoubleProperty needleAngleProperty();
}

public final class RadialDial extends Group implements AutoCloseable {
    public static final double SIZE = 1000.0;
    public static final double CENTER = 500.0;

    public RadialDial(ObservableDoubleValue needleAngle);
    public void fit(double x, double y, double width, double height);
    public static Group atAngle(double angle, Node artwork);
    public static Group atPolar(double angle, double radius, Node artwork);
    public static Arc arc(double radius, double startAngle, double sweepAngle);
    public Group needle(Node profile);
    @Override public void close();
}
```

#### Drawing contract

Each skin owns one unmanaged `RadialDial`. The only live input it needs is
an observable angle in degrees, normally `gauge.needleAngleProperty()`.
A test or another instrument can supply a JavaFX double property directly.
The source supplies finite angles on the FX thread. The dial follows them
without clamping, converting readings or starting a second animation.

Set minimum 0 × 0, preferred 240 × 240 and maximum Double.MAX_VALUE in both
dimensions on `RadialGauge` as overridable defaults. This keeps sizing
stable across skin replacement. The default `SkinBase` size calculation
ignores unmanaged children. Let parents assign rectangular bounds and
pass the inset-adjusted content rectangle directly to `fit`.

- **Layout.** Reject non-finite arguments before changing the view.
  Use `s = max(0, min(width, height))` and replace the dial's dedicated
  affine transform on every fit. Scale by `s / SIZE` about the logical
  origin and translate by `(x + (width - s)/2, y + (height - s)/2)`
  in parent units. Scaling around the center of the artwork bounds could
  move the pivot when asymmetric artwork changes. A zero scale collapses
  the dial until the next positive fit.
- **Rotated artwork.** Supply fresh, unparented nodes with pivot (0, 0)
  and zero direction along negative Y. `atAngle` uses a fixed angle, so
  an indicator may sit between graduations. `needle` uses the current
  observable angle. Rotate about the local origin, then position it at
  (CENTER, CENTER). Keep this placement inside the returned group so
  its translateX and translateY remain available for fixed offsets.
- **Upright artwork.** `atPolar` anchors the center of the artwork's
  layout bounds at the polar point. Account for each minimum coordinate
  as well as half the extent. Recenter on bounds changes, including CSS
  font changes. For outlined digits the skin can adjust optical spacing
  within the supplied artwork.
- **Arcs.** Return an open, unfilled JavaFX `Arc` with both radii equal
  and center (CENTER, CENTER). Convert clockwise degrees from up into
  JavaFX angles with start `90 - startAngle` and length `-sweepAngle`.
  Use unwrapped endpoint differences for zones. The skin supplies strokes
  and adds every returned node in paint order.
- **Lifetime.** Use one shared rotation per dial and release its angle
  subscription on `close()`. Keep the last angle for existing profiles,
  reject new ones with `IllegalStateException` and allow repeated close.
  Other dials and source bindings stay live.

`SkinBase.getChildren()` exposes the control's child list. Install the
dial and register listeners in `install()` after the old skin has been
disposed. Remove the owned root, release helper bindings, close the dial
and call `super.dispose()` to retire registered listeners. Constructing a
replacement alone must leave the active view and subscriptions intact.

#### Minimal appearance

Lay out a uniform square inside the insets. Use a logical 1000-unit square
centered at (500, 500) as a convenient drawing space. For clockwise angle θ
in radians, offsets from the pivot are (r sin θ, −r cos θ). Lay down a face,
zone arcs, indexed ticks, upright labels, unit and optional readout, then
the hand and hub. Keep the unit and readout inside the ring of numerals
so a graduation at 180° stays readable. Rebuild scale geometry on configuration changes and
update only the affected text and rotation on ordinary readings. Use concise
decimal labels without trailing fractional zeros and increase precision if
neighboring labels collide numerically.

Use `atAngle` for each tick, `atPolar` for each major label, `arc` for
warning bands and `needle` for the moving profile. Keep the hub at the
center when the available rectangle changes.
Apply the [four CSS paints](specs/radial-gauge-javafx/spec.md) through
styleable properties and package a user-agent stylesheet under
`src/main/resources/dev/exoticaui/javafx/radialgauge/`. Resolve it through
the owning class. Test resource loading from the installed JAR after moving
outside the checkout. Using a source path would conceal packaging errors.

The industrial reference gives concrete geometry checks with M = S = 10.
At a reference hand radius of 283, the public angle and a fixed pivot predict
the following tip positions. The radius is a test fixture, independent of the
minimal skin's proportions.

| Raw input | Tick index | Target | Reference tip |
| ---: | ---: | ---: | ---: |
| 0 | 0 | −135° | (299.9, 700.1) |
| 5 | 50 | 0° | (500.0, 217.0) |
| 6.5 | 65 | 40.5° | (683.8, 284.8) |
| 10 | 100 | 135° | (700.1, 700.1) |

#### Phase 2 industrial pressure gauge integration

Illustrative only. The future `components/pressure-gauge/javafx/` module
would declare `requires transitive dev.exoticaui.javafx.radialgauge` because
its public control extends `RadialGauge`. The dependency runs from pressure
to radial. The skin and the artwork helpers below belong to pressure.

```java
public final class PressureGauge extends RadialGauge {
    public PressureGauge() {
        setRadialScale(new RadialScale(0, 10, -135, 270, 10, 10, List.of()));
        setUnit("bar");
        setAnimated(true);
        getStyleClass().add("pressure-gauge");
    }

    @Override protected Skin<?> createDefaultSkin() {
        return new IndustrialPressureGaugeSkin(this);
    }
}
```

The skin uses the [industrial coordinates](../../../../components/pressure-gauge/assets/industrial/geometry.md).
The excerpt omits imports and pressure-specific artwork helpers. Each
profile uses a separate node built from the same unrotated path data.
`unitAndReadout` follows the unit, display value and readout visibility.
`releaseTextBindings` releases only those helper bindings.

```java
final class IndustrialPressureGaugeSkin extends SkinBase<PressureGauge> {
    private final Group scaleLayer = new Group();
    private RadialDial dial;

    IndustrialPressureGaugeSkin(PressureGauge gauge) {
        super(gauge);
    }

    @Override public void install() {
        PressureGauge gauge = getSkinnable();
        dial = new RadialDial(gauge.needleAngleProperty());

        Group shadow = dial.needle(shadowProfile());
        shadow.setTranslateX(17);
        shadow.setTranslateY(10);
        dial.getChildren().addAll(housing(), face(), scaleLayer,
            unitAndReadout(gauge), fasteners(), shadow,
            dial.needle(needleProfile()), hub(), glass());

        rebuildScale(gauge.getRadialScale());
        getChildren().setAll(dial);
        registerChangeListener(gauge.radialScaleProperty(),
            ignored -> rebuildScale(gauge.getRadialScale()));
    }

    private void rebuildScale(RadialScale scale) {
        Group warnings = new Group();
        for (WarningZone zone : scale.warningZones()) {
            double from = scale.angleFor(zone.from());
            double to = scale.angleFor(zone.to());
            Arc band = RadialDial.arc(310, from, to - from);
            styleWarning(band);
            warnings.getChildren().add(band);
        }

        Arc outer = RadialDial.arc(265, scale.startAngle(), scale.sweepAngle());
        Arc inner = RadialDial.arc(258, scale.startAngle(), scale.sweepAngle());
        outer.setStroke(Color.web("#3c3a34"));
        outer.setStrokeWidth(3.5);
        inner.setStroke(Color.web("#d9514b"));
        inner.setStrokeWidth(3);

        Group marks = new Group();
        Group labels = new Group();
        List<RadialTick> ticks = scale.ticks();
        for (RadialTick tick : ticks) {
            marks.getChildren().add(RadialDial.atAngle(
                tick.angle(), pairedStrokes(tick.type())));
            if (tick.type() == TickType.MAJOR) {
                boolean end = tick.index() == 0 || tick.index() == ticks.size() - 1;
                labels.getChildren().add(RadialDial.atPolar(
                    tick.angle(), end ? 344 : 334, numeral(tick.value())));
            }
        }
        scaleLayer.getChildren().setAll(warnings, outer, inner, marks, labels);
    }

    @Override protected void layoutChildren(double x, double y, double w, double h) {
        dial.fit(x, y, w, h);
    }

    @Override public void dispose() {
        if (getSkinnable() == null) return;
        if (dial != null) {
            getChildren().remove(dial);
            releaseTextBindings();
            dial.close();
            dial = null;
        }
        super.dispose();
    }
}
```

`pairedStrokes` selects lengths by tick kind within the black 265–298 and
red 230–258 radial bands. Both strokes share one angle. The continuous
arcs meet the graduations at 265 and 258 even when there are no warning
zones. Only a scale change rebuilds this layer. For ordinary readings the
readout and moving profiles update while the hub, glass and printed
scale stay fixed.

```java
PressureGauge gauge = new PressureGauge();
gauge.valueProperty().bind(sensor.pressureProperty());
```

At 6.5 bar the hand settles on the paired half tick at index 65. Relabeling
to kPa leaves the reading and 40.5° angle unchanged. The shadow translation
stays outside rotation even during motion. See the [artwork notes](../../../../components/pressure-gauge/assets/industrial/DESIGN.md).
Phase 2 would package static artwork and credits from the pressure assets
in its own JAR and load them through the pressure class. The complete SVG
already contains a scale and hand, so using it as a background would
duplicate the live elements.

### 5. Accessible output

Expose `AccessibleRole.TEXT` for this read-only display. A slider role would
suggest an editing action. Provide numeric range and value attributes and a
default text description with the displayed value and unit. Notify changed
attributes on target, range or unit updates. Avoid announcements on every
animation pulse. Validate JavaFX attribute queries separately from any
manual screen reader checks.

### 6. Verification and distribution

Keep the shared cases in `foundations/radial-gauge/tests/test-vectors.json`
per [ADR 0005](../../../../docs/adr/0005-shared-contracts.md). Load them as a
test resource in JUnit, with any JSON reader confined to test scope. Use a
separate toolkit suite that starts JavaFX once per test JVM, runs scene work
on the FX thread and closes stages. Verify run counts and failures, including
a missing or entirely skipped toolkit suite.

Update `.github/workflows/java-build.yml` to include child POMs in caching,
provision Linux native dependencies and a virtual display (Xvfb), and use
a working Windows desktop session. Run the existing root wrapper commands
in both jobs and check Surefire results for actual executions. Preserve
failure output. A pure geometry job alone would miss CSS and lifecycle
failures. Document equivalent local display setup and the targeted command
in the checkout instructions. See the [build delta](specs/java-build/spec.md).

Install locally and run a minimal independent consumer twice, with the
gauge on the module path and on the classpath. Keep JavaFX available in
both launches. Inspect the module descriptor, dependency tree and packaged
CSS. No project-relative path or extra ExoticaUI runtime may be required.
In the modular consumer, also subclass the gauge and supply a skin using
simple shapes for the paired marks, both arcs, needle and shadow. Exercise
the reference geometry and replace the skin repeatedly while bound. Check
that each replacement leaves one root. This tests the public boundary
without shipping any part of the future pressure component.

## Risks / Trade-offs

- Public drawing primitives commit us to a coordinate system and lifetime
  for subscriptions. Verify both with the external skin and keep artwork,
  layer ordering and CSS choices local to each skin.
- Sweeps extending into the lower gap can intersect the industrial screws
  or unit. Preserve the foundation's scale limits and review clearances
  and supported industrial layouts with the real artwork in Phase 2.
- Dense labels on small dials → inspect endpoint clearance and document
  practical sizes for the tested configurations. The numerical count cap
  bounds work and cannot guarantee legibility at every size.
- Holding the last valid sample can conceal a failed sensor → document this
  behavior and leave data freshness indicators to the application.
- Platform text and pulse timing differences → compare geometry and final
  state across platforms. Reserve pixel comparisons for like-for-like renders.
- A live toolkit introduces display dependencies → surface initialization
  errors in CI and document how to run local checks without a physical display.

## Migration Plan

There is no installed gauge API to migrate. Introduce the child, workflow
checks and matching instructions together. Before release, rollback can
remove the new child and restore the parent-only verification and documentation
as one change. The pressure assets and existing wrapper versions stay intact.
