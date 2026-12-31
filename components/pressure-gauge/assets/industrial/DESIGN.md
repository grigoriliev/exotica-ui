# Industrial dial design

[Preview the dial](../../README.md) · [Inspect the SVG](industrial-gauge.svg) · [Geometry](geometry.md)

The heavy rim, recessed face and counterweighted hand give this gauge its
mechanical appearance. The dial should remain easy to read where the glass
picks up light. Follow the needle from the hub to its narrow tip when judging
contrast.

## From photograph to upright dial

The [photographed gauge](../ATTRIBUTION.md) sits at an angle. Its case, scale
and spindle appear to have slightly different centers. Rotating the whole
drawing would leave the perspective distortion in place and turn the
highlights along with the dial. The redraw uses concentric circles around
one pivot, with upright numbers and lighting fixed to the viewer.

The original used black and red ink for two different units. The new face
preserves the two colors by pairing each black tick with a shorter red stroke
at the same angle. One set of numbers and one unit keep the reading
unambiguous. The extra space below the sweep holds the two fasteners and the
unit. The dial makes no claim about physical calibration.

## Materials and light

| Detail | What gives it depth | What to check after an edit |
| --- | --- | --- |
| Enamel rim | Dark concentric edges separate the rolled lip from the case. Narrow glints sit inside a wider soft glow. | Keep the left and right highlights uneven. Check the transparent silhouette for a halo. |
| Porcelain | A warm off-white gradient darkens at the edge. The upper-left recess casts a shadow beneath the ink. | Keep the shadow close to the rim. It obscured 2 and 3 when it extended farther in. |
| Printed scale | Narrow outlined digits share a consistent weight. The end labels sit slightly farther out. | Check clearance between 10 and the final heavy tick. Keep every numeral upright. |
| Metalwork | The two screw slots have different angles. A bright center pin catches light against the dark hub. | At 5 bar the broad tail should clear the screws and unit. |
| Moving hand | The tip and counterweight share a silhouette. A soft shadow falls down and right. | The shadow falls down and right at both ends of the sweep. |
| Glass | A cool crescent on the left and faint streaks cross the finished dial. | Reflections stay in front of the hand. Check that the narrow tip remains visible under them. |

## Adapting the appearance

For a darker theme, adjust the porcelain and numeral ink together. Inspect
the red ticks against the new face and the hand against both the clear and
shaded parts of the dial. Keep the rim highlights separate from the base color.
If a design adds a warning zone, give it a distinct boundary so the repeating
red strokes still read as graduations.

For a new range or unit, lay out the widest label first and check the endpoints
and counterweight clearance. The SVG draws both digits and the word “bar” as
paths. Changing a title or a font will leave the visible lettering unchanged.

## From artwork to a live instrument

The SVG shows one complete example. A future [native renderer](../../../../docs/adr/0004-native-rendering.md)
can keep the housing, face, screws, hub and glass fixed. Generate ticks,
numbers and the unit from the current scale settings. Reuse the hand profile
for the pointer and shadow and update their shared angle for each reading.
Keep the offset outside the rotation and paint the hub and glass last.

Use the [four reference readings](geometry.md#moving-the-hand) to review a
new rendering. Compare alignment and legibility across rendering engines.
For two readings rendered by the same engine at the same size, check that
the case, outer numbers and glass highlights stay put. The
[render checks](geometry.md#render-checks) describe how to reproduce the SVG views.
