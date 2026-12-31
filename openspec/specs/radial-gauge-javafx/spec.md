# radial-gauge-javafx Specification

## Purpose

Let a JavaFX application bind a live reading to a standalone radial instrument, style the dial and expose its state to assistive technology.

## Requirements

### Requirement: Standalone public control
Consumers SHALL be able to use `dev.exoticaui:radial-gauge-javafx` independently on the classpath or module path. Module `dev.exoticaui.javafx.radialgauge` SHALL export the same-named public package, make JavaFX Controls transitively readable and keep skin internals private. The installed library SHALL provide its default appearance without access to the checkout or another ExoticaUI artifact at runtime.

#### Scenario: Modular consumer
- **GIVEN** an application outside the checkout requiring only the radial module for its gauge and JavaFX API access
- **WHEN** it creates a public no-argument `RadialGauge` as a JavaFX `Control` and places it in a scene
- **THEN** it compiles and displays the default styled gauge with no pressure, showcase or shared runtime module

#### Scenario: Classpath consumer
- **GIVEN** an independent classpath application with JavaFX available
- **WHEN** it uses the installed gauge JAR and applies CSS
- **THEN** the default stylesheet loads from the artifact and the scale and hand appear

### Requirement: Observable gauge properties
`RadialGauge` SHALL expose writable, one-way bindable JavaFX properties `value` (double), `radialScale` (RadialScale), `unit` (String), `readoutVisible` and `animated` (boolean), with standard JavaFX accessors. Read-only double properties `displayValue`, `targetAngle` and `needleAngle` SHALL expose the shared radial gauge's clamped value, target and actual position in degrees. The accepted raw reading is `value`.

#### Scenario: A listener changes the scale or reading
- **GIVEN** a gauge with animation off and a listener that expands the default range to 0 through 200 when the display reaches 100
- **WHEN** the raw input becomes 150
- **THEN** after the listeners return the display is 150 and both angles are 67.5°
- **AND** if a target listener changes the reading again, both angles reflect the latest reading

#### Scenario: Bound overshoot
- **GIVEN** a default gauge with `valueProperty()` bound to a source at 50
- **WHEN** the source changes to 120 on the JavaFX Application Thread
- **THEN** observers see value 120, displayValue 100, targetAngle 135 and needleAngle 135
- **AND** the source still contains 120

#### Scenario: Read during motion
- **GIVEN** a visible animated gauge at the default minimum
- **WHEN** the value changes to 100 and the needle has traveled halfway
- **THEN** displayValue is 100, targetAngle is 135 and needleAngle is 0

#### Scenario: Unbind and resume direct use
- **GIVEN** a gauge with a bound reading of 25
- **WHEN** the application unbinds, calls `setValue(75)` and changes the old source to 90
- **THEN** the gauge retains 75 and its target is 67.5°

### Requirement: Immutable scale configuration
The public `RadialScale(minValue, maxValue, startAngle, sweepAngle, majorIntervals, subdivisions, warningZones)` SHALL take four doubles, two ints and a list of immutable `WarningZone(from, to)` double pairs. It SHALL preserve an immutable copy and support `angleFor(double)` using the shared mapping. A single scale property update SHALL apply a valid configuration atomically.

#### Scenario: Configure the industrial reference
- **GIVEN** a default gauge with raw value 6.5
- **WHEN** the application installs a scale (0, 10, −135, 270, 10, 10, empty list) and sets unit to “bar”
- **THEN** the displayed needle and `angleFor(6.5)` both yield 40.5° with no intermediate invalid range
- **AND** the control shows one scale with 101 positions and 11 labels

#### Scenario: Defensively retain zones
- **GIVEN** a scale constructed with a mutable list containing one zone from 8 to 10 on a 0 through 10 range
- **WHEN** the application clears that list
- **THEN** the scale still exposes the original zone and its band remains visible

### Requirement: Public tick sequence
The exported package SHALL provide `RadialScale.ticks()` returning an immutable `List<RadialTick>` in ascending index order, including endpoints. Public record `RadialTick(int index, double value, double angle, TickType type)` and public enum `TickType` with `MAJOR`, `HALF`, `MINOR` SHALL expose the shared tick semantics without starting JavaFX.

#### Scenario: Inspect ticks outside a scene
- **GIVEN** the industrial reference scale and no toolkit
- **WHEN** a caller reads its ticks and attempts to remove the first entry
- **THEN** removal throws `UnsupportedOperationException` and the list retains 101 entries
- **AND** entries 0 and 100 are major, 65 is (65, 6.5, 40.5, HALF) and 66 is minor

