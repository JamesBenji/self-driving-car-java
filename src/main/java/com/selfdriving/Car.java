package com.selfdriving;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.util.List;

public class Car {
    public double x;
    public double y;
    private double width;
    private double height;

    private double speed;
    private double acceleration;
    private double maxSpeed;
    private double friction;
    public double angle;
    private boolean damaged;

    private Controls controls;
    private Sensor sensor;
    private ControlType controlType;

    public Point[] polygon;

    // Rule-based parameters
    private static final double SAFE_DISTANCE = 100.0;
    private static final double DANGER_DISTANCE = 50.0;
    private static final double LANE_CHANGE_DISTANCE = 80.0;

    public Car(double x, double y, double width, double height, ControlType controlType) {
        this(x, y, width, height, controlType, 3);
    }

    public Car(double x, double y, double width, double height, ControlType controlType, double maxSpeed) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;

        this.speed = 0;
        this.acceleration = 0.2;
        this.maxSpeed = maxSpeed;
        this.friction = 0.05;
        this.angle = 0;
        this.damaged = false;

        this.controlType = controlType;

        if (controlType != ControlType.DUMMY) {
            this.sensor = new Sensor(this);
        }
        this.controls = new Controls(controlType);
    }

    public void update(List<Segment> roadBorders, List<Car> traffic) {
        if (!damaged) {
            move();
            polygon = createPolygon();
            damaged = assessDamage(roadBorders, traffic);
        }
        if (sensor != null) {
            sensor.update(roadBorders, traffic);

            // Rule-based decision making
            if (controlType == ControlType.AI) {
                makeRuleBasedDecision();
            }
        }
    }

    /**
     * Rule-based decision making system:
     * 1. Always move forward unless danger is imminent
     * 2. Steer away from closest obstacles
     * 3. Prefer center lane when safe
     */
    private void makeRuleBasedDecision() {
        // Reset controls
        controls.forward = true;
        controls.left = false;
        controls.right = false;
        controls.reverse = false;

        if (sensor.readings.isEmpty()) {
            return;
        }

        // Get distances from sensor readings (5 rays: left, left-center, center, right-center, right)
        double[] distances = new double[sensor.rayCount];
        for (int i = 0; i < sensor.rayCount; i++) {
            Reading reading = sensor.readings.get(i);
            distances[i] = reading == null ? Double.MAX_VALUE : reading.offset * sensor.rayLength;
        }

        // Find minimum distance and which sensor detected it
        double minDistance = Double.MAX_VALUE;
        int minIndex = -1;
        for (int i = 0; i < distances.length; i++) {
            if (distances[i] < minDistance) {
                minDistance = distances[i];
                minIndex = i;
            }
        }

        // Decision logic based on obstacle proximity
        if (minDistance < DANGER_DISTANCE) {
            // Emergency: obstacle very close
            controls.forward = false;

            // Steer away from the obstacle
            if (minIndex < sensor.rayCount / 2) {
                // Obstacle on left side, steer right
                controls.right = true;
            } else if (minIndex > sensor.rayCount / 2) {
                // Obstacle on right side, steer left
                controls.left = true;
            }
        } else if (minDistance < LANE_CHANGE_DISTANCE) {
            // Proactive: obstacle approaching, start steering
            controls.forward = true;

            // Determine which side has more space
            double leftSpace = 0;
            double rightSpace = 0;

            for (int i = 0; i < sensor.rayCount / 2; i++) {
                leftSpace += distances[i];
            }
            for (int i = sensor.rayCount / 2 + 1; i < sensor.rayCount; i++) {
                rightSpace += distances[i];
            }

            // Steer toward the side with more space
            if (leftSpace > rightSpace) {
                controls.left = true;
            } else if (rightSpace > leftSpace) {
                controls.right = true;
            }
        } else {
            // Safe: maintain forward motion with slight center bias
            controls.forward = true;

            // Gentle steering to keep centered
            double centerDistance = distances[sensor.rayCount / 2];
            if (centerDistance < SAFE_DISTANCE) {
                // Something ahead in center, check sides
                if (distances[0] + distances[1] > distances[sensor.rayCount - 1] + distances[sensor.rayCount - 2]) {
                    controls.left = true;
                } else {
                    controls.right = true;
                }
            }
        }
    }

    private boolean assessDamage(List<Segment> roadBorders, List<Car> traffic) {
        for (Segment border : roadBorders) {
            if (Utils.polysIntersect(polygon, new Point[]{border.start, border.end})) {
                return true;
            }
        }
        for (Car trafficCar : traffic) {
            if (Utils.polysIntersect(polygon, trafficCar.polygon)) {
                return true;
            }
        }
        return false;
    }

    private Point[] createPolygon() {
        Point[] points = new Point[4];
        double rad = Math.hypot(width, height) / 2;
        double alpha = Math.atan2(width, height);
        points[0] = new Point(
                x - Math.sin(angle - alpha) * rad,
                y - Math.cos(angle - alpha) * rad
        );
        points[1] = new Point(
                x - Math.sin(angle + alpha) * rad,
                y - Math.cos(angle + alpha) * rad
        );
        points[2] = new Point(
                x - Math.sin(Math.PI + angle - alpha) * rad,
                y - Math.cos(Math.PI + angle - alpha) * rad
        );
        points[3] = new Point(
                x - Math.sin(Math.PI + angle + alpha) * rad,
                y - Math.cos(Math.PI + angle + alpha) * rad
        );
        return points;
    }

    private void move() {
        // Only forward movement (no reverse)
        if (controls.forward) {
            speed += acceleration;
        } else {
            // Coast to a stop when not accelerating
            if (speed > 0) {
                speed -= friction * 2; // Brake faster when not pressing forward
            }
        }

        if (speed > maxSpeed) {
            speed = maxSpeed;
        }
        if (speed < 0) {
            speed = 0; // No reverse
        }

        if (Math.abs(speed) < friction) {
            speed = 0;
        }

        // Steering only works when moving
        if (speed > 0.1) {
            if (controls.left) {
                angle += 0.03;
            }
            if (controls.right) {
                angle -= 0.03;
            }
        }

        x -= Math.sin(angle) * speed;
        y -= Math.cos(angle) * speed;
    }

    public void draw(GraphicsContext gc, Color color, boolean drawSensor) {
        if (damaged) {
            gc.setFill(Color.GRAY);
        } else {
            gc.setFill(color);
        }
        gc.beginPath();
        gc.moveTo(polygon[0].x, polygon[0].y);
        for (int i = 1; i < polygon.length; i++) {
            gc.lineTo(polygon[i].x, polygon[i].y);
        }
        gc.closePath();
        gc.fill();

        if (sensor != null && drawSensor) {
            sensor.draw(gc);
        }
    }
}