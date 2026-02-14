package com.selfdriving;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;

public class GameScreen extends BorderPane {

    private CarCanvas carCanvas;
    private Runnable onBackToMenu;
    private ControlType controlType;

    public GameScreen(ControlType controlType, Runnable onBackToMenu) {
        this.controlType = controlType;
        this.onBackToMenu = onBackToMenu;
        setupUI();
    }

    private void setupUI() {

        setStyle("-fx-background-color: #ffffff;");

        carCanvas = new CarCanvas(400, 600, controlType);

        HBox topBar = new HBox(16);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(16, 24, 16, 24));
        topBar.setStyle(
                "-fx-background-color: #ffffff;" +
                        "-fx-border-color: #e5e7eb;" +
                        "-fx-border-width: 0 0 1 0;"
        );

        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.rgb(0, 0, 0, 0.05));
        shadow.setRadius(6);
        shadow.setOffsetY(2);
        topBar.setEffect(shadow);

        Label modeLabel = new Label(controlType == ControlType.AI ? "Self-Drive Mode" : "Manual Mode");
        modeLabel.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-font-weight: 600;" +
                        "-fx-text-fill: #374151;" +
                        "-fx-padding: 4 10 4 10;" +
                        "-fx-background-color: #f3f4f6;" +
                        "-fx-background-radius: 6;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button backButton = createSecondaryButton("Back");
        backButton.setOnAction(e -> {

            carCanvas.stop();

            if (carCanvas.isCarDamaged()) {
                int finalScore = carCanvas.getScore();
                String mode = controlType == ControlType.AI ? "AI" : "Manual";
                HighScoreManager.addScore(finalScore, mode);
            }

            onBackToMenu.run();
        });

        Button restartButton = createPrimaryButton("Restart");
        restartButton.setOnAction(e -> restart());

        topBar.getChildren().addAll(modeLabel, spacer, backButton, restartButton);

        setTop(topBar);
        setCenter(carCanvas);

        carCanvas.start();
    }

    private Button createPrimaryButton(String text) {
        Button button = new Button(text);

        String baseStyle =
                "-fx-font-size: 13px;" +
                        "-fx-font-weight: 600;" +
                        "-fx-text-fill: #ffffff;" +
                        "-fx-background-color: #111827;" +
                        "-fx-padding: 8 18 8 18;" +
                        "-fx-background-radius: 8;" +
                        "-fx-cursor: hand;";

        String hoverStyle =
                "-fx-font-size: 13px;" +
                        "-fx-font-weight: 600;" +
                        "-fx-text-fill: #ffffff;" +
                        "-fx-background-color: #1f2937;" +
                        "-fx-padding: 8 18 8 18;" +
                        "-fx-background-radius: 8;" +
                        "-fx-cursor: hand;";

        String pressedStyle =
                "-fx-font-size: 13px;" +
                        "-fx-font-weight: 600;" +
                        "-fx-text-fill: #ffffff;" +
                        "-fx-background-color: #000000;" +
                        "-fx-padding: 8 18 8 18;" +
                        "-fx-background-radius: 8;" +
                        "-fx-scale-x: 0.98;" +
                        "-fx-scale-y: 0.98;";

        button.setStyle(baseStyle);

        button.setOnMouseEntered(e -> button.setStyle(hoverStyle));
        button.setOnMouseExited(e -> button.setStyle(baseStyle));
        button.setOnMousePressed(e -> button.setStyle(pressedStyle));
        button.setOnMouseReleased(e -> button.setStyle(hoverStyle));

        return button;
    }

    private Button createSecondaryButton(String text) {
        Button button = new Button(text);

        String baseStyle =
                "-fx-font-size: 13px;" +
                        "-fx-font-weight: 600;" +
                        "-fx-text-fill: #374151;" +
                        "-fx-background-color: #f3f4f6;" +
                        "-fx-padding: 8 18 8 18;" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-color: #e5e7eb;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 8;" +
                        "-fx-cursor: hand;";

        String hoverStyle =
                "-fx-font-size: 13px;" +
                        "-fx-font-weight: 600;" +
                        "-fx-text-fill: #111827;" +
                        "-fx-background-color: #e5e7eb;" +
                        "-fx-padding: 8 18 8 18;" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-radius: 8;" +
                        "-fx-cursor: hand;";

        String pressedStyle =
                "-fx-font-size: 13px;" +
                        "-fx-font-weight: 600;" +
                        "-fx-text-fill: #111827;" +
                        "-fx-background-color: #d1d5db;" +
                        "-fx-padding: 8 18 8 18;" +
                        "-fx-background-radius: 8;" +
                        "-fx-scale-x: 0.98;" +
                        "-fx-scale-y: 0.98;";

        button.setStyle(baseStyle);

        button.setOnMouseEntered(e -> button.setStyle(hoverStyle));
        button.setOnMouseExited(e -> button.setStyle(baseStyle));
        button.setOnMousePressed(e -> button.setStyle(pressedStyle));
        button.setOnMouseReleased(e -> button.setStyle(hoverStyle));
        return button;
    }

    private void restart() {

        if (carCanvas.isCarDamaged()) {
            int finalScore = carCanvas.getScore();
            String mode = controlType == ControlType.AI ? "AI" : "Manual";
            HighScoreManager.addScore(finalScore, mode);
        }

        carCanvas.stop();
        setupUI();
    }
}
