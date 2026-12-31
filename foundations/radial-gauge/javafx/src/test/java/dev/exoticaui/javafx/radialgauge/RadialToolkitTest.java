package dev.exoticaui.javafx.radialgauge;

import example.PairedGauge;
import example.PairedGauge.PairedSkin;
import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.geometry.Point2D;
import javafx.scene.*;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.scene.text.Text;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import static javafx.scene.AccessibleAttribute.*;
import static org.junit.jupiter.api.Assertions.*;

class RadialToolkitTest {
    @BeforeAll static void start() {
        var ready = new CompletableFuture<Void>();
        Thread.ofPlatform().daemon().start(() -> {
            try {
                Platform.startup(() -> {
                    Platform.setImplicitExit(false);
                    ready.complete(null);
                });
            } catch (Throwable failure) {
                ready.completeExceptionally(failure);
            }
        });
        try {
            ready.get(20, TimeUnit.SECONDS);
        } catch (Exception failure) {
            throw new AssertionError("JavaFX startup failed. Check native libraries and display.", failure);
        }
    }

    private static void fx(Runnable test) throws Exception {
        var task = new FutureTask<>(test, null);
        Platform.runLater(task);
        task.get(15, TimeUnit.SECONDS);
    }

    @AfterEach void closeWindows() throws Exception {
        fx(() -> List.copyOf(Window.getWindows()).forEach(Window::hide));
    }

    private static final RadialScale DENSE = new RadialScale(0, 10, -135, 270, 10, 10, List.of());
    private static final RadialScale WARNING = new RadialScale(0, 100, -135, 270, 10, 5,
            List.of(new WarningZone(80, 100)));

    private static Stage show(Parent root) {
        var stage = new Stage();
        stage.setScene(new Scene(root));
        stage.show();
        return stage;
    }

    @Test void listenerExpandsRangeDuringDisplayUpdate() throws Exception {
        fx(() -> {
            var gauge = new RadialGauge();
            var sensor = new SimpleDoubleProperty();
            gauge.valueProperty().bind(sensor);
            gauge.displayValueProperty().addListener((_, _, display) -> {
                if (display.doubleValue() == 100) {
                    gauge.setRadialScale(new RadialScale(0, 200, -135, 270, 10, 5, List.of()));
                }
            });
            sensor.set(150);
            assertEquals(150, gauge.getDisplayValue());
            assertEquals(67.5, gauge.getTargetAngle());
            assertEquals(67.5, gauge.getNeedleAngle());
            assertEquals("150", gauge.queryAccessibleAttribute(TEXT));
        });
    }

    @Test void listenerChangesReadingDuringTargetUpdate() throws Exception {
        fx(() -> {
            var gauge = new RadialGauge();
            gauge.targetAngleProperty().addListener((_, _, angle) -> {
                if (angle.doubleValue() > 100) gauge.setValue(50);
            });
            gauge.setValue(100);
            assertEquals(50, gauge.getValue());
            assertEquals(50, gauge.getDisplayValue());
            assertEquals(0, gauge.getTargetAngle());
            assertEquals(0, gauge.getNeedleAngle());
        });
    }

