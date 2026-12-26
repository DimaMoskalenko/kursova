package com.sumdu.hr;

import com.sumdu.hr.ui.MainController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) {
        MainController controller = new MainController(stage);
        Scene scene = new Scene(controller.buildRoot(), 1140, 680);
        stage.setTitle("СумДУ — Курсова робота (Варіант 2: Кадри та підрозділи)");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
