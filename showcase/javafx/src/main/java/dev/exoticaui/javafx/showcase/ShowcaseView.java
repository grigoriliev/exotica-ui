package dev.exoticaui.javafx.showcase;

import dev.exoticaui.javafx.radialgauge.RadialGauge;
import dev.exoticaui.javafx.radialgauge.RadialScale;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

final class ShowcaseView extends BorderPane implements AutoCloseable {
    private static final int SLIDER_STEPS = 100;

    final RadialGauge gauge = new RadialGauge();
    final Slider reading = new Slider(0, 100, 0);
    final TextField minimum = new TextField("0");
    final TextField maximum = new TextField("100");
    final Button apply = new Button("Apply");
    final Label error = new Label();
    final CheckBox animated = new CheckBox("Animate needle");
    final ChoiceBox<String> theme = new ChoiceBox<>();

    ShowcaseView() {
        gauge.setReadoutVisible(true);
        gauge.valueProperty().bind(reading.valueProperty());
        gauge.animatedProperty().bind(animated.selectedProperty());
        var preview = new StackPane(gauge);
        preview.setPadding(new Insets(24));
        preview.setStyle("-fx-background-color: #e4edf1;");
        setCenter(preview);

        reading.setMinorTickCount(0);
        setSteps(gauge.getRadialScale());
        apply.setOnAction(_ -> applyRange());
        theme.getItems().addAll("Light", "Dark");
        theme.setValue("Light");
        theme.setOnAction(_ -> {
            if ("Dark".equals(theme.getValue())) gauge.getStyleClass().add("dark");
            else gauge.getStyleClass().remove("dark");
        });
        var appearance = new HBox(10, label("Theme", theme), theme, animated);
        appearance.setAlignment(Pos.CENTER_LEFT);

        var title = new Label("Radial gauge");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #193449;");
        var panel = new VBox(16, title, new VBox(8, label("Reading", reading), reading),
                rangeEditors(), appearance, new Separator(), examples());
        panel.setPadding(new Insets(24));
        panel.setStyle("-fx-background-color: white; -fx-accent: #00796b; -fx-focus-color: #00796b;");
        var scroll = new ScrollPane(panel);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.setPrefWidth(390);
        setRight(scroll);
    }

    private VBox rangeEditors() {
        var low = new VBox(5, label("Minimum", minimum), minimum);
        var high = new VBox(5, label("Maximum", maximum), maximum);
        HBox.setHgrow(low, Priority.ALWAYS);
        HBox.setHgrow(high, Priority.ALWAYS);
        var fields = new HBox(10, low, high, apply);
        fields.setAlignment(Pos.BOTTOM_LEFT);
        apply.setMinWidth(USE_PREF_SIZE);
        error.setWrapText(true);
        error.setMinHeight(USE_PREF_SIZE);
        error.setStyle("-fx-text-fill: #a33019;");
        error.setManaged(false);
        return new VBox(6, fields, error);
    }

    private void applyRange() {
        RadialScale scale;
        try {
            scale = RangeDraft.parse(minimum.getText(), maximum.getText(), gauge.getRadialScale());
        } catch (IllegalArgumentException invalid) {
            error.setText(invalid.getMessage());
            error.setManaged(true);
            return;
        }

        double min = scale.minValue();
        double max = scale.maxValue();
        double value = Math.clamp(reading.getValue(), min, max);
        // Expand first so even disjoint ranges never cross the slider's opposite limit.
        if (min < reading.getMin()) reading.setMin(min);
        if (max > reading.getMax()) reading.setMax(max);
        reading.setMin(min);
        reading.setMax(max);
        setSteps(scale);
        reading.setValue(value);
        gauge.setRadialScale(scale);
        error.setText("");
        error.setManaged(false);
    }

    private void setSteps(RadialScale scale) {
        double min = scale.minValue();
        double max = scale.maxValue();
        double step = (max - min) / SLIDER_STEPS;
        // Arrow keys must advance even at the least precise end of the range.
        double spacing = Math.max(Math.ulp(min), Math.ulp(max));
        double increment = Math.max(step, spacing);
        reading.setBlockIncrement(increment);
        reading.setMajorTickUnit(increment);
        // Keep snapping only when neighboring ticks are distinct and End lands exactly on max.
        reading.setSnapToTicks(step >= 2 * spacing && min + SLIDER_STEPS * step == max);
    }

    private static VBox examples() {
        var code = new TextArea("""
                import dev.exoticaui.javafx.radialgauge.*;
                import javafx.beans.property.*;
                import java.util.List;

                // Create the dial
                var gauge = new RadialGauge();
                gauge.setReadoutVisible(true);

                // Bind a live reading
                var source = new SimpleDoubleProperty();
                gauge.valueProperty().bind(source);

                // Configure the scale and theme
                gauge.setRadialScale(new RadialScale(
                    -100, 0, -135, 270, 10, 5, List.of()));
                gauge.getStyleClass().add("dark");
                source.set(-50);
                """);
        code.setEditable(false);
        code.setWrapText(true);
        code.setStyle("-fx-font-family: monospace; -fx-font-size: 12px;");
        code.setPrefRowCount(16);
        code.setMinHeight(175);
        VBox.setVgrow(code, Priority.ALWAYS);
        var hint = new Label("Add radial-gauge-javafx to your project. Use these imports, then run the "
                + "statements on the JavaFX Application Thread and add gauge to your scene.");
        hint.setWrapText(true);
        hint.setMinHeight(USE_PREF_SIZE);
        var group = new VBox(8, label("Java examples", code), hint, code);
        VBox.setVgrow(group, Priority.ALWAYS);
        return group;
    }

    private static Label label(String text, Control control) {
        var label = new Label(text);
        label.setLabelFor(control);
        return label;
    }

    @Override public void close() {
        gauge.valueProperty().unbind();
        gauge.animatedProperty().unbind();
        apply.setOnAction(null);
        theme.setOnAction(null);
    }
}
