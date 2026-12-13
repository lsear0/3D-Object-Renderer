package src;

import java.awt.Color;

public class Triangle {
    private Point p1;
    private Point p2;
    private Point p3;
    private Color color;

    // Constructors
    public Triangle(Point p1, Point p2, Point p3) {
        this.p1 = p1;
        this.p2 = p2;
        this.p3 = p3;
        color = Color.white;
    }
    public Triangle(Point p1, Point p2, Point p3, Color color) {
        this.p1 = p1;
        this.p2 = p2;
        this.p3 = p3;
        this.color = color;
    }

    // Getters
    public Point getP1() { return p1; }
    public Point getP2() { return p2; }
    public Point getP3() { return p3; }
    public Point[] getPoints() { return new Point[]{p1, p2, p3}; }
    public Color getColor() { return color; }

    // Copiers
    public Point copyPoint(Point p) {
        Point pCopy = new Point(p.getX(), p.getY(), p.getZ());
        return pCopy;
    }
    public Point[] copyPoints() {
         return new Point[]{copyPoint(p1), copyPoint(p2), copyPoint(p3)}; 
    }

    // Unified point setter (unused)
    public void set(Point p, Matrix m) {
        // Note that m doesn't need to be a 1x4 matrix, it just needs to contain a 1x4 submatrix (design choice)
        if (m == null || m.length() < 4) {
            return;
        }

        if (p == null) {
            p = new Point(0, 0, 0);
        }
        p.setX(m.get(0, 0));
        p.setY(m.get(1, 0));
        p.setZ(m.get(2, 0));
        p.setW(m.get(3, 0));
    }
    
    public void setColor(Color color) { this.color = color; }
}
