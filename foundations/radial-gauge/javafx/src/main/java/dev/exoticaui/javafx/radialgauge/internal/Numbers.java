package dev.exoticaui.javafx.radialgauge.internal;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.List;

public final class Numbers {
    private Numbers() {}

    public static String format(double value) {
        return decimal(BigDecimal.valueOf(value));
    }

    private static String decimal(BigDecimal number) {
        var compact = number.stripTrailingZeros();
        return compact.scale() < -6 || compact.scale() > 12 ? compact.toString() : compact.toPlainString();
    }

    /** Suppress arithmetic noise while preserving differences between adjacent labels. */
    static List<String> labels(List<Double> values) {
        for (int precision = 12; precision < 17; precision++) {
            var context = new MathContext(precision);
            var labels = values.stream().map(v -> decimal(BigDecimal.valueOf(v).round(context))).toList();
            if (labels.stream().distinct().count() == labels.size()) return labels;
        }
        return values.stream().map(Numbers::format).toList();
    }
}