    @Test void directAndBoundReadings() throws Exception {
        fx(() -> {
            var gauge = new RadialGauge();
            gauge.setValue(25);
            var original = gauge.getRadialScale();
            assertThrows(IllegalArgumentException.class, () -> gauge.setValue(Double.NaN));
            assertThrows(IllegalArgumentException.class, () -> gauge.valueProperty().set(Double.POSITIVE_INFINITY));
            assertThrows(IllegalArgumentException.class, () -> gauge.valueProperty().setValue(null));
            assertThrows(IllegalArgumentException.class, () -> gauge.animatedProperty().setValue(null));
            assertThrows(IllegalArgumentException.class, () -> gauge.setUnit(null));
            assertThrows(IllegalArgumentException.class, () -> gauge.setRadialScale(null));
            assertSame(original, gauge.getRadialScale());
            var changes = new ArrayList<Number>();
            gauge.valueProperty().addListener((_, _, n) -> changes.add(n));
            var source = new SimpleObjectProperty<Number>(Double.NaN);
            gauge.valueProperty().bind(source);
            assertThrows(RuntimeException.class, () -> gauge.setValue(99));
            source.set(null);
            source.set(Double.NEGATIVE_INFINITY);
            source.set(Double.POSITIVE_INFINITY);
            assertTrue(changes.isEmpty());
            assertEquals(25, gauge.getDisplayValue());
            source.set(75);
            assertEquals(List.of(75.0), changes);
            assertEquals(67.5, gauge.getTargetAngle());
            var next = new SimpleDoubleProperty(50);
            gauge.valueProperty().bind(next);
            source.set(0);
            assertEquals(50, gauge.getDisplayValue());
            next.set(120);
            assertEquals(120, next.get());
            assertEquals(120, gauge.getValue());
            assertEquals(100, gauge.getDisplayValue());
            assertEquals(135, gauge.getNeedleAngle());
            gauge.valueProperty().unbind();
            assertEquals(120, gauge.getValue());
            gauge.setValue(75);
            next.set(90);
            assertEquals(75, gauge.getValue());
        });
    }

    @Test void atomicScaleAndAccessibleReading() throws Exception {
        fx(() -> {
            var gauge = new RadialGauge();
            gauge.setValue(150);
            var source = new SimpleObjectProperty<RadialScale>();
            var displays = new ArrayList<Double>();
            gauge.radialScaleProperty().addListener((_, _, _) -> displays.add(gauge.getDisplayValue()));
            gauge.radialScaleProperty().bind(source);
            assertEquals(100, gauge.getDisplayValue());
            source.set(new RadialScale(100, 200, -135, 270, 10, 5, List.of()));
            assertEquals(0, gauge.getNeedleAngle());
            source.set(null);
            source.set(DENSE);
            assertEquals(List.of(150.0, 10.0), displays);
            var unit = new SimpleStringProperty("bar");
            gauge.unitProperty().bind(unit);
            unit.set(null);
            assertEquals(AccessibleRole.TEXT, gauge.getAccessibleRole());
            assertFalse(gauge.isReadoutVisible());
            assertEquals(0.0, gauge.queryAccessibleAttribute(MIN_VALUE));
            assertEquals(10.0, gauge.queryAccessibleAttribute(MAX_VALUE));
            assertEquals(10.0, gauge.queryAccessibleAttribute(VALUE));
            assertEquals("10 bar", gauge.queryAccessibleAttribute(TEXT));
            unit.set("kPa");
            assertEquals("10 kPa", gauge.queryAccessibleAttribute(TEXT));
            var flag = new SimpleObjectProperty<>(true);
            gauge.readoutVisibleProperty().bind(flag);
            flag.set(null);
            assertTrue(gauge.isReadoutVisible());
            flag.set(false);
            assertFalse(gauge.isReadoutVisible());
        });
    }

    private static void point(double x, double y, Point2D actual) {
        assertEquals(x, actual.getX(), 1e-6);
        assertEquals(y, actual.getY(), 1e-6);
    }

    @Test void fitAndUprightLabels() throws Exception {
        fx(() -> {
            try (var dial = new RadialDial(new SimpleDoubleProperty())) {
                assertFalse(dial.isManaged());
                dial.fit(10, 20, 320, 200);
                point(170, 120, dial.localToParent(500, 500));
                dial.getChildren().add(new Rectangle(-600, 0, 800, 900));
                dial.fit(10, 20, 320, 200);
                dial.fit(10, 20, 320, 200);
                point(70, 20, dial.localToParent(0, 0));
                point(170, 120, dial.localToParent(500, 500));
                var marker = RadialDial.atAngle(90, new Line(0, 0, 0, -100));
                point(500, 500, marker.localToParent(0, 0));
                point(600, 500, marker.localToParent(0, -100));
                var label = new Text("bar");
                var upright = RadialDial.atPolar(180, 251, label);
                dial.getChildren().add(upright);
                var root = new Group(dial);
                new Scene(root);
                label.setStyle("-fx-font-size: 64px");
                label.setText("kPa");
                root.applyCss();
                root.layout();
                var bounds = label.getLayoutBounds();
                point(500, 751, upright.localToParent(bounds.getCenterX(), bounds.getCenterY()));
                for (int w : new int[]{0, 240}) {
                    dial.fit(0, 0, w, w == 0 ? 240 : -1);
                    assertEquals(dial.localToParent(0, 0), dial.localToParent(1000, 1000));
                }
                dial.fit(0, 0, 240, 240);
                assertThrows(IllegalArgumentException.class, () -> dial.fit(Double.NaN, 0, 1, 1));
                assertThrows(IllegalArgumentException.class, () -> dial.fit(0, 0, Double.POSITIVE_INFINITY, 1));
                point(120, 120, dial.localToParent(500, 500));
                point(240, 240, dial.localToParent(1000, 1000));
            }
        });
    }

