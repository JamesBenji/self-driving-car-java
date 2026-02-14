package com.selfdriving;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

import java.util.List;
import java.util.function.Consumer;

public class MenuScreen extends ScrollPane {

    private Consumer<ControlType> onModeSelected;

    public MenuScreen(Consumer<ControlType> onModeSelected) {
        this.onModeSelected = onModeSelected;
        setupUI();
    }

    private void setupUI() {

        VBox content = new VBox();
        content.setAlignment(Pos.TOP_CENTER);
        content.setSpacing(20);
        content.setPadding(new Insets(20, 20, 20, 20));
        content.setStyle("-fx-background-color: #ffffff;");

        Label title = new Label("Self-Driving Car");
        title.setStyle(
                "-fx-font-family: 'Inter', system-ui, sans-serif;" +
                        "-fx-font-size: 36px;" +
                        "-fx-font-weight: 700;" +
                        "-fx-text-fill: #111827;"
        );

        Label subtitle = new Label("Neural Network Simulator");
        subtitle.setStyle(
                "-fx-font-family: 'Inter', system-ui, sans-serif;" +
                        "-fx-font-size: 15px;" +
                        "-fx-text-fill: #6b7280;"
        );

        Label modeLabel = new Label("SELECT MODE");
        modeLabel.setStyle(
                "-fx-font-size: 11px;" +
                        "-fx-font-weight: 600;" +
                        "-fx-text-fill: #9ca3af;" +
                        "-fx-padding: 12 0 0 0;"
        );

        Button aiButton = createModeButton(
                "Self-Drive",
                "Watch the neural network drive autonomously",
                "",
                ControlType.AI
        );

        Button manualButton = createModeButton(
                "Manual Drive",
                "Control the vehicle using your keyboard",
                "",
                ControlType.KEYS
        );

        VBox funFactBox = createFunFactBox();
        VBox controlsCard = createControlsCard();
        VBox highScoreBox = createHighScoreBox();

        content.getChildren().addAll(
                title,
                modeLabel,
                aiButton,
                manualButton,
                funFactBox,
                controlsCard,
                highScoreBox
        );

        setContent(content);
        setFitToWidth(true);
        setStyle("-fx-background-color: #ffffff;");
        setPannable(true);
        setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
    }

    private Button createModeButton(String title, String description, String icon, ControlType type) {

        Button button = new Button();
        button.setPrefWidth(460);
        button.setPrefHeight(75);

        HBox content = new HBox(16);
        content.setAlignment(Pos.CENTER_LEFT);
        content.setPadding(new Insets(18));

        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-font-size: 26px;");

        VBox textBox = new VBox(4);
        textBox.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label(title);
        titleLabel.setStyle(
                "-fx-font-size: 17px;" +
                        "-fx-font-weight: 600;" +
                        "-fx-text-fill: #111827;"
        );

        Label descLabel = new Label(description);
        descLabel.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-text-fill: #6b7280;"
        );

        textBox.getChildren().addAll(titleLabel, descLabel);
        content.getChildren().addAll(textBox);

        button.setGraphic(content);

        String baseStyle =
                "-fx-background-color: #ffffff;" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: #e5e7eb;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 10;" +
                        "-fx-cursor: hand;";

        String hoverStyle =
                "-fx-background-color: #f9fafb;" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: #d1d5db;" +
                        "-fx-border-radius: 10;" +
                        "-fx-cursor: hand;";

        String pressedStyle =
                "-fx-background-color: #f3f4f6;" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-radius: 10;";

        button.setStyle(baseStyle);

        button.setOnMouseEntered(e -> button.setStyle(hoverStyle));
        button.setOnMouseExited(e -> button.setStyle(baseStyle));
        button.setOnMousePressed(e -> button.setStyle(pressedStyle));
        button.setOnMouseReleased(e -> button.setStyle(hoverStyle));

        button.setOnAction(e -> onModeSelected.accept(type));

