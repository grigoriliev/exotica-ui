# Tasks

## 1. Module and linear scale

- [x] 1.1 Confirm JDK 25 and Maven 3.9.16 with `./mvnw --version`. Register `foundations/radial-gauge/javafx` in the parent and add its POM, JPMS descriptor and public scale types. Inspect the effective POM and compile the module to verify release 25, JavaFX Controls 27.0.1.1 and JUnit Jupiter 6.1.3.
- [x] 1.2 Implement immutable `RadialScale` and `WarningZone` validation. Cover invalid bounds, overflow, angles, nulls, count limits, collapsed ticks, immutable zone copies, touching and overlapping intervals with JUnit construction tests.
- [x] 1.3 Implement clamping, `angleFor` and immutable `RadialScale.ticks()` with public `RadialTick` and `TickType`. Add `foundations/radial-gauge/tests/test-vectors.json` and a JUnit reader in test scope. Run the [shared scenarios](specs/radial-gauge/spec.md) for endpoints, overshoot, negative ranges, non-finite values, unwrapped angles, fractional labels and warning boundaries without starting JavaFX. Verify index order, angle, value, kind and rejected list mutation.
- [x] 1.4 Add the 0–10 configuration to the vectors and document the angle convention and example in the foundation README. Check all 101 positions, tick classes, 11 labels and the four [reference tips](design.md#4-native-drawing-and-the-industrial-example) to one decimal place with radius 283. Run these tests without reading the pressure component's files.

## 2. JavaFX control and toolkit verification

- [x] 2.1 Add a toolkit test fixture with bounded startup, FX thread dispatch and window cleanup. Exercise a real scene under a local display or Xvfb and confirm that a startup error fails the suite with a diagnostic.
- [x] 2.2 Provide displays and dependencies in the Linux and Windows jobs, update Maven caching for child POMs and check reports for executed logic and toolkit tests. Exercise the [CI failure scenarios](specs/java-build/spec.md) with a failed startup and missing toolkit results. Verify that neither can pass silently.
- [x] 2.3 Update checkout instructions and architecture status for the child module, native prerequisites and display setup. Run the documented root and targeted wrapper commands on a configured checkout and confirm both test groups execute.
- [x] 2.4 Implement `RadialGauge` properties, accepted-value validation and derived state. Test [direct and bound updates](specs/radial-gauge-javafx/spec.md), initial invalid sources, boxed nulls, recovery, rebinding, unbinding, raw overshoot and disjoint atomic scale replacement on the FX thread.
- [x] 2.5 Implement accessible role, text, bounds, value queries and change notifications. Test clamping and unit changes with a hidden readout. Document validation, thread ownership and one-way binding in the public API and compile a minimal binding example.
- [x] 2.6 Support subclassing and overriding `createDefaultSkin()` with the [proposed signatures](design.md#proposed-public-api). Confirm a test subclass inherits binding, validation, derived values and accessibility. Record the extension boundary in an ADR and link it from the architecture overview.

## 3. Native presentation

- [x] 3.1 Implement unmanaged `RadialDial` with `SIZE`, `CENTER` and `fit`. Verify [layout](specs/radial-gauge-javafx/spec.md#requirement-dial-layout-and-placement) with insets, asymmetric bounds, repeated fits, zero and negative space, recovery and rejection of non-finite inputs.
- [x] 3.2 Implement `atAngle` and `atPolar`. Test a marker between ticks, paired graduations, two label radii, upright centering after CSS and text changes, and refitting after a scale replacement without stale marks.
- [x] 3.3 Implement `arc`. Check open, unfilled geometry and caller styling for the [two scale arcs and warning arc](specs/radial-gauge-javafx/spec.md#requirement-concentric-arcs), including endpoint alignment and passage through the downward direction.
- [x] 3.4 Implement `RadialDial(ObservableDoubleValue)`, `needle` and `close`. Exercise initial angle, synchronization, fixed outer translations and disposal without a control. Run the full motion checks in task 4.4.
- [x] 3.5 Set [control sizing defaults](specs/radial-gauge-javafx/spec.md#requirement-control-sizing) and build the private skin using the public primitives. Check an unmanaged dial in an HBox, caller overrides across skins, the default view, endpoint and half-tick alignment, the 80–100 warning arc, relabeling 6.5 without conversion and both rectangular layouts. Check that ordinary samples preserve static node identity in the default and alternate skins.
- [x] 3.6 Package the user-agent stylesheet and implement light, dark and four paint overrides. Apply and remove styles on a live scene, check the resulting paints and unchanged angles and inspect the built JAR for its stylesheet.
- [x] 3.7 Add a preview, sizing guidance and runnable styling and alternate skin examples to the foundation README. Check the default and dense scales at 128, 240 and 360 px and record observed legibility limits. Link the component from the root catalogue and verify links.

## 4. Motion and lifecycle

- [x] 4.1 Implement immediate and timed movement. Add elapsed-time cases to the shared vectors and test the 125 ms reversal, 250 ms completion, unchanged clamped target, scale replacement and disabling mid-flight with controlled time.
- [x] 4.2 Connect motion to the scene and skin lifecycle. Run toolkit tests for actual movement, immediate readout and accessible target, hide and restore, detachment, skin disposal and replacement. Confirm retired listeners stop firing and application bindings survive.
- [x] 4.3 Document animation, interruption and visibility semantics. Run the example with a second reading during motion and verify that the exposed angle continues from the current position and settles at the new target.
- [x] 4.4 Verify [observable needle profiles](specs/radial-gauge-javafx/spec.md#requirement-synchronized-needle-profiles) with a standalone double property and a second profile added during use. In a synthetic skin check all four tips at radius 283, fixed (+17, +10) shadow offset and stationary foreground. Close one of two dials twice, check subscription removal, frozen profiles, rejected new needles and continued motion on the other dial.
- [x] 4.5 Exercise [skin installation and replacement](specs/radial-gauge-javafx/spec.md#requirement-scene-and-skin-lifecycle). Construct a replacement without installing it, then replace three times including during motion. Verify one attached root each time, detached retired roots, listener cleanup, immediate accessible text, preserved bindings and one transition per new target.

## 5. Independent consumption and final checks

- [x] 5.1 Run `./mvnw clean verify` and `./mvnw -pl :radial-gauge-javafx -am clean verify` from the root. Check both suites, the JAR descriptor and exports with `jar --describe-module` and the runtime graph with `./mvnw -pl :radial-gauge-javafx dependency:tree`. Confirm no pressure, showcase, test or shared runtime artifacts leak into the library.
- [x] 5.2 Use `./mvnw -pl :radial-gauge-javafx -am clean install` and run the README examples outside the checkout with modular and classpath consumers. Confirm default CSS loads from the installed JAR and both consumers show the same reading.
- [x] 5.3 Run a documented subclass and alternate skin in an isolated JPMS consumer requiring only the radial module. Reproduce the [Phase 2 example](design.md#phase-2-industrial-pressure-gauge-integration) with synthetic shapes, paired marks, both arcs and two synchronized profiles. Bind 6.5, check index 65 at 40.5°, change unit and repeatedly replace the skin. Verify one attached dial, an unexported default skin and no extra module flags, private lookups, pressure classes or assets.
- [x] 5.4 Run `openspec validate add-javafx-radial-gauge --strict`. Review the diff against all three deltas, match each scenario to a test or recorded observation and report actual Linux and Windows results, unavailable checks and remaining limitations separately.

## 6. Review follow-up

- [x] 6.1 Preserve the latest reading and scale when a derived property listener writes during an update. Test both a range expansion and a changed input.
- [x] 6.2 Keep the default readout clear of the scale numerals. Check live text bounds on a 45° start and 270° sweep and inspect the preview.
- [x] 6.3 Settle animation when an ancestor hides. Exercise nested visibility, reparenting and changes to a former ancestor.
- [x] 6.4 Remove assumptions about intermediate pulse counts. Verify delayed completion with a controlled clock and rerun the wrapper builds and external consumers.

## Verification record

### Linux

JDK 25.0.4, Maven Wrapper 3.9.16, JavaFX 27.0.1.1 and a local graphical
session. Both `./mvnw clean verify` and
`./mvnw -pl :radial-gauge-javafx -am clean verify` passed with 7 logic and
16 toolkit tests, zero skipped. Strict validation passed separately.

| Scenarios | Tests or observations |
| --- | --- |
| Bounds, angles, count limits, collapsed ticks, immutable zones and overlaps | `RadialScaleTest.limits`, `zoneValidationAndCopy` |
| Mapping, negative range, overshoot, non-finite samples, unwrapped angles, fractional and dense ticks | `sharedMapping`, `denseScale` and `RadialToolkitTest.displayedAndAccessibleTargets` |
| Timed reversal, completion, repeated target, disable, scale replacement and interruption between pulses | `motionWithControlledClock`, `retargetBetweenPulsesPreservesPublishedAngle` |
| Direct writes, binding recovery, unbind, disjoint range, hidden readout and unit changes | `directAndBoundReadings`, `atomicScaleAndAccessibleReading`, `displayedAndAccessibleTargets` |
| First view, sizing, fit, insets, invalid bounds, recovery, marker placement, labels and refitting | `sceneLayout`, `fitAndUprightLabels`, `pairedAppearance` |
| Paired marks, concentric arcs, warning band, static artwork, CSS overrides and restoration | `pairedAppearance`, `concentricArcs`, `liveStylesAndWarning`, `sceneLayout` |
| Standalone profiles, shadow, disposal and retained source binding | `independentNeedles`, `pairedAppearance` |
| Live animation, immediate accessible target, hide, detach, uninstalled and replaced skins | `visibleMotionAndReconnection`, `replaceSkinsDuringMotion` |
| Listener-driven range and sample changes | `listenerExpandsRangeDuringDisplayUpdate`, `listenerChangesReadingDuringTargetUpdate` |
| Readout placement across downward graduations | `downwardGraduationClearsReadout` at 360 px with 270° and 120° sweeps |
| Ancestor visibility, reparenting and scale replacement | `motionFollowsCurrentAncestorsOnly`, `equalScaleReplacementSettlesButInvalidBindingDoesNot` |
| Delayed first pulse | `delayedFirstPulseCompletesMotion` samples at 500 ms. Live checks await completion and check monotonicity without requiring intermediate frames. |
| Missing display and absent toolkit coverage | Startup failed with an explicit display diagnostic. The CI report check returned exit 1 for both missing and entirely skipped toolkit results. |
| Module boundary and runtime dependencies | `jar --describe-module` showed one export and transitive JavaFX Controls. `dependency:tree` showed only JavaFX at runtime. The JAR includes CSS and excludes test and example classes. |
| Independent use | After targeted `clean install`, the README launches outside the checkout retained the visible angle on interruption and settled at 6.5 bar and 40.5°. Both loaded the packaged light face (#f5f8fa) in a separate check. |
| External subclass | An isolated module requiring only the radial library checked tick 65, paired marks, arcs, fixed shadow offset, relabeling to kPa, three skin replacements, a single live root and the unexported default skin. |

The component README records visual checks at 128, 240 and 360 px.
JDK 25 warned about native access from JavaFX Graphics. Launches succeeded
without additional access flags.

### Unavailable checks

Windows and the hosted GitHub Actions jobs were unavailable locally. The
workflow configures both jobs, but this record covers local Linux execution
only. Accessibility checks used JavaFX queries. Screen reader announcements
were not tested.
