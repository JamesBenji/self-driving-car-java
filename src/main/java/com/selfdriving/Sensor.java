package com.selfdriving;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.util.ArrayList;
import java.util.List;

public class Sensor {
    private Car car;
    public int rayCount;
    public double rayLength;
    private double raySpread;

    public List<Ray> rays;
    public List<Reading> readings;

    public Sensor(Car car) {
        this.car = car;
        this.rayCount = 5;
        this.rayLength = 150;
        this.raySpread = Math.PI / 2;

        this.rays = new ArrayList<>();
        this.readings = new ArrayList<>();
    }

    public void update(List<Segment> roadBorders, List<Car> traffic) {
        castRays();
        readings = new ArrayList<>();
        for (Ray ray : rays) {
            readings.add(getReading(ray, roadBorders, traffic));
        }
    }

    private Reading getReading(Ray ray, List<Segment> roadBorders, List<Car> traffic) {
        List<Touch> touches = new ArrayList<>();

        for (Segment border : roadBorders) {
            Touch touch = Utils.getIntersection(
                    ray.start, ray.end,
                    border.start, border.end
            );
            if (touch != null) {
                touches.add(touch);
            }
        }

        for (Car trafficCar : traffic) {
            Point[] poly = trafficCar.polygon;
            for (int j = 0; j < poly.length; j++) {
                Touch touch = Utils.getIntersection(
                        ray.start, ray.end,
                        poly[j], poly[(j + 1) % poly.length]
                );
                if (touch != null) {
                    touches.add(touch);
                }
            }
        }

        if (touches.isEmpty()) {
            return null;
        } else {
            double[] offsets = touches.stream().mapToDouble(e -> e.offset).toArray();
            double minOffset = Double.MAX_VALUE;
            for (double offset : offsets) {
                if (offset < minOffset) {
                    minOffset = offset;
                }
            }
            for (Touch touch : touches) {
                if (touch.offset == minOffset) {
                    return new Reading(touch.point, touch.offset);
                }
            }
        }
        return null;
    }

    private void castRays() {
        rays = new ArrayList<>();
        for (int i = 0; i < rayCount; i++) {
            double rayAngle = lerp(
                    raySpread / 2,
                    -raySpread / 2,
                    rayCount == 1 ? 0.5 : (double) i / (rayCount - 1)
            ) + car.angle;

            Point start = new Point(car.x, car.y);
            Point end = new Point(
                    car.x - Math.sin(rayAngle) * rayLength,
                    car.y - Math.cos(rayAngle) * rayLength
            );
            rays.add(new Ray(start, end));
        }
    }

    public void draw(GraphicsContext gc) {
        for (int i = 0; i < rayCount; i++) {
            Point end = rays.get(i).end;
            if (readings.get(i) != null) {
                end = readings.get(i).point;
            }

            gc.setStroke(Color.YELLOW);
            gc.setLineWidth(2);
            gc.strokeLine(rays.get(i).start.x, rays.get(i).start.y, end.x, end.y);

            gc.setStroke(Color.BLACK);
            gc.setLineWidth(2);
            gc.strokeLine(rays.get(i).end.x, rays.get(i).end.y, end.x, end.y);
        }
    }

    private double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }
}