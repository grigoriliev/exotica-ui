package dev.exoticaui.javafx.radialgauge.internal;

import dev.exoticaui.javafx.radialgauge.*;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.SkinBase;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.text.Text;

import static dev.exoticaui.javafx.radialgauge.RadialDial.*;

public final class GaugeSkin extends SkinBase<RadialGauge> {
    private RadialDial dial;
    private final Group scale = new Group();
    private final Text unit = styled(new Text(), "gauge-unit");
    private final Text reading = styled(new Text(), "gauge-readout");

    public GaugeSkin(RadialGauge gauge) {
        super(gauge);
    }

    @Override public void install() {
        var gauge = getSkinnable();
        dial = new RadialDial(gauge.needleAngleProperty());
        var face = styled(new Circle(CENTER, CENTER, 492), "gauge-face");
        var hand = styled(new Polygon(-15, 20, -6, -397, 0, -422, 6, -397, 15, 20), "gauge-hand");
        var hub = styled(new Circle(CENTER, CENTER, 34), "gauge-hub");
        // Keep both text rows inside the numeral ring even when the scale crosses 180°.
        dial.getChildren().addAll(face, scale, atPolar(180, 95, unit), atPolar(180, 205, reading),
                dial.needle(hand), hub, styled(new Circle(CENTER, CENTER, 13), "gauge-pin"));
        rebuildScale();
        unit.setText(gauge.getUnit());
        updateReading();
        registerChangeListener(gauge.radialScaleProperty(), _ -> rebuildScale());
        registerChangeListener(gauge.unitProperty(), _ -> unit.setText(gauge.getUnit()));
        registerChangeListener(gauge.displayValueProperty(), _ -> updateReading());
        registerChangeListener(gauge.readoutVisibleProperty(), _ -> updateReading());
        getChildren().add(dial);
    }

    private static <T extends Node> T styled(T node, String style) {
        node.getStyleClass().add(style);
        return node;
    }

    private void updateReading() {
        reading.setVisible(getSkinnable().isReadoutVisible());
        reading.setText(Numbers.format(getSkinnable().getDisplayValue()));
    }

    private void rebuildScale() {
        var model = getSkinnable().getRadialScale();
        var nodes = scale.getChildren();
        nodes.clear();
        for (var zone : model.warningZones()) {
            double from = model.angleFor(zone.from());
            nodes.add(styled(arc(463, from, model.angleFor(zone.to()) - from), "gauge-warning"));
        }
        var ticks = model.ticks();
        var labels = Numbers.labels(ticks.stream().filter(t -> t.type() == TickType.MAJOR)
                .map(RadialTick::value).toList()).iterator();
        for (var tick : ticks) {
            double inner = switch (tick.type()) {
                case MAJOR -> 375;
                case HALF -> 399;
                case MINOR -> 419;
            };
            var mark = styled(new Line(0, -441, 0, -inner), "gauge-tick");
            mark.setStrokeWidth(tick.type() == TickType.MAJOR ? 10 : 5);
            nodes.add(atAngle(tick.angle(), mark));
            if (tick.type() == TickType.MAJOR) {
                nodes.add(atPolar(tick.angle(), 308, styled(new Text(labels.next()), "gauge-number")));
            }
        }
    }

    @Override protected void layoutChildren(double x, double y, double w, double h) {
        dial.fit(x, y, w, h);
    }

    @Override public void dispose() {
        if (getSkinnable() == null) return;
        if (dial != null) {
            getChildren().remove(dial);
            dial.close();
            dial = null;
        }
        super.dispose();
    }
}
