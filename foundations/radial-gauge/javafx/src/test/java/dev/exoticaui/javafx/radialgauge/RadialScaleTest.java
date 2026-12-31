package dev.exoticaui.javafx.radialgauge;

import dev.exoticaui.javafx.radialgauge.internal.NeedleMotion;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RadialScaleTest {
    static JsonObject vectors() throws Exception {
        try (var input = RadialScaleTest.class.getResourceAsStream("/test-vectors.json")) {
            return JsonParser.parseReader(new InputStreamReader(input, StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }

    @Test void limits() {
        for (double[] b : new double[][]{{5,5}, {10,0}, {Double.NaN,1}, {0,Double.POSITIVE_INFINITY},
                {-1e308,1e308}, {1,Math.nextUp(1.0)}}) {
            assertThrows(IllegalArgumentException.class, () -> new RadialScale(b[0], b[1], 0, 90, 2, 1, List.of()));
        }
        for (double[] a : new double[][]{{180,90}, {-181,90}, {0,0}, {0,-90}, {0,360},
                {Double.NaN,90}, {0,Double.POSITIVE_INFINITY}}) {
            assertThrows(IllegalArgumentException.class, () -> new RadialScale(0, 10, a[0], a[1], 2, 1, List.of()));
        }
        for (int[] n : new int[][]{{0,1},{10,-1},{101,1},{100,11},{10,Integer.MAX_VALUE}}) {
            assertThrows(IllegalArgumentException.class, () -> new RadialScale(0, 10, 0, 90, n[0], n[1], List.of()));
        }
        assertEquals(1001, new RadialScale(0, 1, -180, 359, 100, 10, List.of()).ticks().size());
    }

    private RadialScale withZones(List<WarningZone> zones) {
        return new RadialScale(0, 100, -135, 270, 10, 5, zones);
    }

    @Test void zoneValidationAndCopy() {
        var touching = List.of(new WarningZone(80, 90), new WarningZone(70, 80));
        var input = new ArrayList<>(touching);
        var scale = withZones(input);
        input.clear();
        assertEquals(touching, scale.warningZones());
        assertThrows(UnsupportedOperationException.class, scale.warningZones()::clear);
        assertThrows(IllegalArgumentException.class, () -> withZones(null));
        assertThrows(IllegalArgumentException.class, () -> withZones(Collections.singletonList(null)));
        assertThrows(IllegalArgumentException.class, () -> withZones(List.of(new WarningZone(70,85), touching.getFirst())));
        assertThrows(IllegalArgumentException.class, () -> withZones(List.of(new WarningZone(-1,5))));
        assertThrows(IllegalArgumentException.class, () -> withZones(List.of(new WarningZone(70,101))));
        for (double end : new double[]{0, -1, Double.NaN, Double.POSITIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class, () -> new WarningZone(0, end));
        }
    }

    @Test void sharedMapping() throws Exception {
        var data = vectors();
        for (var entry : data.getAsJsonArray("mapping")) {
            var c = entry.getAsJsonObject();
            var scale = new RadialScale(c.get("min").getAsDouble(), c.get("max").getAsDouble(),
                    c.get("start").getAsDouble(), c.get("sweep").getAsDouble(), 10, 5, List.of());
            for (var sample : c.getAsJsonArray("samples")) {
                var row = sample.getAsJsonArray();
                double raw = row.get(0).getAsDouble();
                assertEquals(row.get(1).getAsDouble(), scale.clamp(raw));
                assertEquals(row.get(2).getAsDouble(), scale.angleFor(raw), 1e-9);
            }
            for (var invalid : data.getAsJsonArray("invalid")) {
                assertThrows(IllegalArgumentException.class, () -> scale.angleFor(invalid.getAsDouble()));
            }
        }
        var quarters = new RadialScale(0, 1, -135, 270, 4, 1, List.of()).ticks();
        assertEquals(5, quarters.size());
        for (var tick : quarters) {
            assertEquals(TickType.MAJOR, tick.type());
            assertEquals(data.getAsJsonArray("quarters").get(tick.index()).getAsDouble(), tick.value());
        }
    }

    @Test void denseScale() throws Exception {
        var c = vectors().getAsJsonObject("dense");
        var scale = new RadialScale(c.get("min").getAsDouble(), c.get("max").getAsDouble(),
                c.get("start").getAsDouble(), c.get("sweep").getAsDouble(),
                c.get("majorIntervals").getAsInt(), c.get("subdivisions").getAsInt(), List.of());
        var ticks = scale.ticks();
        assertThrows(UnsupportedOperationException.class, ticks::removeFirst);
        assertEquals(101, ticks.size());
        for (int i = 0; i <= 100; i++) {
            var tick = ticks.get(i);
            assertEquals(i, tick.index());
            assertEquals(i / 10.0, tick.value(), 1e-9);
            assertEquals(-135 + i * 2.7, tick.angle(), 1e-9);
            assertEquals(switch (i % 10) {
                case 0 -> TickType.MAJOR;
                case 5 -> TickType.HALF;
                default -> TickType.MINOR;
            }, tick.type());
        }
        for (var entry : c.getAsJsonArray("tips")) {
            var tip = entry.getAsJsonArray();
            double angle = scale.angleFor(tip.get(0).getAsDouble());
            assertEquals(tip.get(2).getAsDouble(), angle, 1e-9);
            assertEquals(angle, ticks.get(tip.get(1).getAsInt()).angle(), 1e-9);
            double radius = c.get("radius").getAsDouble();
            assertEquals(tip.get(3).getAsDouble(), 500 + radius * Math.sin(Math.toRadians(angle)), .05);
            assertEquals(tip.get(4).getAsDouble(), 500 - radius * Math.cos(Math.toRadians(angle)), .05);
        }
    }

    @Test void motionWithControlledClock() throws Exception {
        for (var entry : vectors().getAsJsonArray("motion")) {
            var scenario = entry.getAsJsonObject();
            var motion = new NeedleMotion(-135);
            var scale = withZones(List.of());
            for (var frame : scenario.getAsJsonArray("frames")) {
                var row = frame.getAsJsonArray();
                long ms = row.get(0).getAsLong();
                if (scenario.get("name").getAsString().equals("replace") && ms >= 125) {
                    scale = new RadialScale(100, 200, -135, 270, 10, 5, List.of());
                }
                double target = scale.angleFor(row.get(1).getAsDouble());
                motion.sample(ms * 1_000_000);
                double actual = motion.moveTo(target, ms * 1_000_000, row.get(2).getAsBoolean());
                assertEquals(row.get(3).getAsDouble(), actual, 1e-9, frame.toString());
            }
            assertFalse(motion.moving());
        }
    }

    @Test void delayedFirstPulseCompletesMotion() {
        var motion = new NeedleMotion(-135);
        assertEquals(-135, motion.moveTo(135, 0, true));
        assertEquals(135, motion.sample(500_000_000));
        assertFalse(motion.moving());
    }

    @Test void retargetBetweenPulsesPreservesPublishedAngle() {
        var motion = new NeedleMotion(-135);
        motion.moveTo(135, 0, true);
        assertEquals(-27, motion.sample(100_000_000));
        assertEquals(-27, motion.moveTo(40.5, 125_000_000, true));
        assertEquals(40.5, motion.sample(375_000_000));
    }
}
