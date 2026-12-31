package example;

import dev.exoticaui.javafx.radialgauge.*;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.scene.Scene;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.List;

public final class GaugeDemo {
    public static void main(String[] args) {
        Platform.startup(() -> show(List.of(args).contains("--check")));
    }

    private static void show(boolean check) {
        var input = new SimpleDoubleProperty();
        var gauge = new RadialGauge();
        gauge.setRadialScale(new RadialScale(0, 10, -135, 270, 10, 10, List.of(new WarningZone(8, 10))));
        gauge.setReadoutVisible(true);
        gauge.setUnit("bar");
        gauge.getStyleClass().add("dark");
        gauge.setStyle("-exotica-needle: #64f5d4;");
        var paired = new PairedGauge();
        for (var view : List.of(gauge, paired)) {
            view.setPrefSize(360, 360);
            view.valueProperty().bind(input);
            view.setAnimated(true);
        }
        var stage = new Stage();
        stage.setScene(new Scene(new HBox(12, gauge, paired)));
        stage.show();

        var interrupt = new PauseTransition(Duration.millis(125));
        interrupt.setOnFinished(_ -> {
            double before = gauge.getNeedleAngle();
            input.set(6.5);
            System.out.printf("Retarget %.2f° → %.2f° (target %.2f°)%n",
                    before, gauge.getNeedleAngle(), gauge.getTargetAngle());
        });
        var report = new PauseTransition(Duration.seconds(1));
        report.setOnFinished(_ -> {
            for (var view : List.of(gauge, paired)) {
                System.out.println(view.getDisplayValue() + " " + view.getUnit() + " at " + view.getNeedleAngle() + "°");
            }
            if (check) stage.close();
        });
        input.set(10);
        interrupt.play();
        report.play();
    }
}
