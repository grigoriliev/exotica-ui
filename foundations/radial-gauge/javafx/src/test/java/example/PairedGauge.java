package example;

import dev.exoticaui.javafx.radialgauge.*;
import javafx.scene.Group;
import javafx.scene.control.Skin;
import javafx.scene.control.SkinBase;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

import java.math.BigDecimal;
import java.util.List;

import static dev.exoticaui.javafx.radialgauge.RadialDial.*;

/** Synthetic artwork to demonstrate the exported skin API. */
public final class PairedGauge extends RadialGauge {
    public PairedGauge() {
        setRadialScale(new RadialScale(0, 10, -135, 270, 10, 10, List.of()));
        setUnit("bar");
        setReadoutVisible(true);
    }

    @Override protected Skin<?> createDefaultSkin() { return new PairedSkin(this); }

    public static final class PairedSkin extends SkinBase<PairedGauge> {
        public RadialDial dial;
        public Group shadow, hand;
        public final Group marks = new Group();
        public final Group labels = new Group();
        public final Group tracks = new Group();
        public final Text unit = text("", 52);
        public final Text reading = text("", 64);
        public final Circle hub = new Circle(CENTER, CENTER, 28, Color.BLACK);

        public PairedSkin(PairedGauge gauge) { super(gauge); }

        @Override public void install() {
            var gauge = getSkinnable();
            dial = new RadialDial(gauge.needleAngleProperty());
            shadow = dial.needle(profile(Color.rgb(0, 0, 0, .22)));
            shadow.setTranslateX(17);
            shadow.setTranslateY(10);
            hand = dial.needle(profile(Color.BLACK));
            var glass = new Circle(CENTER, CENTER, 454, Color.TRANSPARENT);
            glass.setStroke(Color.WHITE);
            glass.setStrokeWidth(6);
            dial.getChildren().addAll(new Circle(CENTER, CENTER, 490, Color.DARKSLATEGRAY),
                    new Circle(CENTER, CENTER, 460, Color.IVORY), tracks, marks, labels,
                    atPolar(180, 251, unit), atPolar(180, 345, reading), shadow, hand, hub, glass);
            getChildren().add(dial);
            rebuild();
            updateText();
            registerChangeListener(gauge.radialScaleProperty(), _ -> rebuild());
            registerChangeListener(gauge.displayValueProperty(), _ -> updateText());
            registerChangeListener(gauge.readoutVisibleProperty(), _ -> updateText());
            registerChangeListener(gauge.unitProperty(), _ -> updateText());
        }

        private void updateText() {
            var gauge = getSkinnable();
            unit.setText(gauge.getUnit());
            reading.setVisible(gauge.isReadoutVisible());
            reading.setText(number(gauge.getDisplayValue()));
        }

        private static String number(double value) {
            return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
        }

        private static Text text(String value, int size) {
            var text = new Text(value);
            text.setFont(Font.font(size));
            return text;
        }

        private static Polygon profile(Color color) {
            var shape = new Polygon(-13, 70, 0, -283, 13, 70);
            shape.setFill(color);
            return shape;
        }

        private static <S extends Shape> S stroke(S shape, Color color, double width) {
            shape.setStroke(color);
            shape.setStrokeWidth(width);
            return shape;
        }

        private void rebuild() {
            var model = getSkinnable().getRadialScale();
            tracks.getChildren().clear();
            marks.getChildren().clear();
            labels.getChildren().clear();
            for (var zone : model.warningZones()) {
                double from = model.angleFor(zone.from());
                tracks.getChildren().add(stroke(arc(310, from, model.angleFor(zone.to()) - from), Color.RED, 8));
            }
            tracks.getChildren().addAll(
                    stroke(arc(265, model.startAngle(), model.sweepAngle()), Color.BLACK, 3.5),
                    stroke(arc(258, model.startAngle(), model.sweepAngle()), Color.FIREBRICK, 3));
            var ticks = model.ticks();
            for (var tick : ticks) {
                int length = switch (tick.type()) {
                    case MAJOR -> 33;
                    case HALF -> 23;
                    case MINOR -> 13;
                };
                var pair = new Group(stroke(new Line(0, -265, 0, -265 - length), Color.BLACK, 4),
                        stroke(new Line(0, -258, 0, -258 + length * .84), Color.FIREBRICK, 3));
                marks.getChildren().add(atAngle(tick.angle(), pair));
                if (tick.type() == TickType.MAJOR) {
                    boolean end = tick.index() == 0 || tick.index() == ticks.size() - 1;
                    labels.getChildren().add(atPolar(tick.angle(), end ? 344 : 334, text(number(tick.value()), 48)));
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
            }
            super.dispose();
        }
    }
}
