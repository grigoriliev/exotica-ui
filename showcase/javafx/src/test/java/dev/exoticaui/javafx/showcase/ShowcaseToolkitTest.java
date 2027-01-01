package dev.exoticaui.javafx.showcase;

import javafx.application.Platform;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.shape.Shape;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static javafx.scene.AccessibleAttribute.*;
import static org.junit.jupiter.api.Assertions.*;

class ShowcaseToolkitTest {
    private Showcase app;
    private Stage stage;
    private ShowcaseView view;

    @BeforeAll static void startToolkit() {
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

    @BeforeEach void launch() throws Exception {
        fx(() -> {
            app = new Showcase();
            stage = new Stage();
            app.start(stage);
            view = (ShowcaseView) stage.getScene().getRoot();
        });
    }

    @AfterEach void close() throws Exception {
        fx(() -> {
            stage.close();
            app.stop();
            assertFalse(view.gauge.valueProperty().isBound());
            assertFalse(view.gauge.animatedProperty().isBound());
        });
    }

    private void reading(double expected, String text) {
        assertEquals(expected, view.reading.getValue());
        assertEquals(expected, view.gauge.getValue());
        assertEquals(expected, view.gauge.getDisplayValue());
        assertEquals(expected, view.gauge.queryAccessibleAttribute(VALUE));
        assertEquals(text, ((Text) view.gauge.lookup(".gauge-readout")).getText());
    }

    private void bounds(double min, double max) {
        assertEquals(min, view.reading.getMin());
        assertEquals(max, view.reading.getMax());
        assertEquals(min, view.gauge.getRadialScale().minValue());
        assertEquals(max, view.gauge.getRadialScale().maxValue());
        assertEquals(min, view.gauge.queryAccessibleAttribute(MIN_VALUE));
        assertEquals(max, view.gauge.queryAccessibleAttribute(MAX_VALUE));
    }

    @Test void firstLaunchAndLiveReading() throws Exception {
        fx(() -> {
            assertTrue(stage.isShowing());
            assertTrue(stage.isResizable());
            assertEquals("0", view.minimum.getText());
            assertEquals("100", view.maximum.getText());
            assertEquals("Light", view.theme.getValue());
            assertFalse(view.animated.isSelected());
            assertTrue(view.gauge.valueProperty().isBound());
            assertTrue(view.gauge.isReadoutVisible());
            assertEquals("", view.gauge.getUnit());
            assertFalse(view.gauge.isAnimated());
            assertFalse(view.gauge.getStyleClass().contains("dark"));
            bounds(0, 100);
            reading(0, "0");
            assertEquals(-135, view.gauge.getNeedleAngle());
            view.reading.setValue(50);
            reading(50, "50");
            assertEquals(0, view.gauge.getNeedleAngle());
            view.reading.setValue(100);
            reading(100, "100");
            assertEquals(135, view.gauge.getNeedleAngle());
        });
    }

    private void draft(String min, String max) {
        view.minimum.setText(min);
        view.maximum.setText(max);
    }

    private static void labeled(Control control, String name) {
        var label = assertInstanceOf(Label.class, control.queryAccessibleAttribute(LABELED_BY));
        assertEquals(name, label.getText());
    }

    @Test void accessibleLabelsPreserveCurrentText() throws Exception {
        fx(() -> {
            draft("25", "75");
            view.theme.setValue("Dark");
            var examples = (TextArea) view.lookup(".text-area");
            labeled(view.reading, "Reading");
            labeled(view.minimum, "Minimum");
            labeled(view.maximum, "Maximum");
            labeled(view.theme, "Theme");
            labeled(examples, "Java examples");
            assertEquals("25", view.minimum.queryAccessibleAttribute(TEXT));
            assertEquals("75", view.maximum.queryAccessibleAttribute(TEXT));
            assertEquals("Dark", view.theme.queryAccessibleAttribute(TEXT));
            assertEquals(examples.getText(), examples.queryAccessibleAttribute(TEXT));
        });
    }

    private void press(KeyCode key) {
        for (var type : List.of(KeyEvent.KEY_PRESSED, KeyEvent.KEY_RELEASED)) {
            view.reading.fireEvent(new KeyEvent(type, "", "", key, false, false, false, false));
        }
    }

    @ParameterizedTest
    @CsvSource({"0, 29", "1, 1.0000000000000111", "10000000000000000, 10000000000000100"})
    void keyboardReachesExactBoundsAndStepsInBothDirections(double min, double max) throws Exception {
        fx(() -> {
            draft(Double.toString(min), Double.toString(max));
            view.apply.fire();
            bounds(min, max);
            press(KeyCode.END);
            assertEquals(max, view.reading.getValue());
            assertEquals(max, view.gauge.queryAccessibleAttribute(VALUE));
            press(KeyCode.LEFT);
            assertTrue(view.gauge.getValue() < max, "Left must decrease the maximum reading");
            press(KeyCode.HOME);
            assertEquals(min, view.reading.getValue());
            assertEquals(min, view.gauge.queryAccessibleAttribute(VALUE));
            press(KeyCode.RIGHT);
            assertTrue(view.gauge.getValue() > min, "Right must increase the minimum reading");
        });
    }

    @Test void restoringStandardRangeKeepsFractionalReading() throws Exception {
        fx(() -> {
            draft("0", "29");
            view.apply.fire();
            press(KeyCode.RIGHT);
            reading(0.29, "0.29");
            draft("0", "100");
            view.apply.fire();
            reading(0.29, "0.29");
            press(KeyCode.END);
            reading(100, "100");
        });
    }

    @Test void commitsBothDraftsOnceAndKeepsReading() throws Exception {
        fx(() -> {
            var changes = new AtomicInteger();
            view.gauge.radialScaleProperty().addListener((_, _, _) -> changes.incrementAndGet());
            view.reading.setValue(50);
            draft("25", "75");
            bounds(0, 100);
            reading(50, "50");
            assertEquals(0, changes.get());
            view.apply.fire();
            bounds(25, 75);
            reading(50, "50");
            assertEquals(0, view.gauge.getNeedleAngle());
            assertEquals(1, changes.get());
        });
    }

    @Test void clampsAcrossDisjointRangesWithMotionEnabled() throws Exception {
        fx(() -> {
            var changes = new AtomicInteger();
            view.gauge.radialScaleProperty().addListener((_, _, _) -> changes.incrementAndGet());
            view.reading.setValue(50);
            view.animated.fire();
            view.theme.setValue("Dark");
            draft("-100", "0");
            view.apply.fire();
            bounds(-100, 0);
            reading(0, "0");
            assertEquals(135, view.gauge.getNeedleAngle());
            assertEquals(1, changes.get());
            draft("2.5", "7.5");
            view.apply.fire();
            bounds(2.5, 7.5);
            reading(2.5, "2.5");
            assertEquals(-135, view.gauge.getNeedleAngle());
            assertEquals(2, changes.get());
            assertTrue(view.gauge.isAnimated());
            assertTrue(view.gauge.getStyleClass().contains("dark"));
        });
    }

    @Test void invalidDraftsKeepWorkingPreviewUntilCorrected() throws Exception {
        fx(() -> {
            view.reading.setValue(50);
            var original = view.gauge.getRadialScale();
            String[][] rejected = {
                    {"", "5"}, {"2", "abc"}, {"NaN", "5"}, {"1", "Infinity"}, {"1", "1"},
                    {"-1e308", "1e308"}, {"1", "1.0000000000000002"}, {"10", "5"}
            };
            for (var pair : rejected) {
                draft(pair[0], pair[1]);
                view.apply.fire();
                assertEquals(pair[0], view.minimum.getText());
                assertEquals(pair[1], view.maximum.getText());
                assertTrue(view.error.isManaged() && view.error.isVisible());
                assertFalse(view.error.getText().isBlank());
                assertSame(original, view.gauge.getRadialScale());
                bounds(0, 100);
                reading(50, "50");
            }
            view.reading.setValue(25);
            reading(25, "25");
            assertEquals(-67.5, view.gauge.getNeedleAngle());
            view.maximum.setText("4e1");
            view.apply.fire();
            bounds(10, 40);
            reading(25, "25");
            assertEquals(0, view.gauge.getNeedleAngle());
            assertEquals("", view.error.getText());
            assertFalse(view.error.isManaged());
        });
    }

    @Test void disablingMotionSettlesImmediately() throws Exception {
        fx(() -> {
            view.animated.fire();
            view.reading.setValue(100);
            reading(100, "100");
            assertEquals(135, view.gauge.getTargetAngle());
            assertTrue(view.gauge.getNeedleAngle() < 135);
            view.animated.fire();
            assertEquals(135, view.gauge.getNeedleAngle());
            view.reading.setValue(50);
            reading(50, "50");
            assertEquals(0, view.gauge.getNeedleAngle());
        });
    }

    @Test void resizeAndThemePreserveLiveAnimatedReading() throws Exception {
        var settled = new CompletableFuture<Void>();
        fx(() -> {
            draft("-100", "0");
            view.apply.fire();
            view.reading.setValue(-50);
            view.animated.fire();
            view.resize(1200, 480);
            view.applyCss();
            view.layout();
            assertTrue(view.gauge.getWidth() > view.gauge.getHeight());
            var face = (Shape) view.gauge.lookup(".gauge-face");
            var tick = (Shape) view.gauge.lookup(".gauge-tick");
            var lightFace = face.getFill();
            var lightTick = tick.getStroke();
            view.theme.setValue("Dark");
            view.applyCss();
            assertNotEquals(lightFace, face.getFill());
            assertNotEquals(lightTick, tick.getStroke());
            view.resize(760, 850);
            view.layout();
            assertTrue(view.gauge.getWidth() < view.gauge.getHeight());
            view.theme.setValue("Light");
            view.applyCss();
            assertEquals(lightFace, face.getFill());
            assertEquals(lightTick, tick.getStroke());
            reading(-50, "-50");
            assertEquals(0, view.gauge.getNeedleAngle());
            view.gauge.needleAngleProperty().addListener((_, _, angle) -> {
                if (angle.doubleValue() == 135) settled.complete(null);
            });
            view.reading.setValue(0);
            reading(0, "0");
            assertTrue(view.gauge.getNeedleAngle() < 135);
        });
        settled.get(5, TimeUnit.SECONDS);
    }
}