### Requirement: Specialized controls and skins
An external module SHALL be able to extend `RadialGauge`, override protected `Skin<?> createDefaultSkin()` and install a JavaFX skin using only exported APIs. Binding, derived values, accessibility and animation SHALL remain control responsibilities across skin changes. The default skin SHALL remain internal.

#### Scenario: Replace the appearance in a consumer module
- **GIVEN** a visible animated subclass at 0 with its own skin in a module requiring only the radial module
- **AND** a bound reading starts a transition toward 5 on the reference scale
- **WHEN** the skin is replaced during animation and the bound reading then changes to 6.5 on the reference scale with unit bar
- **THEN** the new skin sees one transition to 40.5°, accessible text includes “6.5 bar” immediately and the old skin receives no further motion
- **AND** the consumer needs no extra exports, reflective access or private node lookup

### Requirement: Control sizing
`RadialGauge` SHALL default to minimum 0 × 0, preferred 240 × 240 and unbounded maximum dimensions across skins. Explicit JavaFX size overrides SHALL take precedence. The available rectangle may be non-square.

#### Scenario: Unmanaged dial in a layout container
- **GIVEN** a gauge with zero insets in an HBox with ample space and a skin whose only child is an unmanaged dial
- **WHEN** the parent queries sizes and lays out the gauge
- **THEN** each dimension reports minimum 0, preferred 240 and maximum Double.MAX_VALUE and the gauge receives 240 × 240 without growth constraints
- **AND** an explicit preferred size of 320 × 200 survives a skin replacement

### Requirement: Dial layout and placement
Exported `RadialDial` SHALL be an unmanaged JavaFX `Group` by default with public static final double constants `SIZE = 1000` and `CENTER = 500`. `fit(x, y, width, height)` SHALL map that logical square uniformly into the largest centered square in the supplied content rectangle, replacing the previous fit independently of artwork bounds. A nonpositive extent SHALL collapse the dial. Non-finite arguments SHALL raise `IllegalArgumentException` without changing the last fit.

#### Scenario: Asymmetric artwork and repeated layout
- **GIVEN** a dial fitted to (10, 20, 320, 200)
- **WHEN** artwork extending beyond the left edge is added and the same fit is applied twice
- **THEN** the pivot remains at (170, 120) before and after refitting and logical (0, 0) maps to (70, 20)

#### Scenario: Insufficient space and recovery
- **GIVEN** a fitted dial
- **WHEN** the width becomes zero or the height becomes negative
- **THEN** the dial occupies zero area without throwing
- **AND** fitting (0, 0, 240, 240) restores the pivot to (120, 120) and scale to 0.24

#### Scenario: Invalid layout arguments
- **GIVEN** a dial fitted to (0, 0, 240, 240)
- **WHEN** a caller supplies NaN for x or infinity for width
- **THEN** each call raises IllegalArgumentException and the pivot and scale remain (120, 120) and 0.24

### Requirement: Angular and upright artwork
Static `RadialDial.atAngle(double angle, Node artwork)` SHALL return a group rotating the artwork about local (0, 0) and placing that origin at (500, 500). Static `RadialDial.atPolar(double angle, double radius, Node artwork)` SHALL return a group keeping the artwork upright with its layout bounds centered at the radial anchor even as those bounds change. Both SHALL use degrees clockwise from up and accept angles independent of ticks.

#### Scenario: Place a marker between ticks
- **GIVEN** pivot-relative artwork with a tip at (0, −100)
- **WHEN** a caller places it at 90° without a scale
- **THEN** its origin maps to (500, 500) and its tip maps to (600, 500)

#### Scenario: Recenter after a font change
- **GIVEN** upright text placed at 180° and radius 251
- **WHEN** CSS changes the font size and the text changes from “bar” to “kPa”
- **THEN** after layout the center of the text's layout bounds remains (500, 751) in logical coordinates

#### Scenario: Place paired marks and upright labels
- **GIVEN** a skin using the reference scale and two strokes in one mark at index 65
- **WHEN** it places labels at radius 344 for endpoints and 334 otherwise and fits the dial into (10, 20, 320, 200)
- **THEN** both strokes point at 40.5° and the pivot maps to (170, 120)
- **AND** the 5 label maps to center (170, 53.2) and the endpoint labels stay upright at 68.8 units from the mapped pivot

