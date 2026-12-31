# Pressure gauge

The industrial dial shows a single pressure reading in bar. The
[standalone SVG](assets/industrial/industrial-gauge.svg) is ready for design review.
The [JavaFX PressureGauge control](../../PROJECT_PLAN.md#phase-2-pressure-gauge)
is planned for Phase 2. There is no library to install or live binding yet.

<img src="assets/industrial/industrial-gauge.svg" width="360" alt="Pressure gauge reading 0 bar. The hand points down and left, 5 is at the top and 10 is at the lower right.">

## Read the dial

The hand sweeps clockwise through 270° from 0 to 10 bar. Each numbered mark
represents one bar. The longer intermediate tick marks half a bar and the
smallest step is 0.1 bar. The red marks repeat the black divisions on the
inside of the arc. Both colors indicate the same pressure. Red has no warning
meaning here.

Open the SVG directly in a browser to inspect it at full size. At 128 px the
needle direction is clear, but individual tenths are hard to distinguish.
Use a larger view to judge fine divisions.

## Try a different reading

In a copy of the SVG, find the path with `id="needle"` in `defs`. Change its
`rotate(-135)` to `rotate(40.5)` and reopen the copy. The tip should point to
the long tick halfway between 6 and 7. The shadow follows the hand while the
slotted screws and blue reflection stay in place.

- [Design notes](assets/industrial/DESIGN.md) explain the materials, lighting and choices behind the redraw.
- [Geometry and render checks](assets/industrial/geometry.md) give the layer order, positions and example readings.
- [Artwork credits](assets/ATTRIBUTION.md) record the source and changes for reuse.