    @Test void concentricArcs() throws Exception {
        fx(() -> {
            for (int radius : new int[]{265, 258, 310}) {
                boolean zone = radius == 310;
                var arc = RadialDial.arc(radius, zone ? 150 : -135, zone ? 60 : 270);
                assertEquals(ArcType.OPEN, arc.getType());
                assertNull(arc.getFill());
                assertEquals(500, arc.getCenterX());
                assertEquals(500, arc.getCenterY());
                assertEquals(radius, arc.getRadiusX());
                assertEquals(radius, arc.getRadiusY());
                assertEquals(zone ? -60 : 225, arc.getStartAngle());
                assertEquals(zone ? -120 : -45, arc.getStartAngle() + arc.getLength());
                arc.setStroke(Color.RED);
                arc.setStrokeWidth(4);
                assertEquals(Color.RED, arc.getStroke());
                assertTrue(arc.contains(500, zone ? 810 : 500 - radius));
                assertFalse(arc.contains(500, zone ? 190 : 500 + radius));
            }
        });
    }

    @Test void independentNeedles() throws Exception {
        fx(() -> {
            var raw = new SimpleDoubleProperty(-135);
            var angle = new SimpleDoubleProperty() {
                int observers;
                @Override public void addListener(javafx.beans.InvalidationListener l) { super.addListener(l); observers++; }
                @Override public void removeListener(javafx.beans.InvalidationListener l) { super.removeListener(l); observers--; }
            };
            angle.bind(raw);
            var dial = new RadialDial(angle);
            var first = dial.needle(new Line());
            tip(first, 299.9, 700.1);
            raw.set(0);
            var second = dial.needle(new Line());
            tip(first, 500, 217);
            tip(second, 500, 217);
            try (var other = new RadialDial(angle)) {
                var live = other.needle(new Line());
                assertEquals(2, angle.observers);
                raw.set(40.5);
                tip(first, 683.8, 284.8);
                tip(second, 683.8, 284.8);
                dial.close();
                dial.close();
                assertEquals(1, angle.observers);
                assertThrows(IllegalStateException.class, () -> dial.needle(new Line()));
                raw.set(135);
                assertTrue(angle.isBound());
                tip(first, 683.8, 284.8);
                tip(live, 700.1, 700.1);
            }
            assertEquals(0, angle.observers);
        });
    }

    private static void tip(Group profile, double x, double y) {
        var point = profile.localToParent(0, -283);
        assertEquals(x, point.getX(), .05);
        assertEquals(y, point.getY(), .05);
    }