#### Scenario: Refit after a scale replacement
- **GIVEN** a skin that replaces its marks and labels from the new scale on each scale change
- **WHEN** the reference scale changes to four major intervals with one subdivision and the dial is refitted into (0, 0, 180, 300)
- **THEN** only five major marks and five labels remain and the pivot maps to (90, 150)

### Requirement: Concentric arcs
Static `RadialDial.arc(double radius, double startAngle, double sweepAngle)` SHALL return a JavaFX `Arc` centered at (500, 500) with equal radii, open ends and no fill. It SHALL follow the scale convention of zero up and positive sweeps clockwise. Callers control stroke width and paint.

#### Scenario: Industrial scale arcs
- **GIVEN** the reference scale with no warning zones
- **WHEN** a skin creates arcs of radii 265 and 258 with start −135° and sweep 270°
- **THEN** both arcs start on the first graduation, pass through (500, 235) and (500, 242) respectively and end on the final graduation
- **AND** neither arc crosses the gap below the pivot

#### Scenario: Warning arc across the downward direction
- **GIVEN** a 0 through 100 scale starting at 120° with sweep 120° and a zone from 25 to 75
- **WHEN** the skin creates an arc of radius 310 from the mapped start and the difference of the mapped angles
- **THEN** the arc travels clockwise from 150° through (500, 810) to 210°

### Requirement: Synchronized needle profiles
`RadialDial(ObservableDoubleValue needleAngle)` SHALL accept an observable angle in degrees independently of a control. `needle(Node profile)` SHALL return a group rotating a pivot-relative profile at the current angle about (500, 500). All profiles SHALL follow the same updates immediately, leaving the returned groups' translations available for offsets along the fixed dial axes.

#### Scenario: Observable angle without a gauge
- **GIVEN** a dial constructed with a SimpleDoubleProperty at −135° and a profile with tip (0, −283)
- **WHEN** the source changes to 0°, a second identical profile is added and the source changes to 40.5°
- **THEN** the first tip starts at (299.9, 700.1), both coincide at (500, 217) when the second joins and both finish at (683.8, 284.8) to one decimal place

#### Scenario: Shadow during motion
- **GIVEN** a needle and a separate shadow profile with outer translation (+17, +10) and a stationary hub
- **WHEN** the needle passes 0° and reaches 40.5°
- **THEN** the shadow tip remains (+17, +10) from the needle tip in logical coordinates and the hub stays centered

### Requirement: Dial disposal
`RadialDial` SHALL implement `AutoCloseable`. Its idempotent `close()` SHALL release the angle subscription and freeze existing profiles without modifying the source or other dials. Adding a needle after closure SHALL throw `IllegalStateException`.

#### Scenario: Retire one of two dials
- **GIVEN** two dials following one bound angle at 40.5°
- **WHEN** the first closes twice and the source changes to 135°
- **THEN** the first stays at 40.5°, its subscription is gone and the second reaches 135° with the source binding intact
- **AND** calling `needle` on the closed dial raises IllegalStateException

### Requirement: Direct and bound validation
Invalid direct inputs to an unbound property, invalid configuration construction and non-finite arguments to `angleFor` SHALL raise `IllegalArgumentException`. Null readings, scales, units, zone lists and zone entries are invalid. An invalid sample from a one-way binding SHALL leave the last accepted property and derived state intact, keep the binding live and allow the next valid update. The gauge SHALL never write corrections to the source.

#### Scenario: Reject invalid direct writes
- **GIVEN** an unbound default gauge showing 25
- **WHEN** a caller sets NaN through `setValue`, writes infinity through `valueProperty().set`, assigns a null scale or unit, or constructs a reversed scale
- **THEN** each attempt raises the specified exception and leaves the gauge showing 25 on its original scale

#### Scenario: Continuously bound input recovers
- **GIVEN** a gauge showing 25
- **WHEN** it binds to an initially NaN reading followed by infinity and then 75
- **THEN** the first two samples leave the accepted value at 25 without a false value change
- **AND** the binding remains active and the last sample moves the display to 75

#### Scenario: Bound configuration recovers
- **GIVEN** an existing scale bound to a configuration source
- **WHEN** the source emits null and then a valid replacement
- **THEN** observers see only the valid replacement and its recomputed display state

