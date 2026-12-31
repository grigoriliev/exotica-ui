# Radial gauge

Zero points up. Positive angles turn clockwise and stay unwrapped through 180°.
For example, a 0–10 scale starting at −135° and sweeping 270° with ten major
intervals and ten subdivisions has 101 positions and 11 labels. A reading of
6.5 aligns with the half tick at index 65, or 40.5°.

The [shared cases](tests/test-vectors.json) give samples as input, display and
angle. Each tip row holds input, index, angle, x and y for a pivot at (500, 500).
Each motion frame gives elapsed milliseconds, raw input, whether to animate
and the expected angle. The replacement case switches to 100–200 at 125 ms.

![Light and dark gauges reading 6.5 bar with a warning band from 8 to 10](preview.png)

## Install locally

Use [JDK 25 and a display](../../README.md#verify-a-checkout). Run
`./mvnw -pl :radial-gauge-javafx -am clean install` at the repository root
(`mvnw.cmd` on Windows). Add this dependency to your application's POM.

```xml
<dependency>
    <groupId>dev.exoticaui</groupId>
    <artifactId>radial-gauge-javafx</artifactId>
    <version>0.1.0-SNAPSHOT</version>
</dependency>
```

The snapshot is available from the local Maven repository. It depends on
JavaFX Controls 27.0.1.1. A named module needs just
`requires dev.exoticaui.javafx.radialgauge;` for the gauge and JavaFX APIs.

## Bind a reading

On the JavaFX Application Thread, import `dev.exoticaui.javafx.radialgauge.*`,
`javafx.beans.property.SimpleDoubleProperty` and `java.util.List`.

```java
var sensor = new SimpleDoubleProperty(6.5);
var gauge = new RadialGauge();
gauge.setRadialScale(new RadialScale(0, 10, -135, 270, 10, 10, List.of(new WarningZone(8, 10))));
gauge.setUnit("bar");
gauge.setReadoutVisible(true);
gauge.valueProperty().bind(sensor);
```

By default the reading is 0 on a 0–100 scale with the angles above, ten major
intervals and five subdivisions. The unit is empty, with no warning zones,
readout or animation. Replace the entire scale to change bounds and markings.
Warning intervals can touch. Their bands stay fixed as the hand moves.

Keep writes to the gauge and its bound sources on the FX thread. Use
`Platform.runLater` for background readings. The raw `value` retains finite
overshoot. `displayValue` clamps it to the scale. The readout and accessible
text use that value immediately. Changing the unit only changes the label.
Invalid configurations, nulls and non-finite direct inputs throw
`IllegalArgumentException`. One-way bindings retain the last good sample
until a valid one arrives, so applications should track sensor freshness.
Unbind before writing directly. Bidirectional validation is unsupported.

## Style and motion

```java
gauge.getStyleClass().add("dark");
gauge.setStyle("-exotica-face: #102637; -exotica-ink: #e2f2ff; "
        + "-exotica-needle: #64f5d4; -exotica-warning: #ff805c;");
gauge.setAnimated(true);
```

The default `radial-gauge` style is light. Clear the inline style and remove
`dark` to restore it. With animation enabled in a showing window the needle
travels linearly to `targetAngle` in 250 ms. A different target starts a fresh
250 ms from the current position. The same clamped target keeps its deadline.
Observe `needleAngle` for the moving hand. Disabling motion, changing scale,
hiding the gauge, an ancestor or the window, removing the gauge from the
scene or replacing its skin settles it immediately. Restoring the view shows
the latest input. A listener that changes the scale or reading during an
update leaves the hand at the latest target when animation is off.

## Run both appearances

[GaugeDemo](javafx/src/test/java/example/GaugeDemo.java) binds two instruments
to one source. It changes the target from 10 to 6.5 after 125 ms and prints
both angles. [PairedGauge](javafx/src/test/java/example/PairedGauge.java)
overrides `createDefaultSkin()` with a synthetic dial. It groups two strokes
at each tick, draws two arcs and uses a shared rotation for the hand and
offset shadow. The skin attaches the dial in `install()` and closes it in
`dispose()`. See the [extension decision](../../docs/adr/0006-radial-skins.md).

After installing, run these Bash commands from the repository root on Linux
x86-64 with the default Maven cache and JDK 25 on `PATH`. They copy only the
example sources into a temporary directory. Omit `--check` to leave the window open.

```bash
work=$(mktemp -d)
cp -R foundations/radial-gauge/javafx/src/test/java/example "$work/"
cd "$work"
repo="$HOME/.m2/repository"
jar="$repo/dev/exoticaui/radial-gauge-javafx/0.1.0-SNAPSHOT/radial-gauge-javafx-0.1.0-SNAPSHOT.jar"
fx=$(echo "$repo"/org/openjfx/javafx-{base,controls,graphics}/27.0.1.1/*-linux.jar | tr ' ' ':')
echo 'module demo { requires dev.exoticaui.javafx.radialgauge; }' > module-info.java
javac --module-path "$fx:$jar" -d mods module-info.java example/*.java
java --module-path "$fx:$jar:mods" -m demo/example.GaugeDemo --check
javac --module-path "$fx" --add-modules javafx.controls -cp "$jar" -d classes example/*.java
java --module-path "$fx" --add-modules javafx.controls -cp "$jar:classes" example.GaugeDemo --check
```

The second launch keeps JavaFX on the module path and puts the gauge and
application on the classpath. Neither example ships in the gauge JAR.

## Sizing and limits

The preferred size is 240 × 240. The dial centers in the largest square
inside the available insets. Use `setPrefSize` to request different dimensions.
These observations use JavaFX on Linux at 1× scale. Windows is a CI target.

| Side | Default 0–100 | Dense 0–10 as pictured |
| --- | --- | --- |
| 128 px | Numbers are small and thin. | Half marks are hard to distinguish and the unit is tiny. |
| 240 px | All 11 numbers are readable. | Minor ticks separate and the readout is clear. |
| 360 px | Endpoint labels have ample clearance. | Half ticks and the warning band are easy to distinguish. |

Prefer at least 240 px. Long units, many digits, narrow sweeps or more labels
can overlap. The limits of 100 major intervals and 1000 steps bound the
amount of drawing. Choose a scale and size appropriate to the labels.

See the [shared radial gauge requirements](../../openspec/specs/radial-gauge/spec.md)
and [JavaFX contract](../../openspec/specs/radial-gauge-javafx/spec.md) for the
full behavior and skin API.
