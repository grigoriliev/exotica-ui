package dev.exoticaui.javafx.radialgauge;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Immutable linear scale in clockwise degrees from up. Start is in [-180, 180),
 * sweep in (0, 360). Up to 100 major intervals and 1000 distinct steps.
 * Invalid configurations, including overlapping zones, throw IllegalArgumentException.
 */
public record RadialScale(double minValue, double maxValue, double startAngle, double sweepAngle,
                          int majorIntervals, int subdivisions, List<WarningZone> warningZones) {
    public RadialScale {
        if (!(minValue < maxValue) || !Double.isFinite(maxValue - minValue)) {
            throw new IllegalArgumentException("Expected increasing bounds with finite span");
        }
        if (!(startAngle >= -180 && startAngle < 180 && sweepAngle > 0 && sweepAngle < 360)) {
            throw new IllegalArgumentException("Start outside [-180, 180) or sweep outside (0, 360)");
        }
        if (majorIntervals < 1 || majorIntervals > 100 || subdivisions < 1
                || subdivisions > 1000 / majorIntervals) {
            throw new IllegalArgumentException("Expected 1–100 major intervals and 1–1000 steps");
        }
        int steps = majorIntervals * subdivisions;
        double previous = minValue;
        for (int i = 1; i <= steps; i++) {
            double next = interpolate(minValue, maxValue, (double) i / steps);
            if (next <= previous) {
                throw new IllegalArgumentException("Indistinguishable graduations at step " + i);
            }
            previous = next;
        }
        if (warningZones == null || warningZones.stream().anyMatch(java.util.Objects::isNull)) {
            throw new IllegalArgumentException("Null warning list or entry");
        }
        warningZones = List.copyOf(warningZones);
        double end = minValue;
        for (var zone : warningZones.stream().sorted(Comparator.comparingDouble(WarningZone::from)).toList()) {
            if (zone.from() < end || zone.to() > maxValue) {
                throw new IllegalArgumentException("Overlapping or out-of-range zone " + zone);
            }
            end = zone.to();
        }
    }

    private static double interpolate(double min, double max, double fraction) {
        if (fraction == 0) return min;
        if (fraction == 1) return max;
        return min + fraction * (max - min);
    }

    double clamp(double value) {
        if (!Double.isFinite(value)) throw new IllegalArgumentException("Expected a finite reading");
        return Math.clamp(value, minValue, maxValue);
    }

    /** Clamps a finite reading and returns its unwrapped angle. */
    public double angleFor(double value) {
        return startAngle + sweepAngle * ((clamp(value) - minValue) / (maxValue - minValue));
    }

    /** Immutable graduations in ascending order, including both endpoints. */
    public List<RadialTick> ticks() {
        int steps = majorIntervals * subdivisions;
        var ticks = new ArrayList<RadialTick>(steps + 1);
        for (int i = 0; i <= steps; i++) {
            double fraction = (double) i / steps;
            int offset = i % subdivisions;
            TickType type = offset == 0 ? TickType.MAJOR
                    : offset * 2 == subdivisions ? TickType.HALF : TickType.MINOR;
            ticks.add(new RadialTick(i, interpolate(minValue, maxValue, fraction),
                    startAngle + sweepAngle * fraction, type));
        }
        return List.copyOf(ticks);
    }
}
