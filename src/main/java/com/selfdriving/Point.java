package com.selfdriving;

public class Point {
    public double x;
    public double y;

    public Point(double x, double y) {
        this.x = x;
        this.y = y;
    }
}

class Segment {
    public Point start;
    public Point end;

    public Segment(Point start, Point end) {
        this.start = start;
        this.end = end;
    }
}

class Ray {
    public Point start;
    public Point end;

    public Ray(Point start, Point end) {
        this.start = start;
        this.end = end;
    }
}

class Touch {
    public Point point;
    public double offset;

    public Touch(Point point, double offset) {
        this.point = point;
        this.offset = offset;
    }
}

class Reading {
    public Point point;
    public double offset;

    public Reading(Point point, double offset) {
        this.point = point;
        this.offset = offset;
    }
}