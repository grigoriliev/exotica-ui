package dev.exoticaui.javafx.radialgauge;

import dev.exoticaui.javafx.radialgauge.internal.AcceptedValue;
import dev.exoticaui.javafx.radialgauge.internal.GaugeSkin;
import dev.exoticaui.javafx.radialgauge.internal.Numbers;
import dev.exoticaui.javafx.radialgauge.internal.NeedleMotion;
import javafx.animation.AnimationTimer;
import javafx.beans.property.*;
import javafx.beans.value.ObservableValue;
import javafx.scene.AccessibleAttribute;
import javafx.scene.AccessibleRole;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Control;
import javafx.scene.control.Skin;
import javafx.stage.Window;

import java.util.List;

/**
 * Read-only instrument. Construct, mutate and update bound sources on the JavaFX
 * Application Thread. Null and non-finite direct writes throw IllegalArgumentException.
 * One-way bindings ignore invalid samples until the next valid update. Unbinding
 * retains the accepted value. Bidirectional validation is unsupported.
 * Subclasses may override {@link #createDefaultSkin()} to supply their own artwork.
 */
public class RadialGauge extends Control {
    private final DoubleProperty value = new SimpleDoubleProperty(this, "value") {
        private AcceptedValue<Number> accepted;

        @Override public void set(double sample) {
            if (!Double.isFinite(sample)) throw new IllegalArgumentException("Expected a finite reading");
            super.set(sample);
        }

        @Override public void setValue(Number sample) {
            set(required(sample).doubleValue());
        }

        @Override public void bind(ObservableValue<? extends Number> source) {
            var next = new AcceptedValue<Number>(source, get(), n -> Double.isFinite(n.doubleValue()));
            super.bind(next);
            accepted = next;
        }

        @Override public void unbind() {
            super.unbind();
            if (accepted != null) accepted.disconnect();
            accepted = null;
        }
    };

    private final ObjectProperty<RadialScale> radialScale = new SimpleObjectProperty<>(this, "radialScale",
            new RadialScale(0, 100, -135, 270, 10, 5, List.of())) {
        private AcceptedValue<RadialScale> accepted;

        @Override public void set(RadialScale scale) { super.set(required(scale)); }

        @Override public void bind(ObservableValue<? extends RadialScale> source) {
            var next = new AcceptedValue<RadialScale>(source, get(), _ -> true);
            super.bind(next);
            accepted = next;
        }

        @Override public void unbind() {
            super.unbind();
            if (accepted != null) accepted.disconnect();
            accepted = null;
        }
    };

    private final StringProperty unit = new SimpleStringProperty(this, "unit", "") {
        private AcceptedValue<String> accepted;

        @Override public void set(String text) { super.set(required(text)); }

        @Override public void bind(ObservableValue<? extends String> source) {
            var next = new AcceptedValue<String>(source, get(), _ -> true);
            super.bind(next);
            accepted = next;
        }

        @Override public void unbind() {
            super.unbind();
            if (accepted != null) accepted.disconnect();
            accepted = null;
        }
    };

    private static <T> T required(T input) {
        if (input == null) throw new IllegalArgumentException("Null gauge property");
        return input;
    }

    private BooleanProperty flag(String name) {
        return new SimpleBooleanProperty(this, name) {
            private AcceptedValue<Boolean> accepted;

            @Override public void setValue(Boolean state) { set(required(state)); }

            @Override public void bind(ObservableValue<? extends Boolean> source) {
                var next = new AcceptedValue<Boolean>(source, get(), _ -> true);
                super.bind(next);
                accepted = next;
            }

            @Override public void unbind() {
                super.unbind();
                if (accepted != null) accepted.disconnect();
                accepted = null;
            }
        };
    }

    private final BooleanProperty animated = flag("animated");
    private final BooleanProperty readoutVisible = flag("readoutVisible");
    private final ReadOnlyDoubleWrapper displayValue = new ReadOnlyDoubleWrapper(this, "displayValue");
    private final ReadOnlyDoubleWrapper targetAngle = new ReadOnlyDoubleWrapper(this, "targetAngle", -135);
    private final ReadOnlyDoubleWrapper needleAngle = new ReadOnlyDoubleWrapper(this, "needleAngle", -135);

    // flatMap releases the previous branch when any node in the path is reparented.
    private static ObservableValue<Boolean> visibleInTree(Node node) {
        return node.visibleProperty().flatMap(visible -> visible
                ? node.parentProperty().flatMap(RadialGauge::visibleInTree).orElse(true)
                : null).orElse(false);
    }

    private RadialScale appliedScale = radialScale.get();
    private long readingRevision;
    private final ObservableValue<Boolean> treeVisible = visibleInTree(this);
    private final ObservableValue<Boolean> showing = sceneProperty().flatMap(Scene::windowProperty)
            .flatMap(Window::showingProperty).orElse(false);
    private final NeedleMotion motion = new NeedleMotion(getNeedleAngle());
    private final AnimationTimer timer = new AnimationTimer() {
        @Override public void handle(long now) {
            // Use the same time base as source changes between pulses.
            needleAngle.set(motion.sample(System.nanoTime()));
            if (!motion.moving()) stop();
        }
    };

