package dev.exoticaui.javafx.radialgauge;

/** One indexed graduation, with an unwrapped clockwise angle in degrees from up. */
public record RadialTick(int index, double value, double angle, TickType type) {}
