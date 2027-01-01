package dev.exoticaui.javafx.showcase;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public final class Showcase extends Application {
    private ShowcaseView view;

    @Override public void start(Stage stage) {
        view = new ShowcaseView();
        stage.setTitle("ExoticaUI • Radial gauge");
        stage.setScene(new Scene(view, 1000, 660));
        stage.setMinWidth(740);
        stage.setMinHeight(360);
        stage.show();
        view.reading.requestFocus();
    }

    @Override public void stop() {
        view.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