    public RadialGauge() {
        getStyleClass().add("radial-gauge");
        setAccessibleRole(AccessibleRole.TEXT);
        setMinSize(0, 0);
        setPrefSize(240, 240);
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        animated.addListener((_, _, _) -> settle());
        showing.addListener((_, _, _) -> settle());
        treeVisible.addListener((_, _, _) -> settle());
        skinProperty().addListener((_, _, _) -> settle());
        value.addListener((_, _, _) -> updateReading(false));
        // Change listeners suppress equal records. A new instance still ends motion,
        // while binding an invalid source retains the same accepted scale.
        radialScale.addListener(_ -> {
            var replacement = getRadialScale();
            if (replacement == appliedScale) return;
            appliedScale = replacement;
            updateReading(true);
            notifyAccessibleAttributeChanged(AccessibleAttribute.MIN_VALUE);
            notifyAccessibleAttributeChanged(AccessibleAttribute.MAX_VALUE);
        });
        unit.addListener((_, _, _) -> notifyAccessibleAttributeChanged(AccessibleAttribute.TEXT));
    }

    private void settle() {
        timer.stop();
        needleAngle.set(motion.moveTo(getTargetAngle(), System.nanoTime(), false));
    }

    private void updateReading(boolean scaleChanged) {
        // Each property write can synchronously trigger a newer reading or scale.
        // Leave that update in charge of all remaining derived state.
        long revision = ++readingRevision;
        var scale = getRadialScale();
        double target = scale.angleFor(getValue());
        displayValue.set(scale.clamp(getValue()));
        if (revision != readingRevision) return;
        targetAngle.set(target);
        if (revision != readingRevision) return;
        boolean animate = !scaleChanged && isAnimated() && treeVisible.getValue()
                && showing.getValue() && getSkin() != null;
        needleAngle.set(motion.moveTo(target, System.nanoTime(), animate));
        if (revision != readingRevision) return;
        if (motion.moving()) timer.start();
        else timer.stop();
        notifyAccessibleAttributeChanged(AccessibleAttribute.VALUE);
        notifyAccessibleAttributeChanged(AccessibleAttribute.TEXT);
    }

    @Override public Object queryAccessibleAttribute(AccessibleAttribute attribute, Object... parameters) {
        return switch (attribute) {
            case VALUE -> getDisplayValue();
            case MIN_VALUE -> getRadialScale().minValue();
            case MAX_VALUE -> getRadialScale().maxValue();
            case TEXT -> getAccessibleText() != null ? getAccessibleText()
                    : Numbers.format(getDisplayValue()) + (getUnit().isEmpty() ? "" : " " + getUnit());
            default -> super.queryAccessibleAttribute(attribute, parameters);
        };
    }

    @Override protected Skin<?> createDefaultSkin() { return new GaugeSkin(this); }

    @Override public String getUserAgentStylesheet() {
        return RadialGauge.class.getResource("radial-gauge.css").toExternalForm();
    }

    /** Last accepted raw input, including finite overshoot. */
    public final double getValue() { return value.get(); }
    public final void setValue(double reading) { value.set(reading); }
    public final DoubleProperty valueProperty() { return value; }

    public final RadialScale getRadialScale() { return radialScale.get(); }
    public final void setRadialScale(RadialScale scale) { radialScale.set(scale); }
    public final ObjectProperty<RadialScale> radialScaleProperty() { return radialScale; }

    public final String getUnit() { return unit.get(); }
    public final void setUnit(String text) { unit.set(text); }
    public final StringProperty unitProperty() { return unit; }

    public final boolean isAnimated() { return animated.get(); }
    public final void setAnimated(boolean enabled) { animated.set(enabled); }
    public final BooleanProperty animatedProperty() { return animated; }

    public final boolean isReadoutVisible() { return readoutVisible.get(); }
    public final void setReadoutVisible(boolean visible) { readoutVisible.set(visible); }
    public final BooleanProperty readoutVisibleProperty() { return readoutVisible; }

    /** Clamped target reading, independent of animation. */
    public final double getDisplayValue() { return displayValue.get(); }
    public final ReadOnlyDoubleProperty displayValueProperty() { return displayValue.getReadOnlyProperty(); }

    public final double getTargetAngle() { return targetAngle.get(); }
    public final ReadOnlyDoubleProperty targetAngleProperty() { return targetAngle.getReadOnlyProperty(); }

    /** Instantaneous angle in clockwise degrees from up, for use by skins. */
    public final double getNeedleAngle() { return needleAngle.get(); }
    public final ReadOnlyDoubleProperty needleAngleProperty() { return needleAngle.getReadOnlyProperty(); }
}
