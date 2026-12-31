# radial-gauge Specification

## Purpose

Give radial instruments a common way to turn a numeric reading into a position, scale markings and accessible display across platforms.

## Requirements

### Requirement: Initial display
A new radial gauge SHALL use a linear range of 0 to 100, input 0, start −135°, clockwise sweep 270°, ten major intervals and five equal subdivisions per interval. It SHALL start with an empty unit, no warning zones, no numeric readout and animation off.

#### Scenario: First view
- **GIVEN** a gauge with no overrides
- **WHEN** its first view appears
- **THEN** the hand points down and left at −135° and the scale shows 11 upright numbers from 0 to 100 with 40 intervening ticks
- **AND** there is no unit, warning band, separate readout or initial movement

### Requirement: Atomic scale replacement
A gauge SHALL accept the bounds, angles, interval counts and zones as one scale. Bounds must be finite with minimum below maximum and a finite span. Start must be in [−180°, 180°) and sweep in (0°, 360°), both finite. The gauge SHALL reject invalid replacements in full and retain the prior valid state. A valid replacement immediately repositions the hand using the retained input.

#### Scenario: Move to a disjoint range
- **GIVEN** the default scale with raw input 150
- **WHEN** the range changes to 100 through 200 in one operation
- **THEN** the displayed reading changes from 100 to 150 and the target becomes 0° without an intermediate range

#### Scenario: Invalid bounds and overflow
- **GIVEN** the default scale showing 50
- **WHEN** proposed bounds are (5, 5), (10, 0), (NaN, 1), (0, +infinity) or (−1e308, 1e308) with an overflowing binary64 span
- **THEN** each attempt leaves the scale at 0 through 100 and the hand at 0°

#### Scenario: Distinct endpoints
- **GIVEN** a valid scale
- **WHEN** a replacement uses start 180°, start −181°, sweep 0°, sweep −90°, sweep 360° or a non-finite angle
- **THEN** the replacement is rejected and all previous settings remain in force

### Requirement: Linear target and reading
The gauge SHALL retain the last accepted finite input as the raw reading and clamp it to the inclusive range for display. With zero up and positive angles clockwise, the target SHALL be start + sweep × ((display − min) / (max − min)), without wrapping. The optional readout and accessible value SHALL report the displayed target immediately, independently of needle motion. Non-finite input SHALL leave the last accepted reading and target unchanged.

#### Scenario: Clamp before computing a fraction
- **GIVEN** the default scale with the readout visible
- **WHEN** inputs are −20, 0, 50, 100 and 120 in sequence
- **THEN** the raw readings are −20, 0, 50, 100 and 120
- **AND** the readout and accessible values are 0, 0, 50, 100 and 100 with angles −135°, −135°, 0°, 135° and 135°

#### Scenario: Negative range
- **GIVEN** the range −100 through 0 with default angles
- **WHEN** the input becomes −50
- **THEN** the displayed value is −50 and the target is 0°

#### Scenario: Cross the downward direction
- **GIVEN** a 0 through 100 scale with start 120° and sweep 120°
- **WHEN** the input becomes 75
- **THEN** the target is 210° and the maximum corresponds to 240°

#### Scenario: Recover after a bad sample
- **GIVEN** a valid input of 50 on the default scale
- **WHEN** NaN, positive infinity and negative infinity arrive in turn
- **THEN** the raw and displayed readings remain 50 and the target remains 0°
- **AND** the next finite input of 75 sets the target to 67.5°

### Requirement: Indexed tick marks
The gauge SHALL divide the sweep into N = M × S equal steps for positive integer major interval count M and subdivisions S, with M ≤ 100 and N ≤ 1000. At index i from 0 to N inclusive the fraction is i/N. Multiples of S SHALL carry upright numeric labels at the corresponding scale values. Interior halfway ticks for even S SHALL be distinct from ordinary minor ticks. Invalid counts or indistinguishable adjacent binary64 tick values SHALL invalidate the scale.

