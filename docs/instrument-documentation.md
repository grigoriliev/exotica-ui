# Documenting an instrument

Start with the [pressure gauge](../components/pressure-gauge/README.md) as a
worked example. Give someone browsing the catalogue a preview, someone editing
the artwork the measurements to reproduce it, and someone reusing it the source
credits. Add each document when there is content for it.

## Where each detail belongs

Use `components/<instrument>/` for a specialized instrument and
`foundations/<instrument>/` for a reusable foundation. Name instrument and
appearance directories in kebab-case. Keep the files together as described in
[the component layout decision](adr/0001-component-first.md).

| File under the instrument | What to include |
| --- | --- |
| `README.md` | Purpose, current status, preview with descriptive alt text, how to read it, one example and limitations. Link planned work to the roadmap. |
| `assets/ATTRIBUTION.md` | For each sourced asset, name the affected files, creator, source URL, license link and changes. Give a credit that travels with exports. |
| `assets/<appearance>/DESIGN.md` | Explain which visual cues matter, why they work and what an edit might break. Include rendering order, variations and visual review criteria. |
| `assets/<appearance>/geometry.md` | Give the coordinate system, bounds, layer IDs, anchors, movement, colors, example states and reproducible checks. Link to the maintained artwork. |

Use the same artwork for the component and catalogue previews where possible.
For a second appearance, add its own design and geometry alongside its assets.
Keep common usage and credits at the instrument level. An instrument drawn
entirely in code can illustrate its states in the README and link to the
renderer when available.

## Starter README

Copy the relevant headings and replace the prompts with concrete observations.

```markdown
# Instrument name

What does the instrument show? What can a reader open or run today?
Include a preview with the state and unit in its alt text.

## Read the display

Explain the scale or indicators, direction, unit and any meaning carried by color.

## Try a reading

Give one reproducible input, the visible result and a detail that stays fixed.

## Limitations

Which sizes or states lose detail? Which platforms have been checked?

## References

Link the artwork, design notes, geometry, credits and applicable plan or specs.
```

## Choosing review cases

Pick examples that expose different mistakes. Record the input, expected
appearance and one feature that should stay fixed. Include the renderer and
sizes used for observations. Keep exact pixel comparisons within one renderer
at one size.

| Instrument | Example review | What stays fixed |
| --- | --- | --- |
| [Pressure gauge](../components/pressure-gauge/assets/industrial/geometry.md#render-checks) | Compare both endpoints, the midpoint and 6.5 bar. Check the tip against the tick marks. | The pivot, numerals and glass. |
| Rotary knob | Turn from one stop to the other. Check the index against the stop marks. | The panel legend and shaft center. |
| Segmented display | Switch from a narrow digit to a wide one. Check for clipped strokes. | The cell bounds and baseline. |

## When a control ships

Update the README with verified installation, supported platforms, defaults,
a runnable binding example, styling and known limitations. Run the example
outside the source tree and check that packaged artwork and credits are present.
Link to the [current OpenSpec requirements](../openspec/specs/) for behavior.
Keep proposed features in the [project plan](../PROJECT_PLAN.md) or an
[OpenSpec change](../PROJECT_PLAN.md#working-with-openspec).

Before review, follow the preview links from the [root catalogue](../README.md#first-milestone),
open the artwork, run the examples and check layer names and angles against
the source. When an asset changes, repeat the visual checks for each platform
that uses it and update any observations that changed.