        return button;
    }

    private VBox createControlsCard() {

        VBox card = createCardContainer();
        card.setMaxWidth(460);

        Label header = new Label("Keyboard Controls");
        header.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-font-weight: 600;" +
                        "-fx-text-fill: #9ca3af;"
        );

        HBox controls = new HBox(30);
        controls.setAlignment(Pos.CENTER);

        String[] keys = {"W / ↑  Forward", "A / ←  Left", "D / →  Right"};

        for (String key : keys) {
            Label keyLabel = new Label(key);
            keyLabel.setStyle(
                    "-fx-font-size: 13px;" +
                            "-fx-font-weight: 500;" +
                            "-fx-text-fill: #374151;"
            );
            controls.getChildren().add(keyLabel);
        }

        card.getChildren().addAll(header, controls);

        return card;
    }

    private VBox createHighScoreBox() {

        VBox box = createCardContainer();
        box.setMaxWidth(500);

        Label header = new Label("High Scores");
        header.setStyle(
                "-fx-font-size: 18px;" +
                        "-fx-font-weight: 700;" +
                        "-fx-text-fill: #111827;"
        );

        VBox scoresContainer = new VBox(10);

        List<HighScoreManager.ScoreEntry> scores = HighScoreManager.getHighScores();

        if (scores.isEmpty()) {
            Label noScores = new Label("No high scores yet — be the first!");
            noScores.setStyle("-fx-text-fill: #6b7280;");
            scoresContainer.getChildren().add(noScores);
        } else {
            for (int i = 0; i < Math.min(5, scores.size()); i++) {

                HighScoreManager.ScoreEntry entry = scores.get(i);

                HBox row = new HBox(20);
                row.setAlignment(Pos.CENTER_LEFT);

                Label position = new Label((i + 1) + ".");
                position.setStyle("-fx-font-weight: 600; -fx-text-fill: #111827;");

                Label score = new Label(String.valueOf(entry.score));
                score.setStyle("-fx-font-weight: 600; -fx-text-fill: #111827;");

                Label mode = new Label(entry.mode);
                mode.setStyle(
                        "-fx-font-size: 11px;" +
                                "-fx-font-weight: 600;" +
                                "-fx-text-fill: #374151;" +
                                "-fx-padding: 2 8 2 8;" +
                                "-fx-background-color: #f3f4f6;" +
                                "-fx-background-radius: 6;"
                );

                Label date = new Label(entry.date);
                date.setStyle("-fx-text-fill: #9ca3af;");

                row.getChildren().addAll(position, score, mode, date);
                scoresContainer.getChildren().add(row);
            }
        }

        Button clearButton = createSmallButton("Clear Scores");
        clearButton.setOnAction(e -> {
            HighScoreManager.clearScores();
            setupUI();
        });

        box.getChildren().addAll(header, scoresContainer, clearButton);

        return box;
    }

    private VBox createFunFactBox() {

        VBox box = createCardContainer();
        box.setMaxWidth(500);

        Label header = new Label("Fun Fact");
        header.setStyle(
                "-fx-font-size: 18px;" +
                        "-fx-font-weight: 700;" +
                        "-fx-text-fill: #111827;"
        );

        TextFlow factText = new TextFlow();
        factText.setPrefWidth(420);
        factText.setPadding(new Insets(14));
        factText.setStyle(
                "-fx-background-color: #f9fafb;" +
                        "-fx-background-radius: 8;"
        );

        Text loading = new Text("Loading...");
        loading.setFill(Color.web("#6b7280"));
        factText.getChildren().add(loading);

        Button refreshButton = createSmallButton("New Fact");
        refreshButton.setOnAction(e -> loadCarFact(factText));

        box.getChildren().addAll(header, factText, refreshButton);

        loadCarFact(factText);

        return box;
    }

    private VBox createCardContainer() {

        VBox box = new VBox(14);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(20));

        box.setStyle(
                "-fx-background-color: #ffffff;" +
                        "-fx-border-color: #e5e7eb;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 12;" +
                        "-fx-background-radius: 12;"
        );

        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.rgb(0, 0, 0, 0.06));
        shadow.setRadius(6);
        shadow.setOffsetY(2);
        box.setEffect(shadow);

        return box;
    }

    private Button createSmallButton(String text) {

        Button button = new Button(text);

        String baseStyle =
                "-fx-font-size: 12px;" +
                        "-fx-font-weight: 600;" +
                        "-fx-text-fill: #374151;" +
                        "-fx-background-color: #f3f4f6;" +
                        "-fx-padding: 6 14 6 14;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #e5e7eb;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 6;" +
                        "-fx-cursor: hand;";

        String hoverStyle =
                "-fx-font-size: 12px;" +
                        "-fx-font-weight: 600;" +
                        "-fx-text-fill: #111827;" +
                        "-fx-background-color: #e5e7eb;" +
                        "-fx-padding: 6 14 6 14;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-radius: 6;" +
                        "-fx-cursor: hand;";

        button.setStyle(baseStyle);
        button.setOnMouseEntered(e -> button.setStyle(hoverStyle));
        button.setOnMouseExited(e -> button.setStyle(baseStyle));

        return button;
    }

    private void loadCarFact(TextFlow factText) {

        new Thread(() -> {

            String fact = CarFactAPI.getRandomCarFact();

            Platform.runLater(() -> {
                factText.getChildren().clear();
                Text text = new Text(fact);
                text.setFill(Color.web("#374151"));
                text.setFont(Font.font("Inter", 14));
                factText.getChildren().add(text);
            });

        }).start();
    }
}