#### Scenario: Dense dial with a half step
- **GIVEN** a 0 through 10 range with default angles, M = 10 and S = 10
- **WHEN** the scale is drawn for input 6.5
- **THEN** its 101 positions are spaced 2.7° apart, with 11 major labels, 10 half ticks and 80 ordinary minor ticks
- **AND** inputs 0, 5, 6.5 and 10 align with indices 0, 50, 65 and 100 at −135°, 0°, 40.5° and 135° respectively

#### Scenario: Major marks only
- **GIVEN** a 0 through 1 scale with M = 4 and S = 1
- **WHEN** the scale appears
- **THEN** the five labeled values are 0, 0.25, 0.5, 0.75 and 1 with no intermediate marks

#### Scenario: Invalid or excessive tick requests
- **GIVEN** a working gauge
- **WHEN** a scale requests (M, S) of (0, 1), (10, −1), (101, 1), (100, 11) or (10, 2147483647), or divides 1 through 1.0000000000000002 into two steps
- **THEN** the prior scale stays intact and no partial set of ticks appears

### Requirement: Consistent graduations across appearances
Each tick SHALL have one index, value, unwrapped angle and kind. Multiples of S are major, interior halfway positions for even S are half and all others are minor. The value and angle SHALL use the same index fraction, with exact endpoint values. Multiple strokes for one tick SHALL share its angle and kind without adding readings, labels or warning intervals.

#### Scenario: Paired strokes on a single scale
- **GIVEN** a 0 through 10 scale with default angles, M = S = 10 and no warnings
- **WHEN** an appearance draws an outer and inner stroke at every position
- **THEN** both strokes at index 65 mark 6.5 at 40.5° as a half tick
- **AND** there are still 101 positions, 11 numeric labels and no warning bands

### Requirement: Unit and readout
The gauge SHALL show a nonempty unit as a label and expose it with the accessible reading even when the numeric readout is hidden. Editing the label or toggling the readout SHALL preserve the input, display value, scale and needle motion.

#### Scenario: Relabel without conversion
- **GIVEN** a 0 through 10 scale showing 6.5 with unit “bar” and default angles
- **WHEN** the label changes to “kPa” and the numeric readout is hidden
- **THEN** the dial shows “kPa”, the accessible reading is 6.5 kPa and the hand stays at 40.5°
- **AND** showing the readout again reveals 6.5

### Requirement: Warning intervals
The gauge SHALL draw each warning interval as a distinct band between its mapped endpoint angles independently of the current reading. Each interval must have finite, strictly increasing endpoints inside the inclusive scale bounds. Intervals may touch but SHALL NOT overlap. A violation invalidates the whole scale.

#### Scenario: Highlight a portion of the arc
- **GIVEN** the default range and angles with a warning interval from 80 to 100
- **WHEN** the reading moves from 50 to 90
- **THEN** the band remains between 81° and 135° and the target moves from 0° to 108°

#### Scenario: Reject invalid zones
- **GIVEN** a 0 through 100 scale with zones 70–80 and 80–90
- **WHEN** a replacement contains an out-of-range, empty, reversed or non-finite interval or the overlapping pair 70–85 and 80–90
- **THEN** the original two intervals remain in place

### Requirement: Optional needle motion
With animation off, the hand SHALL track the target immediately. When enabled on a visible gauge, a target change SHALL move the hand linearly from its current angle to the new target over 250 ms along the configured arc. A new target restarts that duration from the current position. An unchanged target SHALL NOT restart motion. Disabling animation or replacing the scale SHALL cancel motion and snap to the current target.

#### Scenario: Reverse midway
- **GIVEN** the default scale with animation enabled and the hand at 0 input
- **WHEN** input becomes 100 and then returns to 0 after 125 ms
- **THEN** the hand reverses at 0° without jumping, while the displayed reading returns immediately to 0
- **AND** 250 ms after reversal the hand rests at −135°

#### Scenario: Disable during motion
- **GIVEN** a hand moving toward the default maximum
- **WHEN** animation is disabled before arrival
- **THEN** the hand immediately settles at 135° and remains there until another target is supplied

#### Scenario: Repeated clamped target
- **GIVEN** animation from 0 to 100 began on the default scale 100 ms ago
- **WHEN** the raw reading becomes 120
- **THEN** the hand reaches 135° at the original 250 ms deadline and the displayed reading stays at 100