    @Test void pairedAppearance() throws Exception {
        fx(() -> {
            var gauge = new PairedGauge();
            var source = new SimpleDoubleProperty();
            gauge.valueProperty().bind(source);
            var box = new HBox(gauge);
            box.setFillHeight(false);
            show(box);
            assertEquals(0, gauge.minWidth(-1));
            assertEquals(0, gauge.minHeight(-1));
            assertEquals(Double.MAX_VALUE, gauge.maxWidth(-1));
            assertEquals(Double.MAX_VALUE, gauge.maxHeight(-1));
            assertEquals(240, gauge.getWidth());
            assertEquals(240, gauge.getHeight());
            var skin = (PairedSkin) gauge.getSkin();
            assertEquals(101, skin.marks.getChildren().size());
            assertEquals(11, skin.labels.getChildren().size());
            assertEquals(2, skin.tracks.getChildren().size());
            var pair = (Group) skin.marks.getChildren().get(65);
            assertEquals(2, ((Group) pair.getChildren().getFirst()).getChildren().size());
            tip(pair, 683.8, 284.8);
            skin.dial.fit(10, 20, 320, 200);
            for (int i : new int[]{0, 5, 10}) {
                var label = skin.labels.getChildren().get(i);
                var b = label.getBoundsInParent();
                var center = skin.dial.localToParent(b.getCenterX(), b.getCenterY());
                if (i == 5) point(170, 53.2, center);
                else assertEquals(68.8, center.distance(170, 120), .001);
            }
            var layers = List.copyOf(skin.dial.getChildren());
            var marks = List.copyOf(skin.marks.getChildren());
            var labels = List.copyOf(skin.labels.getChildren());
            var tracks = List.copyOf(skin.tracks.getChildren());
            for (double[] row : new double[][]{{0,299.9,700.1},{5,500,217},{6.5,683.8,284.8},{10,700.1,700.1}}) {
                source.set(row[0]);
                tip(skin.hand, row[1], row[2]);
                tip(skin.shadow, row[1] + 17, row[2] + 10);
                assertEquals(500, skin.hub.getCenterX());
                assertEquals(500, skin.hub.getCenterY());
            }
            assertEquals(layers, skin.dial.getChildren());
            assertEquals(marks, skin.marks.getChildren());
            assertEquals(labels, skin.labels.getChildren());
            assertEquals(tracks, skin.tracks.getChildren());
            source.set(Double.NaN);
            assertEquals(10, gauge.getDisplayValue());
            source.set(6.5);
            assertEquals("6.5 bar", gauge.queryAccessibleAttribute(TEXT));
            assertEquals("6.5", skin.reading.getText());
            assertEquals(40.5, gauge.getNeedleAngle());
            gauge.setRadialScale(new RadialScale(0, 1, -135, 270, 4, 1, List.of()));
            skin.dial.fit(0, 0, 180, 300);
            point(90, 150, skin.dial.localToParent(500, 500));
            assertEquals(5, skin.marks.getChildren().size());
            assertEquals(5, skin.labels.getChildren().size());
            gauge.setPrefSize(320, 200);
            gauge.setSkin(new PairedSkin(gauge));
            assertEquals(320, gauge.prefWidth(-1));
            assertEquals(200, gauge.prefHeight(-1));
        });
    }

