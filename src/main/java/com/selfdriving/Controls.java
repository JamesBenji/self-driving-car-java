package com.selfdriving;

import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import java.util.HashSet;
import java.util.Set;


public class Controls {
    public boolean forward;
    public boolean left;
    public boolean right;
    public boolean reverse;

    private static Set<KeyCode> pressedKeys = new HashSet<>();

    public Controls(ControlType type) {
        this.forward = false;
        this.left = false;
        this.right = false;
        this.reverse = false;

        switch (type) {
            case KEYS:
                addKeyboardListeners();
                break;
            case DUMMY:
                this.forward = true;
                break;
        }
    }

    private void addKeyboardListeners() {
    }

    public static void handleKeyPressed(KeyEvent e) {
        pressedKeys.add(e.getCode());
    }

    public static void handleKeyReleased(KeyEvent e) {
        pressedKeys.remove(e.getCode());
    }

    public void update() {
        forward = pressedKeys.contains(KeyCode.W) || pressedKeys.contains(KeyCode.UP);
        left = pressedKeys.contains(KeyCode.A) || pressedKeys.contains(KeyCode.LEFT);
        right = pressedKeys.contains(KeyCode.D) || pressedKeys.contains(KeyCode.RIGHT);
        reverse = pressedKeys.contains(KeyCode.S) || pressedKeys.contains(KeyCode.DOWN);
    }
}