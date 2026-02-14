package com.selfdriving;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class Main extends Application {
    private StackPane root;
    private Scene scene;

    @Override
    public void start(Stage primaryStage) {
        root = new StackPane();
        scene = new Scene(root, 600, 700);

        scene.setOnKeyPressed(Controls::handleKeyPressed);
        scene.setOnKeyReleased(Controls::handleKeyReleased);

        primaryStage.setTitle("Rule-Based Self Driving Car");
        primaryStage.setScene(scene);
        primaryStage.show();

        showMenu();
    }

    private void showMenu() {
        MenuScreen menu = new MenuScreen(controlType -> {
            showGame(controlType);
        });

        root.getChildren().clear();
        root.getChildren().add(menu);
    }

    private void showGame(ControlType controlType) {
        GameScreen game = new GameScreen(controlType, this::showMenu);

        root.getChildren().clear();
        root.getChildren().add(game);
    }

    public static void main(String[] args) {
        launch(args);
    }
}