    @Test void displayedAndAccessibleTargets() throws Exception {
        fx(() -> {
            var gauge = new RadialGauge();
            gauge.setReadoutVisible(true);
            var source = new SimpleDoubleProperty();
            gauge.valueProperty().bind(source);
            show(new StackPane(gauge));
            var text = (Text) gauge.lookup(".gauge-readout");
            for (int[] row : new int[][]{{-20,0,-135}, {0,0,-135}, {50,50,0}, {100,100,135}, {120,100,135}}) {
                source.set(row[0]);
                assertEquals(row[0], gauge.getValue());
                assertEquals((double) row[1], gauge.queryAccessibleAttribute(VALUE));
                assertEquals(Integer.toString(row[1]), text.getText());
                assertEquals(row[2], gauge.getNeedleAngle());
            }
            source.set(50);
            for (double invalid : new double[]{Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
                source.set(invalid);
                assertEquals(50, gauge.getValue());
                assertEquals("50", text.getText());
                assertEquals(0, gauge.getNeedleAngle());
            }
            source.set(75);
            assertEquals(67.5, gauge.getNeedleAngle());
            var zones = new ArrayList<>(List.of(new WarningZone(.8, 1)));
            gauge.setRadialScale(new RadialScale(0, 1, -135, 270, 4, 1, zones));
            zones.clear();
            assertNotNull(gauge.lookup(".gauge-warning"));
            assertEquals(List.of("0", "0.25", "0.5", "0.75", "1"), gauge.lookupAll(".gauge-number").stream()
                    .map(node -> ((Text) node).getText()).sorted().toList());
        });
    }

    @Test void sceneLayout() throws Exception {
        fx(() -> {
            var gauge = new RadialGauge();
            show(new Group(gauge));
            assertEquals(-135, gauge.getNeedleAngle());
            assertFalse(gauge.isAnimated());
            assertEquals("", gauge.getUnit());
            assertEquals(51, gauge.lookupAll(".gauge-tick").size());
            assertEquals(11, gauge.lookupAll(".gauge-number").size());
            assertNull(gauge.lookup(".gauge-warning"));
            var dial = (RadialDial) gauge.getChildrenUnmodifiable().getFirst();
            var hand = gauge.lookup(".gauge-hand").getParent();
            for (int[] size : new int[][]{{320,200},{180,300}}) {
                gauge.resize(size[0], size[1]);
                gauge.layout();
                point(size[0] / 2, size[1] / 2, dial.localToParent(500, 500));
                assertEquals(Math.min(size[0], size[1]), dial.localToParent(0, 0)
                        .distance(dial.localToParent(1000, 0)), .001);
            }
            gauge.setPadding(new javafx.geometry.Insets(20, 30, 40, 10));
            gauge.resize(360, 260);
            gauge.layout();
            point(170, 120, dial.localToParent(500, 500));
            tip((Group) hand, 299.9, 700.1);
            gauge.setValue(50);
            tip((Group) hand, 500, 217);
            gauge.setValue(120);
            tip((Group) hand, 700.1, 700.1);
            gauge.setRadialScale(DENSE);
            var ticks = gauge.lookupAll(".gauge-tick");
            assertEquals(101, ticks.size());
            gauge.setValue(6.5);
            gauge.setUnit("bar");
            tip((Group) hand, 683.8, 284.8);
            gauge.setUnit("kPa");
            assertEquals("6.5 kPa", gauge.queryAccessibleAttribute(TEXT));
            assertEquals("kPa", ((Text) gauge.lookup(".gauge-unit")).getText());
            var readout = (Text) gauge.lookup(".gauge-readout");
            assertFalse(readout.isVisible());
            gauge.setReadoutVisible(true);
            assertEquals("6.5", readout.getText());
            assertTrue(readout.isVisible());
            assertEquals(ticks, gauge.lookupAll(".gauge-tick"));
        });
    }

    private static void paints(RadialGauge gauge, String face, String ink, String needle, String warning) {
        gauge.applyCss();
        assertEquals(Color.web(face), ((Shape) gauge.lookup(".gauge-face")).getFill());
        assertEquals(Color.web(ink), ((Shape) gauge.lookup(".gauge-tick")).getStroke());
        assertEquals(Color.web(ink), ((Text) gauge.lookup(".gauge-number")).getFill());
        assertEquals(Color.web(ink), ((Text) gauge.lookup(".gauge-unit")).getFill());
        assertEquals(Color.web(needle), ((Shape) gauge.lookup(".gauge-hand")).getFill());
        assertEquals(Color.web(warning), ((Shape) gauge.lookup(".gauge-warning")).getStroke());
    }

    @Test void downwardGraduationClearsReadout() throws Exception {
        fx(() -> {
            var gauge = new RadialGauge();
            gauge.setPrefSize(360, 360);
            gauge.setReadoutVisible(true);
            gauge.setUnit("bar");
            var root = new StackPane(gauge);
            show(root);
            for (var scale : List.of(new RadialScale(0, 100, 45, 270, 4, 5, List.of()),
                    new RadialScale(0, 100, 120, 120, 4, 5, List.of()))) {
                gauge.setRadialScale(scale);
                gauge.setValue(75);
                root.applyCss();
                root.layout();
                var readout = (Text) gauge.lookup(".gauge-readout");
                assertTrue(readout.isVisible());
                assertEquals("75", readout.getText());
                var bounds = readout.localToScene(readout.getLayoutBounds());
                var labels = gauge.lookupAll(".gauge-number");
                assertEquals(5, labels.size());
                for (var label : labels) {
                    assertFalse(bounds.intersects(label.localToScene(label.getLayoutBounds())),
                            "Readout overlaps " + ((Text) label).getText());
                }
                var unit = gauge.lookup(".gauge-unit");
                assertFalse(bounds.intersects(unit.localToScene(unit.getLayoutBounds())));
            }
        });
    }

    @Test void liveStylesAndWarning() throws Exception {
        fx(() -> {
            var gauge = new RadialGauge();
            gauge.setRadialScale(WARNING);
            gauge.setUnit("Hz");
            gauge.setReadoutVisible(true);
            gauge.setValue(50);
            show(new StackPane(gauge));
            var band = (Arc) gauge.lookup(".gauge-warning");
            assertEquals(9, band.getStartAngle());
            assertEquals(-54, band.getLength());
            gauge.setValue(90);
            assertSame(band, gauge.lookup(".gauge-warning"));
            paints(gauge, "#f5f8fa", "#193449", "#008477", "#d54b27");
            gauge.getStyleClass().add("dark");
            gauge.setStyle("-exotica-face: beige; -exotica-ink: black; -exotica-needle: blue; -exotica-warning: red;");
            paints(gauge, "beige", "black", "blue", "red");
            gauge.setStyle("");
            paints(gauge, "#112435", "#def0fa", "#52e4c4", "#ff805c");
            gauge.getStyleClass().remove("dark");
            paints(gauge, "#f5f8fa", "#193449", "#008477", "#d54b27");
            assertEquals(108, gauge.getNeedleAngle());
            assertEquals(90, gauge.getDisplayValue());
        });
    }

    @Test void equalScaleReplacementSettlesButInvalidBindingDoesNot() throws Exception {
        fx(() -> {
            var gauge = new RadialGauge();
            gauge.setAnimated(true);
            show(new StackPane(gauge));
            gauge.setValue(100);
            var source = new SimpleObjectProperty<RadialScale>();
            gauge.radialScaleProperty().bind(source);
            assertEquals(-135, gauge.getNeedleAngle());
            source.set(new RadialScale(0, 100, -135, 270, 10, 5, List.of()));
            assertEquals(135, gauge.getNeedleAngle());
        });
    }

    @Test void motionFollowsCurrentAncestorsOnly() throws Exception {
        fx(() -> {
            var gauge = new RadialGauge();
            gauge.setAnimated(true);
            var branch = new StackPane(gauge);
            var first = new StackPane(branch);
            var second = new StackPane();
            show(new StackPane(first, second));

            gauge.setValue(100);
            assertEquals(-135, gauge.getNeedleAngle());
            first.setVisible(false);
            assertEquals(135, gauge.getNeedleAngle());
            gauge.setValue(75);
            assertEquals(67.5, gauge.getNeedleAngle());
            first.setVisible(true);
            assertEquals(67.5, gauge.getNeedleAngle());

            first.getChildren().remove(branch);
            second.getChildren().add(branch);
            gauge.setValue(0);
            first.setVisible(false);
            assertEquals(67.5, gauge.getNeedleAngle());
            second.setVisible(false);
            assertEquals(-135, gauge.getNeedleAngle());
            branch.setVisible(false);
            second.setVisible(true);
            gauge.setValue(50);
            assertEquals(0, gauge.getNeedleAngle());
            branch.setVisible(true);
            gauge.setValue(100);
            assertEquals(0, gauge.getNeedleAngle());
        });
    }

    @Test void visibleMotionAndReconnection() throws Exception {
        var finished = new CompletableFuture<Void>();
        var pulses = new ArrayList<Double>();
        fx(() -> {
            var gauge = new RadialGauge();
            gauge.setRadialScale(DENSE);
            gauge.setUnit("bar");
            gauge.setAnimated(true);
            var input = new SimpleDoubleProperty(5);
            gauge.valueProperty().bind(input);
            var root = new StackPane(gauge);
            var stage = show(root);
            assertEquals(0, gauge.getNeedleAngle());
            input.set(12);
            assertEquals(0, gauge.getNeedleAngle());
            assertEquals("10 bar", gauge.queryAccessibleAttribute(TEXT));
            assertEquals(10.0, gauge.queryAccessibleAttribute(VALUE));
            gauge.setUnit("kPa");
            gauge.setReadoutVisible(true);
            assertEquals("10", ((Text) gauge.lookup(".gauge-readout")).getText());
            assertEquals("10 kPa", gauge.queryAccessibleAttribute(TEXT));
            stage.hide();
            assertEquals(135, gauge.getNeedleAngle());
            input.set(0);
            input.set(6.5);
            stage.show();
            assertEquals(40.5, gauge.getNeedleAngle());
            input.set(0);
            root.getChildren().clear();
            assertEquals(-135, gauge.getNeedleAngle());
            input.set(5);
            input.set(10);
            root.getChildren().add(gauge);
            assertEquals(135, gauge.getNeedleAngle());
            input.set(0);
            gauge.setAnimated(false);
            assertEquals(-135, gauge.getNeedleAngle());
            gauge.setAnimated(true);
            input.set(10);
            gauge.setRadialScale(WARNING);
            assertEquals(-108, gauge.getNeedleAngle());
            var old = gauge.getChildrenUnmodifiable().getFirst();
            var retired = (Text) gauge.lookup(".gauge-readout");
            input.set(70);
            gauge.setSkin(null);
            assertNull(old.getParent());
            assertEquals(54, gauge.getNeedleAngle());
            gauge.setSkin(gauge.createDefaultSkin());
            assertEquals(1, gauge.getChildrenUnmodifiable().size());
            assertTrue(gauge.valueProperty().isBound());
            gauge.needleAngleProperty().addListener((_, _, value) -> {
                pulses.add(value.doubleValue());
                if (value.doubleValue() == 135) finished.complete(null);
            });
            input.set(100);
            assertEquals("70", retired.getText());
            assertEquals("100", ((Text) gauge.lookup(".gauge-readout")).getText());
            assertEquals(54, gauge.getNeedleAngle());
        });
        finished.get(10, TimeUnit.SECONDS);
        assertEquals(135.0, pulses.getLast());
        for (int i = 1; i < pulses.size(); i++) assertTrue(pulses.get(i) > pulses.get(i - 1));
    }

    @Test void replaceSkinsDuringMotion() throws Exception {
        var finished = new CompletableFuture<Void>();
        var positions = new ArrayList<Double>();
        fx(() -> {
            var gauge = new PairedGauge();
            var input = new SimpleDoubleProperty();
            gauge.valueProperty().bind(input);
            show(new StackPane(gauge));
            var installed = (PairedSkin) gauge.getSkin();
            var pending = new PairedSkin(gauge);
            input.set(5);
            assertNull(pending.dial);
            assertEquals(List.of(installed.dial), gauge.getChildrenUnmodifiable());
            tip(installed.hand, 500, 217);
            input.set(0);
            gauge.setAnimated(true);
            input.set(5);
            assertEquals(-135, gauge.getNeedleAngle());
            for (int i = 0; i < 3; i++) {
                var old = (PairedSkin) gauge.getSkin();
                var next = i == 0 ? pending : new PairedSkin(gauge);
                var frozen = old.hand.localToParent(0, -283);
                var text = old.reading.getText();
                gauge.setSkin(next);
                assertEquals(gauge.getTargetAngle(), gauge.getNeedleAngle());
                assertNull(old.dial.getParent());
                assertEquals(List.of(next.dial), gauge.getChildrenUnmodifiable());
                assertTrue(gauge.valueProperty().isBound());
                if (i == 2) {
                    gauge.needleAngleProperty().addListener((_, _, angle) -> {
                        positions.add(angle.doubleValue());
                        if (angle.doubleValue() == 40.5) finished.complete(null);
                    });
                }
                input.set(i == 0 ? 10 : i == 1 ? 5 : 6.5);
                assertEquals(frozen, old.hand.localToParent(0, -283));
                assertEquals(text, old.reading.getText());
                assertEquals(next.reading.getText() + " bar", gauge.queryAccessibleAttribute(TEXT));
            }
            assertEquals("6.5 bar", gauge.queryAccessibleAttribute(TEXT));
            assertEquals(0, gauge.getNeedleAngle());
        });
        finished.get(10, TimeUnit.SECONDS);
        assertEquals(40.5, positions.getLast());
        for (int i = 1; i < positions.size(); i++) assertTrue(positions.get(i) > positions.get(i - 1));
    }
}
