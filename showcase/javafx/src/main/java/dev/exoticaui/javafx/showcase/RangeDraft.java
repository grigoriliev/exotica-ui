package dev.exoticaui.javafx.showcase;

import dev.exoticaui.javafx.radialgauge.RadialScale;

import java.util.regex.Pattern;

final class RangeDraft {
    private static final Pattern DECIMAL =
            Pattern.compile("[+-]?(?:[0-9]+(?:[.][0-9]*)?|[.][0-9]+)(?:[eE][+-]?[0-9]+)?");

    private RangeDraft() {}

    static RadialScale parse(String minimum, String maximum, RadialScale current) {
        double min = bound("Minimum", minimum);
        double max = bound("Maximum", maximum);
        return new RadialScale(min, max, current.startAngle(), current.sweepAngle(),
                current.majorIntervals(), current.subdivisions(), current.warningZones());
    }

    private static double bound(String name, String draft) {
        String text = draft.strip();
        if (!DECIMAL.matcher(text).matches()) {
            throw new IllegalArgumentException(name + " must be a decimal number, such as -2.5 or 4e1.");
        }
        double value = Double.parseDouble(text);
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException(name + " must be finite.");
        }
        return value;
    }
}
