package com.selfdriving;

public class Utils {
    public static Touch getIntersection(Point A, Point B, Point C, Point D) {
        double tTop = (D.x - C.x) * (A.y - C.y) - (D.y - C.y) * (A.x - C.x);
        double uTop = (C.y - A.y) * (A.x - B.x) - (C.x - A.x) * (A.y - B.y);
        double bottom = (D.y - C.y) * (B.x - A.x) - (D.x - C.x) * (B.y - A.y);

        if (bottom != 0) {
            double t = tTop / bottom;
            double u = uTop / bottom;
            if (t >= 0 && t <= 1 && u >= 0 && u <= 1) {
                return new Touch(
                        new Point(
                                lerp(A.x, B.x, t),
                                lerp(A.y, B.y, t)
                        ),
                        t
                );
            }
        }

        return null;
    }

    public static boolean polysIntersect(Point[] poly1, Point[] poly2) {
        for (int i = 0; i < poly1.length; i++) {
            for (int j = 0; j < poly2.length; j++) {
                Touch touch = getIntersection(
                        poly1[i],
                        poly1[(i + 1) % poly1.length],
                        poly2[j],
                        poly2[(j + 1) % poly2.length]
                );
                if (touch != null) {
                    return true;
                }
            }
        }
        return false;
    }

    public static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }
}