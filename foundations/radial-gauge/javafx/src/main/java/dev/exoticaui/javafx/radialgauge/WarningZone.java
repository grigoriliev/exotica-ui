package dev.exoticaui.javafx.radialgauge;

/** A highlighted interval in scale units. Adjacent intervals may share an endpoint. */
public record WarningZone(double from, double to) {
    public WarningZone {
        if (!Double.isFinite(from) || !Double.isFinite(to) || from >= to) {
            throw new IllegalArgumentException("Expected finite warning limits with from < to");
        }
    }
}
