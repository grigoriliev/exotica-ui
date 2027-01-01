# Spec Delta

## Purpose

Let developers explore a working JavaFX instrument and learn how to reproduce its behavior in their own applications.

## ADDED Requirements

### Requirement: Live radial preview
The showcase SHALL open directly on a live `RadialGauge` with its standard scale, empty unit, visible numeric readout, light appearance and animation off. A labeled slider spanning the active range SHALL drive the reading through a live binding. Interactive controls SHALL have accessible names and support keyboard operation.

#### Scenario: First launch
- **GIVEN** a new session
- **WHEN** the window opens
- **THEN** the editors and slider bounds show 0 and 100, the slider and dial read 0 and the hand points to −135°
- **AND** the Light theme is selected and animation is unchecked

#### Scenario: Adjust a reading
- **GIVEN** the initial preview
- **WHEN** the user moves the slider to 50 and then to 100
- **THEN** the readout and accessible value follow 50 and 100 immediately and the needle points to 0° and 135° respectively

#### Scenario: Keyboard operation
- **GIVEN** the preview has keyboard focus
- **WHEN** the user navigates by keyboard through the controls
- **THEN** the slider, minimum, maximum, Apply action, animation toggle and theme selector each expose their purpose and can be operated without a pointer

### Requirement: Apply both bounds together
The showcase SHALL accept signed decimal bounds with a dot separator and optional exponent. Only an explicit Apply action SHALL commit both edits together using the existing radial scale constraints. The slider SHALL adopt the new bounds and supply the previous reading clamped to them. The preview SHALL retain its theme and animation setting.

#### Scenario: Keep a reading inside the new range
- **GIVEN** the initial range with reading 50
- **WHEN** the user edits the minimum to 25 and maximum to 75
- **THEN** the live scale and slider still span 0 to 100 until Apply
- **AND** applying makes both span 25 to 75 with reading 50 and the hand pointing up

#### Scenario: Move between disjoint ranges
- **GIVEN** a dark animated preview at 50 on the initial range
- **WHEN** the user applies −100 to 0
- **THEN** the slider, raw input, readout and accessible value become 0 and the hand settles at 135°
- **AND** applying 2.5 to 7.5 next moves all four readings to 2.5 and the hand to −135° with dark appearance and animation still selected

### Requirement: Recoverable range errors
The showcase SHALL explain invalid edits in visible text, retain the drafts for correction and keep the last valid scale, slider bounds and reading until the user changes them. A successful correction SHALL clear the error.

#### Scenario: Reject invalid text and scales
- **GIVEN** the initial range at 50
- **WHEN** the user applies a blank or malformed field, NaN, infinity, equal bounds, reversed bounds, an overflowing span (−1e308 to 1e308) or indistinguishable graduations (1 to 1.0000000000000002)
- **THEN** each attempt leaves the preview at 50 on 0 to 100 with an explanation of the failed constraint and both edits still visible

#### Scenario: Continue after rejection
- **GIVEN** the rejected draft 10 to 5 on the initial scale
- **WHEN** the user moves the slider to 25, corrects the maximum to 4e1 and applies
- **THEN** the preview responds to 25 before correction and retains 25 on 10 to 40 afterwards with no remaining error

### Requirement: Preview motion
The animation toggle SHALL control the existing radial needle animation while the numeric and accessible readings continue to follow the slider immediately.

#### Scenario: Stop during travel
- **GIVEN** a visible preview at 0 on the initial range
- **WHEN** the user enables animation and moves the slider to 100
- **THEN** the readout and accessible value show 100 while the hand travels toward 135°
- **AND** disabling animation mid-travel immediately settles the hand at 135° and subsequent slider changes move it directly

### Requirement: Resize and restyle the preview
The dial SHALL resize with the available preview area and support Light and Dark themes without resetting the active controls or losing the live binding.

#### Scenario: Compare appearances at different sizes
- **GIVEN** a light preview at −50 on −100 to 0 with animation enabled
- **WHEN** the user selects Dark, resizes the preview from wide to tall and returns to Light
- **THEN** the face and markings change appearance and return to their original colors, and the circular dial stays centered and fits the shorter dimension
- **AND** the reading remains −50 with the hand upright, and moving the slider to 0 still animates to the maximum

### Requirement: In-application examples
The showcase SHALL provide short selectable Java examples for creating a radial gauge, binding a live reading and configuring its scale and appearance using public APIs.

#### Scenario: Learn from the preview
- **GIVEN** the running application
- **WHEN** a developer reads the examples and uses them in a JavaFX scene with the indicated imports and prerequisites
- **THEN** the examples compile and demonstrate a gauge responding to its source and a configured scale and appearance without private APIs or test classes
