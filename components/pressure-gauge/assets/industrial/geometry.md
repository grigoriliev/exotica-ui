# Industrial pressure gauge

[Open the standalone SVG](industrial-gauge.svg)

This design reference shows the [proposed pressure defaults](../../../../PROJECT_PLAN.md#phase-2-pressure-gauge)
at 0 bar. It contains a complete example dial for visual review. For a live control,
generate the scale, labels, unit and needle position from the current settings.
Keep the glass above the moving hand. The SVG uses gradients, filters, clipping
and local references. JavaFX `SVGPath` accepts the individual path data.

## Coordinates and layers

Scale the 1000 × 1000 viewBox uniformly. The origin is at the top left. Positive
Y points down. The case, window, dial and pivot share the center (500, 500).
The transparent margin is 10 units on each side.

| Back to front | Geometry in viewBox units |
| --- | --- |
| `housing` | Black enamel case of radius 490. The inner lip frames the glass at radius 411. |
| `face` | Porcelain disc of radius 394. The recessed shadow lies beneath the printed marks. |
| `graduations` | Black marks span radii 265–298. The red strokes span 230–258 and repeat the same divisions. |
| `labels` | Upright outlined digits centered at radius 334. The two endpoints sit at 344 to clear the wider 10. |
| `units` | Outlined lowercase bar centered near (500, 751). |
| `fasteners` | Slotted screws at (446, 676) and (554, 676), each about 43 units across. |
| `movement` | Local origin at the pivot. Draw `needle-shadow`, then `hand`, then the stationary `hub` of radius 31. |
| `reflections` | Fixed glass highlights clipped to radius 411. |

## Scale construction

The two arcs in `graduations` start at −135° and finish at +135°. Ten
instances of `interval` each draw a major mark and nine intermediate marks.
The fifth intermediate mark uses `half`. A final `major` completes the scale
at 10 bar. This gives 101 paired positions, including both endpoints.

For position `i` from 0 through 100, set `θ = (−135 + 2.7 × i) × π / 180`
in radians. To locate a point at radius `r` in the viewBox, use
`x = 500 + r × sin(θ)` and `y = 500 − r × cos(θ)`. Use the tick radii above
for the strokes and the label radii for the numeral anchors. Translate each
label to its anchor without rotating its baseline.

## Moving the hand

Zero degrees points up. For a value in bar, use
`angle = -135 + 27 × clamp(value, 0, 10)` degrees clockwise. Every 0.1 bar
adds 2.7°. Each half bar has a longer tick. The two colors form one scale.

Change only the rotation on the `needle` path in `defs`. Its tip is (0, −283)
before rotation and the counterweight reaches about 150 units below the pivot.
The hand and shadow reuse that path. The shadow offset stays (+17, +10) in
viewBox units along the fixed dial axes. Rotating the entire movement would
rotate the lighting.

| Reading (bar) | Rotation | Tip (x, y), rounded |
| ---: | ---: | ---: |
| 0 | -135° | (299.9, 700.1) |
| 5 | 0° | (500.0, 217.0) |
| 6.5 | 40.5° | (683.8, 284.8) |
| 10 | 135° | (700.1, 700.1) |

## Color and material

The `case` and `lip` gradients control the enamel. Keep the narrow rim highlights
separate. Use `ivory` for the dial, `#3b3934` for the numeral ink and `#d44d47`
for the unit. Adjust the related dark and red tick strokes in `major`, `half`,
`minor` and `graduations` together. The red ink carries no warning threshold.
The moving hand uses `pointerFinish` and the cap uses `hubFinish`.

## Render checks

To reproduce the review on Unix, run the following from the repository root
with `rsvg-convert` from librsvg available. It writes temporary copies and
renders each one directly at four sizes. Only the rotation on `needle` changes.
Other elements also use `rotate(-135)`, including the first tick interval.

```sh
svg=components/pressure-gauge/assets/industrial/industrial-gauge.svg
out=$(mktemp -d) || exit 1
for pair in 0:-135 5:0 6.5:40.5 10:135; do
  bar=${pair%:*}
  angle=${pair#*:}
  sed "/id=\"needle\"/s/rotate(-135)/rotate($angle)/" "$svg" > "$out/$bar.svg"
  for size in 128 240 360 1000; do
    rsvg-convert -w "$size" "$out/$bar.svg" -o "$out/$bar-$size.png"
  done
done
printf 'Review images in %s\n' "$out"
```

- At 0 and 10 bar, check the tip against each end mark and the gap to the numeral.
- At 5 bar, check that the hand is vertical and the counterweight clears the screws.
- At 6.5 bar, check that the tip aligns with the half mark between 6 and 7.
- Compare each image with the 0 bar image at the same size. In the librsvg
  2.60.0 review, alpha was identical everywhere and all pixel changes fell
  within 315 viewBox units of the pivot. This is a check on these four views.
  Blur and antialiasing can vary across renderers.
- At 240 and 360 px, inspect the upper-left numerals under the glass.
  At 128 px, judge direction only. Use 1000 px to inspect the fine divisions.

See the [design notes](DESIGN.md) for material and lighting checks and the
[artwork credits](../ATTRIBUTION.md) for provenance and reuse.
