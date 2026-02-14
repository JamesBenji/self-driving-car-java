package com.selfdriving;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class CarCanvas extends Canvas {
    private Road road;
    private Car car;
    private List<Car> traffic;
    private AnimationTimer timer;
    private Random random;
    private double nextTrafficY;
    private int score;
    private double distanceTraveled;
    private ControlType controlType;

    public CarCanvas(double width, double height, ControlType controlType) {
        super(width, height);
        this.controlType = controlType;
        this.random = new Random();
        this.score = 0;
        this.distanceTraveled = 0;

        road = new Road(width / 2, width * 0.9, 3);
        car = new Car(road.getLaneCenter(1), 100, 30, 50, controlType);

        traffic = new ArrayList<>();
        nextTrafficY = -100;
        generateInitialTraffic(15);
    }

    private void generateInitialTraffic(int count) {
        for (int i = 0; i < count; i++) {
            addRandomTrafficCar();
        }
    }

    private void addRandomTrafficCar() {
        int lane = random.nextInt(3);
        double speed = 1.5 + random.nextDouble() * 1.5;
        traffic.add(new Car(road.getLaneCenter(lane), nextTrafficY, 30, 50, ControlType.DUMMY, speed));
        nextTrafficY -= 150 + random.nextInt(200);
    }

    public int getScore() {
        return score;
    }

    public boolean isCarDamaged() {
        return car.isDamaged();
    }

    public void start() {
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                animate();
            }
        };
        timer.start();
    }

    public void stop() {
        if (timer != null) {
            timer.stop();
        }
    }

    private void animate() {
        for (Car trafficCar : traffic) {
            trafficCar.update(road.borders, new ArrayList<>());
        }

        if (controlType == ControlType.KEYS) {
            car.getControls().update();
        }
        car.update(road.borders, traffic);

        if (!car.isDamaged()) {
            distanceTraveled += Math.abs(car.speed);
            score = (int) (distanceTraveled / 10);

            if (car.y < nextTrafficY + 500) {
                addRandomTrafficCar();
            }

            traffic.removeIf(t -> t.y > car.y + 300);
        }

        GraphicsContext gc = getGraphicsContext2D();
        gc.setFill(Color.DARKGRAY);
        gc.fillRect(0, 0, getWidth(), getHeight());

        gc.save();
        gc.translate(0, -car.y + getHeight() * 0.7);

        road.draw(gc);

        for (Car trafficCar : traffic) {
            trafficCar.draw(gc, Color.RED, false);
        }

        car.draw(gc, Color.BLUE, controlType == ControlType.AI);

        gc.restore();

        gc.setFill(Color.WHITE);
        gc.setFont(new Font("Arial", 20));
        gc.fillText("Score: " + score, 10, 30);

        if (car.isDamaged()) {
            gc.setFont(new Font("Arial", 40));
            gc.fillText("GAME OVER", getWidth() / 2 - 100, getHeight() / 2);
            gc.setFont(new Font("Arial", 20));
            gc.fillText("Final Score: " + score, getWidth() / 2 - 70, getHeight() / 2 + 40);
        }
    }
}