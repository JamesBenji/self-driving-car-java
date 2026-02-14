package com.selfdriving;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.util.ArrayList;
import java.util.List;

public class Road {
    private double x;
    private double width;
    private int laneCount;
    private double left;
    private double right;
    public List<Segment> borders;
    private double top = -1000000;
    private double bottom = 1000000;

    public Road(double x, double width, int laneCount) {
        this.x = x;
        this.width = width;
        this.laneCount = laneCount;

        this.left = x - width / 2;
        this.right = x + width / 2;

        this.borders = new ArrayList<>();
        this.borders.add(new Segment(new Point(left, top), new Point(left, bottom)));
        this.borders.add(new Segment(new Point(right, top), new Point(right, bottom)));
    }

    public double getLaneCenter(int laneIndex) {
        double laneWidth = width / laneCount;
        return left + laneWidth / 2 + Math.min(laneIndex, laneCount - 1) * laneWidth;
    }

    public void draw(GraphicsContext gc) {
        gc.setLineWidth(5);
        gc.setStroke(Color.WHITE);

        for (int i = 1; i <= laneCount - 1; i++) {
            double x = lerp(left, right, (double) i / laneCount);

            gc.setLineDashes(20, 20);
            gc.strokeLine(x, top, x, bottom);
        }

        gc.setLineDashes();
        gc.setStroke(Color.WHITE);
        for (Segment border : borders) {
            gc.strokeLine(border.start.x, border.start.y, border.end.x, border.end.y);
        }
    }

    private double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }
}