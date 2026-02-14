package com.selfdriving;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.util.ArrayList;
import java.util.List;

public class CarCanvas extends Canvas {
    private Road road;
    private Car car;
    private List<Car> traffic;
    private AnimationTimer timer;

    public CarCanvas(double width, double height) {
        super(width, height);

        road = new Road(width / 2, width * 0.9, 3);
        car = new Car(road.getLaneCenter(1), 100, 30, 50, ControlType.AI);

        traffic = new ArrayList<>();
        traffic.add(new Car(road.getLaneCenter(1), -100, 30, 50, ControlType.DUMMY, 2));
        traffic.add(new Car(road.getLaneCenter(0), -300, 30, 50, ControlType.DUMMY, 2));
        traffic.add(new Car(road.getLaneCenter(2), -300, 30, 50, ControlType.DUMMY, 2));
        traffic.add(new Car(road.getLaneCenter(0), -500, 30, 50, ControlType.DUMMY, 2));
        traffic.add(new Car(road.getLaneCenter(1), -500, 30, 50, ControlType.DUMMY, 2));
        traffic.add(new Car(road.getLaneCenter(1), -700, 30, 50, ControlType.DUMMY, 2));
        traffic.add(new Car(road.getLaneCenter(2), -900, 30, 50, ControlType.DUMMY, 2));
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

    private void animate() {
        for (Car trafficCar : traffic) {
            trafficCar.update(road.borders, new ArrayList<>());
        }

        car.update(road.borders, traffic);

        GraphicsContext gc = getGraphicsContext2D();
        gc.setFill(Color.DARKGRAY);
        gc.fillRect(0, 0, getWidth(), getHeight());

        gc.save();
        gc.translate(0, -car.y + getHeight() * 0.7);

        road.draw(gc);

        for (Car trafficCar : traffic) {
            trafficCar.draw(gc, Color.RED, false);
        }

        car.draw(gc, Color.BLUE, true);

        gc.restore();
    }
}