### Requirement: Native layout and styling
The default skin SHALL render a native vector dial centered in the largest square inside its content bounds, honor JavaFX preferred sizing and redraw after resize. Style class `radial-gauge` SHALL default to light and support an additional `dark` class. CSS paints `-exotica-face`, `-exotica-ink`, `-exotica-needle` and `-exotica-warning` SHALL customize the corresponding surfaces without changing the mapping.

#### Scenario: Rectangular layout
- **GIVEN** zero insets and a requested preferred size of 320 by 200
- **WHEN** the control receives that size and later 180 by 300
- **THEN** the dial squares have sides 200 and 180 with centers (160, 100) and (90, 150)
- **AND** the labels remain upright and a midpoint hand on the default scale continues to point up

#### Scenario: Keep a downward graduation clear of the readout
- **GIVEN** a 360 × 360 gauge with a 0 through 100 range, 45° start, 270° sweep and four major intervals
- **WHEN** the numeric readout shows 75
- **THEN** its text bounds do not overlap the 50 label below the pivot or the other scale numerals

#### Scenario: Restyle a live gauge
- **GIVEN** a light gauge with a visible warning band, unit and readout
- **WHEN** the application adds `dark`, overrides the four paints and reapplies CSS
- **THEN** the face, marks and lettering, hand and warning band use the overrides while position and values stay fixed
- **AND** removing the overrides reveals the dark appearance and removing `dark` restores the light appearance

### Requirement: Static artwork during motion
For reading changes alone, the default skin and the documented alternate skin SHALL retain their static artwork and update only the readout and moving profiles.

#### Scenario: Ordinary reading updates preserve static artwork
- **GIVEN** a skin with a housing, scale, labels, unit, readout, needle, shadow and glass
- **WHEN** only the reading changes from 5 to 6.5 on the reference scale
- **THEN** the readout updates and the moving profiles turn together while the same housing, ticks, arcs, labels, unit and glass remain attached in their original positions

### Requirement: Accessible reading
The gauge SHALL report a read-only text role with `AccessibleAttribute.VALUE`, `MIN_VALUE`, `MAX_VALUE` and `TEXT`. Numeric queries SHALL expose the shared display value and current bounds. Default accessible text SHALL include the displayed number and any unit. Relevant changes SHALL notify accessibility clients even when the numeric readout is hidden.

#### Scenario: Query during animation
- **GIVEN** a hidden readout, unit “bar”, a 0 through 10 range and animation enabled
- **WHEN** a bound source changes from 5 to 12
- **THEN** before the hand settles, queries yield value 10, minimum 0, maximum 10 and text containing “10 bar”
- **AND** changing the unit updates the text without changing the numeric value

### Requirement: Scene and skin lifecycle
Control mutation, binding updates and toolkit operations SHALL occur on the JavaFX Application Thread. With either default or specialized skins the control SHALL stop animation on hiding the gauge, any ancestor or its window, scene detachment or skin disposal during removal or replacement, settle at the latest target and release obsolete listeners. Restoring a view SHALL show the current input without replaying stale motion or losing application bindings.

#### Scenario: Hide a container and move the gauge
- **GIVEN** an animated gauge inside a visible container in a showing window
- **WHEN** an ancestor becomes invisible during motion and the reading changes while hidden
- **THEN** the hand settles immediately and the restored view shows the latest target
- **AND** after reparenting, only the current ancestors affect motion

#### Scenario: Hide and reconnect
- **GIVEN** a visible moving gauge
- **WHEN** the window is hidden or the gauge leaves the scene, the input changes twice and the view returns
- **THEN** no hidden transition continues and the restored pointer shows the latest target immediately

### Requirement: Skin ownership
The default skin and the documented alternate skin SHALL attach their dial only on installation, detach it on disposal and release their own subscriptions. Constructing a replacement SHALL leave the installed view intact.

#### Scenario: Construct a replacement without installing it
- **GIVEN** a gauge displaying a bound reading through its installed skin
- **WHEN** another skin is constructed for that gauge and the reading changes before installation
- **THEN** only the installed dial is attached and it continues to display the live reading

#### Scenario: Replace skins repeatedly
- **GIVEN** a gauge with an installed dial and a bound source
- **WHEN** three fresh skins are installed successively and the source changes after each installation
- **THEN** exactly one dial root remains attached after each replacement, all retired roots are detached and only the active skin receives updates

#### Scenario: Replace an animating skin
- **GIVEN** a visible gauge bound to a live reading with animation in progress
- **WHEN** the skin is disposed and a fresh default skin is installed
- **THEN** the old skin stops receiving updates, the current target is shown and the next source change drives one transition
