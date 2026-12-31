package dev.exoticaui.javafx.radialgauge.internal;

import javafx.beans.InvalidationListener;
import javafx.beans.WeakInvalidationListener;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ObservableValue;

import java.util.Objects;
import java.util.function.Predicate;

/** Adapter between an untrusted source and a normal JavaFX one-way binding. */
public final class AcceptedValue<T> extends SimpleObjectProperty<T> {
    private final ObservableValue<? extends T> source;
    private final Predicate<T> valid;
    private final InvalidationListener listener = ignored -> sample();
    private final WeakInvalidationListener weak = new WeakInvalidationListener(listener);

    public AcceptedValue(ObservableValue<? extends T> source, T previous, Predicate<T> valid) {
        super(previous);
        this.source = Objects.requireNonNull(source);
        this.valid = valid;
        source.addListener(weak);
        sample();
    }

    private void sample() {
        T value = source.getValue();
        if (value != null && valid.test(value)) set(value);
    }

    public void disconnect() {
        source.removeListener(weak);
    }
}
