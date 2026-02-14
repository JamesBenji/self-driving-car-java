package com.selfdriving;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage primaryStage) {
        CarCanvas carCanvas = new CarCanvas(400, 600);

        HBox root = new HBox();
        root.getChildren().add(carCanvas);

        Scene scene = new Scene(root, 400, 600);
        primaryStage.setTitle("Rule-Based Self Driving Car");
        primaryStage.setScene(scene);
        primaryStage.show();

        carCanvas.start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}