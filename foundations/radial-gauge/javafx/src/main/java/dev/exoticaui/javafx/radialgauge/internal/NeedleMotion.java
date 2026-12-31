package dev.exoticaui.javafx.radialgauge.internal;

/** One linear, unwrapped trajectory. All timestamps use the same monotonic clock. */
public final class NeedleMotion {
    private static final long DURATION_NANOS = 250_000_000;
    private double position;
    private double from;
    private double target;
    private long started;

    public NeedleMotion(double initial) {
        position = from = target = initial;
    }

    public double moveTo(double angle, long now, boolean animate) {
        if (!animate) {
            position = from = target = angle;
        } else if (target != angle) {
            // A source can change between pulses. Continue from the last published frame.
            from = position;
            target = angle;
            started = now;
        }
        return position;
    }

    public double sample(long now) {
        long elapsed = now - started;
        if (!moving() || elapsed >= DURATION_NANOS) {
            position = from = target;
        } else {
            position = from + (target - from) * ((double) elapsed / DURATION_NANOS);
        }
        return position;
    }

    public boolean moving() {
        return from != target;
    }
}
